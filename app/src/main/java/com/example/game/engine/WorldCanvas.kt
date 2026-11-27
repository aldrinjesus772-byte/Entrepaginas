package com.example.game.engine

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import com.example.game.data.GameContent
import com.example.game.engine.PixelPropSprites.drawDetailedAlbum
import com.example.game.engine.PixelPropSprites.drawDetailedBed
import com.example.game.engine.PixelPropSprites.drawDetailedBooks
import com.example.game.engine.PixelPropSprites.drawDetailedBox
import com.example.game.engine.PixelPropSprites.drawDetailedChairClothes
import com.example.game.engine.PixelPropSprites.drawDetailedChatBubble
import com.example.game.engine.PixelPropSprites.drawDetailedCushion
import com.example.game.engine.PixelPropSprites.drawDetailedFragment
import com.example.game.engine.PixelPropSprites.drawDetailedLantern
import com.example.game.engine.PixelPropSprites.drawDetailedMug
import com.example.game.engine.PixelPropSprites.drawDetailedPlant
import com.example.game.engine.PixelPropSprites.drawDetailedPolaroid
import com.example.game.engine.PixelPropSprites.drawDetailedPortal
import com.example.game.engine.PixelPropSprites.drawDetailedPushable
import com.example.game.engine.PixelPropSprites.drawDetailedRibbon
import com.example.game.engine.PixelPropSprites.drawDetailedSofa
import com.example.game.engine.PixelPropSprites.drawDetailedSwitch
import com.example.game.engine.PixelPropSprites.drawDetailedToyMouse
import com.example.game.engine.PixelPropSprites.drawDetailedUmbrella
import com.example.game.engine.PixelPropSprites.drawHomeBackdropVignettes
import com.example.game.engine.PixelPropSprites.drawPixelSparkle
import com.example.game.engine.PixelPropSprites.drawStorybookHeart
import com.example.game.engine.StorybookKittenRenderer.drawStorybookKitten
import com.example.game.model.PlatformStyle
import com.example.game.model.PropKind
import com.example.game.model.PushableKind
import com.example.game.model.ShaderPreset
import com.example.game.model.ZoneId
import com.example.game.model.ZoneTheme
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private val WorldInk = Color(0xFF4F3437)

@Composable
fun WorldCanvas(
    engine: GameEngine,
    shaderPreset: ShaderPreset,
    modifier: Modifier = Modifier
) {
    var frameTick by remember { mutableLongStateOf(0L) }

    val emotePaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            textSize = 22f
            isFakeBoldText = true
            color = android.graphics.Color.parseColor("#FFF8EE")
        }
    }
    val emoteStrokePaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            textSize = 22f
            isFakeBoldText = true
            style = Paint.Style.STROKE
            strokeWidth = 5f
            color = android.graphics.Color.parseColor("#4F3437")
        }
    }

    LaunchedEffect(engine) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = (now - lastNanos) / 1_000_000_000f
                    engine.update(dt, 780f, 520f)
                }
                lastNanos = now
                frameTick = now
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (frameTick < 0L) return@Canvas

        val canvasW = size.width
        val canvasH = size.height
        if (canvasW <= 0f || canvasH <= 0f) return@Canvas

        val targetWorldH = if (canvasH > canvasW) 660f else 560f
        val scale = (canvasH / targetWorldH).coerceIn(0.65f, 2.2f)
        val visibleWorldW = canvasW / scale
        val visibleWorldH = canvasH / scale

        if (engine.homecomingMode) {
            drawHomecomingScene(engine, canvasW, canvasH, scale, emotePaint, emoteStrokePaint)
            drawPostEffects(engine, shaderPreset)
            return@Canvas
        }

        val theme = GameContent.zoneThemes[engine.zoneId]!!
        val layout = engine.layout

        val camX = (engine.kittenX - visibleWorldW * 0.5f).coerceIn(
            0f,
            (layout.worldWidth - visibleWorldW).coerceAtLeast(0f)
        )
        val camY = (layout.floorY + 115f - visibleWorldH).coerceIn(
            0f,
            (layout.worldHeight - visibleWorldH).coerceAtLeast(0f)
        )

        val shakeX = if (engine.shakeTimer > 0f) (Random.nextFloat() * 2f - 1f) * engine.shakeIntensity else 0f
        val shakeY = if (engine.shakeTimer > 0f) (Random.nextFloat() * 2f - 1f) * engine.shakeIntensity else 0f

        // 1. Silky smooth pastel watercolor sky gradient
        drawStorybookSky(theme)

        // 2. World space rendering
        withTransform({
            scale(scale, scale, Offset.Zero)
            translate(-(camX + shakeX), -(camY + shakeY))
        }) {
            drawParallaxBackdrop(engine.zoneId, layout.worldWidth, layout.floorY, camX, engine.elapsedTime)
            drawFloor(engine.zoneId, theme, layout.worldWidth, layout.floorY, layout.worldHeight, engine.elapsedTime)
            drawPlatforms(engine)
            drawProps(engine)
            drawPushables(engine)
            drawPortal(engine)
            drawCollectibles(engine)
            drawKitten(engine, emotePaint, emoteStrokePaint)
            drawParticles(engine)
        }

        drawPostEffects(engine, shaderPreset)
    }
}

private fun DrawScope.drawStorybookSky(theme: ZoneTheme) {
    val bands = theme.skyBandColors
    if (bands.isEmpty()) return
    val colors = if (bands.size == 1) listOf(bands[0], bands[0]) else bands
    drawRect(
        brush = Brush.verticalGradient(colors = colors),
        topLeft = Offset.Zero,
        size = size
    )
}

