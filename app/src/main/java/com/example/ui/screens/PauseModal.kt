package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.model.ProgressStats
import com.example.ui.components.PawPrintIcon
import com.example.ui.components.PeekingCatHeader
import com.example.ui.components.PixelLightButton
import com.example.ui.components.PixelPaperPanel
import com.example.ui.components.PixelPrimaryButton
import com.example.ui.components.YarnBallAccent
import com.example.ui.theme.CreamText
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodMuted

@Composable
fun PauseModal(
    stats: ProgressStats,
    onResume: () -> Unit,
    onOpenAlbum: () -> Unit,
    onOpenWorlds: () -> Unit,
    onOpenSettings: () -> Unit,
    onReturnTitle: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onResume() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xC4231B36))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        // Centered Parchment Scroll with Peeking Calico Cat on top + Yarn Ball bottom-right
        Box(
            modifier = Modifier
                .widthIn(min = 270.dp, max = 330.dp)
                .padding(top = 40.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            PixelPaperPanel(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(top = 24.dp, start = 22.dp, end = 22.dp, bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    // "🐾 Pausa 🐾" Title
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PawPrintIcon(modifier = Modifier.size(16.dp), color = WoodDark)
                        Text(
                            text = "Pausa",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                color = WoodDark,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        PawPrintIcon(modifier = Modifier.size(16.dp), color = WoodDark)
                    }

                    Text(
                        text = "Fotos ${stats.photosFound}/${stats.photosTotal} · Secretos ${stats.secretsFound}/${stats.secretsTotal} · ${stats.completionPercent}%",
                        style = MaterialTheme.typography.labelSmall.copy(color = WoodMuted)
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    // Rose-Pink Primary Pill: ▶ Continuar 🐾
                    PixelPrimaryButton(
                        onClick = onResume,
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pause_resume_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Continuar",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        PawPrintIcon(modifier = Modifier.size(14.dp), color = CreamText)
                    }

                    // Cream Pill: Álbum
                    PixelLightButton(
                        onClick = onOpenAlbum,
                        minHeight = 40.dp,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pause_album_button")
                    ) {
                        Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(17.dp))
                        Text("Álbum", style = MaterialTheme.typography.titleSmall)
                    }

                    // Cream Pill: Mundos
                    PixelLightButton(
                        onClick = onOpenWorlds,
                        minHeight = 40.dp,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pause_worlds_button")
                    ) {
                        Icon(Icons.Filled.Explore, contentDescription = null, modifier = Modifier.size(17.dp))
                        Text("Mundos", style = MaterialTheme.typography.titleSmall)
                    }

                    // Cream Pill: Configuración
                    PixelLightButton(
                        onClick = onOpenSettings,
                        minHeight = 40.dp,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pause_settings_button")
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(17.dp))
                        Text("Configuración", style = MaterialTheme.typography.titleSmall)
                    }

                    // Cream Pill: Salir al Menú
                    PixelLightButton(
                        onClick = onReturnTitle,
                        minHeight = 40.dp,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pause_title_button")
                    ) {
                        Icon(Icons.Filled.Home, contentDescription = null, modifier = Modifier.size(17.dp))
                        Text("Salir al Menú", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }

            // Kawaii calico cat peeking over the top edge of the scroll
            PeekingCatHeader(
                showStars = false,
                modifier = Modifier
                    .offset(y = (-42).dp)
                    .size(width = 128.dp, height = 66.dp)
            )

            // Cute pink knitted yarn ball tucked at bottom-right
            YarnBallAccent(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 14.dp, y = 12.dp)
                    .size(46.dp)
            )
        }
    }
}
