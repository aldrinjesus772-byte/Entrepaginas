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
 * Hand-illustrated cozy storybook furniture, apartment vignettes, interactive props,
 * floating Polaroids, lavender puzzle-piece fragments, and swirling violet portals
 * styled after the Entre Páginas watercolor & cocoa-ink game asset sheet.
 */
object PixelPropSprites {

    private val Ink = Color(0xFF4F3437)
    private val WoodDeep = Color(0xFF6B4337)
    private val WoodMid = Color(0xFF9C664C)
    private val WoodWarm = Color(0xFFC58963)
    private val WoodLight = Color(0xFFE7B98D)
    private val Cream = Color(0xFFFFF6E8)
    private val CreamShade = Color(0xFFEDD9C0)
    private val GoldBright = Color(0xFFFFE58F)
    private val GoldMid = Color(0xFFF2B65A)
    private val RosePink = Color(0xFFF29CAE)
    private val RoseDeep = Color(0xFFD97288)
    private val LavenderSoft = Color(0xFFB5A2E8)
    private val LavenderDeep = Color(0xFF6F5DA6)
    private val IndigoPlush = Color(0xFF6F68A6)
    private val IndigoDark = Color(0xFF4F497D)
    private val WashiBeige = Color(0xFFE5C496)

    /** Smooth 4-point storybook diamond star sparkle with soft glow. */
    fun DrawScope.drawPixelSparkle(
        cx: Float,
        cy: Float,
        radius: Float,
        color: Color = GoldBright
    ) {
        drawCircle(color.copy(alpha = color.alpha * 0.25f), radius = radius * 1.4f, center = Offset(cx, cy))
        val path = Path().apply {
            val inner = radius * 0.28f
            moveTo(cx, cy - radius)
            quadraticTo(cx + inner * 0.6f, cy - inner * 0.6f, cx + radius, cy)
            quadraticTo(cx + inner * 0.6f, cy + inner * 0.6f, cx, cy + radius)
            quadraticTo(cx - inner * 0.6f, cy + inner * 0.6f, cx - radius, cy)
            quadraticTo(cx - inner * 0.6f, cy - inner * 0.6f, cx, cy - radius)
            close()
        }
        drawPath(path, color)
        drawCircle(Color.White.copy(alpha = color.alpha * 0.9f), radius = radius * 0.26f, center = Offset(cx, cy))
    }

    /** Soft glowing pastel rose heart (used in Efectos y Decorativos & Polaroids). */
    fun DrawScope.drawStorybookHeart(
        cx: Float,
        cy: Float,
        radius: Float,
        color: Color = RosePink,
        outlined: Boolean = false
    ) {
        val path = Path().apply {
            moveTo(cx, cy + radius * 0.85f)
            cubicTo(
                cx - radius * 1.25f, cy + radius * 0.15f,
                cx - radius * 1.05f, cy - radius * 0.95f,
                cx, cy - radius * 0.25f
            )
            cubicTo(
                cx + radius * 1.05f, cy - radius * 0.95f,
                cx + radius * 1.25f, cy + radius * 0.15f,
                cx, cy + radius * 0.85f
            )
            close()
        }
        drawPath(path, color)
        if (outlined) {
            drawPath(path, Ink, style = Stroke(1.8f, join = StrokeJoin.Round))
        }
    }