private fun DrawScope.drawParallaxBackdrop(
    zoneId: ZoneId,
    worldWidth: Float,
    floorY: Float,
    camX: Float,
    time: Float
) {
    val farShift = camX * 0.65f
    val midShift = camX * 0.35f

    when (zoneId) {
        ZoneId.CASA -> drawCasaBackdrop(worldWidth, floorY, time)
        ZoneId.FOTOGRAFIAS -> drawFotografiasBackdrop(worldWidth, floorY, farShift, midShift, time)
        ZoneId.DIFICILES -> drawDificilesBackdrop(worldWidth, floorY, time)
        ZoneId.FELICES -> drawFelicesBackdrop(worldWidth, floorY, farShift, time)
        ZoneId.ULTIMO -> drawUltimoBackdrop(worldWidth, floorY, farShift, time)
    }
}

private fun DrawScope.drawCasaBackdrop(worldWidth: Float, floorY: Float, time: Float) {
    // Warm sunset peach-apricot painted living room walls (Escenarios #1!)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFD59685), Color(0xFFE8B59B), Color(0xFFF6D2B2)),
            startY = 76f,
            endY = floorY
        ),
        topLeft = Offset(0f, 76f),
        size = Size(worldWidth, floorY - 76f)
    )
    // Subtle soft wallpaper shimmer stripes
    var sx = 0f
    while (sx < worldWidth) {
        drawRect(Color(0x14FFF5E6), Offset(sx, 86f), Size(24f, floorY - 196f))
        sx += 48f
    }

    // Warm honey-wood crown molding & cozy wainscot baseboard
    drawRect(Color(0xFF8C5A46), Offset(0f, 76f), Size(worldWidth, 14f))
    drawRect(Color(0xFFBA8462), Offset(0f, 80f), Size(worldWidth, 6f))
    drawRect(Color(0xFF9C6B52), Offset(0f, floorY - 102f), Size(worldWidth, 102f))
    drawRect(Color(0xFFC99571), Offset(0f, floorY - 104f), Size(worldWidth, 8f))
    drawLine(WorldInk.copy(alpha = 0.7f), Offset(0f, floorY - 104f), Offset(worldWidth, floorY - 104f), strokeWidth = 2f)

    var px = 26f
    while (px < worldWidth) {
        drawRoundRect(
            color = Color(0xFF7D5241),
            topLeft = Offset(px, floorY - 86f),
            size = Size(88f, 70f),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(2f)
        )
        px += 116f
    }

    // Tall arched wooden mullioned windows showing dreamy twilight lavender sky & crescent moon (Escenarios #1!)
    listOf(255f, 815f, 1345f, 1880f).forEachIndexed { idx, wx ->
        val ww = 152f
        val wh = 216f
        val wl = wx - ww / 2f
        val wt = 136f
        val archR = ww / 2f

        // Arched twilight sky inside window
        val archPath = Path().apply {
            moveTo(wl, wt + wh)
            lineTo(wl, wt + archR)
            cubicTo(wl, wt, wl + ww, wt, wl + ww, wt + archR)
            lineTo(wl + ww, wt + wh)
            close()
        }
        drawPath(
            archPath,
            Brush.verticalGradient(
                listOf(Color(0xFF6B5C9E), Color(0xFFB38BBF), Color(0xFFF6C2B5)),
                startY = wt,
                endY = wt + wh
            )
        )
        // Soft fluffy sunset clouds & tiny stars outside window
        val drift = sin(time * 0.35f + idx).toFloat() * 7f
        drawOval(Color(0x90FFEAD8), Offset(wl + 22f + drift, wt + 96f), Size(74f, 26f))
        drawOval(Color(0x75FFF4E6), Offset(wl + 66f - drift * 0.5f, wt + 124f), Size(62f, 22f))
        // Glowing crescent moon in the arch
        drawCircle(Color(0xFFFFF0B8), radius = 13f, center = Offset(wx + 24f, wt + 54f))
        drawCircle(Color(0xFF7B6AA8), radius = 11f, center = Offset(wx + 29f, wt + 50f))
        drawPixelSparkle(wx - 24f, wt + 62f, 4.5f, Color(0xFFFFF2C4))
        drawPixelSparkle(wx + 4f, wt + 42f, 3.5f, Color(0xFFFFF2C4))

        // Wooden window mullions & arched trim
        drawLine(Color(0xFF9C664C), Offset(wx, wt + 10f), Offset(wx, wt + wh), strokeWidth = 6f)
        drawLine(Color(0xFF9C664C), Offset(wl + 4f, wt + wh * 0.52f), Offset(wl + ww - 4f, wt + wh * 0.52f), strokeWidth = 6f)
        drawLine(Color(0xFF9C664C), Offset(wl + 4f, wt + wh * 0.78f), Offset(wl + ww - 4f, wt + wh * 0.78f), strokeWidth = 5f)
        drawPath(archPath, Color(0xFF9C664C), style = Stroke(10f, join = StrokeJoin.Round))
        drawPath(archPath, WorldInk, style = Stroke(2.2f, join = StrokeJoin.Round))

        // Rounded wooden sill
        drawRoundRect(Color(0xFFB87F5C), Offset(wl - 12f, wt + wh - 2f), Size(ww + 24f, 13f), CornerRadius(5f, 5f))
        drawRoundRect(WorldInk, Offset(wl - 12f, wt + wh - 2f), Size(ww + 24f, 13f), CornerRadius(5f, 5f), style = Stroke(2f))

        // Warm watercolor golden sunbeam pooling onto the oak floorboards
        val beam = Path().apply {
            moveTo(wl + 14f, wt + wh + 11f)
            lineTo(wl + ww - 14f, wt + wh + 11f)
            lineTo(wl + ww + 84f, floorY)
            lineTo(wl + 44f, floorY)
            close()
        }
        drawPath(
            beam,
            Brush.verticalGradient(
                listOf(Color(0x36FFEBB5), Color(0x0AFFEBB5)),
                startY = wt + wh,
                endY = floorY
            )
        )
    }

    drawHomeBackdropVignettes(floorY, time)
}

