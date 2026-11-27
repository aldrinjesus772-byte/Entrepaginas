package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.WashiTapeBlue
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodInk

private val CatOutline = Color(0xFF4D343A)
private val CatCream = Color(0xFFFFF7EE)
private val CatTaupe = Color(0xFF8A6A66)
private val CatGinger = Color(0xFFD69A72)
private val CatBlush = Color(0xFFF5A7B8)
private val CatEarPink = Color(0xFFF2B6C1)

/**
 * Illustrated kawaii calico kitten peeking over the top edge of a parchment scroll,
 * gripping the edge with both tiny paws (inspired by the Pausa & Nivel Completado reference panels).
 */
@Composable
fun PeekingCatHeader(
    modifier: Modifier = Modifier,
    showStars: Boolean = true
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val stroke = (w * 0.022f).coerceIn(2f, 4.5f)

        if (showStars) {
            drawHandStar(Offset(w * 0.16f, h * 0.54f), w * 0.07f, stroke * 0.8f)
            drawHandStar(Offset(w * 0.84f, h * 0.52f), w * 0.06f, stroke * 0.8f)
            drawSparkleDot(Offset(w * 0.27f, h * 0.30f), w * 0.028f)
            drawSparkleDot(Offset(w * 0.74f, h * 0.28f), w * 0.024f)
        }

        val headRx = w * 0.25f
        val headRy = h * 0.36f
        val headCy = h * 0.58f

        // Left ear
        val leftEar = Path().apply {
            moveTo(cx - headRx * 0.82f, headCy - headRy * 0.40f)
            lineTo(cx - headRx * 0.68f, headCy - headRy * 1.48f)
            lineTo(cx - headRx * 0.16f, headCy - headRy * 0.86f)
            close()
        }
        drawPath(leftEar, CatTaupe)
        drawPath(leftEar, CatOutline, style = Stroke(stroke, join = StrokeJoin.Round))
        val leftEarIn = Path().apply {
            moveTo(cx - headRx * 0.68f, headCy - headRy * 0.58f)
            lineTo(cx - headRx * 0.60f, headCy - headRy * 1.18f)
            lineTo(cx - headRx * 0.30f, headCy - headRy * 0.78f)
            close()
        }
        drawPath(leftEarIn, CatEarPink)

        // Right ear
        val rightEar = Path().apply {
            moveTo(cx + headRx * 0.82f, headCy - headRy * 0.40f)
            lineTo(cx + headRx * 0.68f, headCy - headRy * 1.48f)
            lineTo(cx + headRx * 0.16f, headCy - headRy * 0.86f)
            close()
        }
        drawPath(rightEar, CatGinger)
        drawPath(rightEar, CatOutline, style = Stroke(stroke, join = StrokeJoin.Round))
        val rightEarIn = Path().apply {
            moveTo(cx + headRx * 0.68f, headCy - headRy * 0.58f)
            lineTo(cx + headRx * 0.60f, headCy - headRy * 1.18f)
            lineTo(cx + headRx * 0.30f, headCy - headRy * 0.78f)
            close()
        }
        drawPath(rightEarIn, CatEarPink)

        // Plump head oval
        drawOval(
            color = CatCream,
            topLeft = Offset(cx - headRx, headCy - headRy),
            size = Size(headRx * 2f, headRy * 2f)
        )
        // Calico forehead patches (taupe left + ginger right)
        drawOval(
            color = CatTaupe,
            topLeft = Offset(cx - headRx * 0.94f, headCy - headRy * 0.96f),
            size = Size(headRx * 1.12f, headRy * 0.92f)
        )
        drawOval(
            color = CatGinger,
            topLeft = Offset(cx + headRx * 0.04f, headCy - headRy * 0.92f),
            size = Size(headRx * 0.88f, headRy * 0.84f)
        )
        // Soft cream muzzle mask overlapping lower face
        drawOval(
            color = CatCream,
            topLeft = Offset(cx - headRx * 0.92f, headCy - headRy * 0.12f),
            size = Size(headRx * 1.84f, headRy * 1.12f)
        )
        // Crisp head outline
        drawOval(
            color = CatOutline,
            topLeft = Offset(cx - headRx, headCy - headRy),
            size = Size(headRx * 2f, headRy * 2f),
            style = Stroke(stroke)
        )

        // Bright round eyes with catchlights
        val eyeY = headCy + headRy * 0.08f
        val eyeOffX = headRx * 0.42f
        val eyeR = headRx * 0.12f
        drawCircle(CatOutline, radius = eyeR, center = Offset(cx - eyeOffX, eyeY))
        drawCircle(CatOutline, radius = eyeR, center = Offset(cx + eyeOffX, eyeY))
        drawCircle(Color.White, radius = eyeR * 0.40f, center = Offset(cx - eyeOffX - eyeR * 0.25f, eyeY - eyeR * 0.28f))
        drawCircle(Color.White, radius = eyeR * 0.40f, center = Offset(cx + eyeOffX - eyeR * 0.25f, eyeY - eyeR * 0.28f))

        // Rosy blush cheeks
        drawOval(
            color = CatBlush.copy(alpha = 0.72f),
            topLeft = Offset(cx - headRx * 0.76f, eyeY + eyeR * 0.6f),
            size = Size(headRx * 0.30f, headRy * 0.20f)
        )
        drawOval(
            color = CatBlush.copy(alpha = 0.72f),
            topLeft = Offset(cx + headRx * 0.46f, eyeY + eyeR * 0.6f),
            size = Size(headRx * 0.30f, headRy * 0.20f)
        )

        // Cute pink nose & tiny "w" smile
        val noseY = eyeY + headRy * 0.18f
        drawCircle(CatBlush, radius = eyeR * 0.52f, center = Offset(cx, noseY))
        val mouth = Path().apply {
            moveTo(cx - headRx * 0.14f, noseY + headRy * 0.14f)
            quadraticTo(cx - headRx * 0.06f, noseY + headRy * 0.28f, cx, noseY + headRy * 0.14f)
            quadraticTo(cx + headRx * 0.06f, noseY + headRy * 0.28f, cx + headRx * 0.14f, noseY + headRy * 0.14f)
        }
        drawPath(mouth, CatOutline, style = Stroke(stroke * 0.75f, cap = StrokeCap.Round))

        // Two little paws gripping the parchment edge
        val pawW = headRx * 0.46f
        val pawH = headRy * 0.40f
        val pawY = h * 0.74f
        drawRoundRect(
            color = CatCream,
            topLeft = Offset(cx - headRx * 1.10f, pawY),
            size = Size(pawW, pawH),
            cornerRadius = CornerRadius(pawH * 0.5f, pawH * 0.5f)
        )
        drawRoundRect(
            color = CatOutline,
            topLeft = Offset(cx - headRx * 1.10f, pawY),
            size = Size(pawW, pawH),
            cornerRadius = CornerRadius(pawH * 0.5f, pawH * 0.5f),
            style = Stroke(stroke)
        )
        drawRoundRect(
            color = CatCream,
            topLeft = Offset(cx + headRx * 0.64f, pawY),
            size = Size(pawW, pawH),
            cornerRadius = CornerRadius(pawH * 0.5f, pawH * 0.5f)
        )
        drawRoundRect(
            color = CatOutline,
            topLeft = Offset(cx + headRx * 0.64f, pawY),
            size = Size(pawW, pawH),
            cornerRadius = CornerRadius(pawH * 0.5f, pawH * 0.5f),
            style = Stroke(stroke)
        )
    }
}

