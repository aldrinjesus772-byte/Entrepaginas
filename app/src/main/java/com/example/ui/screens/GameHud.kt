package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.data.GameContent
import com.example.game.model.DialogueMessage
import com.example.game.model.InteractionPrompt
import com.example.game.model.ProgressStats
import com.example.game.model.SaveState
import com.example.game.model.ZoneId
import com.example.ui.components.PawPrintIcon
import com.example.ui.components.PixelKittenPortrait
import com.example.ui.components.PixelSecondaryButton
import com.example.ui.components.StorybookStarIcon
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.AmberShadow
import com.example.ui.theme.AmberText
import com.example.ui.theme.CreamMuted
import com.example.ui.theme.CreamText
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.HudGlass
import com.example.ui.theme.HudGlassLight
import com.example.ui.theme.HudRim
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.ParchmentCard
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodInk
import kotlin.math.abs

@Composable
fun GameHud(
    zoneId: ZoneId,
    saveState: SaveState,
    stats: ProgressStats,
    muted: Boolean,
    prompt: InteractionPrompt,
    dialogue: DialogueMessage?,
    showTouchControls: Boolean,
    onToggleTouchControls: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenAlbum: () -> Unit,
    onPause: () -> Unit,
    onLeftChanged: (Boolean) -> Unit,
    onRightChanged: (Boolean) -> Unit,
    onRunChanged: (Boolean) -> Unit,
    onJumpPressed: () -> Unit,
    onJumpReleased: () -> Unit,
    onInteractPressed: () -> Unit,
    onMeowPressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = GameContent.zoneThemes[zoneId]!!
    val objective = remember(zoneId, saveState) {
        when (zoneId) {
            ZoneId.CASA -> if (saveState.prologueCompleted) {
                "Reúne recuerdos y entra al portal"
            } else {
                "Busca el álbum sobre la mesa"
            }
            ZoneId.DIFICILES -> {
                val remaining = 4 - saveState.reconstructedIds.count { it.startsWith("mem-dif-") }
                if (remaining > 0) "Reconstruye $remaining recuerdos" else "Busca el portal"
            }
            ZoneId.ULTIMO -> if ("mem-ultimo-1" in saveState.foundPhotoIds) {
                "Corre al portal del inicio"
            } else {
                "Avanza a la última foto"
            }
            ZoneId.FOTOGRAFIAS, ZoneId.FELICES -> "Explora y busca el portal"
        }
    }

    val totalItems = (stats.photosTotal + stats.secretsTotal).coerceAtLeast(1)
    val foundItems = stats.photosFound + stats.secretsFound
    val progressFrac = (foundItems.toFloat() / totalItems.toFloat()).coerceIn(0f, 1f)
    val progressPct = (progressFrac * 100f).toInt()

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        // TOP BAR (UI Principal style: Cat medallion, cream stitched counters, rose-pink paw progress bar, dark circular buttons)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                // Calico cat medallion badge
                PixelKittenPortrait(
                    frameKey = "idle_0",
                    shape = CircleShape,
                    modifier = Modifier.size(38.dp)
                )

                // Cream parchment counter capsule (Zone + Photos + Stars)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(ParchmentBg.copy(alpha = 0.95f))
                        .border(1.8.dp, WoodInk, CircleShape)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = theme.shortTitle,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = WoodDark,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 1.dp, height = 13.dp)
                            .background(WoodInk.copy(alpha = 0.25f))
                    )
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = null,
                        tint = WoodDark,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${stats.photosFound}/${stats.photosTotal}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = WoodDark,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    StorybookStarIcon(modifier = Modifier.size(14.dp))
                    Text(
                        text = "${stats.secretsFound}/${stats.secretsTotal}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = WoodDark,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                // Rose-pink progress pill with pastel paw badge (UI Principal reference!)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .height(26.dp)
                        .width(96.dp)
                        .shadow(3.dp, CircleShape)
                        .clip(CircleShape)
                        .background(ParchmentBg.copy(alpha = 0.94f))
                        .border(1.6.dp, WoodInk, CircleShape)
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color(0xFFEEDCC8))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progressFrac.coerceAtLeast(0.14f))
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(listOf(AmberPrimary, AmberHighlight))
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$progressPct%",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = WoodDark,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                            PawPrintIcon(
                                modifier = Modifier.size(12.dp),
                                color = Color(0xFFC4687B)
                            )
                        }
                    }
                }

                // Subtle whisper objective ribbon
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0x9A2B2042))
                        .border(1.dp, HudRim.copy(alpha = 0.55f), CircleShape)
                        .padding(horizontal = 11.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = objective,
                        style = MaterialTheme.typography.labelSmall.copy(color = CreamText),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right: Circular dusk-lavender & cream-accented utility buttons (Otros UI)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PixelSecondaryButton(
                    onClick = onOpenAlbum,
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("hud_album_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = stringResource(R.string.action_open_album),
                        tint = GoldSoft,
                        modifier = Modifier.size(19.dp)
                    )
                }

                PixelSecondaryButton(
                    onClick = onToggleTouchControls,
                    highlighted = showTouchControls,
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("hud_controls_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Gamepad,
                        contentDescription = "Alternar controles táctiles",
                        modifier = Modifier.size(19.dp)
                    )
                }

                PixelSecondaryButton(
                    onClick = onToggleMute,
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("hud_mute_button")
                ) {
                    Icon(
                        imageVector = if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (muted) stringResource(R.string.action_unmute) else stringResource(R.string.action_mute),
                        tint = if (muted) CreamMuted else GoldSoft,
                        modifier = Modifier.size(19.dp)
                    )
                }

                PixelSecondaryButton(
                    onClick = onPause,
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("hud_pause_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Pause,
                        contentDescription = stringResource(R.string.action_pause),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        // CENTER-BOTTOM OVERLAY: Interactive Dusk Popover ("¿Entrar? [🐾 E]")
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (showTouchControls) 10.dp else 14.dp)
                .widthIn(max = 410.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = dialogue == null && prompt.visible && prompt.label.isNotBlank(),
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 }
            ) {
                Row(
                    modifier = Modifier
                        .shadow(8.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xD9392C4F))
                        .border(1.5.dp, HudRim, RoundedCornerShape(16.dp))
                        .clickable { onInteractPressed() }
                        .padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = prompt.label,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = CreamText,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(AmberHighlight, AmberPrimary)))
                            .border(1.3.dp, WoodInk, CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        PawPrintIcon(modifier = Modifier.size(12.dp), color = WoodDark)
                        Text(
                            text = prompt.keyHint,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = WoodDark,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        // BOTTOM CORNERS: Controles (Móvil) hidden cleanly while a pixel dialogue box is open
        if (showTouchControls && dialogue == null) {
            // Bottom-Left: Interactive Circular Joystick Ring ("Mover")
            StorybookJoystickPad(
                onLeftChanged = onLeftChanged,
                onRightChanged = onRightChanged,
                onSprintChanged = onRunChanged,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 6.dp, bottom = 4.dp)
            )

            // Bottom-Right: Circular Paw Interactuar + Circular Up-Arrow Saltar + mini Maullar/Correr
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 6.dp, bottom = 4.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GamePadTapButton(
                        onTap = onMeowPressed,
                        highlighted = false,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("touch_meow_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Pets,
                            contentDescription = stringResource(R.string.action_meow),
                            tint = GoldSoft,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    GamePadHoldButton(
                        onPressChanged = onRunChanged,
                        primary = false,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("touch_run_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = stringResource(R.string.action_run),
                            tint = GoldSoft,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Interactuar (Toque) — smoky-lavender circle with crisp Paw icon (highlights rose-pink near interactable!)
                    GamePadTapButton(
                        onTap = onInteractPressed,
                        highlighted = prompt.visible,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(62.dp)
                            .testTag("touch_interact_button")
                    ) {
                        PawPrintIcon(
                            modifier = Modifier.size(28.dp),
                            color = if (prompt.visible) WoodDark else Color(0xFFE7DBF5)
                        )
                    }

                    // Saltar (Botón) — smoky-lavender circle with crisp Up-Arrow + 2x indicator
                    GamePadHoldButton(
                        onPressChanged = { pressed ->
                            if (pressed) onJumpPressed() else onJumpReleased()
                        },
                        primary = false,
                        accentOnPress = true,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(68.dp)
                            .testTag("touch_jump_button")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.ArrowUpward,
                                contentDescription = stringResource(R.string.action_jump),
                                tint = Color(0xFFF3EBFF),
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = "2×",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = GoldSoft,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Circular smoky-lavender Joystick Ring matching Controles (Móvil) in the reference asset sheet.
 * Supports both smooth thumb dragging left/right AND direct left/right side tapping.
 */
@Composable
private fun StorybookJoystickPad(
    onLeftChanged: (Boolean) -> Unit,
    onRightChanged: (Boolean) -> Unit,
    onSprintChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var knobX by remember { mutableFloatStateOf(0f) } // -1f..1f
    var knobY by remember { mutableFloatStateOf(0f) } // -1f..1f
    var isActive by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(116.dp)
            .testTag("touch_joystick_pad")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val maxR = size.width * 0.36f

                    fun applyPosition(pos: Offset) {
                        val dx = (pos.x - cx)
                        val dy = (pos.y - cy)
                        val nx = (dx / maxR).coerceIn(-1f, 1f)
                        val ny = (dy / maxR).coerceIn(-1f, 1f)
                        knobX = nx
                        knobY = ny
                        isActive = true
                        val left = nx < -0.18f
                        val right = nx > 0.18f
                        onLeftChanged(left)
                        onRightChanged(right)
                        onSprintChanged(abs(nx) > 0.82f)
                    }

                    applyPosition(down.position)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        applyPosition(change.position)
                    }
                    knobX = 0f
                    knobY = 0f
                    isActive = false
                    onLeftChanged(false)
                    onRightChanged(false)
                    onSprintChanged(false)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f - 3.dp.toPx()
            val c = Offset(size.width / 2f, size.height / 2f)

            // Smoky translucent twilight-lavender outer disc
            drawCircle(
                color = Color(0xA84B3E61),
                radius = r,
                center = c
            )
            // Soft outer ring stroke
            drawCircle(
                color = if (isActive) AmberHighlight else Color(0xCCBFB3D9),
                radius = r,
                center = c,
                style = Stroke(width = 2.dp.toPx())
            )

            // 4 crisp directional indicator triangles (left, right, up, down)
            val triDist = r * 0.72f
            val triSize = r * 0.13f
            fun drawTri(tip: Offset, p1: Offset, p2: Offset, lit: Boolean) {
                val p = Path().apply {
                    moveTo(tip.x, tip.y)
                    lineTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    close()
                }
                drawPath(p, if (lit) AmberHighlight else Color(0xDDDAD0EE))
            }
            // Left arrow
            drawTri(
                Offset(c.x - triDist - triSize, c.y),
                Offset(c.x - triDist + triSize * 0.5f, c.y - triSize),
                Offset(c.x - triDist + triSize * 0.5f, c.y + triSize),
                lit = knobX < -0.18f
            )
            // Right arrow
            drawTri(
                Offset(c.x + triDist + triSize, c.y),
                Offset(c.x + triDist - triSize * 0.5f, c.y - triSize),
                Offset(c.x + triDist - triSize * 0.5f, c.y + triSize),
                lit = knobX > 0.18f
            )
            // Up & Down subtle guide arrows
            drawTri(
                Offset(c.x, c.y - triDist - triSize),
                Offset(c.x - triSize, c.y - triDist + triSize * 0.5f),
                Offset(c.x + triSize, c.y - triDist + triSize * 0.5f),
                lit = false
            )
            drawTri(
                Offset(c.x, c.y + triDist + triSize),
                Offset(c.x - triSize, c.y + triDist - triSize * 0.5f),
                Offset(c.x + triSize, c.y + triDist - triSize * 0.5f),
                lit = false
            )

            // Floating central thumb knob
            val knobCenter = Offset(
                c.x + knobX * r * 0.42f,
                c.y + knobY * r * 0.25f
            )
            drawCircle(
                color = Color(0xCC62527C),
                radius = r * 0.36f,
                center = knobCenter
            )
            drawCircle(
                color = if (isActive) AmberHighlight else Color(0xFFD5CAE8),
                radius = r * 0.36f,
                center = knobCenter,
                style = Stroke(width = 1.6.dp.toPx())
            )
        }
    }
}

@Composable
private fun GamePadHoldButton(
    onPressChanged: (Boolean) -> Unit,
    primary: Boolean,
    shape: Shape,
    modifier: Modifier = Modifier,
    accentOnPress: Boolean = false,
    content: @Composable () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }

    val fillBrush = when {
        (primary || accentOnPress) && pressed -> Brush.verticalGradient(listOf(AmberPrimary, AmberShadow))
        primary -> Brush.verticalGradient(listOf(AmberHighlight, AmberPrimary))
        pressed -> Brush.verticalGradient(listOf(Color(0xCC7B669B), Color(0xCC564572)))
        else -> Brush.verticalGradient(listOf(Color(0xB862527C), Color(0xB846395C)))
    }
    val borderCol = when {
        primary -> WoodInk
        pressed -> AmberHighlight
        else -> Color(0xCCBFB3D9)
    }

    Box(
        modifier = modifier
            .shadow(if (pressed) 2.dp else 6.dp, shape)
            .clip(shape)
            .background(fillBrush)
            .border(if (primary || pressed) 2.dp else 1.8.dp, borderCol, shape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onPressChanged(true)
                    waitForUpOrCancellation()
                    pressed = false
                    onPressChanged(false)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun GamePadTapButton(
    onTap: () -> Unit,
    highlighted: Boolean,
    shape: Shape,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val fillBrush = when {
        pressed -> Brush.verticalGradient(listOf(AmberPrimary, AmberShadow))
        highlighted -> Brush.verticalGradient(listOf(AmberHighlight, AmberPrimary))
        else -> Brush.verticalGradient(listOf(Color(0xB862527C), Color(0xB846395C)))
    }
    val borderCol = if (highlighted || pressed) WoodInk else Color(0xCCBFB3D9)

    Box(
        modifier = modifier
            .shadow(if (pressed) 2.dp else 6.dp, shape)
            .clip(shape)
            .background(fillBrush)
            .border(if (highlighted) 2.dp else 1.8.dp, borderCol, shape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onTap()
                    waitForUpOrCancellation()
                    pressed = false
                }
            },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