private fun DrawScope.drawFotografiasBackdrop(
    worldWidth: Float,
    floorY: Float,
    farShift: Float,
    midShift: Float,
    time: Float
) {
    // Glowing pastel crescent moon & twinkling stars
    val mx = 460f + farShift
    drawCircle(Color(0x22FFF2C8), radius = 110f, center = Offset(mx, 108f))
    drawCircle(Color(0xF0FFF4CE), radius = 38f, center = Offset(mx, 108f))
    drawCircle(Color(0xFF7B6AA8), radius = 34f, center = Offset(mx + 14f, 98f))

    for (i in 0 until 40) {
        val sx = ((i * 97) % 1900).toFloat() + farShift * 0.8f
        val sy = 34f + ((i * 53) % 240).toFloat()
        val pulse = 0.45f + 0.55f * sin(time * 2.2f + i).toFloat()
        drawPixelSparkle(sx, sy, if (i % 5 == 0) 6f else 3.2f, Color(0xFFFFF0BE).copy(alpha = pulse))
    }

    // Dreamy billowing pastel pink & cream clouds (Escenarios #2!)
    var cx = -40f
    var cIdx = 0
    while (cx < worldWidth + 200f) {
        val cy = 175f + (cIdx % 3) * 62f
        val shift = farShift * 0.35f + sin(time * 0.3f + cIdx).toFloat() * 8f
        drawOval(Color(0x55F7C9C6), Offset(cx + shift, cy), Size(180f, 64f))
        drawOval(Color(0x70FFE8DF), Offset(cx + 34f + shift, cy - 22f), Size(124f, 58f))
        drawOval(Color(0x45D5B6DF), Offset(cx + 96f + shift, cy + 12f), Size(134f, 44f))
        cx += 260f
        cIdx++
    }

    // Mossy floating rocky sky-islands with hanging ivy vines (Escenarios #2!)
    for (i in 0 until 8) {
        val ix = 160f + i * 320f + midShift * 0.25f
        val iy = 240f + (i % 3) * 58f + sin(time * 0.9f + i).toFloat() * 6f
        val iw = 108f + (i % 2) * 34f
        val rock = Path().apply {
            moveTo(ix, iy)
            lineTo(ix + iw, iy)
            quadraticTo(ix + iw * 0.85f, iy + 58f, ix + iw * 0.52f, iy + 72f)
            quadraticTo(ix + iw * 0.18f, iy + 54f, ix, iy)
            close()
        }
        drawPath(rock, Color(0xFF9C7E8C))
        drawPath(rock, WorldInk.copy(alpha = 0.55f), style = Stroke(1.8f))
        // Lush mossy grass cap
        drawRoundRect(Color(0xFF8AA876), Offset(ix - 4f, iy - 10f), Size(iw + 8f, 18f), CornerRadius(9f, 9f))
        drawRoundRect(Color(0xFFB3CC8E), Offset(ix + 6f, iy - 8f), Size(iw * 0.6f, 6f), CornerRadius(4f, 4f))
        // Dangling ivy vines
        drawLine(Color(0xFF6B8F5E), Offset(ix + 18f, iy + 6f), Offset(ix + 14f, iy + 42f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        drawLine(Color(0xFF6B8F5E), Offset(ix + iw - 22f, iy + 6f), Offset(ix + iw - 18f, iy + 36f), strokeWidth = 2.6f, cap = StrokeCap.Round)
    }

    // Tilted glowing framed memory photographs drifting in midair (Escenarios #2!)
    for (i in 0 until 10) {
        val px = 110f + i * 245f + midShift * 0.40f
        val py = 110f + (i % 3) * 86f + sin(time * 1.15f + i).toFloat() * 8f
        val tilt = if (i % 2 == 0) -9f else 8f
        withTransform({ rotate(tilt, Offset(px + 38f, py + 44f)) }) {
            drawRoundRect(Color(0x40FFF4DC), Offset(px - 6f, py - 6f), Size(88f, 102f), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xB8FFF7EA), Offset(px, py), Size(76f, 90f), CornerRadius(6f, 6f))
            drawRoundRect(Color(0xAA7F76AD), Offset(px + 8f, py + 8f), Size(60f, 56f), CornerRadius(3f, 3f))
            drawCircle(Color(0x88534873), 7f, Offset(px + 29f, py + 34f))
            drawCircle(Color(0x88534873), 6f, Offset(px + 45f, py + 37f))
        }
    }
}

private fun DrawScope.drawDificilesBackdrop(worldWidth: Float, floorY: Float, time: Float) {
    // Atmospheric misty slate-violet rainy stone buildings & arches (Escenarios #3!)
    var bx = 0f
    var bIdx = 0
    while (bx < worldWidth) {
        val bh = 165f + ((bIdx * 53) % 155)
        drawRoundRect(
            color = Color(0xBB494668),
            topLeft = Offset(bx, floorY - bh),
            size = Size(124f, bh + 8f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        // Soft arched misty stone doorway
        drawRoundRect(
            color = Color(0x8835334F),
            topLeft = Offset(bx + 30f, floorY - 76f),
            size = Size(54f, 76f),
            cornerRadius = CornerRadius(27f, 27f)
        )
        // Warm distant glowing amber windows
        var wy = floorY - bh + 28f
        while (wy < floorY - 94f) {
            if ((bIdx + wy.toInt()) % 3 != 0) {
                drawRoundRect(Color(0x68FFE0A3), Offset(bx + 22f, wy), Size(18f, 24f), CornerRadius(5f, 5f))
            }
            if ((bIdx + wy.toInt()) % 2 == 0) {
                drawRoundRect(Color(0x55F7C68E), Offset(bx + 76f, wy), Size(18f, 24f), CornerRadius(5f, 5f))
            }
            wy += 42f
        }
        bx += 136f
        bIdx++
    }

    // Vintage curved wrought-iron streetlamps with dreamy amber rain halos (Escenarios #3!)
    var lx = 210f
    while (lx < worldWidth) {
        val flicker = 0.85f + 0.15f * sin(time * 4.2f + lx).toFloat()
        drawLine(Color(0xFF2B283E), Offset(lx, floorY), Offset(lx, floorY - 210f), strokeWidth = 6f)
        // Curved iron shepherd crook
        drawArc(
            color = Color(0xFF2B283E),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(lx, floorY - 228f),
            size = Size(28f, 28f),
            style = Stroke(4.5f, cap = StrokeCap.Round)
        )
        val lampX = lx + 28f
        val lampY = floorY - 212f
        // Soft radial misty light halo
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFEAB0).copy(alpha = 0.42f * flicker), Color.Transparent),
                center = Offset(lampX, lampY + 12f),
                radius = 74f
            ),
            radius = 74f,
            center = Offset(lampX, lampY + 12f)
        )
        drawRoundRect(Color(0xFFFFF0C2).copy(alpha = flicker), Offset(lampX - 7f, lampY), Size(14f, 18f), CornerRadius(5f, 5f))
        drawRoundRect(Color(0xFF2B283E), Offset(lampX - 7f, lampY), Size(14f, 18f), CornerRadius(5f, 5f), style = Stroke(2f))
        lx += 340f
    }
}