/**
 * Cute lounging calico kitten accent for bottom-right corners of Album & Controls sheets.
 */
@Composable
fun CornerCatLounging(modifier: Modifier = Modifier) {
    PeekingCatHeader(modifier = modifier, showStars = false)
}

/**
 * Cozy pink knitted yarn ball tucked at the corner of the Pause scroll.
 */
@Composable
fun YarnBallAccent(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val r = size.minDimension * 0.42f
        val c = Offset(size.width * 0.52f, size.height * 0.52f)
        val stroke = (size.minDimension * 0.06f).coerceIn(1.8f, 3.5f)
        // Trailing yarn curl
        val trail = Path().apply {
            moveTo(c.x - r * 0.8f, c.y + r * 0.65f)
            quadraticTo(c.x - r * 1.35f, c.y + r * 0.95f, c.x - r * 1.55f, c.y + r * 0.45f)
        }
        drawPath(trail, CatOutline, style = Stroke(stroke * 1.4f, cap = StrokeCap.Round))
        drawPath(trail, AmberPrimary, style = Stroke(stroke * 0.8f, cap = StrokeCap.Round))
        // Yarn sphere
        drawCircle(AmberPrimary, radius = r, center = c)
        drawCircle(Color(0x55FFFFFF), radius = r * 0.42f, center = Offset(c.x - r * 0.26f, c.y - r * 0.28f))
        // Knit thread arcs
        drawArc(
            color = CatOutline.copy(alpha = 0.55f),
            startAngle = -40f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(c.x - r * 0.72f, c.y - r * 0.72f),
            size = Size(r * 1.44f, r * 1.44f),
            style = Stroke(stroke * 0.75f, cap = StrokeCap.Round)
        )
        drawArc(
            color = CatOutline.copy(alpha = 0.55f),
            startAngle = 110f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(c.x - r * 0.55f, c.y - r * 0.45f),
            size = Size(r * 1.1f, r * 0.9f),
            style = Stroke(stroke * 0.75f, cap = StrokeCap.Round)
        )
        drawCircle(CatOutline, radius = r, center = c, style = Stroke(stroke))
    }
}

