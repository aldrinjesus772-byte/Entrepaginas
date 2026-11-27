package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.game.engine.KittenSprites
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.AmberShadow
import com.example.ui.theme.BlushBg
import com.example.ui.theme.BlushBorder
import com.example.ui.theme.CreamText
import com.example.ui.theme.HudGlass
import com.example.ui.theme.HudGlassLight
import com.example.ui.theme.HudRim
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentCard
import com.example.ui.theme.ParchmentInset
import com.example.ui.theme.ParchmentLightBtn
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodInk
import com.example.ui.theme.WoodMid
import kotlin.math.roundToInt

private val ParchmentSheetShape = RoundedCornerShape(20.dp)
private val CardRoundedShape = RoundedCornerShape(14.dp)
private val PillButtonShape = CircleShape

/**
 * Handmade illustrated cream parchment paper panel matching the cozy storybook reference sheet.
 */
@Composable
fun PixelPaperPanel(
    modifier: Modifier = Modifier,
    shape: Shape = ParchmentSheetShape,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .shadow(16.dp, shape, ambientColor = Color(0x881F1533), spotColor = Color(0x991F1533))
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(ParchmentBg, Color(0xFFF8E6CB), Color(0xFFF2D8BA))
                )
            )
            .drawBehind {
                // Soft warm parchment edge shading & corner blush
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x00FFFFFF), Color(0x24C79B84)),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = size.maxDimension * 0.72f
                    )
                )
                // Delicate inner sketchbook border line
                val inset = 7.dp.toPx()
                drawRoundRect(
                    color = Color(0x55A88078),
                    topLeft = Offset(inset, inset),
                    size = Size((size.width - inset * 2f).coerceAtLeast(1f), (size.height - inset * 2f).coerceAtLeast(1f)),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }
            .border(2.dp, WoodInk, shape),
        content = content
    )
}

/**
 * Framed circular/squircle illustrated calico kitten medallion matching UI Principal & Diálogos.
 */
@Composable
fun PixelKittenPortrait(
    modifier: Modifier = Modifier,
    frameKey: String = "sit",
    shape: Shape = CircleShape
) {
    val happy = frameKey == "meow" || frameKey == "clean"
    val blinking = frameKey == "blink" || frameKey.startsWith("sleep")
    Box(
        modifier = modifier
            .shadow(5.dp, shape, ambientColor = Color(0x55221410), spotColor = Color(0x66221410))
            .clip(shape)
            .background(Color(0xFFFFFCF7))
            .border(2.dp, WoodInk, shape)
            .padding(2.dp)
            .clip(shape)
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFFFFF5EB), BlushBg)
                )
            )
            .border(1.dp, BlushBorder, shape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            with(com.example.game.engine.StorybookKittenRenderer) {
                drawKittenAvatarHead(
                    center = Offset(size.width / 2f, size.height * 0.54f),
                    radius = size.minDimension * 0.40f,
                    blinking = blinking,
                    happy = happy
                )
            }
        }
    }
}

/**
 * Dreamy translucent dusk-lavender glass capsule for floating HUD elements.
 */
@Composable
fun PixelDarkPanel(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .shadow(8.dp, shape, ambientColor = Color(0x66171029), spotColor = Color(0x88171029))
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(HudGlassLight, HudGlass)
                )
            )
            .border(1.5.dp, HudRim, shape),
        content = content
    )
}

/**
 * Rounded Polaroid / storybook card.
 */
@Composable
fun PixelCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val borderCol = if (highlighted) AmberShadow else ParchmentBorder
    Box(
        modifier = modifier
            .shadow(if (highlighted) 7.dp else 2.dp, CardRoundedShape)
            .clip(CardRoundedShape)
            .background(ParchmentCard)
            .border(if (highlighted) 2.5.dp else 1.5.dp, borderCol, CardRoundedShape),
        content = content
    )
}

/**
 * Iconic Pastel Rose-Pink Primary Pill Button matching the reference sheet:
 * pink gradient, crisp inner cream highlight border, cocoa-plum text, and soft raised depth.
 */
@Composable
fun PixelPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 11.dp),
    content: @Composable RowScope.() -> Unit
) {
    val topCol = if (enabled) AmberHighlight else AmberHighlight.copy(alpha = 0.45f)
    val mainCol = if (enabled) AmberPrimary else AmberPrimary.copy(alpha = 0.45f)
    val lipCol = if (enabled) AmberShadow else AmberShadow.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .shadow(if (enabled) 5.dp else 0.dp, PillButtonShape)
            .clip(PillButtonShape)
            .background(lipCol)
            .padding(bottom = 2.5.dp)
            .clip(PillButtonShape)
            .background(Brush.verticalGradient(listOf(topCol, mainCol)))
            .border(1.8.dp, WoodInk, PillButtonShape)
            .padding(2.dp)
            .border(1.2.dp, Color(0xB8FFF8F2), PillButtonShape)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 46.dp)
                .padding(contentPadding)
                .align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(LocalContentColor provides WoodDark) {
                content()
            }
        }
    }
}