private fun DrawScope.drawFelicesBackdrop(
    worldWidth: Float,
    floorY: Float,
    farShift: Float,
    time: Float
) {
    // Soft glowing pastel golden sun
    val sx = 460f + farShift
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFFF8D6), Color(0x66FFE2A8), Color.Transparent),
            center = Offset(sx, 185f),
            radius = 135f
        ),
        radius = 135f,
        center = Offset(sx, 185f)
    )

    // Billowing warm peach-cream sunset clouds
    var cx = 40f
    while (cx < worldWidth) {
        val cy = 96f + ((cx.toInt() / 240) % 3) * 38f
        drawOval(Color(0x68FFF2DF), Offset(cx, cy), Size(156f, 44f))
        drawOval(Color(0x52F6C4C8), Offset(cx + 32f, cy - 16f), Size(96f, 38f))
        cx += 265f
    }

    // Grand stone garden archways wrapped in climbing roses & green ivy (Escenarios #4!!)
    var ax = 260f
    while (ax < worldWidth - 120f) {
        val archW = 148f
        val archH = 192f
        val left = ax - archW / 2f
        val top = floorY - archH
        // Stone columns
        drawRoundRect(Color(0xFFE7D3C0), Offset(left, top + 66f), Size(26f, archH - 66f), CornerRadius(5f, 5f))
        drawRoundRect(Color(0xFFE7D3C0), Offset(left + archW - 26f, top + 66f), Size(26f, archH - 66f), CornerRadius(5f, 5f))
        // Semicircular stone arch crown
        drawArc(
            color = Color(0xFFEAD7C5),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(left + 13f, top + 12f),
            size = Size(archW - 26f, archW - 26f),
            style = Stroke(width = 24f, cap = StrokeCap.Butt)
        )
        // Lush leafy vine clusters draped across arch
        for (k in 0..8) {
            val ang = PI.toFloat() + (k / 8f) * PI.toFloat()
            val vx = ax + kotlin.math.cos(ang) * (archW * 0.45f)
            val vy = top + 72f + sin(ang) * (archW * 0.45f)
            drawCircle(Color(0xFF7CA46A), radius = 15f, center = Offset(vx, vy))
            drawCircle(Color(0xFFA2C480), radius = 10f, center = Offset(vx - 3f, vy - 3f))
            // Climbing pink & peach roses!
            if (k % 2 == 0) {
                drawCircle(Color(0xFFF29CAE), radius = 6.5f, center = Offset(vx + 4f, vy + 2f))
                drawCircle(Color(0xFFFFD6DF), radius = 2.8f, center = Offset(vx + 3f, vy + 1f))
            } else {
                drawCircle(Color(0xFFF6C28E), radius = 5.5f, center = Offset(vx - 4f, vy + 3f))
            }
        }
        ax += 440f
    }

    // Lush flowering meadow bushes along the base of the garden
    var vx = 0f
    while (vx < worldWidth) {
        val r = 34f + ((vx.toInt() * 17) % 20)
        drawCircle(Color(0xFF6B9464), radius = r, center = Offset(vx + 24f, floorY - r * 0.4f))
        drawCircle(Color(0xFF8CB378), radius = r * 0.72f, center = Offset(vx + 16f, floorY - r * 0.55f))
        drawCircle(Color(0xFFF4A3B4), radius = 5f, center = Offset(vx + 14f, floorY - r * 0.6f))
        drawCircle(Color(0xFFFFDF94), radius = 4.5f, center = Offset(vx + 34f, floorY - r * 0.42f))
        vx += 68f
    }

    // Warm glowing fairy-light garlands
    var gx = 100f
    while (gx < worldWidth - 180f) {
        val wire = Path().apply {
            moveTo(gx, 176f)
            quadraticTo(gx + 130f, 214f, gx + 260f, 176f)
        }
        drawPath(wire, Color(0x886A4848), style = Stroke(2f))
        for (b in 0..5) {
            val t = b / 5f
            val bx = gx + b * 52f
            val sag = sin(t * PI.toFloat()) * 20f
            val pulse = 0.72f + 0.28f * sin(time * 3.1f + b + gx * 0.01f).toFloat()
            drawCircle(Color(0xFFFFE594).copy(alpha = 0.30f * pulse), radius = 15f, center = Offset(bx, 180f + sag))
            drawCircle(Color(0xFFFFF6CC).copy(alpha = pulse), radius = 4.5f, center = Offset(bx, 180f + sag))
        }
        gx += 310f
    }
}

