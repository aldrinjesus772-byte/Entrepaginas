package com.example.game.engine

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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Cozy hand-illustrated storybook calico kitten renderer inspired by the warm cocoa-ink,
 * creamy fur, peach-ginger & cinnamon patches, blush cheeks, and expressive poses of the
 * Entre Páginas asset sheet.
 */
object StorybookKittenRenderer {

    val Ink = Color(0xFF4D3232)
    val CreamFur = Color(0xFFFFF6E9)
    val CreamShade = Color(0xFFF3E2CE)
    val GingerPatch = Color(0xFFE79C69)
    val CinnamonPatch = Color(0xFFC97B4B)
    val EarPink = Color(0xFFF6B7C3)
    val BlushPink = Color(0xFFF59DAE)
    val EyeDark = Color(0xFF3A2324)
    val BoxTan = Color(0xFFD6A06E)
    val BoxDark = Color(0xFFB57C4E)
    val BoxInner = Color(0xFF7D5236)

    /**
     * Draws the animated calico kitten centered horizontally at [cx] with paws resting on [bottomY].
     */
    fun DrawScope.drawStorybookKitten(
        cx: Float,
        bottomY: Float,
        frameKey: String,
        facingRight: Boolean,
        squashX: Float,
        squashY: Float,
        time: Float
    ) {
        withTransform({
            translate(cx, bottomY)
            scale(
                scaleX = (if (facingRight) 1f else -1f) * squashX,
                scaleY = squashY,
                pivot = Offset.Zero
            )
        }) {
            when (frameKey) {
                "box" -> drawKittenInBox(time)
                "sleep_0", "sleep_1" -> drawSleepingKitten(frameKey == "sleep_1", time)
                "sit", "clean" -> drawSittingKitten(isCleaning = frameKey == "clean", time = time)
                "jump" -> drawJumpingKitten(isFalling = false, time = time)
                "fall" -> drawJumpingKitten(isFalling = true, time = time)
                "run_0", "run_1" -> drawRunningKitten(phase = if (frameKey == "run_0") 0f else 1f, fast = true, time = time)
                "walk_0", "walk_1", "walk_2" -> {
                    val phase = when (frameKey) {
                        "walk_0" -> 0f
                        "walk_1" -> 0.5f
                        else -> 1f
                    }
                    drawRunningKitten(phase = phase, fast = false, time = time)
                }
                "sniff" -> drawSniffingKitten(time)
                "startled" -> drawStartledKitten(time)
                else -> drawIdleKitten(
                    breathe = frameKey == "idle_1",
                    blink = frameKey == "blink",
                    earTwitch = frameKey == "ear_twitch",
                    meow = frameKey == "meow",
                    time = time
                )
            }
        }
    }