/**
 * Sleek frosted twilight capsule / circular button for dark & in-game overlay actions.
 */
@Composable
fun PixelSecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    highlighted: Boolean = false,
    shape: Shape = PillButtonShape,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val bgBrush = when {
        !enabled -> Brush.verticalGradient(listOf(HudGlass.copy(alpha = 0.4f), HudGlass.copy(alpha = 0.4f)))
        highlighted -> Brush.verticalGradient(listOf(AmberHighlight, AmberPrimary))
        else -> Brush.verticalGradient(listOf(HudGlassLight, HudGlass))
    }
    val borderCol = if (highlighted) Color(0xD9FFF6EC) else HudRim
    val contentCol = if (highlighted) WoodDark else CreamText

    Box(
        modifier = modifier
            .shadow(5.dp, shape)
            .clip(shape)
            .background(bgBrush)
            .border(1.5.dp, borderCol, shape)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .padding(contentPadding)
                .align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(LocalContentColor provides contentCol) {
                content()
            }
        }
    }
}

/**
 * Warm Cream-Ivory Storybook Pill Button matching secondary pills on Title, Pause, World Select, and Album.
 */
@Composable
fun PixelLightButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    minHeight: Dp = 44.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 9.dp),
    content: @Composable RowScope.() -> Unit
) {
    val bgBrush = when {
        selected -> Brush.verticalGradient(listOf(AmberHighlight, AmberPrimary))
        enabled -> Brush.verticalGradient(listOf(Color(0xFFFFFBF2), ParchmentLightBtn))
        else -> Brush.verticalGradient(listOf(Color(0xFFEBE2D9), Color(0xFFE2D7CD)))
    }
    val borderCol = when {
        selected -> WoodInk
        enabled -> WoodMid
        else -> Color(0xFFC4B3AB)
    }
    val fg = when {
        selected -> WoodDark
        enabled -> WoodDark
        else -> Color(0xFF9F8E88)
    }
    Box(
        modifier = modifier
            .shadow(if (enabled) 3.dp else 0.dp, PillButtonShape)
            .clip(PillButtonShape)
            .background(ParchmentInset)
            .padding(bottom = 2.dp)
            .clip(PillButtonShape)
            .background(bgBrush)
            .drawBehind {
                val inset = 4.dp.toPx()
                val cr = (size.height / 2f - inset).coerceAtLeast(6f)
                drawRoundRect(
                    color = Color(0x558B6158),
                    topLeft = Offset(inset, inset),
                    size = Size((size.width - inset * 2f).coerceAtLeast(1f), (size.height - inset * 2f).coerceAtLeast(1f)),
                    cornerRadius = CornerRadius(cr, cr),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )
                )
            }
            .border(1.6.dp, borderCol, PillButtonShape)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = minHeight)
                .padding(contentPadding)
                .align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(LocalContentColor provides fg) {
                content()
            }
        }
    }
}

@Composable
fun PixelPolaroidMiniIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRect(WoodInk, Offset.Zero, size)
        val pad = size.width * 0.12f
        drawRect(Color(0xFFFFF6E4), Offset(pad, pad), Size(size.width - pad * 2f, size.height - pad * 2f))
        drawRect(
            Color(0xFFE5A45C),
            Offset(pad * 2f, pad * 2f),
            Size(size.width - pad * 4f, size.height * 0.48f)
        )
        drawRect(
            Color(0xFFFFE594),
            Offset(size.width * 0.42f, pad * 2.5f),
            Size(size.width * 0.18f, size.width * 0.18f)
        )
    }
}

@Composable
fun PixelSparkleMiniIcon(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFFFDF7E)
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val arm = size.width * 0.44f
        val thick = (size.width * 0.24f).coerceAtLeast(2f)
        drawRect(color, Offset(cx - thick / 2f, cy - arm), Size(thick, arm * 2f))
        drawRect(color, Offset(cx - arm, cy - thick / 2f), Size(arm * 2f, thick))
        drawRect(Color.White, Offset(cx - thick / 2f, cy - thick / 2f), Size(thick, thick))
    }
}

@Composable
fun PixelHeartIcon(
    modifier: Modifier = Modifier,
    color: Color = AmberPrimary
) {
    Canvas(modifier = modifier) {
        val px = size.width / 7f
        val py = size.height / 6f
        val rects = listOf(
            Pair(1, 0) to Pair(2, 1),
            Pair(4, 0) to Pair(2, 1),
            Pair(0, 1) to Pair(7, 2),
            Pair(1, 3) to Pair(5, 1),
            Pair(2, 4) to Pair(3, 1),
            Pair(3, 5) to Pair(1, 1)
        )
        rects.forEach { (pos, dim) ->
            drawRect(
                color = color,
                topLeft = Offset(pos.first * px, pos.second * py),
                size = Size(dim.first * px, dim.second * py)
            )
        }
    }
}