private fun DrawScope.drawUltimoBackdrop(
    worldWidth: Float,
    floorY: Float,
    farShift: Float,
    time: Float
) {
    // Twinkling twilight stars & golden crescent moon
    val mx = 540f + farShift * 0.7f
    drawCircle(Color(0x28FFEAB0), radius = 92f, center = Offset(mx, 102f))
    drawCircle(Color(0xF0FFF2C4), radius = 32f, center = Offset(mx, 102f))
    drawCircle(Color(0xFF4C3668), radius = 29f, center = Offset(mx + 12f, 94f))

    for (i in 0 until 46) {
        val sx = ((i * 97) % 1900).toFloat() + farShift * 0.7f
        val sy = 30f + ((i * 47) % 210).toFloat()
        val pulse = 0.5f + 0.5f * sin(time * 2.3f + i).toFloat()
        drawPixelSparkle(sx, sy, if (i % 6 == 0) 5.5f else 2.8f, Color(0xFFFFEAB0).copy(alpha = pulse))
    }

    // Soft layered twilight garden silhouettes along the horizon
    var tx = 290f
    while (tx < worldWidth) {
        val r = 46f + ((tx.toInt() * 19) % 34)
        drawCircle(Color(0x884A3254), radius = r, center = Offset(tx, floorY - r * 0.45f))
        tx += 76f
    }

    // Cozy glowing home waiting at the beginning of the path
    val hx = 190f
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0x55FFE5A6), Color.Transparent),
            center = Offset(hx, floorY - 76f),
            radius = 148f
        ),
        radius = 148f,
        center = Offset(hx, floorY - 76f)
    )
    drawRoundRect(Color(0xDD4C3352), Offset(hx - 64f, floorY - 122f), Size(128f, 122f), CornerRadius(8f, 8f))
    val roof = Path().apply {
        moveTo(hx - 78f, floorY - 118f)
        lineTo(hx, floorY - 168f)
        lineTo(hx + 78f, floorY - 118f)
        close()
    }
    drawPath(roof, Color(0xDD38243E))
    drawRoundRect(Color(0xF5FFE9AE), Offset(hx - 30f, floorY - 88f), Size(24f, 32f), CornerRadius(6f, 6f))
    drawRoundRect(Color(0xF5FFE9AE), Offset(hx + 8f, floorY - 88f), Size(24f, 32f), CornerRadius(6f, 6f))
}

