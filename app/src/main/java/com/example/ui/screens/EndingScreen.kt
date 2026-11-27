package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.game.model.MemoryPhoto
import com.example.game.model.ProgressStats
import com.example.ui.components.MemoryArtworkCard
import com.example.ui.components.PawPrintIcon
import com.example.ui.components.PeekingCatHeader
import com.example.ui.components.PixelLightButton
import com.example.ui.components.PixelPrimaryButton
import com.example.ui.components.WashiTapeStrip
import com.example.ui.theme.CreamBody
import com.example.ui.theme.CreamSoft
import com.example.ui.theme.CreamText
import com.example.ui.theme.EspressoDeep
import com.example.ui.theme.EspressoVoid
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.WoodDark
import kotlinx.coroutines.delay

@Composable
fun EndingScreen(
    finalHiddenMemory: MemoryPhoto?,
    stats: ProgressStats,
    onOpenCompleteAlbum: () -> Unit,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    var stage by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        delay(2400L)
        stage = 1
        delay(3200L)
        stage = 2
        delay(3400L)
        stage = 3
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(EspressoVoid, Color(0xFF3E2D5E), EspressoDeep)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        when (stage) {
            0 -> {
                Column(
                    modifier = Modifier.widthIn(max = 580.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PeekingCatHeader(
                        showStars = true,
                        modifier = Modifier.size(width = 160.dp, height = 74.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "La puerta se abre despacio. Jesús y Wes dejan las maletas en la entrada y encuentran a la gatita esperándolos junto al álbum.",
                        style = MaterialTheme.typography.headlineMedium.copy(color = CreamText),
                        textAlign = TextAlign.Center
                    )
                }
            }

            1 -> {
                Column(
                    modifier = Modifier.widthIn(max = 580.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Lo levantan del suelo y lo abren con cuidado.",
                        style = MaterialTheme.typography.headlineMedium.copy(color = CreamText),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Todas sus fotografías están nuevamente en su lugar… pero al pasar hasta el final, descubren una página nueva que nunca antes había existido.",
                        style = MaterialTheme.typography.bodyLarge.copy(color = CreamSoft),
                        textAlign = TextAlign.Center
                    )
                }
            }

            else -> {
                // Horizontal 2-column landscape finale (matching Bottom-Left reference composition)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 820.dp),
                    horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Tilted washi-taped final Polaroid showcase
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .rotate(-2.5f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(12.dp, RoundedCornerShape(8.dp))
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ParchmentCream)
                                    .border(1.5.dp, ParchmentBorder, RoundedCornerShape(8.dp))
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(4f / 3f)
                                        .clip(RoundedCornerShape(4.dp))
                                        .border(1.dp, ParchmentBorder, RoundedCornerShape(4.dp))
                                ) {
                                    finalHiddenMemory?.let {
                                        MemoryArtworkCard(memory = it, modifier = Modifier.fillMaxSize())
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "«Gracias por dejarme formar parte de su historia.» ♡",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = WoodDark,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    textAlign = TextAlign.Center
                                )
                            }

                            WashiTapeStrip(
                                angleDegrees = -26f,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .offset(x = (-10).dp, y = (-8).dp)
                                    .size(width = 62.dp, height = 22.dp)
                            )
                        }
                    }

                    // Right: Sculpted title, stats & Rose-Pink + Cream pills
                    AnimatedVisibility(
                        visible = stage >= 3,
                        enter = fadeIn(),
                        modifier = Modifier.weight(0.95f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Entre Páginas",
                                style = MaterialTheme.typography.displayMedium.copy(color = CreamText),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Para Jesús y Wes ♡\nFotos ${stats.photosFound}/${stats.photosTotal} · Secretos ${stats.secretsFound}/${stats.secretsTotal} · ${stats.completionPercent}%",
                                style = MaterialTheme.typography.bodyMedium.copy(color = CreamBody.copy(alpha = 0.9f)),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            PixelPrimaryButton(
                                onClick = onOpenCompleteAlbum,
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .fillMaxWidth(0.88f)
                                    .testTag("ending_open_album_button")
                            ) {
                                Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("Ver álbum completo", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                PawPrintIcon(modifier = Modifier.size(14.dp), color = CreamText)
                            }
                            PixelLightButton(
                                onClick = onPlayAgain,
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 9.dp),
                                modifier = Modifier
                                    .fillMaxWidth(0.88f)
                                    .testTag("ending_play_again_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                                Text("Volver a jugar", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