    /**
     * Draws a crisp, adorable calico kitten face inside a circular medallion or dialogue portrait.
     */
    fun DrawScope.drawKittenAvatarHead(
        center: Offset,
        radius: Float,
        blinking: Boolean = false,
        happy: Boolean = false
    ) {
        val stroke = (radius * 0.11f).coerceIn(1.6f, 3.6f)
        val rx = radius * 0.86f
        val ry = radius * 0.74f
        val headY = center.y + radius * 0.10f

        // Left ear (ginger outer, pink inner)
        val leftEar = Path().apply {
            moveTo(center.x - rx * 0.78f, headY - ry * 0.30f)
            quadraticTo(center.x - rx * 0.82f, headY - ry * 1.38f, center.x - rx * 0.55f, headY - ry * 1.34f)
            lineTo(center.x - rx * 0.14f, headY - ry * 0.82f)
            close()
        }
        drawPath(leftEar, GingerPatch)
        drawPath(leftEar, Ink, style = Stroke(stroke, join = StrokeJoin.Round))
        val leftEarIn = Path().apply {
            moveTo(center.x - rx * 0.64f, headY - ry * 0.50f)
            lineTo(center.x - rx * 0.56f, headY - ry * 1.06f)
            lineTo(center.x - rx * 0.28f, headY - ry * 0.72f)
            close()
        }
        drawPath(leftEarIn, EarPink)

        // Right ear (cinnamon outer, pink inner)
        val rightEar = Path().apply {
            moveTo(center.x + rx * 0.78f, headY - ry * 0.30f)
            quadraticTo(center.x + rx * 0.82f, headY - ry * 1.38f, center.x + rx * 0.55f, headY - ry * 1.34f)
            lineTo(center.x + rx * 0.14f, headY - ry * 0.82f)
            close()
        }
        drawPath(rightEar, CinnamonPatch)
        drawPath(rightEar, Ink, style = Stroke(stroke, join = StrokeJoin.Round))
        val rightEarIn = Path().apply {
            moveTo(center.x + rx * 0.64f, headY - ry * 0.50f)
            lineTo(center.x + rx * 0.56f, headY - ry * 1.06f)
            lineTo(center.x + rx * 0.28f, headY - ry * 0.72f)
            close()
        }
        drawPath(rightEarIn, EarPink)

        // Head base cream oval
        drawOval(
            color = CreamFur,
            topLeft = Offset(center.x - rx, headY - ry),
            size = Size(rx * 2f, ry * 2f)
        )
        // Soft calico forehead patches
        drawOval(
            color = GingerPatch,
            topLeft = Offset(center.x - rx * 0.92f, headY - ry * 0.96f),
            size = Size(rx * 0.98f, ry * 0.92f)
        )
        drawOval(
            color = CinnamonPatch,
            topLeft = Offset(center.x + rx * 0.08f, headY - ry * 0.92f),
            size = Size(rx * 0.84f, ry * 0.80f)
        )
        // Cream lower muzzle & center forehead blaze
        drawOval(
            color = CreamFur,
            topLeft = Offset(center.x - rx * 0.94f, headY - ry * 0.20f),
            size = Size(rx * 1.88f, ry * 1.20f)
        )
        drawOval(
            color = CreamFur,
            topLeft = Offset(center.x - rx * 0.22f, headY - ry * 0.56f),
            size = Size(rx * 0.44f, ry * 0.58f)
        )
        // Soft chin shadow
        drawArc(
            color = CreamShade,
            startAngle = 18f,
            sweepAngle = 144f,
            useCenter = false,
            topLeft = Offset(center.x - rx * 0.88f, headY - ry * 0.86f),
            size = Size(rx * 1.76f, ry * 1.76f),
            style = Stroke(stroke * 1.1f, cap = StrokeCap.Round)
        )
        // Crisp head outline
        drawOval(
            color = Ink,
            topLeft = Offset(center.x - rx, headY - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(stroke)
        )

        // Eyes
        val eyeY = headY + ry * 0.08f
        val eyeDx = rx * 0.42f
        val eyeR = rx * 0.145f
        if (blinking || happy) {
            val sweep = if (happy) -160f else 150f
            val start = if (happy) 170f else 15f
            listOf(center.x - eyeDx, center.x + eyeDx).forEach { ex ->
                drawArc(
                    color = EyeDark,
                    startAngle = start,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(ex - eyeR, eyeY - eyeR * 0.6f),
                    size = Size(eyeR * 2f, eyeR * 1.3f),
                    style = Stroke(stroke * 0.95f, cap = StrokeCap.Round)
                )
            }
        } else {
            listOf(center.x - eyeDx, center.x + eyeDx).forEach { ex ->
                drawCircle(EyeDark, radius = eyeR, center = Offset(ex, eyeY))
                drawCircle(Color.White, radius = eyeR * 0.40f, center = Offset(ex - eyeR * 0.28f, eyeY - eyeR * 0.28f))
                drawCircle(Color.White.copy(alpha = 0.7f), radius = eyeR * 0.18f, center = Offset(ex + eyeR * 0.28f, eyeY + eyeR * 0.26f))
            }
        }

        // Rosy blush cheeks
        drawOval(
            color = BlushPink.copy(alpha = 0.68f),
            topLeft = Offset(center.x - rx * 0.76f, eyeY + eyeR * 0.75f),
            size = Size(rx * 0.30f, ry * 0.20f)
        )
        drawOval(
            color = BlushPink.copy(alpha = 0.68f),
            topLeft = Offset(center.x + rx * 0.46f, eyeY + eyeR * 0.75f),
            size = Size(rx * 0.30f, ry * 0.20f)
        )

        // Tiny pink nose + cute "w" smile
        val noseY = eyeY + ry * 0.20f
        drawOval(
            color = BlushPink,
            topLeft = Offset(center.x - eyeR * 0.50f, noseY - eyeR * 0.35f),
            size = Size(eyeR, eyeR * 0.70f)
        )
        val smile = Path().apply {
            moveTo(center.x - rx * 0.15f, noseY + ry * 0.14f)
            quadraticTo(center.x - rx * 0.06f, noseY + ry * 0.28f, center.x, noseY + ry * 0.14f)
            quadraticTo(center.x + rx * 0.06f, noseY + ry * 0.28f, center.x + rx * 0.15f, noseY + ry * 0.14f)
        }
        drawPath(smile, Ink, style = Stroke(stroke * 0.75f, cap = StrokeCap.Round))
    }

    // ────────────────────────── ANIMATED POSES ──────────────────────────

    private fun DrawScope.drawIdleKitten(
        breathe: Boolean,
        blink: Boolean,
        earTwitch: Boolean,
        meow: Boolean,
        time: Float
    ) {
        val bob = if (breathe) 1.3f else 0f
        val tailWave = sin(time * 2.8f).toFloat() * 3.5f

        // Graceful curving calico tail
        drawCurvedTail(
            start = Offset(-15f, -15f + bob),
            ctrl1 = Offset(-28f, -18f + tailWave * 0.5f),
            ctrl2 = Offset(-31f, -34f + tailWave),
            end = Offset(-22f, -39f + tailWave)
        )

        // Back legs (far side)
        drawPaw(Offset(-11f, -8f), 5.5f, 9f, CreamShade)
        drawPaw(Offset(7f, -8f), 5.5f, 9f, CreamShade)

        // Plump cream body with calico back saddle
        drawFluffyTorso(
            cx = -2f,
            cy = -16.5f + bob,
            rx = 16.5f,
            ry = 11.2f,
            tiltDeg = -3f
        )

        // Front legs (near side)
        drawPaw(Offset(-14f, -7f), 6f, 9.5f, CreamFur)
        drawPaw(Offset(10f, -7f), 6f, 9.5f, CreamFur)

        // Head
        drawSideHead(
            cx = 13.5f,
            cy = -28f + bob,
            rx = 14.5f,
            ry = 12.2f,
            blink = blink,
            meow = meow,
            earTwitch = earTwitch
        )
    }

    private fun DrawScope.drawRunningKitten(phase: Float, fast: Boolean, time: Float) {
        val stride = sin((phase * PI).toFloat())
        val lift = if (fast) 4.2f else 2.4f
        val bodyY = -17.5f - stride * lift
        val tilt = if (fast) -11f + phase * 12f else -5f + phase * 6f
        val tailSway = sin(time * 8f).toFloat() * 3f

        // Streaming tail behind
        drawCurvedTail(
            start = Offset(-16f, bodyY + 1f),
            ctrl1 = Offset(-28f, bodyY - 4f + tailSway),
            ctrl2 = Offset(-34f, bodyY - 14f - tailSway),
            end = Offset(-29f, bodyY - 21f + tailSway)
        )

        val legSwing = (phase - 0.5f) * (if (fast) 22f else 14f)
        // Far legs
        drawAngledLeg(Offset(-10f, bodyY + 6f), -legSwing * 0.85f, 11f, CreamShade)
        drawAngledLeg(Offset(8f, bodyY + 6f), legSwing * 0.85f, 11f, CreamShade)

        // Stretched aerodynamic torso
        drawFluffyTorso(
            cx = -1f,
            cy = bodyY,
            rx = if (fast) 18.5f else 17f,
            ry = if (fast) 10.2f else 10.8f,
            tiltDeg = tilt
        )

        // Near legs
        drawAngledLeg(Offset(-13f, bodyY + 6f), legSwing, 11.5f, CreamFur)
        drawAngledLeg(Offset(11f, bodyY + 6f), -legSwing, 11.5f, CreamFur)

        // Forward-leaning head
        drawSideHead(
            cx = 15.5f,
            cy = bodyY - 10.5f,
            rx = 14.2f,
            ry = 11.8f,
            blink = false,
            meow = false,
            earTwitch = false,
            happyEyes = fast && phase > 0.6f
        )
    }

    private fun DrawScope.drawJumpingKitten(isFalling: Boolean, time: Float) {
        val tilt = if (isFalling) 14f else -20f
        val bodyY = if (isFalling) -20f else -22f
        val sway = sin(time * 9f).toFloat() * 2.5f

        drawCurvedTail(
            start = Offset(-16f, bodyY + (if (isFalling) -3f else 5f)),
            ctrl1 = Offset(-28f, bodyY + (if (isFalling) -14f else 8f) + sway),
            ctrl2 = Offset(-35f, bodyY + (if (isFalling) -22f else 2f)),
            end = Offset(-32f, bodyY + (if (isFalling) -26f else -5f))
        )

        // Outstretched paws
        if (isFalling) {
            drawAngledLeg(Offset(-12f, bodyY + 6f), -16f, 12f, CreamShade)
            drawAngledLeg(Offset(10f, bodyY + 6f), 14f, 12f, CreamShade)
        } else {
            drawAngledLeg(Offset(-14f, bodyY + 7f), -26f, 13f, CreamShade)
            drawAngledLeg(Offset(12f, bodyY + 3f), 24f, 12f, CreamShade)
        }

        drawFluffyTorso(
            cx = -1f,
            cy = bodyY,
            rx = 18.5f,
            ry = 10.2f,
            tiltDeg = tilt
        )

        if (isFalling) {
            drawAngledLeg(Offset(-14f, bodyY + 7f), -10f, 12.5f, CreamFur)
            drawAngledLeg(Offset(12f, bodyY + 7f), 10f, 12.5f, CreamFur)
        } else {
            drawAngledLeg(Offset(-16f, bodyY + 8f), -22f, 13f, CreamFur)
            drawAngledLeg(Offset(14f, bodyY + 4f), 28f, 12f, CreamFur)
        }

        drawSideHead(
            cx = if (isFalling) 14f else 16f,
            cy = bodyY - (if (isFalling) 8f else 12f),
            rx = 14.2f,
            ry = 11.8f,
            blink = false,
            meow = false,
            earTwitch = false
        )
    }

    private fun DrawScope.drawSittingKitten(isCleaning: Boolean, time: Float) {
        val tailTip = sin(time * 2.2f).toFloat() * 3f
        // Curled resting tail beside paws
        drawCurvedTail(
            start = Offset(-12f, -7f),
            ctrl1 = Offset(-24f, -4f),
            ctrl2 = Offset(-26f, -18f + tailTip),
            end = Offset(-18f, -22f + tailTip)
        )

        // Plump pear-shaped sitting body
        val bodyPath = Path().apply {
            moveTo(-14f, -4f)
            quadraticTo(-17f, -24f, 0f, -27f)
            quadraticTo(14f, -24f, 13f, -4f)
            quadraticTo(0f, 1f, -14f, -4f)
            close()
        }
        drawPath(bodyPath, CreamFur)
        // Calico shoulder/hip patches
        drawOval(GingerPatch, Offset(-13.5f, -22f), Size(14f, 12f))
        drawOval(CinnamonPatch, Offset(-11f, -13f), Size(10f, 8f))
        // Cream chest fluff
        drawOval(CreamFur, Offset(-2f, -23f), Size(14f, 19f))
        drawPath(bodyPath, Ink, style = Stroke(2.2f, join = StrokeJoin.Round))

        // Cute front paws tucked neatly
        drawPaw(Offset(1f, -5.5f), 6.5f, 7f, CreamFur)
        if (isCleaning) {
            // Raised paw grooming cheek!
            val lick = sin(time * 6f).toFloat() * 2f
            drawOval(CreamFur, Offset(8f, -26f + lick), Size(8f, 7f))
            drawOval(Ink, Offset(8f, -26f + lick), Size(8f, 7f), style = Stroke(2f))
        } else {
            drawPaw(Offset(8.5f, -5.5f), 6.5f, 7f, CreamFur)
        }

        drawSideHead(
            cx = 3f,
            cy = -33f,
            rx = 14.5f,
            ry = 12.2f,
            blink = isCleaning,
            meow = false,
            earTwitch = false,
            happyEyes = isCleaning
        )
    }

    private fun DrawScope.drawSleepingKitten(breatheUp: Boolean, time: Float) {
        val puff = if (breatheUp) 1.5f else 0f
        // Curled loaf body
        drawOval(CreamFur, Offset(-20f, -21f - puff), Size(40f, 21f + puff))
        drawOval(GingerPatch, Offset(-17f, -20f - puff), Size(18f, 13f))
        drawOval(CinnamonPatch, Offset(-6f, -19f - puff), Size(12f, 9f))
        // Tail tucked warmly around front
        drawOval(CreamShade, Offset(-18f, -9f), Size(20f, 8f))
        drawOval(Ink, Offset(-20f, -21f - puff), Size(40f, 21f + puff), style = Stroke(2.2f))

        // Rested sleepy head
        drawSideHead(
            cx = 10f,
            cy = -14.5f - puff * 0.5f,
            rx = 13f,
            ry = 10.5f,
            blink = true,
            meow = false,
            earTwitch = false
        )

        // Floating Zz
        val zFloat = sin(time * 2.2f).toFloat() * 3f
        val zAlpha = 0.65f + 0.35f * sin(time * 2.2f).toFloat()
        drawLine(Color(0xFFFFF4D6).copy(alpha = zAlpha), Offset(18f, -31f + zFloat), Offset(24f, -31f + zFloat), 1.8f)
        drawLine(Color(0xFFFFF4D6).copy(alpha = zAlpha), Offset(24f, -31f + zFloat), Offset(18f, -26f + zFloat), 1.8f)
        drawLine(Color(0xFFFFF4D6).copy(alpha = zAlpha), Offset(18f, -26f + zFloat), Offset(24f, -26f + zFloat), 1.8f)
    }

    private fun DrawScope.drawSniffingKitten(time: Float) {
        val wag = sin(time * 5.5f).toFloat() * 4f
        drawCurvedTail(
            start = Offset(-16f, -18f),
            ctrl1 = Offset(-26f, -24f),
            ctrl2 = Offset(-29f, -36f + wag),
            end = Offset(-22f, -41f + wag)
        )
        drawPaw(Offset(-12f, -7f), 6f, 9f, CreamShade)
        drawPaw(Offset(8f, -6f), 6f, 8f, CreamShade)
        drawFluffyTorso(cx = -2f, cy = -14.5f, rx = 17.5f, ry = 10.2f, tiltDeg = 10f)
        drawPaw(Offset(-14f, -6.5f), 6f, 9f, CreamFur)
        drawPaw(Offset(11f, -5.5f), 6f, 8f, CreamFur)
        drawSideHead(cx = 17f, cy = -18.5f, rx = 14f, ry = 11.5f, blink = false, meow = false, earTwitch = true)
    }

    private fun DrawScope.drawStartledKitten(time: Float) {
        val jiggle = sin(time * 18f).toFloat() * 1.2f
        // Puffed upright tail
        drawCurvedTail(
            start = Offset(-14f, -20f),
            ctrl1 = Offset(-22f, -30f),
            ctrl2 = Offset(-20f, -45f),
            end = Offset(-12f, -49f + jiggle)
        )
        drawAngledLeg(Offset(-13f, -12f), -10f, 13f, CreamFur)
        drawAngledLeg(Offset(10f, -12f), 10f, 13f, CreamFur)
        drawFluffyTorso(cx = -1f, cy = -21f + jiggle, rx = 16.5f, ry = 12f, tiltDeg = -8f)
        drawSideHead(cx = 13f, cy = -33f + jiggle, rx = 14.5f, ry = 12.2f, blink = false, meow = true, earTwitch = true)
    }

    private fun DrawScope.drawKittenInBox(time: Float) {
        val peek = sin(time * 2.5f).toFloat() * 1.4f
        // Back flap & interior shadow of cardboard box
        drawRoundRect(BoxDark, Offset(-24f, -26f), Size(48f, 10f), CornerRadius(3f, 3f))
        drawRoundRect(Ink, Offset(-24f, -26f), Size(48f, 10f), CornerRadius(3f, 3f), style = Stroke(2.2f))
        drawRect(BoxInner, Offset(-20f, -22f), Size(40f, 14f))

        // Adorable kitten head peeking out!
        drawSideHead(
            cx = 0f,
            cy = -29f + peek,
            rx = 14.5f,
            ry = 12f,
            blink = false,
            meow = false,
            earTwitch = false,
            happyEyes = true
        )

        // Front cardboard box face
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(BoxTan, Color(0xFFC28B5B))),
            topLeft = Offset(-23f, -21f),
            size = Size(46f, 21f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRect(Color(0xFFEAC79B), Offset(-4f, -21f), Size(8f, 9f)) // tape strip
        drawRoundRect(Ink, Offset(-23f, -21f), Size(46f, 21f), CornerRadius(3f, 3f), style = Stroke(2.2f))

        // Tiny paws resting on the top rim of the box!
        drawOval(CreamFur, Offset(-13f, -24.5f), Size(9f, 6.5f))
        drawOval(Ink, Offset(-13f, -24.5f), Size(9f, 6.5f), style = Stroke(2f))
        drawOval(CreamFur, Offset(4f, -24.5f), Size(9f, 6.5f))
        drawOval(Ink, Offset(4f, -24.5f), Size(9f, 6.5f), style = Stroke(2f))
    }

    // ────────────────────────── SHARED ANATOMY HELPERS ──────────────────────────

    private fun DrawScope.drawFluffyTorso(cx: Float, cy: Float, rx: Float, ry: Float, tiltDeg: Float) {
        withTransform({ rotate(tiltDeg, Offset(cx, cy)) }) {
            // Soft cream body
            drawOval(CreamFur, Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f))
            // Warm ginger calico saddle patch along upper back
            drawOval(GingerPatch, Offset(cx - rx * 0.72f, cy - ry * 0.96f), Size(rx * 1.15f, ry * 1.15f))
            // Secondary cinnamon patch near hip
            drawOval(CinnamonPatch, Offset(cx - rx * 0.88f, cy - ry * 0.52f), Size(rx * 0.56f, ry * 0.82f))
            // Soft cream belly highlight overlapping lower half
            drawOval(CreamFur, Offset(cx - rx * 0.82f, cy - ry * 0.05f), Size(rx * 1.66f, ry * 0.98f))
            // Gentle belly under-shadow
            drawArc(
                color = CreamShade,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - rx * 0.86f, cy - ry * 0.76f),
                size = Size(rx * 1.72f, ry * 1.66f),
                style = Stroke(2.4f, cap = StrokeCap.Round)
            )
            // Warm cocoa outline
            drawOval(Ink, Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f), style = Stroke(2.2f))
        }
    }

    private fun DrawScope.drawCurvedTail(start: Offset, ctrl1: Offset, ctrl2: Offset, end: Offset) {
        val path = Path().apply {
            moveTo(start.x, start.y)
            cubicTo(ctrl1.x, ctrl1.y, ctrl2.x, ctrl2.y, end.x, end.y)
        }
        drawPath(path, Ink, style = Stroke(9.2f, cap = StrokeCap.Round))
        drawPath(path, CreamFur, style = Stroke(5.2f, cap = StrokeCap.Round))
        // Calico ginger tip on tail
        val tipPath = Path().apply {
            moveTo(ctrl2.x, ctrl2.y)
            lineTo(end.x, end.y)
        }
        drawPath(tipPath, GingerPatch, style = Stroke(5.0f, cap = StrokeCap.Round))
        drawCircle(CinnamonPatch, radius = 2.4f, center = end)
    }

    private fun DrawScope.drawPaw(topCenter: Offset, w: Float, h: Float, fill: Color) {
        drawRoundRect(
            color = fill,
            topLeft = Offset(topCenter.x - w / 2f, topCenter.y),
            size = Size(w, h),
            cornerRadius = CornerRadius(w * 0.5f, w * 0.5f)
        )
        drawRoundRect(
            color = Ink,
            topLeft = Offset(topCenter.x - w / 2f, topCenter.y),
            size = Size(w, h),
            cornerRadius = CornerRadius(w * 0.5f, w * 0.5f),
            style = Stroke(2f)
        )
    }

    private fun DrawScope.drawAngledLeg(hip: Offset, angleDeg: Float, length: Float, fill: Color) {
        withTransform({ rotate(angleDeg, hip) }) {
            drawPaw(hip, 6f, length, fill)
        }
    }

    private fun DrawScope.drawSideHead(
        cx: Float,
        cy: Float,
        rx: Float,
        ry: Float,
        blink: Boolean,
        meow: Boolean,
        earTwitch: Boolean,
        happyEyes: Boolean = false
    ) {
        val earShift = if (earTwitch) -2.4f else 0f

        // Back ear (ginger)
        val backEar = Path().apply {
            moveTo(cx - rx * 0.65f, cy - ry * 0.35f)
            lineTo(cx - rx * 0.52f + earShift, cy - ry * 1.48f)
            lineTo(cx - rx * 0.04f, cy - ry * 0.84f)
            close()
        }
        drawPath(backEar, GingerPatch)
        drawPath(backEar, Ink, style = Stroke(2.2f, join = StrokeJoin.Round))
        val backEarIn = Path().apply {
            moveTo(cx - rx * 0.52f, cy - ry * 0.52f)
            lineTo(cx - rx * 0.44f + earShift * 0.7f, cy - ry * 1.15f)
            lineTo(cx - rx * 0.18f, cy - ry * 0.78f)
            close()
        }
        drawPath(backEarIn, EarPink)

        // Front ear (cinnamon)
        val frontEar = Path().apply {
            moveTo(cx + rx * 0.14f, cy - ry * 0.84f)
            lineTo(cx + rx * 0.60f, cy - ry * 1.46f)
            lineTo(cx + rx * 0.76f, cy - ry * 0.36f)
            close()
        }
        drawPath(frontEar, CinnamonPatch)
        drawPath(frontEar, Ink, style = Stroke(2.2f, join = StrokeJoin.Round))
        val frontEarIn = Path().apply {
            moveTo(cx + rx * 0.28f, cy - ry * 0.78f)
            lineTo(cx + rx * 0.54f, cy - ry * 1.14f)
            lineTo(cx + rx * 0.62f, cy - ry * 0.52f)
            close()
        }
        drawPath(frontEarIn, EarPink)

        // Rounded fluffy head
        drawOval(CreamFur, Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f))
        // Calico forehead patches (matching sprite sheet!)
        drawOval(GingerPatch, Offset(cx - rx * 0.90f, cy - ry * 0.96f), Size(rx * 1.05f, ry * 0.96f))
        drawOval(CinnamonPatch, Offset(cx + rx * 0.04f, cy - ry * 0.94f), Size(rx * 0.80f, ry * 0.78f))
        // Cream muzzle & forehead blaze
        drawOval(CreamFur, Offset(cx - rx * 0.88f, cy - ry * 0.18f), Size(rx * 1.82f, ry * 1.16f))
        drawOval(CreamFur, Offset(cx - rx * 0.12f, cy - ry * 0.52f), Size(rx * 0.42f, ry * 0.54f))
        // Head outline
        drawOval(Ink, Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f), style = Stroke(2.2f))

        // Eyes (shifted slightly toward facing side)
        val eyeY = cy + ry * 0.06f
        val leftEyeX = cx - rx * 0.12f
        val rightEyeX = cx + rx * 0.54f
        val eyeR = 2.4f

        if (blink || happyEyes) {
            val sweep = if (happyEyes) -160f else 150f
            val start = if (happyEyes) 170f else 15f
            listOf(leftEyeX, rightEyeX).forEach { ex ->
                drawArc(
                    color = EyeDark,
                    startAngle = start,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(ex - eyeR, eyeY - eyeR * 0.55f),
                    size = Size(eyeR * 2f, eyeR * 1.3f),
                    style = Stroke(1.9f, cap = StrokeCap.Round)
                )
            }
        } else {
            listOf(leftEyeX, rightEyeX).forEach { ex ->
                drawCircle(EyeDark, radius = eyeR, center = Offset(ex, eyeY))
                drawCircle(Color.White, radius = eyeR * 0.42f, center = Offset(ex - 0.6f, eyeY - 0.7f))
            }
        }

        // Cute rosy blush cheeks
        drawOval(BlushPink.copy(alpha = 0.65f), Offset(leftEyeX - 5.2f, eyeY + 1.8f), Size(4.4f, 2.6f))
        drawOval(BlushPink.copy(alpha = 0.65f), Offset(rightEyeX + 0.8f, eyeY + 1.8f), Size(4.0f, 2.6f))

        // Tiny pink nose + expressive mouth
        val noseX = cx + rx * 0.24f
        val noseY = eyeY + 2.4f
        drawCircle(BlushPink, radius = 1.4f, center = Offset(noseX, noseY))
        if (meow) {
            drawOval(Color(0xFFE07988), Offset(noseX - 2.2f, noseY + 1.4f), Size(4.4f, 3.8f))
            drawOval(Ink, Offset(noseX - 2.2f, noseY + 1.4f), Size(4.4f, 3.8f), style = Stroke(1.4f))
        } else {
            val smile = Path().apply {
                moveTo(noseX - 2.6f, noseY + 1.8f)
                quadraticTo(noseX - 1.2f, noseY + 3.4f, noseX, noseY + 1.8f)
                quadraticTo(noseX + 1.2f, noseY + 3.4f, noseX + 2.6f, noseY + 1.8f)
            }
            drawPath(smile, Ink, style = Stroke(1.5f, cap = StrokeCap.Round))
        }

        // Cute golden ear-perked sparkle when alert/twitching
        if (earTwitch) {
            drawCircle(Color(0xFFFFE58F), radius = 2.2f, center = Offset(cx + rx * 0.92f, cy - ry * 1.15f))
        }
    }
}