private fun DrawScope.drawFloor(
    zoneId: ZoneId,
    theme: ZoneTheme,
    worldWidth: Float,
    floorY: Float,
    worldHeight: Float,
    time: Float
) {
    val floorH = (worldHeight - floorY).coerceAtLeast(160f)
    drawRect(
        brush = Brush.verticalGradient(
            listOf(theme.floorColor, theme.floorLine),
            startY = floorY,
            endY = floorY + floorH
        ),
        topLeft = Offset(0f, floorY),
        size = Size(worldWidth, floorH)
    )
    // Lush rounded top trim (wood planks, mossy meadow grass, or rainy stone)
    drawRect(theme.floorTopColor, Offset(0f, floorY), Size(worldWidth, 16f))
    drawRect(theme.floorHighlight, Offset(0f, floorY), Size(worldWidth, 5f))
    drawLine(WorldInk.copy(alpha = 0.7f), Offset(0f, floorY), Offset(worldWidth, floorY), strokeWidth = 2.2f)
    drawLine(theme.floorLine, Offset(0f, floorY + 16f), Offset(worldWidth, floorY + 16f), strokeWidth = 2f)

    var x = 0f
    var idx = 0
    while (x < worldWidth) {
        when (zoneId) {
            ZoneId.CASA -> {
                drawLine(theme.floorLine.copy(alpha = 0.5f), Offset(x + 42f, floorY), Offset(x + 42f, floorY + 16f), strokeWidth = 1.6f)
                drawLine(theme.floorLine.copy(alpha = 0.45f), Offset(x + 18f, floorY + 16f), Offset(x + 18f, floorY + 42f), strokeWidth = 1.6f)
                x += 84f
            }
            ZoneId.FELICES, ZoneId.FOTOGRAFIAS -> {
                // Soft curved grass blades & tiny blossoms along ground edge
                drawCircle(theme.floorTopColor, radius = 10f, center = Offset(x + 18f, floorY + 12f))
                if (idx % 3 == 0) {
                    drawCircle(Color(0xFFF6A7BA), radius = 3.5f, center = Offset(x + 28f, floorY + 4f))
                } else if (idx % 4 == 1) {
                    drawCircle(Color(0xFFFFE594), radius = 3f, center = Offset(x + 12f, floorY + 5f))
                }
                x += 58f
            }
            else -> {
                drawRoundRect(
                    color = theme.floorHighlight.copy(alpha = 0.22f),
                    topLeft = Offset(x + 6f, floorY + 22f),
                    size = Size(34f, 12f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Shimmering rain puddles reflecting twilight & amber streetlamp light in Zone 3
                if (zoneId == ZoneId.DIFICILES && idx % 4 == 1) {
                    val shimmer = 0.55f + 0.45f * sin(time * 3.5f + idx).toFloat()
                    drawOval(Color(0xFF3E446E), Offset(x + 4f, floorY + 2f), Size(58f, 10f))
                    drawOval(Color(0xFFB5B2E6).copy(alpha = 0.45f), Offset(x + 12f, floorY + 4f), Size(38f, 4f))
                    drawOval(Color(0xFFFFE29A).copy(alpha = 0.55f * shimmer), Offset(x + 22f, floorY + 5f), Size(18f, 3.5f))
                }
                x += 64f
            }
        }
        idx++
    }
}

private fun DrawScope.drawPlatforms(engine: GameEngine) {
    for (plat in engine.platforms) {
        if (!plat.active) continue
        val alpha = plat.unlockAlpha
        val left = plat.def.x - plat.def.width / 2f
        val top = plat.currentY - plat.def.height / 2f
        val w = plat.def.width
        val h = plat.def.height
        val cr = CornerRadius(8f, 8f)

        // Soft drop shadow
        drawRoundRect(Color(0x34241628).copy(alpha = alpha), Offset(left + 3f, top + 6f), Size(w, h), cr)

        when (plat.def.style) {
            PlatformStyle.WOOD, PlatformStyle.SHELF, PlatformStyle.TABLE -> {
                if (plat.def.style == PlatformStyle.SHELF && w >= 60f) {
                    drawRoundRect(Color(0xFF6B4337).copy(alpha = alpha), Offset(left + 12f, top + h - 2f), Size(10f, 13f), CornerRadius(3f, 3f))
                    drawRoundRect(Color(0xFF6B4337).copy(alpha = alpha), Offset(left + w - 22f, top + h - 2f), Size(10f, 13f), CornerRadius(3f, 3f))
                }
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFE0AD80).copy(alpha = alpha), Color(0xFFB57B54).copy(alpha = alpha)),
                        startY = top,
                        endY = top + h
                    ),
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    cornerRadius = cr
                )
                drawRoundRect(WorldInk.copy(alpha = alpha), Offset(left, top), Size(w, h), cr, style = Stroke(2f))
            }
            PlatformStyle.PAGE -> {
                // Cream parchment floating page with curled corner & rosy line
                drawRoundRect(Color(0xFFFFF6E8).copy(alpha = alpha), Offset(left, top), Size(w, h), cr)
                drawRoundRect(Color(0xFFECD7BA).copy(alpha = alpha), Offset(left + 2f, top + h - 6f), Size(w - 4f, 5f), CornerRadius(4f, 4f))
                drawLine(Color(0xFFF29CAE).copy(alpha = alpha * 0.7f), Offset(left + 12f, top + 7f), Offset(left + w - 12f, top + 7f), strokeWidth = 2f, cap = StrokeCap.Round)
                drawRoundRect(WorldInk.copy(alpha = alpha), Offset(left, top), Size(w, h), cr, style = Stroke(2f))
            }
            PlatformStyle.PHOTO -> {
                // Mossy floating storybook island / photo ledge (Escenarios #2!)
                drawRoundRect(Color(0xFF9C7F8D).copy(alpha = alpha), Offset(left, top), Size(w, h), cr)
                drawRoundRect(Color(0xFF8AA876).copy(alpha = alpha), Offset(left - 2f, top - 2f), Size(w + 4f, (h * 0.48f).coerceAtLeast(8f)), CornerRadius(7f, 7f))
                drawRoundRect(Color(0xFFB7D194).copy(alpha = alpha), Offset(left + 6f, top), Size(w - 12f, 4f), CornerRadius(3f, 3f))
                drawRoundRect(WorldInk.copy(alpha = alpha), Offset(left, top), Size(w, h), cr, style = Stroke(2f))
            }
            PlatformStyle.BRIDGE -> {
                // Luminous magic starlight ribbon bridge
                drawRoundRect(Color(0x45FFE9A8).copy(alpha = alpha), Offset(left - 6f, top - 6f), Size(w + 12f, h + 12f), CornerRadius(12f, 12f))
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xFFF29CAE).copy(alpha = alpha), Color(0xFFFFE594).copy(alpha = alpha), Color(0xFFC5A8FF).copy(alpha = alpha))
                    ),
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    cornerRadius = cr
                )
                drawRoundRect(WorldInk.copy(alpha = alpha), Offset(left, top), Size(w, h), cr, style = Stroke(2f))
            }
            PlatformStyle.STONE_WET -> {
                // Rounded wet lavender-slate garden stone
                drawRoundRect(Color(0xFF6B688A).copy(alpha = alpha), Offset(left, top), Size(w, h), cr)
                drawRoundRect(Color(0xFFA7A4CC).copy(alpha = alpha * 0.7f), Offset(left + 6f, top + 2f), Size(w - 12f, 4f), CornerRadius(3f, 3f))
                drawRoundRect(WorldInk.copy(alpha = alpha), Offset(left, top), Size(w, h), cr, style = Stroke(2f))
            }
            PlatformStyle.TERRACE -> {
                // Warm garden stone terrace topped with blooming meadow moss & rose petals
                drawRoundRect(Color(0xFFD9BCA7).copy(alpha = alpha), Offset(left, top), Size(w, h), cr)
                drawRoundRect(Color(0xFF8CB378).copy(alpha = alpha), Offset(left, top), Size(w, 7f), CornerRadius(6f, 6f))
                drawCircle(Color(0xFFF29CAE).copy(alpha = alpha), radius = 3.5f, center = Offset(left + 16f, top + 4f))
                drawCircle(Color(0xFFFFE594).copy(alpha = alpha), radius = 3f, center = Offset(left + w - 18f, top + 4f))
                drawRoundRect(WorldInk.copy(alpha = alpha), Offset(left, top), Size(w, h), cr, style = Stroke(2f))
            }
        }
    }
}

