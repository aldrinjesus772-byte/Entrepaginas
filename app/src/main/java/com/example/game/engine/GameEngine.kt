package com.example.game.engine

import com.example.game.audio.SoundEngine
import com.example.game.data.GameContent
import com.example.game.data.SaveRepository
import com.example.game.model.DialogueAccent
import com.example.game.model.DialogueMessage
import com.example.game.model.FragmentSpawn
import com.example.game.model.GamePhysics
import com.example.game.model.InteractionPrompt
import com.example.game.model.KittenAnimState
import com.example.game.model.MicroMemorySession
import com.example.game.model.PhotoSpawn
import com.example.game.model.PlatformDef
import com.example.game.model.PropDef
import com.example.game.model.PropKind
import com.example.game.model.PushableDef
import com.example.game.model.ZoneId
import com.example.game.model.ZoneLayout
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.round
import kotlin.math.sign
import kotlin.math.sin
import kotlin.random.Random

data class RuntimePlatform(
    val def: PlatformDef,
    var active: Boolean,
    var currentY: Float = def.y,
    var unlockAlpha: Float = if (def.unlockedBy == null) 1f else 0f
)

data class RuntimePushable(
    val def: PushableDef,
    var x: Float = def.x,
    var y: Float = def.y,
    var vx: Float = 0f,
    var vy: Float = 0f
)

data class RuntimePhoto(
    val def: PhotoSpawn,
    var collected: Boolean,
    var currentY: Float = def.y
)

data class RuntimeFragment(
    val def: FragmentSpawn,
    var collected: Boolean,
    var currentY: Float = def.y
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var colorArgb: Long,
    var life: Float,
    var maxLife: Float,
    val kind: ParticleKind
)

enum class ParticleKind {
    MOTE, SPARKLE, DUST, RAIN, FLYING_PHOTO
}

data class VirtualControlsState(
    var left: Boolean = false,
    var right: Boolean = false,
    var run: Boolean = false,
    var jumpHeld: Boolean = false
)

interface EngineCallbacks {
    fun onZoneChanged(zoneId: ZoneId)
    fun onPromptChanged(prompt: InteractionPrompt)
    fun onDialogueShow(dialogue: DialogueMessage)
    fun onDialogueClear()
    fun onMicroMemoryStart(session: MicroMemorySession)
    fun onEndingTriggered()
}

