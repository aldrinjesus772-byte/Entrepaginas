package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.data.GameContent
import com.example.game.model.SaveState
import com.example.game.model.ZoneId
import com.example.ui.components.PawPrintIcon
import com.example.ui.components.PixelLightButton
import com.example.ui.components.PixelPrimaryButton
import com.example.ui.components.StorybookStarIcon
import com.example.ui.theme.CreamText
import com.example.ui.theme.EspressoDeep
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.LilacIcon
import com.example.ui.theme.LilacSlotBg
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.ParchmentCard
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodInk
import com.example.ui.theme.WoodMuted

@Composable
fun WorldSelectModal(
    currentZone: ZoneId,
    saveState: SaveState,
    onSelectZone: (ZoneId) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }

    val zones = ZoneId.ordered
    var focusedIndex by remember(currentZone) {
        mutableIntStateOf(zones.indexOf(currentZone).coerceAtLeast(0))
    }
    val focusedZone = zones[focusedIndex]
    val focusedTheme = GameContent.zoneThemes[focusedZone]!!
    val isUnlocked = focusedZone in saveState.unlockedZones || saveState.storyCompleted

    // Compute per-zone completion percentage
    val zonePercent = remember(focusedZone, saveState) {
        val zonePhotos = GameContent.memories.filter { it.zone == focusedZone && !it.isFinalHiddenPage }
        val zoneSecrets = GameContent.secrets.filter { it.zone == focusedZone }
        val total = (zonePhotos.size + zoneSecrets.size).coerceAtLeast(1)
        val found = zonePhotos.count { it.id in saveState.foundPhotoIds } +
            zoneSecrets.count { it.id in saveState.foundSecretIds }
        ((found * 100f) / total).toInt().coerceIn(0, 100)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xF53B2E5C), Color(0xF55E477D), Color(0xF5382B54))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Title Pill flanked by golden stars ("🐾 Selecciona un Mundo")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                StorybookStarIcon(modifier = Modifier.size(20.dp))
                Box(
                    modifier = Modifier
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .background(ParchmentBg)
                        .border(2.dp, WoodInk, CircleShape)
                        .padding(horizontal = 22.dp, vertical = 7.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PawPrintIcon(modifier = Modifier.size(16.dp), color = WoodDark)
                        Text(
                            text = "Selecciona un Mundo",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = WoodDark,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
                StorybookStarIcon(modifier = Modifier.size(20.dp))
            }

            // Center Widescreen Carousel with glowing center card + peeking neighbors
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // Left Arrow
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(ParchmentBg)
                        .border(1.8.dp, WoodInk, CircleShape)
                        .clickable {
                            focusedIndex = (focusedIndex - 1 + zones.size) % zones.size
                        }
                        .testTag("world_prev_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Mundo anterior",
                        tint = WoodDark,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // 3-Card horizontal fan: prev, focused center, next
                val prevZone = zones[(focusedIndex - 1 + zones.size) % zones.size]
                val nextZone = zones[(focusedIndex + 1) % zones.size]

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .widthIn(max = 680.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SideWorldCard(
                        zoneId = prevZone,
                        unlocked = prevZone in saveState.unlockedZones || saveState.storyCompleted,
                        onClick = { focusedIndex = (focusedIndex - 1 + zones.size) % zones.size },
                        modifier = Modifier
                            .weight(0.68f)
                            .fillMaxHeight(0.76f)
                    )

                    // Center Highlighted Hero World Card
                    Box(
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight(0.96f)
                            .shadow(14.dp, RoundedCornerShape(18.dp), spotColor = GoldGlow)
                            .clip(RoundedCornerShape(18.dp))
                            .border(3.dp, GoldGlow, RoundedCornerShape(18.dp))
                            .background(EspressoDeep)
                            .clickable(enabled = isUnlocked) { onSelectZone(focusedZone) }
                            .testTag("world_card_${focusedZone.key}")
                    ) {
                        Image(
                            painter = painterResource(id = worldDrawableFor(focusedZone)),
                            contentDescription = focusedTheme.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(if (isUnlocked) 1f else 0.45f)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color.Transparent,
                                        0.55f to Color(0x33231B36),
                                        1.0f to Color(0xCC231B36)
                                    )
                                )
                        )

                        if (!isUnlocked) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(LilacSlotBg.copy(alpha = 0.92f))
                                    .border(2.dp, WoodInk, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Zona bloqueada",
                                    tint = LilacIcon,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        // Name pill + completion star pill floating at bottom of card
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp, start = 10.dp, end = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(ParchmentBg)
                                    .border(1.8.dp, WoodInk, CircleShape)
                                    .padding(horizontal = 14.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Home,
                                    contentDescription = null,
                                    tint = WoodDark,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = focusedTheme.shortTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = WoodDark,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xE8FDF2DF))
                                    .padding(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                StorybookStarIcon(modifier = Modifier.size(13.dp))
                                Text(
                                    text = if (isUnlocked) "Completado: $zonePercent%" else "Aún por descubrir",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = WoodDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    SideWorldCard(
                        zoneId = nextZone,
                        unlocked = nextZone in saveState.unlockedZones || saveState.storyCompleted,
                        onClick = { focusedIndex = (focusedIndex + 1) % zones.size },
                        modifier = Modifier
                            .weight(0.68f)
                            .fillMaxHeight(0.76f)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Right Arrow
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(ParchmentBg)
                        .border(1.8.dp, WoodInk, CircleShape)
                        .clickable {
                            focusedIndex = (focusedIndex + 1) % zones.size
                        }
                        .testTag("world_next_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Siguiente mundo",
                        tint = WoodDark,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Bottom Row: Back button + Parchment description strip + Select button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PixelLightButton(
                    onClick = onClose,
                    minHeight = 40.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("world_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Text("Volver", style = MaterialTheme.typography.titleSmall)
                }

                // Parchment subtitle capsule
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ParchmentCard.copy(alpha = 0.95f))
                        .border(1.5.dp, WoodInk, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = focusedTheme.subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(color = WoodMuted),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    PawPrintIcon(modifier = Modifier.size(14.dp), color = WoodMuted.copy(alpha = 0.55f))
                }

                PixelPrimaryButton(
                    onClick = { onSelectZone(focusedZone) },
                    enabled = isUnlocked,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("world_select_confirm_button")
                ) {
                    PawPrintIcon(modifier = Modifier.size(15.dp), color = WoodDark)
                    Text(
                        text = if (isUnlocked) "Seleccionar" else "Bloqueado",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun SideWorldCard(
    zoneId: ZoneId,
    unlocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = GameContent.zoneThemes[zoneId]!!
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .border(1.5.dp, Color(0x88F7D6B5), RoundedCornerShape(14.dp))
            .background(EspressoDeep)
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = worldDrawableFor(zoneId)),
            contentDescription = theme.shortTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (unlocked) 0.55f else 0.25f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x55231B36))
        )
        if (!unlocked) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = CreamText.copy(alpha = 0.7f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(22.dp)
            )
        }
        Text(
            text = theme.shortTitle,
            style = MaterialTheme.typography.labelSmall.copy(color = CreamText.copy(alpha = 0.88f)),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(6.dp)
        )
    }
}

private fun worldDrawableFor(zoneId: ZoneId): Int = when (zoneId) {
    ZoneId.CASA -> R.drawable.menu_hero_final
    ZoneId.FOTOGRAFIAS -> R.drawable.memory_first_afternoon
    ZoneId.DIFICILES -> R.drawable.memory_rainy_walk
    ZoneId.FELICES -> R.drawable.memory_golden_evening
    ZoneId.ULTIMO -> R.drawable.memory_portal_final
}