private fun DrawScope.drawProps(engine: GameEngine) {
    val time = engine.elapsedTime
    for (prop in engine.layout.props) {
        val x = if (prop.kind == PropKind.ALBUM_TABLE) engine.albumPropX else prop.x
        val y = if (prop.kind == PropKind.ALBUM_TABLE) engine.albumPropY else prop.y

        when (prop.kind) {
            PropKind.BED -> drawDetailedBed(x, y)
            PropKind.BOX -> drawDetailedBox(x, y)
            PropKind.PLANT -> drawDetailedPlant(x, y)
            PropKind.SOFA -> drawDetailedSofa(x, y, time)
            PropKind.TOY -> drawDetailedToyMouse(x, y)
            PropKind.CLOTHES -> drawDetailedChairClothes(x, y)
            PropKind.BOOKS -> drawDetailedBooks(x, y)
            PropKind.MUG -> drawDetailedMug(x, y, prop.interactionKey == "mug_wes", time)
            PropKind.ALBUM_TABLE -> if (engine.albumVisible) drawDetailedAlbum(x, y, engine.albumPropAngle, time)
            PropKind.SWITCH -> drawDetailedSwitch(x, y, time)
            PropKind.UMBRELLA -> drawDetailedUmbrella(x, y)
            PropKind.CHAT_BUBBLE -> drawDetailedChatBubble(x, y, time)
            PropKind.CUSHION -> drawDetailedCushion(x, y)
            PropKind.RIBBON -> drawDetailedRibbon(x, y, time)
            PropKind.LANTERN -> drawDetailedLantern(x, y, time)
        }
    }
}

private fun DrawScope.drawPushables(engine: GameEngine) {
    for (box in engine.pushables) {
        val left = box.x - box.def.width / 2f
        val top = box.y - box.def.height / 2f
        drawDetailedPushable(left, top, box.def.width, box.def.height, box.def.kind == PushableKind.STOOL)
    }
}

private fun DrawScope.drawPortal(engine: GameEngine) {
    if (!engine.portalActive) return
    val p = engine.layout.portal
    drawDetailedPortal(p.x, p.y, engine.portalRevealAlpha, engine.elapsedTime)
}

private fun DrawScope.drawCollectibles(engine: GameEngine) {
    val time = engine.elapsedTime
    for (photo in engine.photos) {
        if (photo.collected) continue
        drawDetailedPolaroid(
            x = photo.def.x,
            y = photo.currentY,
            isSecret = photo.def.isSecret,
            isFinal = photo.def.memoryId == "mem-ultimo-1",
            time = time
        )
    }

    for (frag in engine.fragments) {
        if (frag.collected) continue
        drawDetailedFragment(frag.def.x, frag.currentY, frag.def.index, time)
    }
}

private fun DrawScope.drawKitten(
    engine: GameEngine,
    emotePaint: Paint,
    emoteStrokePaint: Paint
) {
    val x = engine.kittenX
    val y = engine.kittenY

    // Soft warm glow behind the kitten in twilight/rainy worlds
    if (engine.zoneId == ZoneId.DIFICILES || engine.zoneId == ZoneId.FOTOGRAFIAS || engine.zoneId == ZoneId.ULTIMO) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0x32FFF0C2), Color.Transparent),
                center = Offset(x, y - 8f),
                radius = 44f
            ),
            radius = 44f,
            center = Offset(x, y - 8f)
        )
    }

    // Soft elliptical ground shadow
    if (engine.kittenGrounded || engine.homecomingMode) {
        drawOval(Color(0x40261829), Offset(x - 21f, y + 8f), Size(42f, 9f))
    }

    // Hand-illustrated animated calico kitten!
    drawStorybookKitten(
        cx = x,
        bottomY = y + 13f,
        frameKey = engine.kittenFrameKey,
        facingRight = engine.kittenFacingRight,
        squashX = engine.squashX,
        squashY = engine.squashY,
        time = engine.elapsedTime
    )

    if (engine.emoteAlpha > 0.02f && engine.emoteText.isNotEmpty()) {
        val alphaInt = (engine.emoteAlpha * 255f).toInt().coerceIn(0, 255)
        emoteStrokePaint.alpha = alphaInt
        emotePaint.alpha = alphaInt
        drawContext.canvas.nativeCanvas.drawText(engine.emoteText, x, y + engine.emoteOffsetY - 12f, emoteStrokePaint)
        drawContext.canvas.nativeCanvas.drawText(engine.emoteText, x, y + engine.emoteOffsetY - 12f, emotePaint)
    }
}

