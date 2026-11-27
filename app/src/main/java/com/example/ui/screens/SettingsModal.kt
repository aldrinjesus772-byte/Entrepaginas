package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.game.model.ShaderPreset
import com.example.ui.components.CornerCatLounging
import com.example.ui.components.PixelLightButton
import com.example.ui.components.PixelPaperPanel
import com.example.ui.theme.AmberText
import com.example.ui.theme.BlushBg
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentCard
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodInk
import com.example.ui.theme.WoodMuted

@Composable
fun SettingsModal(
    muted: Boolean,
    showTouchControls: Boolean,
    shaderPreset: ShaderPreset,
    canRestart: Boolean,
    onToggleMute: () -> Unit,
    onToggleTouchControls: () -> Unit,
    onChangeShaderPreset: (ShaderPreset) -> Unit,
    onRestartJourney: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showingControlsGuide by remember { mutableStateOf(false) }

    BackHandler {
        if (showingControlsGuide) showingControlsGuide = false else onClose()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xC8241B38))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(top = 16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            PixelPaperPanel(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (showingControlsGuide) {
                        ControlsGuideBody(
                            onBack = { showingControlsGuide = false }
                        )
                    } else {
                        SettingsBody(
                            muted = muted,
                            showTouchControls = showTouchControls,
                            shaderPreset = shaderPreset,
                            canRestart = canRestart,
                            onToggleMute = onToggleMute,
                            onToggleTouchControls = onToggleTouchControls,
                            onChangeShaderPreset = onChangeShaderPreset,
                            onShowControls = { showingControlsGuide = true },
                            onRestartJourney = onRestartJourney,
                            onClose = onClose
                        )
                    }

                    // Cute lounging calico kitten in bottom-right corner
                    CornerCatLounging(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-10).dp, y = 4.dp)
                            .size(width = 86.dp, height = 56.dp)
                    )
                }
            }

            // Floating Parchment Title Pill overlapping top border
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .offset(y = (-16).dp)
                    .shadow(5.dp, CircleShape)
                    .clip(CircleShape)
                    .background(ParchmentBg)
                    .border(2.dp, WoodInk, CircleShape)
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = if (showingControlsGuide) Icons.Filled.Gamepad else Icons.Filled.Settings,
                    contentDescription = null,
                    tint = WoodDark,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (showingControlsGuide) "Controles" else "Configuración",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = WoodDark,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
private fun SettingsBody(
    muted: Boolean,
    showTouchControls: Boolean,
    shaderPreset: ShaderPreset,
    canRestart: Boolean,
    onToggleMute: () -> Unit,
    onToggleTouchControls: () -> Unit,
    onChangeShaderPreset: (ShaderPreset) -> Unit,
    onShowControls: () -> Unit,
    onRestartJourney: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(top = 30.dp, start = 22.dp, end = 22.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Sound & Music Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    tint = WoodDark,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Música y Efectos",
                    style = MaterialTheme.typography.titleMedium.copy(color = WoodDark)
                )
            }
            PixelLightButton(
                onClick = onToggleMute,
                selected = !muted,
                minHeight = 36.dp,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                modifier = Modifier.testTag("settings_mute_button")
            ) {
                Text(if (muted) "Silenciado" else "Activado", style = MaterialTheme.typography.titleSmall)
            }
        }

        HorizontalDivider(color = ParchmentBorder)

        // Touch Controls + Guide Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Gamepad,
                    contentDescription = null,
                    tint = WoodDark,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Controles",
                    style = MaterialTheme.typography.titleMedium.copy(color = WoodDark)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PixelLightButton(
                    onClick = onToggleTouchControls,
                    selected = showTouchControls,
                    minHeight = 36.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(if (showTouchControls) "Táctil: Sí" else "Táctil: No", style = MaterialTheme.typography.titleSmall)
                }
                PixelLightButton(
                    onClick = onShowControls,
                    minHeight = 36.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("settings_view_controls_button")
                ) {
                    Text("Ver Guía", style = MaterialTheme.typography.titleSmall)
                }
            }
        }

        HorizontalDivider(color = ParchmentBorder)

        // Visual Filter Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Palette,
                    contentDescription = null,
                    tint = WoodDark,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Estilo Visual",
                    style = MaterialTheme.typography.titleMedium.copy(color = WoodDark)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ShaderPreset.entries.forEach { preset ->
                    PixelLightButton(
                        onClick = { onChangeShaderPreset(preset) },
                        selected = shaderPreset == preset,
                        minHeight = 36.dp,
                        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("shader_${preset.key}")
                    ) {
                        Text(preset.label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Bottom Actions Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PixelLightButton(
                onClick = onClose,
                minHeight = 40.dp,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier.testTag("settings_close_button")
            ) {
                Icon(Icons.Filled.Home, contentDescription = null, modifier = Modifier.size(16.dp))
                Text("Volver", style = MaterialTheme.typography.titleSmall)
            }

            if (canRestart) {
                PixelLightButton(
                    onClick = onRestartJourney,
                    minHeight = 40.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("settings_restart_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Reiniciar viaje", style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}

@Composable
private fun ControlsGuideBody(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(top = 30.dp, start = 22.dp, end = 22.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Horizontal row of keycap badges matching the "Controles" reference card
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ControlKeyBadge(keyLabel = "◀  ▶", title = "Mover")
            ControlKeyBadge(keyLabel = "SALTAR 2×", title = "Salto doble")
            ControlKeyBadge(keyLabel = "E", title = "Interactuar")
            ControlKeyBadge(keyLabel = "🐾", title = "Maullar")
        }

        // Tip box ("Consejo")
        Row(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .clip(RoundedCornerShape(14.dp))
                .background(ParchmentCard)
                .border(1.2.dp, ParchmentBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Lightbulb,
                contentDescription = null,
                tint = AmberText,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = "Consejo:",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = WoodDark,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "Explora todos los rincones altos usando el doble salto para encontrar fotografías escondidas.",
                    style = MaterialTheme.typography.bodySmall.copy(color = WoodMuted)
                )
            }
        }

        PixelLightButton(
            onClick = onBack,
            minHeight = 40.dp,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text("Volver", style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun ControlKeyBadge(keyLabel: String, title: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF4F4158))
                .border(1.5.dp, WoodInk, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = keyLabel,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = Color(0xFFFFF8EE),
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(color = WoodDark),
            textAlign = TextAlign.Center
        )
    }
}
