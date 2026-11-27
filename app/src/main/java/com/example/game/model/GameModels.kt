package com.example.game.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

enum class ZoneId(val key: String) {
    CASA("casa"),
    FOTOGRAFIAS("fotografias"),
    DIFICILES("dificiles"),
    FELICES("felices"),
    ULTIMO("ultimo");

    companion object {
        val ordered = listOf(CASA, FOTOGRAFIAS, DIFICILES, FELICES, ULTIMO)
        fun fromKey(key: String): ZoneId = entries.find { it.key == key } ?: CASA
    }
}

enum class ShaderPreset(val key: String, val label: String) {
    BIT_16("16bit", "16-bit"),
    RETRO("retro", "Retro"),
    OFF("off", "Nativo");

    companion object {
        fun fromKey(key: String): ShaderPreset = entries.find { it.key == key } ?: BIT_16
    }
}

enum class GameScreenMode {
    TITLE_MENU,
    PLAYING,
    ENDING
}

enum class MicroMemoryType(val key: String) {
    TERRACE_LIGHTS("terrace-lights"),
    COFFEE_CLINK("coffee-clink"),
    STARLIGHT_NOTES("starlight-notes")
}

enum class PlatformStyle {
    WOOD, SHELF, TABLE, PAGE, PHOTO, BRIDGE, STONE_WET, TERRACE
}

enum class PropKind {
    BED, BOX, PLANT, SOFA, TOY, CLOTHES, BOOKS, MUG, ALBUM_TABLE,
    SWITCH, UMBRELLA, CHAT_BUBBLE, CUSHION, RIBBON, LANTERN
}

enum class PushableKind {
    STOOL, BOOK_STACK
}

enum class KittenAnimState {
    IDLE, WALK, RUN, JUMP, FALL, SIT, CLEAN, SLEEP, LIE, MEOW, SNIFF, STARTLED, BOX, EXCITED
}

enum class DialogueAccent {
    STORY, WARM, PHOTO, SECRET
}

data class ZoneTheme(
    val id: ZoneId,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val skyBandColors: List<Color>,
    val accentColor: Color,
    val floorColor: Color,
    val floorTopColor: Color,
    val floorHighlight: Color,
    val floorLine: Color,
    val platformColor: Color,
    val platformBorder: Color,
    val particleColor: Color,
    val isRainy: Boolean = false
)

data class MemoryPhoto(
    val id: String,
    val order: Int,
    val zone: ZoneId,
    val title: String,
    val dateLabel: String,
    val message: String,
    @DrawableRes val bundledDrawableRes: Int? = null,
    val customImagePath: String? = null,
    val artworkPreset: String,
    val isSecretPhoto: Boolean = false,
    val isReconstructed: Boolean = false,
    val fragmentCount: Int = 0,
    val microMemoryType: MicroMemoryType? = null,
    val isFinalHiddenPage: Boolean = false
)

data class CustomMemoryOverride(
    val title: String? = null,
    val dateLabel: String? = null,
    val message: String? = null,
    val customImagePath: String? = null
)

data class SecretItem(
    val id: String,
    val zone: ZoneId,
    val title: String,
    val note: String,
    val kind: String
)

data class PropInteraction(
    val id: String,
    val label: String,
    val message: String,
    val kittenReaction: KittenAnimState
)

data class PlatformDef(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val style: PlatformStyle,
    val floatAmp: Float = 0f,
    val unlockedBy: String? = null
)

data class PropDef(
    val id: String,
    val x: Float,
    val y: Float,
    val kind: PropKind,
    val interactionKey: String? = null,
    val secretId: String? = null,
    val unlocksTarget: String? = null
)

data class PushableDef(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val kind: PushableKind
)

data class PhotoSpawn(
    val memoryId: String,
    val x: Float,
    val y: Float,
    val isSecret: Boolean = false
)

data class FragmentSpawn(
    val id: String,
    val memoryId: String,
    val index: Int,
    val x: Float,
    val y: Float
)

data class PortalDef(
    val x: Float,
    val y: Float,
    val targetZone: ZoneId?, // null means ending cutscene
    val label: String,
    val hiddenUntilCutscene: Boolean = false,
    val requiresMemoryId: String? = null
)

data class ZoneLayout(
    val id: ZoneId,
    val worldWidth: Float,
    val worldHeight: Float,
    val spawnX: Float,
    val spawnY: Float,
    val floorY: Float,
    val introCaption: String,
    val platforms: List<PlatformDef>,
    val props: List<PropDef>,
    val pushables: List<PushableDef>,
    val photos: List<PhotoSpawn>,
    val fragments: List<FragmentSpawn>,
    val portal: PortalDef
)

data class DialogueMessage(
    val speaker: String,
    val text: String,
    val accent: DialogueAccent = DialogueAccent.WARM,
    val durationMs: Long = 4600L
)

data class InteractionPrompt(
    val visible: Boolean = false,
    val label: String = "",
    val keyHint: String = "E"
)

data class MicroMemorySession(
    val memoryId: String,
    val type: MicroMemoryType,
    val title: String,
    val message: String
)

data class SaveState(
    val currentZone: ZoneId = ZoneId.CASA,
    val unlockedZones: Set<ZoneId> = setOf(ZoneId.CASA),
    val foundPhotoIds: Set<String> = emptySet(),
    val foundFragmentIds: Set<String> = emptySet(),
    val reconstructedIds: Set<String> = emptySet(),
    val foundSecretIds: Set<String> = emptySet(),
    val prologueCompleted: Boolean = false,
    val storyCompleted: Boolean = false,
    val activatedSwitches: Set<String> = emptySet(),
    val customMemories: Map<String, CustomMemoryOverride> = emptyMap(),
    val shaderPreset: ShaderPreset = ShaderPreset.BIT_16
) {
    val hasSavedProgress: Boolean
        get() = foundPhotoIds.isNotEmpty() ||
            foundSecretIds.isNotEmpty() ||
            prologueCompleted ||
            currentZone != ZoneId.CASA
}

data class ProgressStats(
    val photosFound: Int,
    val photosTotal: Int,
    val secretsFound: Int,
    val secretsTotal: Int,
    val reconstructedFound: Int,
    val reconstructedTotal: Int,
    val completionPercent: Int
)

object GamePhysics {
    const val GRAVITY_Y = 1140f
    const val WALK_SPEED = 235f
    const val RUN_SPEED = 325f
    const val JUMP_VELOCITY = -575f
    const val DOUBLE_JUMP_VELOCITY = -495f
    const val MAX_AIR_JUMPS = 1
    const val COYOTE_TIME_SEC = 0.16f
    const val JUMP_BUFFER_SEC = 0.16f
    const val ACCELERATION = 1650f
    const val DRAG_X = 1400f
    const val KITTEN_WIDTH = 34f
    const val KITTEN_HEIGHT = 26f
    const val MAX_FALL_SPEED = 800f
}