private fun DrawScope.drawParticles(engine: GameEngine) {
    for (p in engine.ambientParticles) {
        if (p.kind == ParticleKind.RAIN) {
            drawLine(
                color = Color(p.colorArgb).copy(alpha = 0.65f),
                start = Offset(p.x, p.y),
                end = Offset(p.x - 4.5f, p.y + 15f),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
        } else {
            drawCircle(Color(p.colorArgb).copy(alpha = 0.78f), radius = p.size * 0.75f, center = Offset(p.x, p.y))
        }
    }

    for (p in engine.particles) {
        val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
        when (p.kind) {
            ParticleKind.FLYING_PHOTO -> {
                drawRoundRect(Color(0xFFFFF6E8).copy(alpha = alpha), Offset(p.x - 9f, p.y - 11f), Size(18f, 22f), CornerRadius(3f, 3f))
                drawRoundRect(Color(0xFF9F8FD6).copy(alpha = alpha), Offset(p.x - 6.5f, p.y - 8.5f), Size(13f, 11f), CornerRadius(2f, 2f))
                drawRoundRect(WorldInk.copy(alpha = alpha), Offset(p.x - 9f, p.y - 11f), Size(18f, 22f), CornerRadius(3f, 3f), style = Stroke(1.5f))
            }
            else -> {
                val col = Color(p.colorArgb).copy(alpha = alpha)
                if (p.size >= 5f) {
                    drawStorybookHeart(p.x, p.y, p.size * 0.9f, col)
                } else {
                    drawPixelSparkle(p.x, p.y, (p.size * 1.15f).coerceAtLeast(3.5f), col)
                }
            }
        }
    }
}

private fun DrawScope.drawHomecomingScene(
    engine: GameEngine,
    canvasW: Float,
    canvasH: Float,
    scale: Float,
    emotePaint: Paint,
    emoteStrokePaint: Paint
) {
    val floorY = canvasH * 0.72f
    val centerX = canvasW * 0.5f

    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF473664), Color(0xFF8C6382), Color(0xFFE6AC98)),
            startY = 0f,
            endY = floorY
        ),
        topLeft = Offset.Zero,
        size = Size(canvasW, floorY)
    )
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0x68FFEAB0), Color.Transparent),
            center = Offset(centerX, floorY - 60f * scale),
            radius = 190f * scale
        ),
        radius = 190f * scale,
        center = Offset(centerX, floorY - 60f * scale)
    )

    val homeTheme = GameContent.zoneThemes[ZoneId.CASA]!!
    drawFloor(ZoneId.CASA, homeTheme, canvasW, floorY, canvasH, engine.elapsedTime)

    drawDetailedAlbum(centerX, floorY - 6f * scale, 0f, engine.elapsedTime)

    for (p in engine.homecomingPhotos) {
        if (p.life <= 0f) continue
        val t = (1f - p.life / p.maxLife).coerceIn(0f, 1f)
        val px = centerX + p.x * scale * (1f - t)
        val py = floorY + p.y * scale * (1f - t)
        val s = (1f - t * 0.75f) * scale
        drawRoundRect(Color(0xFFFFF6E8).copy(alpha = 1f - t), Offset(px - 10f * s, py - 12f * s), Size(20f * s, 24f * s), CornerRadius(3f, 3f))
        drawRoundRect(WorldInk.copy(alpha = 1f - t), Offset(px - 10f * s, py - 12f * s), Size(20f * s, 24f * s), CornerRadius(3f, 3f), style = Stroke(1.6f))
    }

    engine.kittenX = (centerX / scale) + 56f
    engine.kittenY = (floorY / scale) - 14f
    withTransform({ scale(scale, scale, Offset.Zero) }) {
        drawKitten(engine, emotePaint, emoteStrokePaint)
    }
}

private fun DrawScope.drawPostEffects(engine: GameEngine, shaderPreset: ShaderPreset) {
    when (shaderPreset) {
        ShaderPreset.RETRO -> {
            var y = 0f
            while (y < size.height) {
                drawRect(Color.Black.copy(alpha = 0.06f), Offset(0f, y), Size(size.width, 2f))
                y += 6f
            }
        }
        ShaderPreset.BIT_16 -> {
            // Soft dreamy storybook radial warm-twilight edge vignette
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0x28231538)),
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = size.maxDimension * 0.72f
                ),
                topLeft = Offset.Zero,
                size = size
            )
        }
        ShaderPreset.OFF -> Unit
    }

    if (engine.flashAlpha > 0.01f) {
        drawRect(Color(0xFFFFF0D4).copy(alpha = engine.flashAlpha), Offset.Zero, size)
    }

    if (engine.fadeAlpha > 0.01f) {
        val fadeCol = if (engine.fadeColorDark) Color(0xFF261B38) else Color(0xFFFFF3DF)
        drawRect(fadeCol.copy(alpha = engine.fadeAlpha), Offset.Zero, size)
    }
}