/**
 * Illustrated rounded paw-print icon matching the reference titles, buttons, and counters.
 */
@Composable
fun PawPrintIcon(
    modifier: Modifier = Modifier,
    color: Color = WoodDark
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Main center pad
        drawOval(
            color = color,
            topLeft = Offset(w * 0.24f, h * 0.46f),
            size = Size(w * 0.52f, h * 0.44f)
        )
        // Four cute toe beans
        drawCircle(color, radius = w * 0.12f, center = Offset(w * 0.18f, h * 0.42f))
        drawCircle(color, radius = w * 0.13f, center = Offset(w * 0.38f, h * 0.24f))
        drawCircle(color, radius = w * 0.13f, center = Offset(w * 0.62f, h * 0.24f))
        drawCircle(color, radius = w * 0.12f, center = Offset(w * 0.82f, h * 0.42f))
    }
}

/**
 * Hand-drawn golden star icon with cocoa outline.
 */
@Composable
fun StorybookStarIcon(
    modifier: Modifier = Modifier,
    fillColor: Color = GoldGlow
) {
    Canvas(modifier = modifier) {
        drawHandStar(
            center = Offset(size.width / 2f, size.height / 2f),
            radius = size.minDimension * 0.45f,
            strokeWidth = (size.minDimension * 0.08f).coerceIn(1.5f, 3f),
            fill = fillColor
        )
    }
}

/**
 * Translucent pastel washi-tape strip placed diagonally over Polaroid corners.
 */
@Composable
fun WashiTapeStrip(
    modifier: Modifier = Modifier,
    angleDegrees: Float = -24f,
    color: Color = WashiTapeBlue
) {
    Canvas(modifier = modifier) {
        rotate(angleDegrees) {
            drawRoundRect(
                color = color,
                topLeft = Offset(0f, size.height * 0.18f),
                size = Size(size.width, size.height * 0.64f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = Color(0x45FFFFFF),
                topLeft = Offset(2f, size.height * 0.22f),
                size = Size(size.width - 4f, size.height * 0.18f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }
    }
}

private fun DrawScope.drawHandStar(
    center: Offset,
    radius: Float,
    strokeWidth: Float,
    fill: Color = GoldGlow
) {
    val path = Path()
    val inner = radius * 0.46f
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) radius else inner
        val angle = Math.toRadians(-90.0 + i * 36.0)
        val x = center.x + (r * kotlin.math.cos(angle)).toFloat()
        val y = center.y + (r * kotlin.math.sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, fill)
    drawPath(path, WoodInk, style = Stroke(strokeWidth, join = StrokeJoin.Round))
}

private fun DrawScope.drawSparkleDot(center: Offset, radius: Float) {
    drawRect(GoldSoft, Offset(center.x - radius * 0.28f, center.y - radius), Size(radius * 0.56f, radius * 2f))
    drawRect(GoldSoft, Offset(center.x - radius, center.y - radius * 0.28f), Size(radius * 2f, radius * 0.56f))
    drawCircle(Color.White, radius = radius * 0.34f, center = center)
}