    /** Soft 5-point puffy storybook golden star. */
    fun DrawScope.drawStorybookStar(
        cx: Float,
        cy: Float,
        radius: Float,
        alpha: Float = 1f
    ) {
        drawCircle(GoldBright.copy(alpha = 0.28f * alpha), radius = radius * 1.55f, center = Offset(cx, cy))
        val path = Path()
        val inner = radius * 0.48f
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) radius else inner
            val ang = (-90.0 + i * 36.0) * PI / 180.0
            val px = cx + (r * cos(ang)).toFloat()
            val py = cy + (r * sin(ang)).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        drawPath(
            path,
            Brush.radialGradient(
                listOf(Color(0xFFFFF8D1).copy(alpha = alpha), GoldMid.copy(alpha = alpha)),
                center = Offset(cx - radius * 0.2f, cy - radius * 0.2f),
                radius = radius * 1.2f
            )
        )
        drawPath(path, Ink.copy(alpha = alpha), style = Stroke(1.8f, join = StrokeJoin.Round))
    }

    /**
     * Cozy watercolor apartment vignettes for Zone 1 (La Casa):
     * framed memory gallery, wooden wall bookshelf with pastel books, hanging clock,
     * braided blue-gold floor rug, and warm wooden coffee table accent.
     */
    fun DrawScope.drawHomeBackdropVignettes(floorY: Float, time: Float) {
        // Framed memory portraits on the peach sunset wall
        drawGalleryWall(468f, 224f)
        // Cozy hanging wooden wall bookshelves (matching Escenarios #1)
        drawWallBookshelf(1045f, 194f)
        drawWallBookshelf(1045f, 256f)
        // Warm vintage pendulum wall clock
        drawStorybookClock(612f, 204f, time)
        // Round braided blue & gold rug on the living room floorboards (matching Escenarios #1!)
        drawBraidedRug(1045f, floorY + 2f, 124f, 18f)
        drawBraidedRug(1540f, floorY + 2f, 92f, 15f)
        // Second small wall portrait pair near hallway
        drawGalleryWall(1618f, 212f)
    }

    private fun DrawScope.drawBraidedRug(cx: Float, cy: Float, rx: Float, ry: Float) {
        drawOval(Color(0x3036221F), Offset(cx - rx + 2f, cy - ry + 3f), Size(rx * 2f, ry * 2f))
        drawOval(Color(0xFF7B84BA), Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f))
        drawOval(Color(0xFFE7C582), Offset(cx - rx * 0.80f, cy - ry * 0.78f), Size(rx * 1.6f, ry * 1.56f), style = Stroke(3f))
        drawOval(Color(0xFF9EA6D9), Offset(cx - rx * 0.56f, cy - ry * 0.54f), Size(rx * 1.12f, ry * 1.08f))
        drawOval(Color(0xFFF6D99F), Offset(cx - rx * 0.30f, cy - ry * 0.28f), Size(rx * 0.60f, ry * 0.56f))
        drawOval(Ink.copy(alpha = 0.7f), Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f), style = Stroke(1.8f))
    }

    private fun DrawScope.drawWallBookshelf(cx: Float, cy: Float) {
        val w = 114f
        val h = 44f
        val l = cx - w / 2f
        val t = cy - h / 2f
        drawRoundRect(Color(0x28362022), Offset(l + 4f, t + 5f), Size(w, h), CornerRadius(8f, 8f))
        drawRoundRect(WoodMid, Offset(l, t), Size(w, h), CornerRadius(7f, 7f))
        drawRoundRect(WoodDeep, Offset(l + 6f, t + 6f), Size(w - 12f, h - 12f), CornerRadius(4f, 4f))
        // Pastel illustrated book spines
        val colors = listOf(Color(0xFFE58C9A), Color(0xFF8AA89B), Color(0xFFF0C67F), Color(0xFF938BC4), Color(0xFFD9876C), Color(0xFF7FA3BA))
        var bx = l + 10f
        colors.forEachIndexed { idx, col ->
            val bw = if (idx % 2 == 0) 12f else 15f
            val bh = if (idx % 3 == 0) 24f else 28f
            drawRoundRect(col, Offset(bx, t + h - 8f - bh), Size(bw, bh), CornerRadius(3f, 3f))
            drawRoundRect(Ink, Offset(bx, t + h - 8f - bh), Size(bw, bh), CornerRadius(3f, 3f), style = Stroke(1.4f))
            bx += bw + 2f
        }
        drawRoundRect(Ink, Offset(l, t), Size(w, h), CornerRadius(7f, 7f), style = Stroke(2f))
    }

    private fun DrawScope.drawStorybookClock(cx: Float, cy: Float, time: Float) {
        val swing = sin(time * 2.4f).toFloat() * 7f
        drawLine(WoodDeep, Offset(cx, cy + 16f), Offset(cx + swing, cy + 42f), strokeWidth = 2.4f)
        drawCircle(GoldMid, radius = 5.5f, center = Offset(cx + swing, cy + 44f))
        drawCircle(Ink, radius = 5.5f, center = Offset(cx + swing, cy + 44f), style = Stroke(1.6f))
        drawCircle(Color(0x28362022), radius = 21f, center = Offset(cx + 2f, cy + 3f))
        drawCircle(WoodWarm, radius = 21f, center = Offset(cx, cy))
        drawCircle(Cream, radius = 16f, center = Offset(cx, cy))
        drawCircle(Ink, radius = 21f, center = Offset(cx, cy), style = Stroke(2f))
        drawLine(Ink, Offset(cx, cy), Offset(cx, cy - 9f), strokeWidth = 2.2f, cap = StrokeCap.Round)
        drawLine(Ink, Offset(cx, cy), Offset(cx + 7f, cy + 2f), strokeWidth = 2f, cap = StrokeCap.Round)
        drawCircle(RosePink, radius = 2.4f, center = Offset(cx, cy))
    }

    private fun DrawScope.drawGalleryWall(cx: Float, cy: Float) {
        val frames = listOf(
            Triple(cx - 38f, cy - 10f, Color(0xFF9E92C9)),
            Triple(cx + 14f, cy + 2f, Color(0xFFF0B7A4))
        )
        frames.forEachIndexed { idx, (fx, fy, bg) ->
            drawRoundRect(Color(0x28362022), Offset(fx + 3f, fy + 4f), Size(42f, 48f), CornerRadius(6f, 6f))
            drawRoundRect(WoodWarm, Offset(fx, fy), Size(42f, 48f), CornerRadius(6f, 6f))
            drawRoundRect(Cream, Offset(fx + 5f, fy + 5f), Size(32f, 38f), CornerRadius(3f, 3f))
            drawRoundRect(bg, Offset(fx + 8f, fy + 8f), Size(26f, 25f), CornerRadius(2f, 2f))
            if (idx == 0) {
                // Couple silhouette under sunset
                drawCircle(GoldBright.copy(alpha = 0.85f), 5f, Offset(fx + 21f, fy + 16f))
                drawOval(Color(0xFF5A4563), Offset(fx + 12f, fy + 21f), Size(8f, 12f))
                drawOval(Color(0xFF5A4563), Offset(fx + 21f, fy + 23f), Size(8f, 10f))
            } else {
                // Cute tiny calico cat portrait
                drawCircle(Cream, 7f, Offset(fx + 21f, fy + 22f))
                drawCircle(Color(0xFFE79C69), 3.5f, Offset(fx + 18f, fy + 18f))
                drawCircle(Ink, 1.3f, Offset(fx + 18.5f, fy + 22f))
                drawCircle(Ink, 1.3f, Offset(fx + 23.5f, fy + 22f))
            }
            drawRoundRect(Ink, Offset(fx, fy), Size(42f, 48f), CornerRadius(6f, 6f), style = Stroke(2f))
        }
    }

    // ────────────────────────── INTERACTIVE FURNITURE & PROPS ──────────────────────────

    fun DrawScope.drawDetailedBed(x: Float, y: Float) {
        // Soft ground shadow
        drawOval(Color(0x32261829), Offset(x - 108f, y + 28f), Size(216f, 12f))

        // Rounded wooden headboard & footboard
        drawRoundRect(WoodMid, Offset(x - 108f, y - 46f), Size(18f, 80f), CornerRadius(7f, 7f))
        drawRoundRect(WoodLight, Offset(x - 105f, y - 42f), Size(5f, 70f), CornerRadius(3f, 3f))
        drawRoundRect(Ink, Offset(x - 108f, y - 46f), Size(18f, 80f), CornerRadius(7f, 7f), style = Stroke(2.2f))

        drawRoundRect(WoodMid, Offset(x + 90f, y - 30f), Size(16f, 64f), CornerRadius(6f, 6f))
        drawRoundRect(Ink, Offset(x + 90f, y - 30f), Size(16f, 64f), CornerRadius(6f, 6f), style = Stroke(2.2f))

        // Wooden frame base
        drawRoundRect(WoodWarm, Offset(x - 96f, y + 8f), Size(192f, 16f), CornerRadius(5f, 5f))
        drawRoundRect(Ink, Offset(x - 96f, y + 8f), Size(192f, 16f), CornerRadius(5f, 5f), style = Stroke(2.2f))

        // Soft cream mattress
        drawRoundRect(Cream, Offset(x - 94f, y - 14f), Size(188f, 24f), CornerRadius(8f, 8f))
        drawRoundRect(Ink, Offset(x - 94f, y - 14f), Size(188f, 24f), CornerRadius(8f, 8f), style = Stroke(2f))

        // Plump pastel rose & cream pillows (matching Objetos Interactivos pillow!)
        drawRoundRect(Cream, Offset(x - 90f, y - 34f), Size(44f, 24f), CornerRadius(12f, 12f))
        drawRoundRect(Ink, Offset(x - 90f, y - 34f), Size(44f, 24f), CornerRadius(12f, 12f), style = Stroke(2f))
        drawRoundRect(Color(0xFFF6D4DB), Offset(x - 62f, y - 28f), Size(40f, 22f), CornerRadius(11f, 11f))
        drawRoundRect(Ink, Offset(x - 62f, y - 28f), Size(40f, 22f), CornerRadius(11f, 11f), style = Stroke(2f))

        // Cozy dusk-lavender quilted blanket with rose fold
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF9387C7), IndigoPlush)),
            topLeft = Offset(x - 36f, y - 22f),
            size = Size(132f, 36f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawRoundRect(RosePink, Offset(x - 36f, y - 22f), Size(20f, 36f), CornerRadius(8f, 8f))
        drawRoundRect(Ink, Offset(x - 36f, y - 22f), Size(132f, 36f), CornerRadius(10f, 10f), style = Stroke(2.2f))

        // Cute round bolster cat bed tucked next to the foot of the bed (Objetos Interactivos #3!)
        val cbx = x + 132f
        val cby = y + 24f
        drawOval(Color(0x2E261829), Offset(cbx - 28f, cby - 4f), Size(56f, 14f))
        drawOval(Color(0xFFDFAC8B), Offset(cbx - 27f, cby - 14f), Size(54f, 22f))
        drawOval(Color(0xFF6B5D7E), Offset(cbx - 20f, cby - 11f), Size(40f, 13f))
        drawOval(Ink, Offset(cbx - 27f, cby - 14f), Size(54f, 22f), style = Stroke(2f))
    }

    fun DrawScope.drawDetailedSofa(x: Float, y: Float, time: Float) {
        // Wooden side table with glowing storybook table lamp (Objetos Interactivos #12!)
        val lx = x + 126f
        drawRoundRect(WoodWarm, Offset(lx - 22f, y - 6f), Size(44f, 40f), CornerRadius(6f, 6f))
        drawRoundRect(WoodDeep, Offset(lx - 15f, y + 2f), Size(30f, 24f), CornerRadius(4f, 4f))
        drawRoundRect(Ink, Offset(lx - 22f, y - 6f), Size(44f, 40f), CornerRadius(6f, 6f), style = Stroke(2f))
        drawDetailedLantern(lx, y - 10f, time)

        // Plush indigo-lavender sofa (matching Escenarios #1 living room!)
        drawOval(Color(0x34231830), Offset(x - 108f, y + 30f), Size(216f, 12f))
        // Wooden feet
        drawRoundRect(WoodDeep, Offset(x - 94f, y + 24f), Size(12f, 12f), CornerRadius(4f, 4f))
        drawRoundRect(WoodDeep, Offset(x + 82f, y + 24f), Size(12f, 12f), CornerRadius(4f, 4f))

        // Rounded backrest cushions
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF837BBF), IndigoPlush)),
            topLeft = Offset(x - 102f, y - 34f),
            size = Size(204f, 60f),
            cornerRadius = CornerRadius(18f, 18f)
        )
        drawLine(IndigoDark, Offset(x - 32f, y - 28f), Offset(x - 32f, y + 2f), strokeWidth = 2f)
        drawLine(IndigoDark, Offset(x + 32f, y - 28f), Offset(x + 32f, y + 2f), strokeWidth = 2f)
        drawRoundRect(Ink, Offset(x - 102f, y - 34f), Size(204f, 60f), CornerRadius(18f, 18f), style = Stroke(2.2f))

        // Rolled rounded armrests
        drawRoundRect(Color(0xFF7B73B5), Offset(x - 112f, y - 14f), Size(24f, 44f), CornerRadius(12f, 12f))
        drawRoundRect(Ink, Offset(x - 112f, y - 14f), Size(24f, 44f), CornerRadius(12f, 12f), style = Stroke(2.2f))
        drawRoundRect(Color(0xFF7B73B5), Offset(x + 88f, y - 14f), Size(24f, 44f), CornerRadius(12f, 12f))
        drawRoundRect(Ink, Offset(x + 88f, y - 14f), Size(24f, 44f), CornerRadius(12f, 12f), style = Stroke(2.2f))

        // Seat cushions
        drawRoundRect(Color(0xFF938BCD), Offset(x - 88f, y - 2f), Size(176f, 20f), CornerRadius(9f, 9f))
        drawRoundRect(Ink, Offset(x - 88f, y - 2f), Size(176f, 20f), CornerRadius(9f, 9f), style = Stroke(2f))

        // Cozy blush throw pillow
        drawRoundRect(Color(0xFFF6D1C3), Offset(x - 82f, y - 22f), Size(32f, 22f), CornerRadius(9f, 9f))
        drawRoundRect(Ink, Offset(x - 82f, y - 22f), Size(32f, 22f), CornerRadius(9f, 9f), style = Stroke(1.8f))
    }

    fun DrawScope.drawDetailedPlant(x: Float, y: Float) {
        // Potted house plant (Objetos Interactivos #1!)
        drawOval(Color(0x2C261829), Offset(x - 18f, y + 20f), Size(36f, 8f))
        // Tapered terracotta pot
        val pot = Path().apply {
            moveTo(x - 15f, y - 2f)
            lineTo(x + 15f, y - 2f)
            lineTo(x + 11f, y + 24f)
            lineTo(x - 11f, y + 24f)
            close()
        }
        drawPath(pot, Brush.horizontalGradient(listOf(Color(0xFFD9875B), Color(0xFFB56642))))
        drawPath(pot, Ink, style = Stroke(2f, join = StrokeJoin.Round))
        drawRoundRect(Color(0xFFE5976A), Offset(x - 18f, y - 8f), Size(36f, 9f), CornerRadius(4f, 4f))
        drawRoundRect(Ink, Offset(x - 18f, y - 8f), Size(36f, 9f), CornerRadius(4f, 4f), style = Stroke(2f))

        // Lush curving hand-painted leaves
        fun leaf(angle: Float, len: Float, wid: Float, col: Color, originY: Float) {
            withTransform({ rotate(angle, Offset(x, originY)) }) {
                val p = Path().apply {
                    moveTo(x, originY)
                    quadraticTo(x - wid, originY - len * 0.55f, x, originY - len)
                    quadraticTo(x + wid, originY - len * 0.55f, x, originY)
                    close()
                }
                drawPath(p, col)
                drawPath(p, Ink, style = Stroke(1.8f, join = StrokeJoin.Round))
            }
        }
        leaf(-46f, 34f, 10f, Color(0xFF6B995E), y - 6f)
        leaf(44f, 34f, 10f, Color(0xFF6B995E), y - 6f)
        leaf(-22f, 44f, 11f, Color(0xFF83B36C), y - 8f)
        leaf(20f, 42f, 11f, Color(0xFF83B36C), y - 8f)
        leaf(0f, 48f, 11f, Color(0xFF9AC97A), y - 9f)
    }

    fun DrawScope.drawDetailedBox(x: Float, y: Float) {
        // Warm kraft cardboard box (Objetos Interactivos #4!)
        drawOval(Color(0x2E261829), Offset(x - 28f, y + 19f), Size(56f, 9f))
        // Top angled lid & taped center seam
        val topFace = Path().apply {
            moveTo(x - 26f, y - 14f)
            lineTo(x, y - 24f)
            lineTo(x + 26f, y - 14f)
            lineTo(x, y - 4f)
            close()
        }
        drawPath(topFace, Color(0xFFE6BA88))
        drawPath(topFace, Ink, style = Stroke(2f, join = StrokeJoin.Round))
        // Left & right warm kraft walls
        val leftFace = Path().apply {
            moveTo(x - 26f, y - 14f)
            lineTo(x, y - 4f)
            lineTo(x, y + 24f)
            lineTo(x - 26f, y + 14f)
            close()
        }
        drawPath(leftFace, Color(0xFFD5A06E))
        drawPath(leftFace, Ink, style = Stroke(2f, join = StrokeJoin.Round))
        val rightFace = Path().apply {
            moveTo(x, y - 4f)
            lineTo(x + 26f, y - 14f)
            lineTo(x + 26f, y + 14f)
            lineTo(x, y + 24f)
            close()
        }
        drawPath(rightFace, Color(0xFFB57F54))
        drawPath(rightFace, Ink, style = Stroke(2f, join = StrokeJoin.Round))
        // Packing tape stripe across top
        drawLine(Color(0xFFF6DFB8), Offset(x - 12f, y - 19f), Offset(x + 12f, y - 9f), strokeWidth = 5f, cap = StrokeCap.Round)
    }

    fun DrawScope.drawDetailedChairClothes(x: Float, y: Float) {
        // Cozy wooden chair with Wes's soft periwinkle knit sweater
        drawOval(Color(0x2A261829), Offset(x - 24f, y + 24f), Size(48f, 8f))
        drawRoundRect(WoodMid, Offset(x - 21f, y - 34f), Size(8f, 62f), CornerRadius(3f, 3f))
        drawRoundRect(WoodMid, Offset(x + 13f, y - 34f), Size(8f, 62f), CornerRadius(3f, 3f))
        drawRoundRect(WoodWarm, Offset(x - 24f, y + 2f), Size(48f, 10f), CornerRadius(4f, 4f))
        drawRoundRect(Ink, Offset(x - 24f, y + 2f), Size(48f, 10f), CornerRadius(4f, 4f), style = Stroke(2f))
        // Draped soft knit sweater
        drawRoundRect(Color(0xFF7B9BC2), Offset(x - 20f, y - 28f), Size(42f, 32f), CornerRadius(10f, 10f))
        drawRoundRect(Cream, Offset(x - 19f, y - 12f), Size(40f, 5f), CornerRadius(2f, 2f))
        drawRoundRect(Ink, Offset(x - 20f, y - 28f), Size(42f, 32f), CornerRadius(10f, 10f), style = Stroke(2f))
    }

    fun DrawScope.drawDetailedBooks(x: Float, y: Float) {
        // Stacked cozy storybook hardcovers (Objetos Interactivos #5!)
        drawOval(Color(0x28261829), Offset(x - 26f, y - 4f), Size(52f, 8f))
        // Bottom sage book
        drawRoundRect(Color(0xFF7A9E8B), Offset(x - 24f, y - 14f), Size(48f, 12f), CornerRadius(4f, 4f))
        drawRoundRect(Cream, Offset(x - 18f, y - 11f), Size(38f, 6f), CornerRadius(2f, 2f))
        drawRoundRect(Ink, Offset(x - 24f, y - 14f), Size(48f, 12f), CornerRadius(4f, 4f), style = Stroke(2f))
        // Middle dusty-rose book
        drawRoundRect(Color(0xFFD98494), Offset(x - 21f, y - 25f), Size(42f, 12f), CornerRadius(4f, 4f))
        drawRoundRect(Cream, Offset(x - 16f, y - 22f), Size(32f, 6f), CornerRadius(2f, 2f))
        drawRoundRect(Ink, Offset(x - 21f, y - 25f), Size(42f, 12f), CornerRadius(4f, 4f), style = Stroke(2f))
        // Top slate-lavender book with hanging ribbon bookmark
        drawRoundRect(Color(0xFF8386B5), Offset(x - 18f, y - 36f), Size(36f, 11f), CornerRadius(4f, 4f))
        drawRoundRect(Ink, Offset(x - 18f, y - 36f), Size(36f, 11f), CornerRadius(4f, 4f), style = Stroke(2f))
        drawRoundRect(RosePink, Offset(x + 12f, y - 31f), Size(5f, 13f), CornerRadius(2f, 2f))
    }

    fun DrawScope.drawDetailedMug(x: Float, y: Float, isWes: Boolean, time: Float) {
        // Cream ceramic cat-face mug (Objetos Interactivos #2!)
        val body = if (isWes) Color(0xFFDCE6F4) else Cream
        val tint = if (isWes) Color(0xFFAEC3DF) else Color(0xFFF2D6C8)
        // Curved handle
        drawCircle(Ink, radius = 6.5f, center = Offset(x + 10f, y), style = Stroke(4.5f))
        drawCircle(body, radius = 6.5f, center = Offset(x + 10f, y), style = Stroke(2.2f))
        // Rounded ceramic cup
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(body, tint)),
            topLeft = Offset(x - 11f, y - 12f),
            size = Size(22f, 24f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(Ink, Offset(x - 11f, y - 12f), Size(22f, 24f), CornerRadius(6f, 6f), style = Stroke(2f))
        // Cute painted cat face motif on mug!
        drawCircle(Color(0xFFE7A286), radius = 5f, center = Offset(x, y + 1f))
        drawCircle(Ink, radius = 1f, center = Offset(x - 2f, y + 1f))
        drawCircle(Ink, radius = 1f, center = Offset(x + 2f, y + 1f))
        // Soft curling steam wisps
        val s = sin(time * 2.4f + x).toFloat() * 3f
        val steam = Path().apply {
            moveTo(x - 3f, y - 15f)
            quadraticTo(x - 7f + s * 0.4f, y - 22f, x - 2f, y - 28f)
        }
        drawPath(steam, Color(0xAAFFF8EC), style = Stroke(2f, cap = StrokeCap.Round))
    }

    fun DrawScope.drawDetailedAlbum(x: Float, y: Float, angle: Float, time: Float) {
        // Open Álbum de Recuerdos with paw-print cream pages & taped photo (Álbum de Recuerdos reference!)
        val pulse = 0.72f + 0.28f * sin(time * 3.0f).toFloat()
        drawCircle(GoldBright.copy(alpha = 0.28f * pulse), radius = 38f, center = Offset(x, y))
        withTransform({ rotate(angle, Offset(x, y)) }) {
            // Leather cover
            drawRoundRect(Color(0xFFC68367), Offset(x - 26f, y - 16f), Size(52f, 32f), CornerRadius(6f, 6f))
            drawRoundRect(Ink, Offset(x - 26f, y - 16f), Size(52f, 32f), CornerRadius(6f, 6f), style = Stroke(2.2f))
            // Cream spread pages
            drawRoundRect(Cream, Offset(x - 22f, y - 13f), Size(44f, 25f), CornerRadius(4f, 4f))
            drawLine(WoodMid, Offset(x, y - 13f), Offset(x, y + 12f), strokeWidth = 1.8f)
            // Mini lavender photo on left page
            drawRoundRect(LavenderSoft, Offset(x - 18f, y - 9f), Size(14f, 13f), CornerRadius(2f, 2f))
            drawLine(WashiBeige, Offset(x - 10f, y - 10f), Offset(x - 4f, y - 6f), strokeWidth = 3f)
            // Tiny golden paw emblem on right page
            drawCircle(Color(0xFFE7B68A), radius = 4f, center = Offset(x + 11f, y))
            // Right leather clasp tab
            drawRoundRect(Color(0xFFD99A6C), Offset(x + 22f, y - 4f), Size(6f, 8f), CornerRadius(2f, 2f))
        }
        drawPixelSparkle(x - 26f, y - 19f, 6.5f * pulse, GoldBright.copy(alpha = pulse))
        drawPixelSparkle(x + 24f, y - 16f, 5.5f * pulse, RosePink.copy(alpha = pulse))
    }

    fun DrawScope.drawDetailedToyMouse(x: Float, y: Float) {
        // Mauve-rose yarn ball + cute periwinkle toy fish side by side (Objetos Interactivos #8 & #9!)
        // Yarn ball
        val yx = x - 11f
        val yy = y + 1f
        drawCircle(Color(0xFFBC7492), radius = 11f, center = Offset(yx, yy))
        drawCircle(Color(0x45FFFFFF), radius = 4.5f, center = Offset(yx - 3f, yy - 3f))
        drawArc(Ink.copy(alpha = 0.55f), -35f, 145f, false, Offset(yx - 8f, yy - 8f), Size(16f, 16f), style = Stroke(1.5f))
        drawArc(Ink.copy(alpha = 0.55f), 110f, 135f, false, Offset(yx - 6f, yy - 5f), Size(12f, 10f), style = Stroke(1.5f))
        drawCircle(Ink, radius = 11f, center = Offset(yx, yy), style = Stroke(2f))
        // Periwinkle plush fish
        val fx = x + 13f
        val fy = y + 3f
        val tail = Path().apply {
            moveTo(fx + 7f, fy)
            lineTo(fx + 14f, fy - 5f)
            lineTo(fx + 14f, fy + 5f)
            close()
        }
        drawPath(tail, Color(0xFF8FA2CC))
        drawPath(tail, Ink, style = Stroke(1.8f, join = StrokeJoin.Round))
        drawOval(Color(0xFFA2B6DE), Offset(fx - 10f, fy - 6f), Size(20f, 12f))
        drawOval(Ink, Offset(fx - 10f, fy - 6f), Size(20f, 12f), style = Stroke(1.8f))
        drawCircle(Ink, radius = 1.4f, center = Offset(fx - 5f, fy - 1f))
    }

    fun DrawScope.drawDetailedSwitch(x: Float, y: Float, time: Float) {
        // Cozy wooden & bronze memory treasure chest with golden star glow (Objetos Interactivos #13!)
        val glow = 0.68f + 0.32f * sin(time * 3.8f).toFloat()
        drawCircle(GoldBright.copy(alpha = 0.25f * glow), radius = 32f, center = Offset(x, y - 4f))
        drawOval(Color(0x30261829), Offset(x - 22f, y + 10f), Size(44f, 8f))
        // Chest lid & body
        drawRoundRect(Color(0xFF9E6B5C), Offset(x - 19f, y - 16f), Size(38f, 28f), CornerRadius(8f, 8f))
        drawRoundRect(Color(0xFFBD8572), Offset(x - 19f, y - 16f), Size(38f, 12f), CornerRadius(8f, 8f))
        // Gold trim bands
        drawRect(GoldMid, Offset(x - 14f, y - 16f), Size(5f, 28f))
        drawRect(GoldMid, Offset(x + 9f, y - 16f), Size(5f, 28f))
        drawLine(Ink, Offset(x - 19f, y - 3f), Offset(x + 19f, y - 3f), strokeWidth = 2f)
        // Center star clasp
        drawRoundRect(GoldBright, Offset(x - 5f, y - 7f), Size(10f, 10f), CornerRadius(3f, 3f))
        drawRoundRect(Ink, Offset(x - 5f, y - 7f), Size(10f, 10f), CornerRadius(3f, 3f), style = Stroke(1.6f))
        drawRoundRect(Ink, Offset(x - 19f, y - 16f), Size(38f, 28f), CornerRadius(8f, 8f), style = Stroke(2.2f))
        drawPixelSparkle(x, y - 24f, 6f * glow, GoldBright.copy(alpha = glow))
    }

    fun DrawScope.drawDetailedUmbrella(x: Float, y: Float) {
        // Curved wooden umbrella handle + rounded golden canopy
        drawLine(WoodMid, Offset(x, y - 4f), Offset(x, y + 18f), strokeWidth = 3.2f, cap = StrokeCap.Round)
        drawArc(WoodMid, 0f, 180f, false, Offset(x, y + 13f), Size(9f, 8f), style = Stroke(3f, cap = StrokeCap.Round))
        val canopy = Path().apply {
            moveTo(x - 26f, y - 2f)
            quadraticTo(x, y - 26f, x + 26f, y - 2f)
            quadraticTo(x + 13f, y - 7f, x, y - 2f)
            quadraticTo(x - 13f, y - 7f, x - 26f, y - 2f)
            close()
        }
        drawPath(canopy, Brush.verticalGradient(listOf(Color(0xFFFFE58F), Color(0xFFE8B454))))
        drawPath(canopy, Ink, style = Stroke(2.2f, join = StrokeJoin.Round))
    }

    fun DrawScope.drawDetailedChatBubble(x: Float, y: Float, time: Float) {
        val bob = sin(time * 2.2f + x * 0.01f).toFloat() * 4f
        drawRoundRect(Cream, Offset(x - 24f, y - 18f + bob), Size(48f, 28f), CornerRadius(12f, 12f))
        drawRoundRect(Ink, Offset(x - 24f, y - 18f + bob), Size(48f, 28f), CornerRadius(12f, 12f), style = Stroke(2f))
        for (i in 0..2) {
            val dotJump = if (((time * 3f).toInt() % 3) == i) -3f else 0f
            drawCircle(RoseDeep, radius = 3.2f, center = Offset(x - 10f + i * 10f, y - 4f + bob + dotJump))
        }
    }

    fun DrawScope.drawDetailedCushion(x: Float, y: Float) {
        // Plump cream-blush pillow with corner tufts (Objetos Interactivos #7!)
        drawOval(Color(0x28261829), Offset(x - 28f, y + 10f), Size(56f, 8f))
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Cream, Color(0xFFF3DDD6))),
            topLeft = Offset(x - 26f, y - 12f),
            size = Size(52f, 26f),
            cornerRadius = CornerRadius(13f, 13f)
        )
        drawRoundRect(Ink, Offset(x - 26f, y - 12f), Size(52f, 26f), CornerRadius(13f, 13f), style = Stroke(2f))
        // Cute corner pinches
        drawCircle(RosePink, radius = 3.2f, center = Offset(x - 26f, y - 10f))
        drawCircle(RosePink, radius = 3.2f, center = Offset(x + 26f, y - 10f))
        drawCircle(RosePink, radius = 3.2f, center = Offset(x - 26f, y + 12f))
        drawCircle(RosePink, radius = 3.2f, center = Offset(x + 26f, y + 12f))
    }

    fun DrawScope.drawDetailedRibbon(x: Float, y: Float, time: Float) {
        // Pink satin bow & glowing star wand (Objetos Interactivos #10 & #11!)
        val bob = sin(time * 2.8f).toFloat() * 3f
        drawCircle(GoldBright.copy(alpha = 0.28f), radius = 26f, center = Offset(x, y - 6f + bob))
        // Wooden wand stem
        drawLine(Ink, Offset(x - 4f, y + 14f + bob), Offset(x + 5f, y - 10f + bob), strokeWidth = 5f, cap = StrokeCap.Round)
        drawLine(WoodLight, Offset(x - 4f, y + 14f + bob), Offset(x + 5f, y - 10f + bob), strokeWidth = 2.6f, cap = StrokeCap.Round)
        // Golden star tip
        drawStorybookStar(x + 6f, y - 14f + bob, 10f)
        // Cute pink bow tied on wand
        drawOval(RosePink, Offset(x - 10f, y - 3f + bob), Size(10f, 7f))
        drawOval(RosePink, Offset(x, y - 3f + bob), Size(10f, 7f))
        drawOval(Ink, Offset(x - 10f, y - 3f + bob), Size(10f, 7f), style = Stroke(1.5f))
        drawOval(Ink, Offset(x, y - 3f + bob), Size(10f, 7f), style = Stroke(1.5f))
    }

    fun DrawScope.drawDetailedLantern(x: Float, y: Float, time: Float) {
        // Cozy glowing bedside table lamp (Objetos Interactivos #12!)
        val pulse = 0.78f + 0.22f * sin(time * 3.0f + x).toFloat()
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFEBAA).copy(alpha = 0.42f * pulse), Color.Transparent),
                center = Offset(x, y - 16f),
                radius = 58f
            ),
            radius = 58f,
            center = Offset(x, y - 16f)
        )
        // Brass stem & oval base
        drawOval(WoodWarm, Offset(x - 10f, y + 1f), Size(20f, 7f))
        drawOval(Ink, Offset(x - 10f, y + 1f), Size(20f, 7f), style = Stroke(1.8f))
        drawLine(Ink, Offset(x, y + 2f), Offset(x, y - 12f), strokeWidth = 4.6f)
        drawLine(GoldMid, Offset(x, y + 2f), Offset(x, y - 12f), strokeWidth = 2.2f)
        // Glowing warm bell lampshade
        val shade = Path().apply {
            moveTo(x - 10f, y - 30f)
            lineTo(x + 10f, y - 30f)
            lineTo(x + 17f, y - 10f)
            lineTo(x - 17f, y - 10f)
            close()
        }
        drawPath(shade, Brush.verticalGradient(listOf(Color(0xFFFFF5CE), Color(0xFFF6C674))))
        drawPath(shade, Ink, style = Stroke(2f, join = StrokeJoin.Round))
    }

    fun DrawScope.drawDetailedPushable(left: Float, top: Float, w: Float, h: Float, isStool: Boolean) {
        drawOval(Color(0x30261829), Offset(left + 2f, top + h - 4f), Size(w, 8f))
        if (isStool) {
            // Cozy kraft cardboard push-box (Objetos Interactivos #4!)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFE0B07E), Color(0xFFC28B5B))),
                topLeft = Offset(left, top),
                size = Size(w, h),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRect(Color(0xFFF5DBB0), Offset(left + w * 0.40f, top + 2f), Size(w * 0.20f, h * 0.42f))
            drawLine(WoodDeep.copy(alpha = 0.5f), Offset(left + 4f, top + h * 0.22f), Offset(left + w - 4f, top + h * 0.22f), strokeWidth = 1.6f)
            drawRoundRect(Ink, Offset(left, top), Size(w, h), CornerRadius(6f, 6f), style = Stroke(2.2f))
        } else {
            // Rounded illustrated hardcover book stack
            val b1 = h * 0.33f
            val b2 = h * 0.34f
            drawRoundRect(Color(0xFFD98494), Offset(left, top), Size(w, b1), CornerRadius(5f, 5f))
            drawRoundRect(Cream, Offset(left + 6f, top + 3f), Size(w - 14f, b1 - 6f), CornerRadius(2f, 2f))
            drawRoundRect(Ink, Offset(left, top), Size(w, b1), CornerRadius(5f, 5f), style = Stroke(2f))

            drawRoundRect(Color(0xFF7D9EB8), Offset(left + 3f, top + b1), Size(w - 6f, b2), CornerRadius(5f, 5f))
            drawRoundRect(Cream, Offset(left + 10f, top + b1 + 3f), Size(w - 18f, b2 - 6f), CornerRadius(2f, 2f))
            drawRoundRect(Ink, Offset(left + 3f, top + b1), Size(w - 6f, b2), CornerRadius(5f, 5f), style = Stroke(2f))

            drawRoundRect(Color(0xFFE3B169), Offset(left, top + b1 + b2), Size(w, h - b1 - b2), CornerRadius(5f, 5f))
            drawRoundRect(Ink, Offset(left, top + b1 + b2), Size(w, h - b1 - b2), CornerRadius(5f, 5f), style = Stroke(2f))
        }
    }

    // ────────────────────────── ELEMENTOS ESPECIALES ──────────────────────────

    fun DrawScope.drawDetailedPolaroid(
        x: Float,
        y: Float,
        isSecret: Boolean,
        isFinal: Boolean,
        time: Float
    ) {
        val pulse = 0.70f + 0.30f * sin(time * 3.6f + x).toFloat()
        val tilt = sin(time * 1.9f + x * 0.02f).toFloat() * 5f - 4f
        val glowCol = when {
            isFinal -> Color(0xFFFFD1E0)
            isSecret -> Color(0xFFFFDF8E)
            else -> Color(0xFFFFEAA8)
        }
        // Soft dreamy watercolor halo
        drawCircle(
            brush = Brush.radialGradient(
                listOf(glowCol.copy(alpha = 0.45f * pulse), Color.Transparent),
                center = Offset(x, y),
                radius = if (isFinal) 52f else 38f
            ),
            radius = if (isFinal) 52f else 38f,
            center = Offset(x, y)
        )

        withTransform({ rotate(tilt, Offset(x, y)) }) {
            // Tilted cream Polaroid frame (Elementos Especiales!)
            drawRoundRect(Cream, Offset(x - 18f, y - 22f), Size(36f, 44f), CornerRadius(4f, 4f))
            val innerSky = when {
                isFinal -> Brush.verticalGradient(listOf(Color(0xFF9C84C9), Color(0xFFF5B6A8)))
                isSecret -> Brush.verticalGradient(listOf(Color(0xFF7D70B5), Color(0xFFEFA5B8)))
                else -> Brush.verticalGradient(listOf(Color(0xFF8C88BD), Color(0xFFD1B3D4)))
            }
            drawRoundRect(innerSky, Offset(x - 13.5f, y - 17f), Size(27f, 26f), CornerRadius(2f, 2f))
            // Soft couple silhouette inside
            drawCircle(Color(0xFF5D537D), radius = 4.2f, center = Offset(x - 4.5f, y - 3.5f))
            drawCircle(Color(0xFF5D537D), radius = 3.8f, center = Offset(x + 4.5f, y - 1.5f))
            drawOval(Color(0xFF5D537D), Offset(x - 10f, y), Size(11f, 9f))
            drawOval(Color(0xFF5D537D), Offset(x - 1f, y + 1.5f), Size(10f, 8f))
            // Warm cocoa outline
            drawRoundRect(Ink, Offset(x - 18f, y - 22f), Size(36f, 44f), CornerRadius(4f, 4f), style = Stroke(2f))
            // Corner washi tape
            drawRoundRect(
                if (isSecret) RosePink else WashiBeige,
                Offset(x - 7f, y - 25f),
                Size(14f, 5.5f),
                CornerRadius(2f, 2f)
            )
        }

        // Orbiting sparkles & tiny heart
        drawPixelSparkle(x + 21f, y - 19f, 6.5f * pulse, GoldBright.copy(alpha = pulse))
        if (isSecret) {
            drawStorybookStar(x - 21f, y + 14f, 6f, pulse)
        } else if (isFinal) {
            drawStorybookHeart(x - 21f, y + 12f, 6f, RosePink.copy(alpha = pulse))
        }
    }

    fun DrawScope.drawDetailedFragment(x: Float, y: Float, index: Int, time: Float) {
        // Glowing pastel lavender jigsaw puzzle piece (Elementos Especiales!)
        val pulse = 0.72f + 0.28f * sin(time * 4f + x).toFloat()
        val tilt = sin(time * 2.2f + index).toFloat() * 7f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(LavenderSoft.copy(alpha = 0.45f * pulse), Color.Transparent),
                center = Offset(x, y),
                radius = 34f
            ),
            radius = 34f,
            center = Offset(x, y)
        )
        withTransform({ rotate(tilt, Offset(x, y)) }) {
            val fill = if (index == 1) Color(0xFFB5A7F5) else Color(0xFF9F92E8)
            val s = 14f
            // Main puzzle square + interlocking tabs
            drawRoundRect(fill, Offset(x - s, y - s), Size(s * 2f, s * 2f), CornerRadius(4f, 4f))
            drawCircle(fill, radius = 5.5f, center = Offset(x, y - s - 2.5f))
            drawCircle(fill, radius = 5.5f, center = Offset(x + s + 2.5f, y))
            // Soft inner gloss
            drawRoundRect(Color(0x45FFFFFF), Offset(x - s + 3f, y - s + 3f), Size(s * 1.1f, s * 0.6f), CornerRadius(3f, 3f))
            // Crisp cocoa outline around jigsaw shape
            drawRoundRect(Ink, Offset(x - s, y - s), Size(s * 2f, s * 2f), CornerRadius(4f, 4f), style = Stroke(2f))
            drawCircle(Ink, radius = 5.5f, center = Offset(x, y - s - 2.5f), style = Stroke(2f))
            drawCircle(Ink, radius = 5.5f, center = Offset(x + s + 2.5f, y), style = Stroke(2f))
            // Erase internal seam lines with fill
            drawCircle(fill, radius = 4.4f, center = Offset(x, y - s - 1f))
            drawCircle(fill, radius = 4.4f, center = Offset(x + s + 1f, y))
        }
        drawPixelSparkle(x - 16f, y - 18f, 5.5f * pulse, Color(0xFFEBE4FF).copy(alpha = pulse))
        drawPixelSparkle(x + 17f, y + 15f, 4.5f * pulse, GoldBright.copy(alpha = pulse))
    }

    fun DrawScope.drawDetailedPortal(x: Float, y: Float, alpha: Float, time: Float) {
        // Luminous swirling violet-lavender vortex portal (Elementos Especiales!)
        val pulse = 1f + 0.06f * sin(time * 3.4f).toFloat()
        val r = 46f * pulse

        // Outer soft violet bloom
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFE9D8FF).copy(alpha = 0.72f * alpha),
                    Color(0xFF9C7CF6).copy(alpha = 0.45f * alpha),
                    Color(0xFF6B4ED1).copy(alpha = 0.16f * alpha),
                    Color.Transparent
                ),
                center = Offset(x, y),
                radius = r * 1.95f
            ),
            radius = r * 1.95f,
            center = Offset(x, y)
        )

        // Core violet swirl disc
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFFFFF).copy(alpha = 0.96f * alpha),
                    Color(0xFFD6BCFF).copy(alpha = 0.92f * alpha),
                    Color(0xFF8C67EB).copy(alpha = 0.88f * alpha),
                    Color(0xFF5D43B5).copy(alpha = 0.55f * alpha)
                ),
                center = Offset(x, y),
                radius = r
            ),
            radius = r,
            center = Offset(x, y)
        )

        // Rotating spiral vortex ribbons
        withTransform({ rotate(time * 68f, Offset(x, y)) }) {
            for (ring in 0 until 3) {
                val ringR = r * (0.38f + ring * 0.24f)
                val startAng = ring * 115f
                drawArc(
                    color = Color(0xFFF6ECFF).copy(alpha = (0.85f - ring * 0.18f) * alpha),
                    startAngle = startAng,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(x - ringR, y - ringR),
                    size = Size(ringR * 2f, ringR * 2f),
                    style = Stroke(width = 4.2f - ring * 0.8f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = Color(0xFFB394FF).copy(alpha = 0.72f * alpha),
                    startAngle = startAng + 180f,
                    sweepAngle = 125f,
                    useCenter = false,
                    topLeft = Offset(x - ringR, y - ringR),
                    size = Size(ringR * 2f, ringR * 2f),
                    style = Stroke(width = 3.4f - ring * 0.6f, cap = StrokeCap.Round)
                )
            }
        }

        // Orbiting golden & lavender 4-point starlight motes
        for (i in 0 until 6) {
            val ang = time * 1.6f + i * (PI.toFloat() / 3f)
            val dist = r * (1.12f + 0.16f * sin(time * 2.5f + i).toFloat())
            val sx = x + cos(ang) * dist
            val sy = y + sin(ang) * dist * 1.08f
            val starCol = if (i % 2 == 0) Color.White else GoldBright
            drawPixelSparkle(sx, sy, 5.5f, starCol.copy(alpha = alpha))
        }
    }
}
