package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.game.model.MemoryPhoto
import java.io.File

/**
 * Displays a memory's custom user photo (if picked), its bundled high-res .webp pixel art,
 * or a hand-crafted procedural 16-bit pixel-art illustration matching its artworkPreset.
 */
@Composable
fun MemoryArtworkCard(
    memory: MemoryPhoto,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.background(Color(0xFF261D17))) {
        when {
            !memory.customImagePath.isNullOrBlank() && File(memory.customImagePath).exists() -> {
                AsyncImage(
                    model = File(memory.customImagePath),
                    contentDescription = memory.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            memory.bundledDrawableRes != null -> {
                Image(
                    painter = painterResource(id = memory.bundledDrawableRes),
                    contentDescription = memory.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                ProceduralMemoryCanvas(
                    preset = memory.artworkPreset,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun ProceduralMemoryCanvas(
    preset: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val px = w / 32f
        val py = h / 24f

        fun block(gx: Float, gy: Float, gw: Float, gh: Float, color: Color) {
            drawRect(color, Offset(gx * px, gy * py), Size(gw * px, gh * py))
        }

        when (preset) {
            "first-keys" -> {
                // Warm sunlit hallway with moving boxes & shiny brass keys
                block(0f, 0f, 32f, 15f, Color(0xFFF3DEC0))
                block(0f, 15f, 32f, 9f, Color(0xFF9C6944))
                block(3f, 9f, 9f, 8f, Color(0xFFC79563))
                block(3f, 9f, 9f, 2f, Color(0xFFE3B886))
                block(11f, 11f, 7f, 6f, Color(0xFFB58252))
                // Golden keys on a little table
                block(19f, 13f, 10f, 3f, Color(0xFF6B4227))
                block(22f, 10f, 4f, 3f, Color(0xFFFFD86B))
                block(25f, 11f, 3f, 1f, Color(0xFFFFEBA3))
                block(23f, 11f, 2f, 1f, Color(0xFF9C6944))
            }
            "sofa-movie" -> {
                // Cozy dark living room with glowing TV & sleeping kitten between two people
                block(0f, 0f, 32f, 24f, Color(0xFF211B2E))
                block(8f, 3f, 16f, 9f, Color(0xFF6891B5))
                block(9f, 4f, 14f, 7f, Color(0xFFAAD2EB))
                // Sofa & silhouettes
                block(3f, 14f, 26f, 8f, Color(0xFF546E63))
                block(7f, 11f, 5f, 6f, Color(0xFF3A2720))
                block(20f, 11f, 5f, 6f, Color(0xFF3A2720))
                // Kitten curled in middle
                block(13f, 15f, 6f, 3f, Color(0xFFFFFDF8))
                block(14f, 14f, 3f, 2f, Color(0xFF9A6848))
            }
            "kitchen-midnight" -> {
                // Warm late-night kitchen with simmering pot & steam
                block(0f, 0f, 32f, 14f, Color(0xFF2A2129))
                block(0f, 14f, 32f, 10f, Color(0xFF7D5438))
                block(10f, 2f, 12f, 8f, Color(0xFF1A2233)) // night window
                block(14f, 4f, 2f, 2f, Color(0xFFFFE599)) // moon
                block(11f, 12f, 10f, 6f, Color(0xFFC96B42)) // pot
                block(13f, 8f, 1.5f, 3f, Color(0xAAFFF4D6))
                block(17f, 7f, 1.5f, 4f, Color(0xAAFFF4D6))
                block(12f, 18f, 8f, 2f, Color(0xFFFF9A4A)) // stove glow
            }
            "train-window" -> {
                // Golden dusk hills rolling past train window
                block(0f, 0f, 32f, 24f, Color(0xFF3B2A24))
                block(3f, 3f, 26f, 15f, Color(0xFFDE8B57))
                block(3f, 8f, 26f, 10f, Color(0xFFF5BE7A))
                block(3f, 13f, 26f, 5f, Color(0xFF5D7862))
                block(12f, 5f, 4f, 4f, Color(0xFFFFF3C4)) // sunset sun
                // Shared headphones cord on sill
                block(7f, 19f, 18f, 2f, Color(0xFFEBD7BC))
                block(10f, 18f, 3f, 3f, Color(0xFF2B211B))
                block(19f, 18f, 3f, 3f, Color(0xFF2B211B))
            }
            "bookshop" -> {
                // Warm amber corner bookshop shelves
                block(0f, 0f, 32f, 24f, Color(0xFF3D271B))
                for (row in 0..2) {
                    val ry = 2f + row * 7f
                    block(2f, ry + 5f, 28f, 1.5f, Color(0xFF8C5B3A))
                    val cols = listOf(Color(0xFFC45B47), Color(0xFF5E8FA3), Color(0xFFE0A458), Color(0xFF6B8F6B), Color(0xFF9C6982))
                    for (b in 0..8) {
                        block(3f + b * 3f, ry + (b % 2), 2.3f, 5f - (b % 2), cols[(b + row) % cols.size])
                    }
                }
            }
            "kitten-adoption" -> {
                // Close-up blurry cute kitten nose & big eyes!
                block(0f, 0f, 32f, 24f, Color(0xFFEAD7BC))
                block(6f, 5f, 20f, 18f, Color(0xFFFFFDF8))
                block(6f, 2f, 6f, 6f, Color(0xFF9A6848))
                block(20f, 2f, 6f, 6f, Color(0xFF9A6848))
                block(8f, 4f, 3f, 3f, Color(0xFFF1AEA3))
                block(21f, 4f, 3f, 3f, Color(0xFFF1AEA3))
                block(10f, 10f, 4f, 4f, Color(0xFF241610))
                block(18f, 10f, 4f, 4f, Color(0xFF241610))
                block(11f, 11f, 1.5f, 1.5f, Color.White)
                block(19f, 11f, 1.5f, 1.5f, Color.White)
                block(14.5f, 14f, 3f, 2f, Color(0xFFF1AEA3))
            }
            "quiet-talk" -> {
                // Quiet blue-amber evening table with two warm mugs & soft lamp
                block(0f, 0f, 32f, 15f, Color(0xFF253242))
                block(14f, 2f, 4f, 3f, Color(0xFFFFE29A))
                block(10f, 5f, 12f, 10f, Color(0x28FFE29A))
                block(0f, 15f, 32f, 9f, Color(0xFF543A2C))
                block(8f, 12f, 4f, 4f, Color(0xFF5E8FA3))
                block(20f, 12f, 4f, 4f, Color(0xFFE3B984))
            }
            "stovetop-tea" -> {
                // Midnight tea kettle with glowing embers
                block(0f, 0f, 32f, 24f, Color(0xFF1B2430))
                block(0f, 17f, 32f, 7f, Color(0xFF394654))
                block(10f, 10f, 12f, 7f, Color(0xFF7D9CB5))
                block(12f, 8f, 8f, 2f, Color(0xFFAEC7DB))
                block(22f, 12f, 3f, 2f, Color(0xFF7D9CB5))
                block(14f, 4f, 1.5f, 4f, Color(0x99FFF8EA))
                block(17f, 3f, 1.5f, 4f, Color(0x99FFF8EA))
                block(11f, 17f, 10f, 2f, Color(0xFFF5A956))
            }
            "after-storm" -> {
                // Clearing storm clouds with golden sunrise breaking through
                block(0f, 0f, 32f, 10f, Color(0xFF425B73))
                block(0f, 10f, 32f, 7f, Color(0xFFE5A168))
                block(0f, 17f, 32f, 7f, Color(0xFF5C7564))
                block(13f, 8f, 6f, 6f, Color(0xFFFFF0B3))
                block(4f, 4f, 9f, 4f, Color(0xFF6B8299))
                block(20f, 5f, 8f, 3f, Color(0xFF6B8299))
            }
            "letters" -> {
                // Hidden love notes tucked among open pages
                block(0f, 0f, 32f, 24f, Color(0xFF6E4B35))
                block(4f, 4f, 24f, 16f, Color(0xFFFBF2E0))
                block(15.5f, 4f, 1f, 16f, Color(0xFFD4BEA0))
                block(7f, 7f, 7f, 1.5f, Color(0xFF9C7B5E))
                block(7f, 10f, 6f, 1.5f, Color(0xFF9C7B5E))
                block(18f, 8f, 8f, 7f, Color(0xFFFFE599)) // sticky note
                block(21f, 10.5f, 2f, 2f, Color(0xFFD9644A)) // tiny heart
            }
            "sunday-nap" -> {
                // Warm sunlit blanket with kitten sleeping peacefully
                block(0f, 0f, 32f, 24f, Color(0xFFF0C68C))
                block(0f, 10f, 32f, 14f, Color(0xFFC9734B))
                block(6f, 11f, 20f, 11f, Color(0xFFE6A56E))
                block(11f, 12f, 10f, 6f, Color(0xFFFFFDF8))
                block(11f, 11f, 5f, 3f, Color(0xFF9A6848))
                block(19f, 9f, 2f, 2f, Color(0xFFFFF4D6))
            }
            "birthday-cake" -> {
                // Homemade cake with one crooked glowing candle
                block(0f, 0f, 32f, 24f, Color(0xFF2E2028))
                block(0f, 18f, 32f, 6f, Color(0xFF7D5438))
                block(9f, 12f, 14f, 6f, Color(0xFFFFF5E1))
                block(9f, 12f, 14f, 2f, Color(0xFFF1A7A1))
                block(15f, 7f, 2f, 5f, Color(0xFF6BA6BD))
                block(15f, 4f, 2f, 3f, Color(0xFFFFE28A))
                block(13f, 3f, 6f, 5f, Color(0x40FFE28A))
            }
            "coming-home" -> {
                // Jesús and Wes walking home under twilight streetlamp with suitcases
                block(0f, 0f, 32f, 15f, Color(0xFF3E2A40))
                block(0f, 10f, 32f, 6f, Color(0xFFBD7457))
                block(0f, 16f, 32f, 8f, Color(0xFF3B2930))
                block(8f, 8f, 4f, 9f, Color(0xFF24181D))
                block(14f, 9f, 4f, 8f, Color(0xFF24181D))
                block(19f, 13f, 4f, 4f, Color(0xFFD99552)) // suitcase
                block(25f, 5f, 3f, 11f, Color(0xFF24181D))
                block(24f, 4f, 5f, 3f, Color(0xFFFFE599))
            }
            else -> {
                // Warm golden sunlit default
                block(0f, 0f, 32f, 14f, Color(0xFFE8A46B))
                block(0f, 14f, 32f, 10f, Color(0xFF6B8574))
                block(13f, 5f, 6f, 6f, Color(0xFFFFF0B3))
            }
        }
    }
}