class GameEngine(
    private val saveRepository: SaveRepository,
    private val soundEngine: SoundEngine,
    private val callbacks: EngineCallbacks
) {
    var zoneId: ZoneId = saveRepository.getState().currentZone
        private set
    var layout: ZoneLayout = GameContent.zoneLayouts[zoneId]!!
        private set

    // Kitten physics & animation state
    var kittenX: Float = layout.spawnX
    var kittenY: Float = layout.spawnY
    var kittenVx: Float = 0f
    var kittenVy: Float = 0f
    var kittenFacingRight: Boolean = true
    var kittenGrounded: Boolean = false
    var kittenAnimState: KittenAnimState = KittenAnimState.IDLE
    var kittenFrameKey: String = "idle_0"
    var squashX: Float = 1f
    var squashY: Float = 1f
    var emoteText: String = ""
    var emoteAlpha: Float = 0f
    var emoteOffsetY: Float = -34f

    private var wasGrounded: Boolean = false
    private var coyoteTimer: Float = 0f
    private var jumpBufferTimer: Float = 0f
    private var airJumpsRemaining: Int = GamePhysics.MAX_AIR_JUMPS
    private var animTime: Float = 0f
    private var idleSeconds: Float = 0f
    private var blinkTimer: Float = 2.6f
    private var isBlinking: Boolean = false
    private var earTwitchTimer: Float = 3.5f
    private var earTwitchActive: Float = 0f
    private var actionLockTimer: Float = 0f
    private var pushSoundCooldown: Float = 0f

    // World runtime objects
    val platforms = mutableListOf<RuntimePlatform>()
    val pushables = mutableListOf<RuntimePushable>()
    val photos = mutableListOf<RuntimePhoto>()
    val fragments = mutableListOf<RuntimeFragment>()
    val particles = mutableListOf<Particle>()
    val ambientParticles = mutableListOf<Particle>()

    var portalActive: Boolean = false
    var portalRevealAlpha: Float = 0f
    var returnRaceActive: Boolean = false

    // Prologue album tumbling animation
    var albumPropX: Float = 0f
    var albumPropY: Float = 0f
    var albumPropAngle: Float = 0f
    var albumVisible: Boolean = true

    // Homecoming cutscene mode
    var homecomingMode: Boolean = false
    var homecomingTimer: Float = 0f
    var homecomingStage: Int = 0
    val homecomingPhotos = mutableListOf<Particle>()

    // Camera & transitions
    var cameraX: Float = 0f
    var cameraY: Float = 0f
    var shakeTimer: Float = 0f
    var shakeIntensity: Float = 0f
    var flashAlpha: Float = 0f
    var fadeAlpha: Float = 1f
    var fadeColorDark: Boolean = true

    var elapsedTime: Float = 0f
    var paused: Boolean = false

    // Cutscene / Transition state machine
    private var cutsceneRunning: Boolean = false
    private var prologuePhase: Int = 0
    private var prologueTimer: Float = 0f
    private var albumStartX: Float = 0f
    private var albumStartY: Float = 0f

    private var pendingZoneTransition: ZoneId? = null
    private var fadeDirection: Int = -1 // -1 fading in, 1 fading out, 0 idle
    private var pendingHomecomingTransition: Boolean = false

    val controls = VirtualControlsState()

    private var currentPromptLabel: String? = null
    private var currentInteractAction: (() -> Unit)? = null

    init {
        loadZone(saveRepository.getState().currentZone, playIntro = true)
    }

    fun loadZone(targetZone: ZoneId, playIntro: Boolean = true) {
        zoneId = targetZone
        layout = GameContent.zoneLayouts[targetZone]!!
        saveRepository.setCurrentZone(targetZone)
        callbacks.onZoneChanged(targetZone)
        soundEngine.playZoneTheme(targetZone)

        kittenX = layout.spawnX
        kittenY = layout.spawnY
        kittenVx = 0f
        kittenVy = 0f
        kittenFacingRight = true
        kittenGrounded = false
        wasGrounded = false
        kittenAnimState = KittenAnimState.IDLE
        kittenFrameKey = "idle_0"
        squashX = 1f
        squashY = 1f
        actionLockTimer = 0f
        idleSeconds = 0f
        coyoteTimer = 0f
        jumpBufferTimer = 0f
        airJumpsRemaining = GamePhysics.MAX_AIR_JUMPS
        emoteAlpha = 0f

        cutsceneRunning = false
        prologuePhase = 0
        homecomingMode = false
        homecomingTimer = 0f
        homecomingStage = 0
        homecomingPhotos.clear()
        returnRaceActive = false
        pendingZoneTransition = null
        pendingHomecomingTransition = false

        val save = saveRepository.getState()

        platforms.clear()
        layout.platforms.forEach { def ->
            val unlocked = def.unlockedBy == null ||
                save.activatedSwitches.contains(def.unlockedBy) ||
                save.reconstructedIds.contains(def.unlockedBy)
            platforms.add(
                RuntimePlatform(
                    def = def,
                    active = unlocked,
                    currentY = def.y,
                    unlockAlpha = if (unlocked) 1f else 0f
                )
            )
        }

        pushables.clear()
        layout.pushables.forEach { def ->
            pushables.add(RuntimePushable(def = def))
        }

        photos.clear()
        layout.photos.forEach { spawn ->
            photos.add(
                RuntimePhoto(
                    def = spawn,
                    collected = saveRepository.hasPhoto(spawn.memoryId),
                    currentY = spawn.y
                )
            )
        }

        fragments.clear()
        layout.fragments.forEach { spawn ->
            fragments.add(
                RuntimeFragment(
                    def = spawn,
                    collected = saveRepository.hasFragment(spawn.id),
                    currentY = spawn.y
                )
            )
        }

        val albumProp = layout.props.find { it.kind == PropKind.ALBUM_TABLE }
        if (albumProp != null) {
            albumPropX = if (save.prologueCompleted) layout.portal.x else albumProp.x
            albumPropY = if (save.prologueCompleted) layout.floorY - 10f else albumProp.y
            albumPropAngle = 0f
            albumVisible = true
        } else {
            albumVisible = false
        }

        portalActive = when {
            layout.portal.hiddenUntilCutscene -> save.prologueCompleted
            layout.portal.requiresMemoryId != null -> saveRepository.hasPhoto(layout.portal.requiresMemoryId!!)
            else -> true
        }
        portalRevealAlpha = if (portalActive) 1f else 0f
        if (zoneId == ZoneId.ULTIMO && saveRepository.hasPhoto("mem-ultimo-1")) {
            returnRaceActive = true
        }

        particles.clear()
        seedAmbientParticles()

        cameraX = (kittenX - 320f).coerceAtLeast(0f)
        cameraY = 0f
        fadeColorDark = true
        fadeAlpha = 1f
        fadeDirection = -1
        currentPromptLabel = null
        currentInteractAction = null
        callbacks.onPromptChanged(InteractionPrompt(visible = false))

        if (playIntro) {
            val theme = GameContent.zoneThemes[zoneId]!!
            callbacks.onDialogueShow(
                DialogueMessage(
                    speaker = theme.title,
                    text = layout.introCaption,
                    accent = DialogueAccent.STORY,
                    durationMs = 5600L
                )
            )
        }
    }

    private fun seedAmbientParticles() {
        ambientParticles.clear()
        val theme = GameContent.zoneThemes[zoneId]!!
        val count = if (theme.isRainy) 95 else 42
        for (i in 0 until count) {
            if (theme.isRainy) {
                ambientParticles.add(
                    Particle(
                        x = Random.nextFloat() * layout.worldWidth,
                        y = Random.nextFloat() * layout.worldHeight,
                        vx = -95f - Random.nextFloat() * 35f,
                        vy = 390f + Random.nextFloat() * 140f,
                        size = 2f,
                        colorArgb = 0xB8DAEEFC,
                        life = 1f,
                        maxLife = 1f,
                        kind = ParticleKind.RAIN
                    )
                )
            } else {
                ambientParticles.add(
                    Particle(
                        x = Random.nextFloat() * layout.worldWidth,
                        y = 40f + Random.nextFloat() * (layout.floorY - 60f),
                        vx = -10f + Random.nextFloat() * 20f,
                        vy = -12f - Random.nextFloat() * 14f,
                        size = if (i % 3 == 0) 4f else 3f,
                        colorArgb = 0xAAFFE8AA,
                        life = Random.nextFloat() * 4f,
                        maxLife = 4f,
                        kind = ParticleKind.MOTE
                    )
                )
            }
        }
    }

    fun triggerJumpPressed() {
        if (!controls.jumpHeld) {
            jumpBufferTimer = GamePhysics.JUMP_BUFFER_SEC
        }
        controls.jumpHeld = true
    }

    fun triggerJumpReleased() {
        controls.jumpHeld = false
    }

    fun triggerInteract() {
        if (paused || cutsceneRunning || homecomingMode) return
        val action = currentInteractAction
        if (action != null) {
            action()
        } else {
            triggerKittenAction(KittenAnimState.MEOW, 0.8f)
        }
    }

    fun triggerMeow() {
        if (paused || cutsceneRunning || homecomingMode) return
        triggerKittenAction(KittenAnimState.MEOW, 0.85f)
    }

    fun requestZoneTravel(targetZone: ZoneId) {
        if (cutsceneRunning && pendingZoneTransition == targetZone) return
        soundEngine.playPortal()
        cutsceneRunning = true
        pendingZoneTransition = targetZone
        fadeColorDark = true
        fadeDirection = 1
        callbacks.onPromptChanged(InteractionPrompt(visible = false))
    }

    fun update(dtRaw: Float, viewportWidth: Float, viewportHeight: Float) {
        val dt = dtRaw.coerceIn(0.001f, 0.05f)
        elapsedTime += dt

        // Handle screen fade transitions even during cutscenes
        if (fadeDirection == -1) {
            fadeAlpha = (fadeAlpha - dt * 2.1f).coerceAtLeast(0f)
            if (fadeAlpha <= 0f) fadeDirection = 0
        } else if (fadeDirection == 1) {
            fadeAlpha = (fadeAlpha + dt * 2.1f).coerceAtMost(1f)
            if (fadeAlpha >= 1f) {
                fadeDirection = 0
                pendingZoneTransition?.let { target ->
                    pendingZoneTransition = null
                    loadZone(target, playIntro = true)
                    return
                }
                if (pendingHomecomingTransition) {
                    pendingHomecomingTransition = false
                    startHomecomingScene()
                    return
                }
                if (homecomingMode && homecomingStage == 3) {
                    saveRepository.markStoryCompleted()
                    callbacks.onDialogueClear()
                    callbacks.onEndingTriggered()
                    return
                }
            }
        }

        if (flashAlpha > 0f) {
            flashAlpha = (flashAlpha - dt * 2.4f).coerceAtLeast(0f)
        }
        if (shakeTimer > 0f) {
            shakeTimer = (shakeTimer - dt).coerceAtLeast(0f)
        }

        if (paused) return

        pushSoundCooldown = (pushSoundCooldown - dt).coerceAtLeast(0f)

        if (homecomingMode) {
            updateHomecoming(dt)
            updateKittenAnimation(dt, false)
            return
        }

        updateFloatingAndAmbient(dt)
        updateBurstParticles(dt)

        if (cutsceneRunning) {
            updatePrologueCutscene(dt)
            updateKittenAnimation(dt, false)
            updateCamera(dt, viewportWidth, viewportHeight)
            return
        }

        updatePlayerPhysics(dt)
        updatePushables(dt)
        updateKittenAnimation(dt, controls.run || returnRaceActive)
        checkCollectibles()
        updateInteractionPrompt()
        updateCamera(dt, viewportWidth, viewportHeight)
    }

    private fun updatePlayerPhysics(dt: Float) {
        val moveLeft = controls.left
        val moveRight = controls.right
        val isRunning = controls.run || returnRaceActive
        val maxSpeed = if (isRunning) GamePhysics.RUN_SPEED else GamePhysics.WALK_SPEED

        if (moveLeft && !moveRight) {
            kittenVx = (kittenVx - GamePhysics.ACCELERATION * dt).coerceAtLeast(-maxSpeed)
        } else if (moveRight && !moveLeft) {
            kittenVx = (kittenVx + GamePhysics.ACCELERATION * dt).coerceAtMost(maxSpeed)
        } else {
            val drag = GamePhysics.DRAG_X * dt
            kittenVx = if (abs(kittenVx) <= drag) 0f else kittenVx - sign(kittenVx) * drag
        }

        if (kittenGrounded) {
            airJumpsRemaining = GamePhysics.MAX_AIR_JUMPS
        }
        if (kittenGrounded && !wasGrounded) {
            squashX = 1.18f
            squashY = 0.84f
            spawnPawDust(5)
            soundEngine.playLand()
        }
        wasGrounded = kittenGrounded

        coyoteTimer = if (kittenGrounded) GamePhysics.COYOTE_TIME_SEC else (coyoteTimer - dt).coerceAtLeast(0f)
        jumpBufferTimer = (jumpBufferTimer - dt).coerceAtLeast(0f)

        if (jumpBufferTimer > 0f && coyoteTimer > 0f) {
            kittenVy = GamePhysics.JUMP_VELOCITY
            squashX = 0.82f
            squashY = 1.22f
            spawnPawDust(5)
            soundEngine.playJump()
            coyoteTimer = 0f
            jumpBufferTimer = 0f
            kittenGrounded = false
        } else if (jumpBufferTimer > 0f && airJumpsRemaining > 0) {
            // Agile cat mid-air pounce (double jump) for responsive mobile platforming
            kittenVy = GamePhysics.DOUBLE_JUMP_VELOCITY
            airJumpsRemaining--
            squashX = 0.80f
            squashY = 1.24f
            spawnSparkleBurst(kittenX, kittenY + 12f, 0xFFFFE599, 7)
            soundEngine.playJump()
            jumpBufferTimer = 0f
            kittenGrounded = false
        }

        if (!controls.jumpHeld && kittenVy < -240f) {
            kittenVy *= 0.91f
        }

        kittenVy = (kittenVy + GamePhysics.GRAVITY_Y * dt).coerceAtMost(GamePhysics.MAX_FALL_SPEED)

        val prevBottom = kittenY + GamePhysics.KITTEN_HEIGHT / 2f
        val nextX = (kittenX + kittenVx * dt).coerceIn(24f, layout.worldWidth - 24f)
        var nextY = kittenY + kittenVy * dt
        var landed = false

        // Floor collision
        val halfH = GamePhysics.KITTEN_HEIGHT / 2f
        if (nextY + halfH >= layout.floorY) {
            nextY = layout.floorY - halfH
            kittenVy = 0f
            landed = true
        }

        // One-way / top-surface platform collisions (cozy & forgiving on mobile!)
        if (kittenVy >= 0f) {
            val halfW = GamePhysics.KITTEN_WIDTH / 2f - 4f
            for (plat in platforms) {
                if (!plat.active) continue
                val pLeft = plat.def.x - plat.def.width / 2f
                val pRight = plat.def.x + plat.def.width / 2f
                val pTop = plat.currentY - plat.def.height / 2f
                if (nextX + halfW > pLeft && nextX - halfW < pRight) {
                    if (prevBottom <= pTop + 10f && nextY + halfH >= pTop) {
                        nextY = pTop - halfH
                        kittenVy = 0f
                        landed = true
                        break
                    }
                }
            }
        }

        // Pushable objects (can push horizontally OR stand on top!)
        var resolvedX = nextX
        val kHalfW = GamePhysics.KITTEN_WIDTH / 2f
        for (box in pushables) {
            val bLeft = box.x - box.def.width / 2f
            val bRight = box.x + box.def.width / 2f
            val bTop = box.y - box.def.height / 2f
            val bBottom = box.y + box.def.height / 2f

            val overlapX = resolvedX + kHalfW > bLeft && resolvedX - kHalfW < bRight
            val overlapY = nextY + halfH > bTop && nextY - halfH < bBottom

            if (overlapX && overlapY) {
                if (kittenVy >= 0f && prevBottom <= bTop + 12f) {
                    nextY = bTop - halfH
                    kittenVy = 0f
                    landed = true
                } else {
                    // Horizontal push
                    if (resolvedX < box.x) {
                        resolvedX = bLeft - kHalfW
                        if (kittenVx > 20f) {
                            box.vx = kittenVx * 0.72f
                            if (pushSoundCooldown <= 0f) {
                                soundEngine.playPush()
                                pushSoundCooldown = 0.45f
                            }
                        }
                    } else {
                        resolvedX = bRight + kHalfW
                        if (kittenVx < -20f) {
                            box.vx = kittenVx * 0.72f
                            if (pushSoundCooldown <= 0f) {
                                soundEngine.playPush()
                                pushSoundCooldown = 0.45f
                            }
                        }
                    }
                }
            }
        }

        kittenX = resolvedX.coerceIn(24f, layout.worldWidth - 24f)
        kittenY = nextY
        kittenGrounded = landed
    }

    private fun updatePushables(dt: Float) {
        for (box in pushables) {
            box.x = (box.x + box.vx * dt).coerceIn(
                box.def.width / 2f + 20f,
                layout.worldWidth - box.def.width / 2f - 20f
            )
            val drag = 900f * dt
            box.vx = if (abs(box.vx) <= drag) 0f else box.vx - sign(box.vx) * drag
            box.y = layout.floorY - box.def.height / 2f
        }
    }

    private fun updateFloatingAndAmbient(dt: Float) {
        for (plat in platforms) {
            if (plat.active) {
                if (plat.unlockAlpha < 1f) {
                    plat.unlockAlpha = (plat.unlockAlpha + dt * 2.4f).coerceAtMost(1f)
                }
                if (plat.def.floatAmp > 0f) {
                    val offset = round(sin(elapsedTime * 1.4f + plat.def.x * 0.01f) * plat.def.floatAmp / 2f) * 2f
                    plat.currentY = plat.def.y + offset
                }
            }
        }

        for (photo in photos) {
            if (!photo.collected) {
                photo.currentY = photo.def.y + round(sin(elapsedTime * 2.2f + photo.def.x * 0.02f) * 5f)
            }
        }

        for (frag in fragments) {
            if (!frag.collected) {
                frag.currentY = frag.def.y + round(sin(elapsedTime * 2.5f + frag.def.x * 0.02f) * 4f)
            }
        }

        if (portalActive && portalRevealAlpha < 1f) {
            portalRevealAlpha = (portalRevealAlpha + dt * 1.8f).coerceAtMost(1f)
        }

        for (p in ambientParticles) {
            p.x += p.vx * dt
            p.y += p.vy * dt
            if (p.kind == ParticleKind.RAIN) {
                if (p.y > layout.floorY) {
                    p.y = -10f
                    p.x = Random.nextFloat() * layout.worldWidth
                }
                if (p.x < 0f) p.x += layout.worldWidth
            } else {
                p.life += dt
                if (p.y < 20f || p.x < 0f || p.x > layout.worldWidth) {
                    p.y = layout.floorY - 30f
                    p.x = Random.nextFloat() * layout.worldWidth
                }
            }
        }
    }

    private fun updateBurstParticles(dt: Float) {
        val iter = particles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.life -= dt
            if (p.life <= 0f) {
                iter.remove()
            } else {
                p.x += p.vx * dt
                p.y += p.vy * dt
                if (p.kind == ParticleKind.FLYING_PHOTO) {
                    p.vx *= 0.985f
                    p.vy *= 0.985f
                } else {
                    p.vy += 120f * dt
                }
            }
        }
    }

    private fun updateKittenAnimation(dt: Float, isRunning: Boolean) {
        animTime += dt
        squashX += (1f - squashX) * (dt * 12f).coerceAtMost(1f)
        squashY += (1f - squashY) * (dt * 12f).coerceAtMost(1f)

        if (emoteAlpha > 0f) {
            emoteAlpha = (emoteAlpha - dt * 0.85f).coerceAtLeast(0f)
            emoteOffsetY -= dt * 15f
        }

        blinkTimer -= dt
        if (blinkTimer <= 0f) {
            if (isBlinking) {
                isBlinking = false
                blinkTimer = 2.4f + Random.nextFloat() * 2.8f
            } else {
                isBlinking = true
                blinkTimer = 0.14f
            }
        }

        earTwitchTimer -= dt
        if (earTwitchTimer <= 0f) {
            earTwitchActive = 0.26f
            earTwitchTimer = 2.8f + Random.nextFloat() * 3.8f
        }
        if (earTwitchActive > 0f) {
            earTwitchActive = (earTwitchActive - dt).coerceAtLeast(0f)
        }

        val speedX = abs(kittenVx)
        if (speedX > 10f) {
            kittenFacingRight = kittenVx > 0f
            if (kittenAnimState in setOf(
                    KittenAnimState.SLEEP, KittenAnimState.SIT, KittenAnimState.LIE,
                    KittenAnimState.CLEAN, KittenAnimState.BOX
                )
            ) {
                actionLockTimer = 0f
            }
        }

        if (actionLockTimer > 0f) {
            actionLockTimer = (actionLockTimer - dt).coerceAtLeast(0f)
            if (kittenAnimState == KittenAnimState.SLEEP &&
                (animTime * 0.85f).toInt() != ((animTime - dt) * 0.85f).toInt()
            ) {
                showEmote("z z")
            }
        } else if (!homecomingMode) {
            if (kittenGrounded) {
                if (speedX > 18f) {
                    idleSeconds = 0f
                    kittenAnimState = if (isRunning || speedX > 240f) KittenAnimState.RUN else KittenAnimState.WALK
                } else {
                    idleSeconds += dt
                    kittenAnimState = when {
                        idleSeconds > 11f -> KittenAnimState.SLEEP
                        idleSeconds > 7.5f -> KittenAnimState.CLEAN
                        idleSeconds > 4.2f -> KittenAnimState.SIT
                        else -> KittenAnimState.IDLE
                    }
                }
            } else {
                idleSeconds = 0f
                kittenAnimState = if (kittenVy < 0f) KittenAnimState.JUMP else KittenAnimState.FALL
            }
        }

        kittenFrameKey = when (kittenAnimState) {
            KittenAnimState.WALK -> "walk_${(animTime * 7f).toInt() % 3}"
            KittenAnimState.RUN -> "run_${(animTime * 11f).toInt() % 2}"
            KittenAnimState.JUMP -> "jump"
            KittenAnimState.FALL -> "fall"
            KittenAnimState.SIT -> "sit"
            KittenAnimState.CLEAN -> "clean"
            KittenAnimState.SLEEP, KittenAnimState.LIE -> "sleep_${(animTime * 1.4f).toInt() % 2}"
            KittenAnimState.MEOW -> "meow"
            KittenAnimState.SNIFF -> "sniff"
            KittenAnimState.STARTLED, KittenAnimState.EXCITED -> "startled"
            KittenAnimState.BOX -> "box"
            KittenAnimState.IDLE -> when {
                isBlinking -> "blink"
                earTwitchActive > 0f -> "ear_twitch"
                else -> "idle_${(animTime * 2f).toInt() % 2}"
            }
        }
    }

    private fun triggerKittenAction(action: KittenAnimState, duration: Float = 1.15f) {
        kittenAnimState = action
        actionLockTimer = duration
        idleSeconds = 0f
        when (action) {
            KittenAnimState.MEOW -> {
                soundEngine.playMeow()
                showEmote("miau ♪")
                squashX = 0.92f
                squashY = 1.12f
            }
            KittenAnimState.STARTLED -> {
                showEmote("!")
                squashX = 0.84f
                squashY = 1.24f
                spawnPawDust(6)
                if (kittenGrounded) kittenVy = -185f
            }
            KittenAnimState.EXCITED -> {
                showEmote("♥")
                squashX = 1.12f
                squashY = 0.90f
            }
            KittenAnimState.SLEEP -> showEmote("z z")
            KittenAnimState.SNIFF -> showEmote("···")
            KittenAnimState.BOX -> showEmote("♥")
            else -> Unit
        }
    }

    private fun showEmote(text: String) {
        emoteText = text
        emoteAlpha = 1f
        emoteOffsetY = -32f
    }

    private fun spawnPawDust(count: Int) {
        repeat(count) {
            particles.add(
                Particle(
                    x = kittenX + (-10f + Random.nextFloat() * 20f),
                    y = kittenY + 12f,
                    vx = -42f + Random.nextFloat() * 84f,
                    vy = -35f + Random.nextFloat() * 27f,
                    size = 4f,
                    colorArgb = 0xDDEFE2CD,
                    life = 0.34f,
                    maxLife = 0.34f,
                    kind = ParticleKind.DUST
                )
            )
        }
    }

    private fun spawnSparkleBurst(x: Float, y: Float, colorArgb: Long, count: Int) {
        repeat(count) {
            val angle = Random.nextFloat() * (2f * PI.toFloat())
            val speed = 45f + Random.nextFloat() * 115f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 30f,
                    size = 4f + Random.nextFloat() * 4f,
                    colorArgb = colorArgb,
                    life = 0.65f + Random.nextFloat() * 0.45f,
                    maxLife = 1.1f,
                    kind = ParticleKind.SPARKLE
                )
            )
        }
    }

    private fun spawnFlyingPhotosBurst(x: Float, y: Float) {
        for (i in 0 until 9) {
            val deg = -145f + i * 14f + (-8f + Random.nextFloat() * 16f)
            val rad = deg * (PI.toFloat() / 180f)
            val speed = 150f + Random.nextFloat() * 140f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(rad) * speed,
                    vy = sin(rad) * speed,
                    size = 18f,
                    colorArgb = if (i % 2 == 0) 0xFFFBF4E4 else 0xFFFFE48F,
                    life = 1.45f,
                    maxLife = 1.45f,
                    kind = ParticleKind.FLYING_PHOTO
                )
            )
        }
        spawnSparkleBurst(x, y, 0xFFFFE489, 26)
    }

    private fun checkCollectibles() {
        for (photo in photos) {
            if (!photo.collected && hypot(kittenX - photo.def.x, kittenY - photo.currentY) < 48f) {
                photo.collected = true
                spawnSparkleBurst(photo.def.x, photo.currentY, 0xFFFFE486, 20)
                soundEngine.playCollectPhoto()
                triggerKittenAction(KittenAnimState.EXCITED, 0.9f)
                val mem = saveRepository.collectPhoto(photo.def.memoryId)
                if (mem != null) {
                    if (photo.def.memoryId == "mem-fotos-secret") {
                        saveRepository.collectSecret("sec-fotos-alcove")
                    }
                    when {
                        mem.microMemoryType != null -> {
                            paused = true
                            callbacks.onMicroMemoryStart(
                                MicroMemorySession(
                                    memoryId = mem.id,
                                    type = mem.microMemoryType,
                                    title = mem.title,
                                    message = mem.message
                                )
                            )
                        }
                        mem.id == "mem-ultimo-1" -> {
                            returnRaceActive = true
                            portalActive = true
                            flashAlpha = 0.72f
                            callbacks.onDialogueShow(
                                DialogueMessage(
                                    speaker = "El último recuerdo",
                                    text = "¡Es Jesús y Wes regresando con sus maletas! Corre de vuelta al portal antes de que abran la puerta.",
                                    accent = DialogueAccent.STORY,
                                    durationMs = 6500L
                                )
                            )
                        }
                        else -> {
                            callbacks.onDialogueShow(
                                DialogueMessage(
                                    speaker = "Recuerdo encontrado · ${mem.title}",
                                    text = mem.message,
                                    accent = DialogueAccent.PHOTO,
                                    durationMs = 5200L
                                )
                            )
                        }
                    }
                }
            }
        }

        for (frag in fragments) {
            if (!frag.collected && hypot(kittenX - frag.def.x, kittenY - frag.currentY) < 46f) {
                frag.collected = true
                spawnSparkleBurst(frag.def.x, frag.currentY, 0xFFBCDCF2, 16)
                val res = saveRepository.collectFragment(frag.def.id, frag.def.memoryId, 2)
                val reconstructed = res.reconstructedMemory
                if (reconstructed != null) {
                    soundEngine.playReconstruct()
                    triggerKittenAction(KittenAnimState.EXCITED, 1.1f)
                    unlockPlatformsByKey(reconstructed.id)
                    triggerShake(0.2f, 5f)
                    callbacks.onDialogueShow(
                        DialogueMessage(
                            speaker = "Recuerdo reconstruido · ${reconstructed.title}",
                            text = reconstructed.message,
                            accent = DialogueAccent.PHOTO,
                            durationMs = 6000L
                        )
                    )
                } else {
                    soundEngine.playFragment()
                    callbacks.onDialogueShow(
                        DialogueMessage(
                            speaker = "Fragmento recuperado (1/2)",
                            text = "Falta la otra mitad de esta fotografía para reconstruir el recuerdo y unir el camino.",
                            accent = DialogueAccent.WARM,
                            durationMs = 3600L
                        )
                    )
                }
            }
        }
    }

    private fun unlockPlatformsByKey(key: String) {
        for (plat in platforms) {
            if (plat.def.unlockedBy == key && !plat.active) {
                plat.active = true
                plat.unlockAlpha = 0.05f
                spawnSparkleBurst(plat.def.x, plat.def.y, 0xFFFFE8A6, 16)
            }
        }
    }

    private fun updateInteractionPrompt() {
        var bestDist = Float.MAX_VALUE
        var bestLabel: String? = null
        var bestAction: (() -> Unit)? = null

        if (portalActive) {
            val d = hypot(kittenX - layout.portal.x, kittenY - layout.portal.y)
            if (d < 88f && d < bestDist) {
                bestDist = d
                bestLabel = layout.portal.label
                bestAction = { enterPortal() }
            }
        }

        val prologueDone = saveRepository.getState().prologueCompleted
        for (prop in layout.props) {
            val key = prop.interactionKey ?: continue
            if (prop.kind == PropKind.ALBUM_TABLE && prologueDone) continue
            val d = hypot(kittenX - prop.x, kittenY - prop.y)
            if (d < 82f && d < bestDist) {
                bestDist = d
                val interaction = GameContent.propInteractions[key]
                bestLabel = if (prop.kind == PropKind.ALBUM_TABLE) {
                    "Curiosear el álbum en la orilla"
                } else {
                    interaction?.label ?: "Explorar"
                }
                bestAction = { interactWithProp(prop) }
            }
        }

        if (bestLabel != null) {
            if (currentPromptLabel != bestLabel) {
                currentPromptLabel = bestLabel
                currentInteractAction = bestAction
                callbacks.onPromptChanged(InteractionPrompt(visible = true, label = bestLabel, keyHint = "E"))
            }
        } else if (currentPromptLabel != null) {
            currentPromptLabel = null
            currentInteractAction = null
            callbacks.onPromptChanged(InteractionPrompt(visible = false))
        }
    }

    private fun interactWithProp(prop: PropDef) {
        soundEngine.playInteract()
        if (prop.kind == PropKind.ALBUM_TABLE && zoneId == ZoneId.CASA) {
            startAlbumPrologueCutscene(prop)
            return
        }

        if (prop.kind == PropKind.SWITCH && prop.unlocksTarget != null) {
            if (saveRepository.activateSwitch(prop.unlocksTarget)) {
                unlockPlatformsByKey(prop.unlocksTarget)
                soundEngine.playReconstruct()
                triggerShake(0.22f, 5f)
            }
        }

        prop.secretId?.let { secretId ->
            val found = saveRepository.collectSecret(secretId)
            if (found != null) {
                soundEngine.playSecret()
                spawnSparkleBurst(prop.x, prop.y - 16f, 0xFFFFE7A4, 18)
            }
        }

        val info = prop.interactionKey?.let { GameContent.propInteractions[it] } ?: return
        when (info.kittenReaction) {
            KittenAnimState.BOX -> {
                kittenX = prop.x
                kittenY = prop.y - 6f
                kittenVx = 0f
                kittenVy = 0f
                triggerKittenAction(KittenAnimState.BOX, 3.4f)
            }
            KittenAnimState.SLEEP -> {
                kittenVx = 0f
                kittenVy = 0f
                triggerKittenAction(KittenAnimState.SLEEP, 4.0f)
            }
            else -> triggerKittenAction(info.kittenReaction, 1.3f)
        }

        callbacks.onDialogueShow(
            DialogueMessage(
                speaker = info.label,
                text = info.message,
                accent = if (prop.secretId != null) DialogueAccent.SECRET else DialogueAccent.WARM,
                durationMs = 4600L
            )
        )
    }

    private fun startAlbumPrologueCutscene(prop: PropDef) {
        if (cutsceneRunning) return
        cutsceneRunning = true
        prologuePhase = 1
        prologueTimer = 0f
        albumStartX = prop.x
        albumStartY = prop.y
        kittenVx = 0f
        kittenVy = 0f
        callbacks.onPromptChanged(InteractionPrompt(visible = false))
        triggerKittenAction(KittenAnimState.SNIFF, 0.65f)
        callbacks.onDialogueShow(
            DialogueMessage(
                speaker = "La gatita",
                text = "Solo un empujoncito chiquito con la pata… ¡uy!",
                accent = DialogueAccent.STORY,
                durationMs = 2600L
            )
        )
    }

    private fun updatePrologueCutscene(dt: Float) {
        if (prologuePhase == 0) return
        prologueTimer += dt
        when (prologuePhase) {
            1 -> {
                if (prologueTimer >= 0.65f) {
                    prologuePhase = 2
                    prologueTimer = 0f
                    triggerKittenAction(KittenAnimState.STARTLED, 0.9f)
                    soundEngine.playPush()
                }
            }
            2 -> {
                val p = (prologueTimer / 0.72f).coerceIn(0f, 1f)
                albumPropX = albumStartX + (layout.portal.x - albumStartX) * p
                val bounceY = sin(p * PI.toFloat()) * 42f
                albumPropY = albumStartY + (layout.floorY - 12f - albumStartY) * p - bounceY * (1f - p * 0.6f)
                albumPropAngle = p * 355f
                if (p >= 1f) {
                    prologuePhase = 3
                    prologueTimer = 0f
                    albumPropAngle = 0f
                    soundEngine.playLand()
                    triggerShake(0.24f, 7f)
                    spawnFlyingPhotosBurst(layout.portal.x, layout.floorY - 20f)
                    soundEngine.playPortal()
                }
            }
            3 -> {
                if (prologueTimer >= 0.45f) {
                    prologuePhase = 4
                    prologueTimer = 0f
                    portalActive = true
                    saveRepository.markPrologueCompleted()
                }
            }
            4 -> {
                val targetX = layout.portal.x - 76f
                val targetY = layout.floorY - 20f
                kittenX += (targetX - kittenX) * (dt * 6f).coerceAtMost(1f)
                kittenY += (targetY - kittenY) * (dt * 6f).coerceAtMost(1f)
                if (prologueTimer >= 0.65f) {
                    prologuePhase = 5
                    prologueTimer = 0f
                    kittenFacingRight = true
                    triggerKittenAction(KittenAnimState.MEOW, 1.1f)
                    callbacks.onDialogueShow(
                        DialogueMessage(
                            speaker = "Prólogo",
                            text = "Las fotografías se escaparon dentro de una luz tibia. La gatita mira el portal, mira el álbum… y decide entrar por ellos.",
                            accent = DialogueAccent.STORY,
                            durationMs = 5600L
                        )
                    )
                }
            }
            5 -> {
                if (prologueTimer >= 1.2f) {
                    prologuePhase = 0
                    cutsceneRunning = false
                }
            }
        }
    }

    private fun enterPortal() {
        if (cutsceneRunning) return
        val target = layout.portal.targetZone
        if (target == null) {
            // Start homecoming cutscene
            cutsceneRunning = true
            kittenVx = 0f
            kittenVy = 0f
            soundEngine.playPortal()
            callbacks.onPromptChanged(InteractionPrompt(visible = false))
            pendingHomecomingTransition = true
            fadeColorDark = false
            fadeDirection = 1
        } else {
            requestZoneTravel(target)
        }
    }

    private fun startHomecomingScene() {
        homecomingMode = true
        homecomingTimer = 0f
        homecomingStage = 1
        fadeColorDark = false
        fadeAlpha = 1f
        fadeDirection = -1

        kittenFacingRight = false
        kittenAnimState = KittenAnimState.LIE
        actionLockTimer = 10f

        homecomingPhotos.clear()
        for (i in 0 until 10) {
            val angle = (i / 10f) * (2f * PI.toFloat())
            homecomingPhotos.add(
                Particle(
                    x = cos(angle) * 210f,
                    y = -110f + sin(angle) * 80f,
                    vx = i * 0.09f, // delay stored in vx
                    vy = 0f,
                    size = 1f,
                    colorArgb = if (i % 2 == 0) 0xFFFBF4E4 else 0xFFFFE48F,
                    life = 0.9f,
                    maxLife = 0.9f,
                    kind = ParticleKind.FLYING_PHOTO
                )
            )
        }

        callbacks.onDialogueShow(
            DialogueMessage(
                speaker = "De vuelta en casa",
                text = "Las fotografías regresan suavemente a sus páginas. La gatita se acuesta junto al álbum… todo parece exactamente igual que antes.",
                accent = DialogueAccent.STORY,
                durationMs = 4200L
            )
        )
    }

    private fun updateHomecoming(dt: Float) {
        homecomingTimer += dt
        for (p in homecomingPhotos) {
            if (homecomingTimer > 0.25f + p.vx && p.life > 0f) {
                p.life = (p.life - dt).coerceAtLeast(0f)
            }
        }

        if (homecomingStage == 1 && homecomingTimer >= 3.8f) {
            homecomingStage = 2
            soundEngine.playDoorKey()
            kittenFacingRight = true
            triggerKittenAction(KittenAnimState.STARTLED, 1.4f)
            callbacks.onDialogueShow(
                DialogueMessage(
                    speaker = "La puerta principal",
                    text = "*Clic…* Se escucha el sonido de una llave abriendo la puerta. Jesús y Wes han regresado.",
                    accent = DialogueAccent.STORY,
                    durationMs = 3200L
                )
            )
        } else if (homecomingStage == 2 && homecomingTimer >= 6.4f) {
            homecomingStage = 3
            fadeColorDark = true
            fadeDirection = 1
        }
    }

    private fun triggerShake(duration: Float, intensity: Float) {
        shakeTimer = duration
        shakeIntensity = intensity
    }

    private fun updateCamera(dt: Float, viewportWidth: Float, viewportHeight: Float) {
        val targetX = (kittenX - viewportWidth * 0.5f).coerceIn(
            0f,
            (layout.worldWidth - viewportWidth).coerceAtLeast(0f)
        )
        val targetY = (kittenY - viewportHeight * 0.56f).coerceIn(
            0f,
            (layout.worldHeight - viewportHeight).coerceAtLeast(0f)
        )
        val lerp = (dt * 6.5f).coerceAtMost(1f)
        cameraX += (targetX - cameraX) * lerp
        cameraY += (targetY - cameraY) * lerp
    }
}
