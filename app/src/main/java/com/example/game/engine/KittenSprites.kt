package com.example.game.engine

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/**
 * Exact 16-bit pixel art sprite matrices for the brown-and-white tabby kitten
 * with her tiny red collar and golden bell from Entre Páginas.
 */
object KittenSprites {

    private val palette: Map<Char, Int> = mapOf(
        'o' to AndroidColor.parseColor("#2d1c15"),
        'c' to AndroidColor.parseColor("#fffdf8"),
        's' to AndroidColor.parseColor("#e6ded2"),
        'g' to AndroidColor.parseColor("#9a6848"),
        'd' to AndroidColor.parseColor("#68452f"),
        'p' to AndroidColor.parseColor("#f1aea3"),
        'e' to AndroidColor.parseColor("#241610"),
        'w' to AndroidColor.parseColor("#ffffff"),
        'r' to AndroidColor.parseColor("#c84b3e"),
        'y' to AndroidColor.parseColor("#f7cf64")
    )

    private val framesRaw: Map<String, List<String>> = mapOf(
        "idle_0" to listOf(
            ".............oo....oo...",
            "............ogo...ogo...",
            "...........ogpo..ogpo...",
            "...oo......ogdgooodgo...",
            "..ogco.....oggggggggo...",
            "..ogdo....occgccgcccco..",
            "...ogo....ocwcoocwccco..",
            "...ogo....ocecooceccco..",
            "....ogo...occccpcccco...",
            "....ogoo..oorrrryrro....",
            "....ooggoodgddgdgcco....",
            "....ooggggggggggccco....",
            ".....occcccccccsccco....",
            ".....ocssssccsssscco....",
            "......occc....occco.....",
            "......occo....occo......",
            "......occo....occo......",
            "......oooo....oooo......"
        ),
        "idle_1" to listOf(
            "........................",
            ".............oo....oo...",
            "....oo......ogo...ogo...",
            "...ogco....ogpo..ogpo...",
            "...ogdo....ogdgooodgo...",
            "....ogo....oggggggggo...",
            "....ogo...occgccgcccco..",
            "....ogo...ocwcoocwccco..",
            "....ogoo..ocecooceccco..",
            "....oogoo.occccpcccco...",
            "....ooggoodgrrrryrro....",
            "....ooggggggggggccco....",
            ".....occcccccccsccco....",
            ".....ocssssccsssscco....",
            "......occc....occco.....",
            "......occo....occo......",
            "......occo....occo......",
            "......oooo....oooo......"
        ),
        "blink" to listOf(
            ".............oo....oo...",
            "............ogo...ogo...",
            "...........ogpo..ogpo...",
            "...oo......ogdgooodgo...",
            "..ogco.....oggggggggo...",
            "..ogdo....occgccgcccco..",
            "...ogo....occccoocccco..",
            "...ogo....ooocooocccoo..",
            "....ogo...occccpcccco...",
            "....ogoo..oorrrryrro....",
            "....ooggoodgddgdgcco....",
            "....ooggggggggggccco....",
            ".....occcccccccsccco....",
            ".....ocssssccsssscco....",
            "......occc....occco.....",
            "......occo....occo......",
            "......occo....occo......",
            "......oooo....oooo......"
        ),
        "ear_twitch" to listOf(
            "...........oo......oo...",
            "..........ogpo....ogo...",
            "...........ogdo..ogpo...",
            "...oo......ogdgooodgo...",
            "..ogco.....oggggggggo...",
            "..ogdo....occgccgcccco..",
            "...ogo....ocwcoocwccco..",
            "...ogo....ocecooceccco..",
            "....ogo...occccpcccco...",
            "....ogoo..oorrrryrro....",
            "....ooggoodgddgdgcco....",
            "....ooggggggggggccco....",
            ".....occcccccccsccco....",
            ".....ocssssccsssscco....",
            "......occc....occco.....",
            "......occo....occo......",
            "......occo....occo......",
            "......oooo....oooo......"
        ),
        "walk_0" to listOf(
            ".............oo....oo...",
            "............ogo...ogo...",
            "...........ogpo..ogpo...",
            "..oo.......ogdgooodgo...",
            ".ogco......oggggggggo...",
            "..ogdo....occgccgcccco..",
            "...ogo....ocwcoocwccco..",
            "...ogoo...ocecooceccco..",
            "....ogoo..occccpcccco...",
            "....oogoo.oorrrryrro....",
            "....ooggoodgddgdgcco....",
            "....ooggggggggggccco....",
            ".....occcccccccsccco....",
            ".....ocssssccsssscco....",
            "....occo......occo......",
            "...occo........occo.....",
            "...oooo........oooo.....",
            "........................"
        ),
        "walk_1" to listOf(
            "........................",
            ".............oo....oo...",
            "............ogo...ogo...",
            "...oo......ogpo..ogpo...",
            "..ogco.....ogdgooodgo...",
            "..ogdo.....oggggggggo...",
            "...ogo....occgccgcccco..",
            "...ogo....ocwcoocwccco..",
            "....ogo...ocecooceccco..",
            "....ogoo..occccpcccco...",
            "....ooggoodgrrrryrro....",
            "....ooggggggggggccco....",
            ".....occcccccccsccco....",
            ".....ocssssccsssscco....",
            ".......occo..occo.......",
            ".......occo..occo.......",
            ".......oooo..oooo.......",
            "........................"
        ),
        "walk_2" to listOf(
            ".............oo....oo...",
            "............ogo...ogo...",
            "...........ogpo..ogpo...",
            "....oo.....ogdgooodgo...",
            "...ogco....oggggggggo...",
            "...ogdo...occgccgcccco..",
            "...ogo....ocwcoocwccco..",
            "....ogo...ocecooceccco..",
            "....ogoo..occccpcccco...",
            "....oogoo.oorrrryrro....",
            "....ooggoodgddgdgcco....",
            "....ooggggggggggccco....",
            ".....occcccccccsccco....",
            ".....ocssssccsssscco....",
            "......occo....occo......",
            ".....occo......occo.....",
            ".....oooo......oooo.....",
            "........................"
        ),
        "run_0" to listOf(
            "........................",
            "..............oo....oo..",
            ".............ogo...ogo..",
            "............ogpo..ogpo..",
            "oo..........ogdgooodgo..",
            "ogco........oggggggggo..",
            ".oggoo.....occgccgcccco.",
            "..ooggoo...ocwcoocwccco.",
            "...ooggoodgocecooceccco.",
            "....oogggggoccccpcccco..",
            ".....ocgggggoorrrryrro..",
            ".....occccccccccccccc...",
            "....ocsscccccccccsscco..",
            "...occo...........occo..",
            "..occo.............occo.",
            "..oooo.............oooo.",
            "........................",
            "........................"
        ),
        "run_1" to listOf(
            "..............oo....oo..",
            ".............ogo...ogo..",
            "............ogpo..ogpo..",
            "............ogdgooodgo..",
            ".oo.........oggggggggo..",
            "ogco.......occgccgcccco.",
            ".oggoo.....ocwcoocwccco.",
            "..ooggoo...ocecooceccco.",
            "...ooggoodgoccccpcccco..",
            "....oogggggoorrrryrro...",
            ".....ocgggggggcccccco...",
            ".....occcccccccsccco....",
            "......ocssscccsscco.....",
            ".......occo..occo.......",
            "........occoocco........",
            "........oooooooo........",
            "........................",
            "........................"
        ),
        "jump" to listOf(
            "..............oo....oo..",
            ".............ogo...ogo..",
            "............ogpo..ogpo..",
            "............ogdgooodgo..",
            "............oggggggggo..",
            "...........occgccgcccco.",
            "...........ocwcoocwccco.",
            "...........ocecooceccco.",
            ".....oo....occccpcccco..",
            "....ogco..ooorrrryrro...",
            "...ogdo..oogggggggcco...",
            "..ogo...ooggddgdgccco...",
            "..ogo...occcccccsccco...",
            "...ogo..ocsssccsssscco..",
            "....oo..occo......occo..",
            ".......occo........oooo.",
            ".......oooo.............",
            "........................"
        ),
        "fall" to listOf(
            ".............oo....oo...",
            "..oo........ogo...ogo...",
            ".ogco......ogpo..ogpo...",
            "..ogdo.....ogdgooodgo...",
            "...ogo.....oggggggggo...",
            "...ogoo...occgccgcccco..",
            "....ogoo..ocwcoocwccco..",
            "....oogoo.ocecooceccco..",
            ".....ooggoodcccpcccco...",
            ".....oogggggorrrryrro...",
            ".....occcccccgcccccco...",
            ".....ocssssccssssccco...",
            "....occo..........occo..",
            "....oooo..........oooo..",
            "........................",
            "........................",
            "........................",
            "........................"
        ),
        "sit" to listOf(
            "..........oo....oo......",
            ".........ogo...ogo......",
            "........ogpo..ogpo......",
            "........ogdgooodgo......",
            "........oggggggggo......",
            ".......occgccgcccco.....",
            ".......ocwcoocwccco.....",
            ".......ocecooceccco.....",
            ".......occccpcccco......",
            ".......ooorrrryrro......",
            "......oogggggggcco......",
            ".....ooggddgggcccco.....",
            "....ooggggggcccccco.....",
            "..oo.occccccsscccco.....",
            ".ogcooccssssccccccoo....",
            "..ogdoocccccccccccco....",
            "...ogoooccco..occco.....",
            "....ooooooo....oooo....."
        ),
        "clean" to listOf(
            "..........oo....oo......",
            ".........ogo...ogo......",
            "........ogpo..ogpo......",
            "........ogdgooodgo......",
            "........oggggggggo......",
            ".......occgccgcccco.....",
            ".......occccoocccco.....",
            ".......ooocooocccoo.....",
            ".......occccpccocco.....",
            ".......ooorrrroccco.....",
            "......ooggggggocco......",
            ".....ooggddgggccco......",
            "....ooggggggcccccco.....",
            "..oo.occccccsscccco.....",
            ".ogcooccssssccccccoo....",
            "..ogdoocccccccccccco....",
            "...ogoooccco..occco.....",
            "....ooooooo....oooo....."
        ),
        "sleep_0" to listOf(
            "........................",
            "........................",
            "........................",
            "........................",
            "........................",
            "........................",
            "........................",
            ".............oo...oo....",
            "............ogo..ogo....",
            "......ooooodgpooodpo....",
            "....ooggggggdgggggggo...",
            "...oggddgggggcccccccco..",
            "..ooggggggggccoocoocco..",
            "..occcccccccccccpcccco..",
            "..ocssssgggggggrryrro...",
            "..oocccogggggggccccco...",
            "...oooooooooooooooooo...",
            "........................"
        ),
        "sleep_1" to listOf(
            "........................",
            "........................",
            "........................",
            "........................",
            "........................",
            "........................",
            ".............oo...oo....",
            "............ogo..ogo....",
            "......ooooodgpooodpo....",
            "....ooggggggdgggggggo...",
            "...oggddgggggcccccccco..",
            "..ooggggggggccoocoocco..",
            "..occcccccccccccpcccco..",
            "..ocssssgggggggrryrro...",
            "..oocccogggggggccccco...",
            "...oooooooooooooooooo...",
            "........................",
            "........................"
        ),
        "meow" to listOf(
            ".............oo....oo...",
            "............ogo...ogo...",
            "...........ogpo..ogpo...",
            "...oo......ogdgooodgo...",
            "..ogco.....oggggggggo...",
            "..ogdo....occgccgcccco..",
            "...ogo....ooocooocccoo..",
            "...ogo....occccpcccco...",
            "....ogo...occcopoccco...",
            "....ogoo..oorrrryrro....",
            "....ooggoodgddgdgcco....",
            "....ooggggggggggccco....",
            ".....occcccccccsccco....",
            ".....ocssssccsssscco....",
            "......occc....occco.....",
            "......occo....occo......",
            "......occo....occo......",
            "......oooo....oooo......"
        ),
        "sniff" to listOf(
            "........................",
            "........................",
            "...............oo....oo.",
            "..............ogo...ogo.",
            "....oo.......ogpo..ogpo.",
            "...ogco......ogdgooodgo.",
            "...ogdo......oggggggggo.",
            "....ogo.....occgccgcccco",
            "....ogoo...oocwcoocwccco",
            "....oogoodggocecooceccco",
            "....oogggggggoccccpccco.",
            ".....occccccccoorrryrro.",
            ".....ocssssccssssccco...",
            "......occo....occo......",
            "......occo....occo......",
            "......occo....occo......",
            "......oooo....oooo......",
            "........................"
        ),
        "startled" to listOf(
            "..oo.........oo....oo...",
            ".oggco......ogo...ogo...",
            ".oggdo.....ogpo..ogpo...",
            "..oggo.....ogdgooodgo...",
            "..oggo.....oggggggggo...",
            "...oggo...occgccgcccco..",
            "...oggoodgocwwoocwwcco..",
            "....oogggggceeoocceeco..",
            "....oggddggoccccpcccco..",
            "....oogggggoorrrryrro...",
            ".....occccccccccccco....",
            ".....ocss.....csscco....",
            "....occo.......occo.....",
            "....occo.......occo.....",
            "....oooo.......oooo.....",
            "........................",
            "........................",
            "........................"
        ),
        "box" to listOf(
            "........................",
            "........................",
            ".......oo......oo.......",
            "......ogo......ogo......",
            ".....ogpo......ogpo.....",
            ".....ogdgoooooodgo......",
            ".....ogggggggggggo......",
            "....occgccgccgcccco.....",
            "....ocwcooccccoocwco....",
            "....ocecooccccooceco....",
            "....occccccpccccccco....",
            "....oocccoooooocccoo....",
            "....occco......occco....",
            "....ooooo......ooooo....",
            "........................",
            "........................",
            "........................",
            "........................"
        )
    )

    private val cacheRight: Map<String, ImageBitmap> by lazy {
        framesRaw.mapValues { (_, grid) -> buildBitmap(grid, flipX = false) }
    }

    private val cacheLeft: Map<String, ImageBitmap> by lazy {
        framesRaw.mapValues { (_, grid) -> buildBitmap(grid, flipX = true) }
    }

    fun getFrame(key: String, facingRight: Boolean): ImageBitmap {
        val map = if (facingRight) cacheRight else cacheLeft
        return map[key] ?: map["idle_0"]!!
    }

    private fun buildBitmap(grid: List<String>, flipX: Boolean): ImageBitmap {
        val h = grid.size
        val w = grid.maxOf { it.length }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        for (y in 0 until h) {
            val row = grid[y]
            for (x in 0 until row.length) {
                val ch = row[x]
                val color = palette[ch] ?: continue
                val drawX = if (flipX) (w - 1 - x) else x
                bmp.setPixel(drawX, y, color)
            }
        }
        return bmp.asImageBitmap()
    }
}
