package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.PawPrintIcon
import com.example.ui.components.PixelLightButton
import com.example.ui.components.PixelPrimaryButton
import com.example.ui.components.PixelSparkleMiniIcon
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.CreamBody
import com.example.ui.theme.CreamSoft
import com.example.ui.theme.CreamText
import com.example.ui.theme.EspressoDeep
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.WoodDark

@Composable
fun TitleScreen(
    hasProgress: Boolean,
    completionPercent: Int,
    onStart: (reset: Boolean) -> Unit,
    onOpenAlbum: () -> Unit,
    onOpenWorlds: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(EspressoDeep)
    ) {
        // Full-bleed illustrated key art framed for horizontal landscape
        Image(
            painter = painterResource(id = R.drawable.menu_hero_final),
            contentDescription = "La pequeña gatita observando el álbum abierto y el portal dorado de recuerdos de Jesús y Wes",
            contentScale = ContentScale.Crop,
            alignment = Alignment.CenterStart,
            modifier = Modifier.fillMaxSize()
        )

        // Dreamy lavender-dusk atmospheric gradient on the right side for crisp typography & pills
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0x1F271E3D),
                        0.45f to Color(0x452A1F42),
                        0.68f to Color(0xC82D2247),
                        1.0f to Color(0xEB261C3D)
                    )
                )
        )

        // Horizontal 2-column landscape layout matching the top-left reference panel
        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Column: Open artwork showcase + cozy whisper in bottom-left
            Box(
                modifier = Modifier
                    .weight(1.15f)
                    .fillMaxHeight()
            ) {
                // Soft whisper note in bottom-left ("¿Lista para una nueva aventura? ♡")
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .clip(CircleShape)
                        .background(Color(0x99261C3D))
                        .border(1.dp, Color(0x55F7D6B5), CircleShape)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "¿Lista para una nueva aventura? ♡",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = CreamText,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Right Column: Sculpted Storybook Title + Stacked Rose-Pink & Cream Pills
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .widthIn(max = 310.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Title with subtle paw print & golden sparkle accents
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    PixelSparkleMiniIcon(
                        modifier = Modifier.size(12.dp),
                        color = GoldGlow
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 36.sp,
                                lineHeight = 40.sp,
                                color = Color(0xAA211636)
                            ),
                            modifier = Modifier.padding(start = 2.dp, top = 2.dp)
                        )
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 36.sp,
                                lineHeight = 40.sp,
                                color = CreamText
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    PawPrintIcon(
                        modifier = Modifier.size(20.dp),
                        color = CreamSoft
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Delicate golden wave flourish & poetic subtitle
                Box(
                    modifier = Modifier
                        .width(88.dp)
                        .height(2.5.dp)
                        .clip(CircleShape)
                        .background(AmberPrimary.copy(alpha = 0.85f))
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Un álbum lleno de recuerdos ♡",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = CreamBody.copy(alpha = 0.94f),
                        fontWeight = FontWeight.SemiBold
                    ),
                    textAlign = TextAlign.Center
                )

                if (hasProgress) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Jesús y Wes · $completionPercent% completado",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldGlow
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Primary Rose-Pink Pill Button ("🐾 Iniciar Juego / Continuar")
                PixelPrimaryButton(
                    onClick = { onStart(false) },
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_story_button")
                ) {
                    PawPrintIcon(modifier = Modifier.size(16.dp), color = WoodDark)
                    Text(
                        text = if (hasProgress) "Continuar Viaje" else "Iniciar Juego",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Cream Pill: Álbum
                PixelLightButton(
                    onClick = onOpenAlbum,
                    minHeight = 42.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_album_title_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = null,
                        tint = WoodDark,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Álbum",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Cream Pill: Seleccionar Mundo
                PixelLightButton(
                    onClick = onOpenWorlds,
                    minHeight = 42.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_worlds_title_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Explore,
                        contentDescription = null,
                        tint = WoodDark,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Mundos",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Cream Pill: Configuración
                PixelLightButton(
                    onClick = onOpenSettings,
                    minHeight = 42.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_settings_title_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        tint = WoodDark,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Configuración",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }
    }
}
