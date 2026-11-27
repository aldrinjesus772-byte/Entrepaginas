package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.engine.KittenSprites
import com.example.game.model.DialogueAccent
import com.example.game.model.DialogueMessage
import com.example.ui.theme.PixelifySansFontFamily
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val PixelBorderDark = Color(0xFF2B1B26)
private val PixelPaperFill = Color(0xFFFDF3E1)
private val PixelPaperHighlight = Color(0xFFFFFDF8)
private val PixelPaperShadow = Color(0xFFE0C7A8)
private val PixelRivetTone = Color(0xFFC79D82)
private val PixelInkText = Color(0xFF3A2229)
private val PixelMutedText = Color(0xFF7D5C62)
private val PixelDropShadow = Color(0x66190F1E)

/**
 * Full-screen landscape-adapted pixel-art dialogue overlay with typewriter reveal
 * and tap-anywhere-on-screen advancement.
 *
 * Tap behavior:
 * 1. If text is still revealing via typewriter, tapping anywhere completes the current page immediately.
 * 2. If the current page is fully revealed and more pages remain, tapping advances to the next page.
 * 3. On the last page, tapping calls [onDialogueFinished] to advance the queue or close the dialogue.
 */
@Composable
fun PixelDialogueOverlay(
    dialogue: DialogueMessage?,
    hasQueuedNext: Boolean = false,
    onAdvanceSound: () -> Unit = {},
    onDialogueFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pages = remember(dialogue) {
        if (dialogue == null) emptyList() else paginateDialogueText(dialogue.text, maxCharsPerPage = 118)
    }

    var pageIndex by remember(dialogue) { mutableIntStateOf(0) }
    val currentPageText = pages.getOrNull(pageIndex).orEmpty()
    var revealedChars by remember(dialogue, pageIndex) { mutableIntStateOf(0) }

    LaunchedEffect(dialogue, pageIndex) {
        if (dialogue == null) return@LaunchedEffect
        revealedChars = 0
        val total = currentPageText.length
        while (revealedChars < total) {
            delay(24L)
            revealedChars = (revealedChars + 1).coerceAtMost(total)
        }
    }

    val isFullyRevealed = revealedChars >= currentPageText.length
    val hasMorePages = pageIndex < pages.lastIndex || hasQueuedNext

    fun handleScreenTap() {
        if (dialogue == null) return
        if (!isFullyRevealed) {
            revealedChars = currentPageText.length
        } else if (pageIndex < pages.lastIndex) {
            onAdvanceSound()
            pageIndex += 1
        } else {
            onAdvanceSound()
            onDialogueFinished()
        }
    }

    AnimatedVisibility(
        visible = dialogue != null,
        enter = fadeIn(tween(150)) + slideInVertically(tween(180)) { it / 4 },
        exit = fadeOut(tween(140)) + slideOutVertically(tween(160)) { it / 4 },
        modifier = modifier.fillMaxSize()
    ) {
        val activeDialogue = dialogue ?: return@AnimatedVisibility
        val interactionSource = remember { MutableInteractionSource() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("pixel_dialogue_overlay")
                .semantics {
                    contentDescription = "Cuadro de diálogo. Toca la pantalla para avanzar."
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = { handleScreenTap() }
                )
        ) {
            // Subtle bottom atmospheric scrim so the horizontal pixel box stays legible over any world
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(148.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color(0x881B122B))
                        )
                    )
            )

            // Landscape-proportioned pixel-art dialogue box anchored cleanly inside safe drawing insets
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 24.dp, vertical = 10.dp)
                    .fillMaxWidth(0.78f)
                    .widthIn(min = 340.dp, max = 640.dp)
            ) {
                PixelDialogueBox(
                    speaker = activeDialogue.speaker,
                    visibleText = currentPageText.take(revealedChars),
                    accent = activeDialogue.accent,
                    portraitFrameKey = portraitFrameForAccent(activeDialogue.accent, isFullyRevealed),
                    currentPage = pageIndex + 1,
                    totalPages = pages.size.coerceAtLeast(1),
                    isTextFullyRevealed = isFullyRevealed,
                    hasMoreToAdvance = hasMorePages,
                    onClick = { handleScreenTap() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Convenience overload to drive a multi-message pixel-art conversation sequence directly.
 */
@Composable
fun PixelDialogueSequenceOverlay(
    messages: List<DialogueMessage>,
    onAdvanceSound: () -> Unit = {},
    onSequenceComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var index by remember(messages) { mutableIntStateOf(0) }
    val current = messages.getOrNull(index)

    PixelDialogueOverlay(
        dialogue = current,
        hasQueuedNext = index < messages.lastIndex,
        onAdvanceSound = onAdvanceSound,
        onDialogueFinished = {
            if (index < messages.lastIndex) {
                index += 1
            } else {
                onSequenceComplete()
            }
        },
        modifier = modifier
    )
}

/**
 * Reusable 16-bit pixel-art dialogue box with stepped notched corners, beveled pixel frame,
 * accent-colored speaker nameplate tab, pixel kitten portrait, and bouncing advance caret.
 * Designed specifically for widescreen horizontal (landscape) gameplay.
 */
@Composable
fun PixelDialogueBox(
    speaker: String,
    visibleText: String,
    accent: DialogueAccent = DialogueAccent.WARM,
    portraitFrameKey: String = "idle_0",
    currentPage: Int = 1,
    totalPages: Int = 1,
    isTextFullyRevealed: Boolean = true,
    hasMoreToAdvance: Boolean = false,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val (tagBg, tagHighlight, tagText) = when (accent) {
        DialogueAccent.STORY -> Triple(Color(0xFF6B53A3), Color(0xFF8F76C7), Color(0xFFFFF8EE))
        DialogueAccent.WARM -> Triple(Color(0xFFE88EA2), Color(0xFFF7B4C3), PixelInkText)
        DialogueAccent.PHOTO -> Triple(Color(0xFFEAAC57), Color(0xFFFCD18A), PixelInkText)
        DialogueAccent.SECRET -> Triple(Color(0xFF72A892), Color(0xFF9ACBB6), Color(0xFFFFF8EE))
    }

    val bounceTransition = rememberInfiniteTransition(label = "pixel_caret_bounce")
    val caretOffsetY by bounceTransition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 420, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "caret_y"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .testTag("pixel_dialogue_box")
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // Stepped Pixel Speaker Nameplate perched on the top-left of the box
        if (speaker.isNotBlank()) {
            Row(
                modifier = Modifier
                    .padding(start = 14.dp)
                    .offset(y = 3.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .drawBehind {
                            drawPixelFrame(
                                pixelSize = 3.dp.toPx(),
                                fill = tagBg,
                                highlight = tagHighlight,
                                shadow = tagBg.copy(alpha = 0.78f),
                                border = PixelBorderDark,
                                drawDropShadow = false,
                                drawRivets = false
                            )
                        }
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = speaker,
                        fontFamily = PixelifySansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        lineHeight = 15.sp,
                        color = tagText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (totalPages > 1) {
                    Box(
                        modifier = Modifier
                            .drawBehind {
                                drawPixelFrame(
                                    pixelSize = 2.5.dp.toPx(),
                                    fill = Color(0xFF3E2D4F),
                                    highlight = Color(0xFF5D4673),
                                    shadow = Color(0xFF2A1E38),
                                    border = PixelBorderDark,
                                    drawDropShadow = false,
                                    drawRivets = false
                                )
                            }
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "$currentPage/$totalPages",
                            fontFamily = PixelifySansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            color = Color(0xFFFFF5E1)
                        )
                    }
                }
            }
        }

        // Main Horizontal Pixel-Art Text Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 86.dp)
                .drawBehind {
                    drawPixelFrame(
                        pixelSize = 3.dp.toPx(),
                        fill = PixelPaperFill,
                        highlight = PixelPaperHighlight,
                        shadow = PixelPaperShadow,
                        border = PixelBorderDark,
                        drawDropShadow = true,
                        drawRivets = true
                    )
                }
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Crisp Pixel-Art Portrait Frame on the left
                PixelPortraitTile(
                    frameKey = portraitFrameKey,
                    accentColor = tagBg,
                    modifier = Modifier.size(58.dp)
                )

                // Right column: Dialogue copy + bottom tap-to-advance indicator
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = visibleText,
                        fontFamily = PixelifySansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        color = PixelInkText,
                        minLines = 2,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val hintLabel = when {
                            !isTextFullyRevealed -> "Toca para completar"
                            hasMoreToAdvance -> "Toca para continuar"
                            else -> "Toca para cerrar"
                        }
                        Text(
                            text = hintLabel,
                            fontFamily = PixelifySansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            color = PixelMutedText
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        PixelAdvanceCaret(
                            isContinue = hasMoreToAdvance || !isTextFullyRevealed,
                            color = tagBg,
                            modifier = Modifier
                                .size(12.dp)
                                .offset(y = if (isTextFullyRevealed) caretOffsetY.dp else 0.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PixelPortraitTile(
    frameKey: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val sprite = remember(frameKey) { KittenSprites.getFrame(frameKey, facingRight = true) }

    Box(
        modifier = modifier
            .drawBehind {
                drawPixelFrame(
                    pixelSize = 2.5.dp.toPx(),
                    fill = Color(0xFFFFF0E2),
                    highlight = Color(0xFFFFFCF7),
                    shadow = accentColor.copy(alpha = 0.28f),
                    border = PixelBorderDark,
                    drawDropShadow = false,
                    drawRivets = false
                )
            }
            .padding(5.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val drawW = (size.width * 0.94f).roundToInt().coerceAtLeast(1)
            val drawH = (drawW * (sprite.height.toFloat() / sprite.width.toFloat())).roundToInt().coerceAtLeast(1)
            val dstX = ((size.width - drawW) / 2f).roundToInt()
            val dstY = ((size.height - drawH) * 0.58f).roundToInt()
            drawImage(
                image = sprite,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(sprite.width, sprite.height),
                dstOffset = IntOffset(dstX, dstY),
                dstSize = IntSize(drawW, drawH),
                filterQuality = FilterQuality.None
            )
        }
    }
}

@Composable
private fun PixelAdvanceCaret(
    isContinue: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val px = (size.minDimension / 5f).coerceAtLeast(2f)
        if (isContinue) {
            // Crisp 3-tier pixel downward arrow (▼) with dark outline
            drawRect(PixelBorderDark, Offset(0f, 0f), Size(px * 5f, px * 2f))
            drawRect(PixelBorderDark, Offset(px, px * 2f), Size(px * 3f, px))
            drawRect(PixelBorderDark, Offset(px * 2f, px * 3f), Size(px, px * 1.4f))
            drawRect(color, Offset(px * 0.6f, px * 0.5f), Size(px * 3.8f, px))
            drawRect(color, Offset(px * 1.5f, px * 1.5f), Size(px * 2f, px))
            drawRect(color, Offset(px * 2f, px * 2.5f), Size(px, px * 0.8f))
        } else {
            // Crisp pixel stop/close square (■)
            drawRect(PixelBorderDark, Offset(px * 0.5f, px * 0.5f), Size(px * 4f, px * 4f))
            drawRect(color, Offset(px * 1.2f, px * 1.2f), Size(px * 2.6f, px * 2.6f))
        }
    }
}

/**
 * Draws an authentic 16-bit notched pixel-art panel frame with stepped corners,
 * inner top/left light bevel, bottom/right shade bevel, optional drop shadow, and corner rivets.
 */
private fun DrawScope.drawPixelFrame(
    pixelSize: Float,
    fill: Color,
    highlight: Color,
    shadow: Color,
    border: Color,
    drawDropShadow: Boolean,
    drawRivets: Boolean
) {
    val p = pixelSize.coerceAtLeast(2f)
    val w = size.width
    val h = size.height
    if (w < p * 4f || h < p * 4f) return

    if (drawDropShadow) {
        drawRect(PixelDropShadow, Offset(p * 2f, p * 2f), Size(w - p * 2f, h - p))
        drawRect(PixelDropShadow, Offset(p, p * 3f), Size(w, h - p * 3f))
    }

    // Stepped notched main fill (clipped 1 pixel at each corner)
    drawRect(fill, Offset(p, p), Size(w - p * 2f, h - p * 2f))
    drawRect(fill, Offset(p * 2f, p), Size(w - p * 4f, h - p * 2f))

    // Inner pixel bevel: top & left cream highlight, bottom & right warm shade
    drawRect(highlight, Offset(p * 2f, p), Size(w - p * 4f, p))
    drawRect(highlight, Offset(p, p * 2f), Size(p, h - p * 4f))
    drawRect(shadow, Offset(p * 2f, h - p * 2f), Size(w - p * 4f, p))
    drawRect(shadow, Offset(w - p * 2f, p * 2f), Size(p, h - p * 4f))

    // Outer stepped dark pixel border
    drawRect(border, Offset(p * 2f, 0f), Size(w - p * 4f, p))            // Top
    drawRect(border, Offset(p * 2f, h - p), Size(w - p * 4f, p))        // Bottom
    drawRect(border, Offset(0f, p * 2f), Size(p, h - p * 4f))           // Left
    drawRect(border, Offset(w - p, p * 2f), Size(p, h - p * 4f))        // Right

    // 4 stepped notch corner pixels
    drawRect(border, Offset(p, p), Size(p, p))
    drawRect(border, Offset(w - p * 2f, p), Size(p, p))
    drawRect(border, Offset(p, h - p * 2f), Size(p, p))
    drawRect(border, Offset(w - p * 2f, h - p * 2f), Size(p, p))

    if (drawRivets) {
        val inset = p * 2.6f
        drawRect(PixelRivetTone, Offset(inset, inset), Size(p, p))
        drawRect(PixelRivetTone, Offset(w - inset - p, inset), Size(p, p))
        drawRect(PixelRivetTone, Offset(inset, h - inset - p), Size(p, p))
        drawRect(PixelRivetTone, Offset(w - inset - p, h - inset - p), Size(p, p))
    }
}

private fun portraitFrameForAccent(accent: DialogueAccent, settled: Boolean): String = when (accent) {
    DialogueAccent.STORY -> if (settled) "sit" else "meow"
    DialogueAccent.PHOTO -> if (settled) "idle_0" else "ear_twitch"
    DialogueAccent.SECRET -> if (settled) "sniff" else "ear_twitch"
    DialogueAccent.WARM -> if (settled) "idle_0" else "meow"
}

/**
 * Splits long dialogue messages cleanly along word/sentence boundaries into landscape-sized pages
 * so text never clips awkwardly and players can tap through multi-page dialogues.
 */
internal fun paginateDialogueText(text: String, maxCharsPerPage: Int = 118): List<String> {
    val clean = text.trim().replace(Regex("\\s+"), " ")
    if (clean.isEmpty()) return listOf("")
    if (clean.length <= maxCharsPerPage) return listOf(clean)

    val pages = mutableListOf<String>()
    val words = clean.split(" ")
    val current = StringBuilder()

    for (word in words) {
        val candidateLen = if (current.isEmpty()) word.length else current.length + 1 + word.length
        if (candidateLen > maxCharsPerPage && current.isNotEmpty()) {
            pages.add(current.toString())
            current.clear()
            current.append(word)
        } else {
            if (current.isNotEmpty()) current.append(' ')
            current.append(word)
        }
    }
    if (current.isNotEmpty()) {
        pages.add(current.toString())
    }
    return pages.ifEmpty { listOf(clean) }
}
