package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.data.GameContent
import com.example.game.model.MemoryPhoto
import com.example.game.model.ProgressStats
import com.example.game.model.SaveState
import com.example.game.model.ZoneId
import com.example.ui.components.CornerCatLounging
import com.example.ui.components.MemoryArtworkCard
import com.example.ui.components.PawPrintIcon
import com.example.ui.components.PixelLightButton
import com.example.ui.components.PixelPaperPanel
import com.example.ui.components.PixelPrimaryButton
import com.example.ui.components.StorybookStarIcon
import com.example.ui.components.WashiTapeStrip
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.AmberText
import com.example.ui.theme.BlushBg
import com.example.ui.theme.LilacIcon
import com.example.ui.theme.LilacSlotBg
import com.example.ui.theme.LilacSlotBorder
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentCard
import com.example.ui.theme.ParchmentChip
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.SageBg
import com.example.ui.theme.SageSuccess
import com.example.ui.theme.SageText
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodInk
import com.example.ui.theme.WoodMuted
import com.example.ui.theme.WoodSubtle

private enum class AlbumTab(val label: String) {
    PAGES("Álbum"),
    SECRETS("Secretos"),
    STUDIO("Editar")
}

@Composable
fun AlbumModal(
    memories: List<MemoryPhoto>,
    saveState: SaveState,
    stats: ProgressStats,
    highlightMemoryId: String?,
    unlockAllView: Boolean,
    onSaveCustomMemory: (memoryId: String, title: String, dateLabel: String, message: String) -> Unit,
    onPickCustomPhoto: (memoryId: String, uri: Uri) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(AlbumTab.PAGES) }
    var zoneFilter by remember { mutableStateOf<ZoneId?>(null) }
    var detailMemoryId by remember(highlightMemoryId) { mutableStateOf(highlightMemoryId) }
    var studioMemoryId by remember(highlightMemoryId) {
        mutableStateOf(highlightMemoryId ?: memories.firstOrNull()?.id)
    }

    BackHandler {
        if (detailMemoryId != null && activeTab == AlbumTab.PAGES) {
            detailMemoryId = null
        } else {
            onClose()
        }
    }

    val filteredMemories = remember(memories, zoneFilter) {
        if (zoneFilter == null) memories else memories.filter { it.zone == zoneFilter }
    }
    val detailMemory = remember(memories, detailMemoryId) {
        detailMemoryId?.let { id -> memories.find { it.id == id } }
    }
    val studioMemory = remember(memories, studioMemoryId) {
        memories.find { it.id == studioMemoryId } ?: memories.firstOrNull()
    }

    fun isMemoryUnlocked(mem: MemoryPhoto): Boolean =
        unlockAllView || saveState.storyCompleted || mem.id in saveState.foundPhotoIds

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xD4231B36))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        if (activeTab == AlbumTab.PAGES && detailMemory != null) {
            // Iconic "Un día cualquiera" 2-column Polaroid detail spread (Middle-Center of reference)
            MemoryPolaroidSpread(
                memory = detailMemory,
                unlocked = isMemoryUnlocked(detailMemory),
                onEditPage = {
                    studioMemoryId = detailMemory.id
                    detailMemoryId = null
                    activeTab = AlbumTab.STUDIO
                },
                onCloseDetail = { detailMemoryId = null }
            )
        } else {
            // Main Widescreen "Álbum de Recuerdos" Parchment Book (Middle-Left of reference)
            PixelPaperPanel(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 920.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        // Top Row: Title Badge (left) + Segmented Tabs (center) + Counter Badge (right)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // "📖 Álbum de Recuerdos" pill
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ParchmentCard)
                                    .border(1.5.dp, WoodInk, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = AmberText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (unlockAllView) "Álbum Completo" else "Álbum de Recuerdos",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = WoodDark,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1
                                )
                            }

                            // Compact Pill Tabs
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xFFEDD8C1))
                                    .border(1.dp, ParchmentBorder, CircleShape)
                                    .padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                AlbumTab.entries.forEach { tab ->
                                    val isSelected = activeTab == tab
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (isSelected) AmberPrimary else Color.Transparent)
                                            .clickable { activeTab = tab }
                                            .padding(horizontal = 12.dp, vertical = 5.dp)
                                            .testTag("album_tab_${tab.name.lowercase()}")
                                    ) {
                                        Icon(
                                            imageVector = when (tab) {
                                                AlbumTab.PAGES -> Icons.Filled.MenuBook
                                                AlbumTab.SECRETS -> Icons.Filled.AutoAwesome
                                                AlbumTab.STUDIO -> Icons.Filled.Edit
                                            },
                                            contentDescription = null,
                                            tint = if (isSelected) WoodDark else WoodMuted,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = if (isSelected) WoodDark else WoodMuted,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }

                            // "🐾 12 / 18 🐾" Counter Pill
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(ParchmentCard)
                                    .border(1.2.dp, ParchmentBorder, CircleShape)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                PawPrintIcon(modifier = Modifier.size(13.dp), color = AmberPrimary)
                                Text(
                                    text = "${stats.photosFound} / ${stats.photosTotal}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = WoodDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                PawPrintIcon(modifier = Modifier.size(13.dp), color = WoodMuted)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Main Content Area
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            when (activeTab) {
                                AlbumTab.PAGES -> {
                                    AlbumGridBody(
                                        memories = filteredMemories,
                                        zoneFilter = zoneFilter,
                                        isUnlocked = ::isMemoryUnlocked,
                                        onSelectFilter = { zoneFilter = it },
                                        onOpenMemory = { mem ->
                                            studioMemoryId = mem.id
                                            detailMemoryId = mem.id
                                        }
                                    )
                                }

                                AlbumTab.SECRETS -> {
                                    SecretsBody(
                                        saveState = saveState,
                                        unlockAll = unlockAllView
                                    )
                                }

                                AlbumTab.STUDIO -> {
                                    StudioBody(
                                        memories = memories,
                                        selectedMemory = studioMemory,
                                        onSelectMemory = { studioMemoryId = it.id },
                                        onSaveCustomMemory = onSaveCustomMemory,
                                        onPickCustomPhoto = onPickCustomPhoto
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Bottom Bar: Volver Pill (left)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            PixelLightButton(
                                onClick = onClose,
                                minHeight = 36.dp,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("album_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Cerrar álbum",
                                    modifier = Modifier.size(15.dp)
                                )
                                Text("Volver", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }

                    // Cute lounging calico kitten peeking from bottom-right corner
                    CornerCatLounging(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-14).dp, y = 4.dp)
                            .size(width = 88.dp, height = 56.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AlbumGridBody(
    memories: List<MemoryPhoto>,
    zoneFilter: ZoneId?,
    isUnlocked: (MemoryPhoto) -> Boolean,
    onSelectFilter: (ZoneId?) -> Unit,
    onOpenMemory: (MemoryPhoto) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Slim zone filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PixelLightButton(
                onClick = { onSelectFilter(null) },
                selected = zoneFilter == null,
                minHeight = 32.dp,
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 4.dp)
            ) {
                Text("Todas", style = MaterialTheme.typography.labelMedium)
            }
            ZoneId.ordered.forEach { z ->
                val short = GameContent.zoneThemes[z]?.shortTitle ?: z.key
                PixelLightButton(
                    onClick = { onSelectFilter(z) },
                    selected = zoneFilter == z,
                    minHeight = 32.dp,
                    contentPadding = PaddingValues(horizontal = 11.dp, vertical = 4.dp)
                ) {
                    Text(short, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // 5-Column Landscape Album Grid (matching Middle-Left reference sheet!)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 112.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(memories, key = { it.id }) { mem ->
                val unlocked = isUnlocked(mem)
                if (unlocked) {
                    // Crisp mini Polaroid card
                    Column(
                        modifier = Modifier
                            .shadow(3.dp, RoundedCornerShape(10.dp))
                            .clip(RoundedCornerShape(10.dp))
                            .background(ParchmentCream)
                            .border(1.5.dp, ParchmentBorder, RoundedCornerShape(10.dp))
                            .clickable { onOpenMemory(mem) }
                            .padding(5.dp)
                            .testTag("memory_card_${mem.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, ParchmentBorder, RoundedCornerShape(6.dp))
                        ) {
                            MemoryArtworkCard(memory = mem, modifier = Modifier.fillMaxSize())
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = mem.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = WoodDark,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    // Iconic Lavender-Lilac Locked Tile (matching reference grid!)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(LilacSlotBg)
                            .border(1.5.dp, LilacSlotBorder, RoundedCornerShape(12.dp))
                            .clickable { onOpenMemory(mem) }
                            .testTag("memory_card_${mem.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Recuerdo bloqueado",
                                tint = LilacIcon,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "#${mem.order}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = LilacIcon,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Iconic "Un día cualquiera" horizontal 2-column Polaroid Spread (Middle-Center of reference):
 * Left = slightly tilted Polaroid taped with blue/lavender washi tape;
 * Right = Title, ★ Date, poetic dedication, Customize link, and 🐾 Cerrar pill.
 */
@Composable
private fun MemoryPolaroidSpread(
    memory: MemoryPhoto,
    unlocked: Boolean,
    onEditPage: () -> Unit,
    onCloseDetail: () -> Unit
) {
    PixelPaperPanel(
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .fillMaxHeight(0.92f)
            .widthIn(max = 760.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Tilted Polaroid Frame with diagonal pastel washi tape strips
            Box(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .rotate(-2.4f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(6.dp))
                            .clip(RoundedCornerShape(6.dp))
                            .background(ParchmentCream)
                            .border(1.5.dp, ParchmentBorder, RoundedCornerShape(6.dp))
                            .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 26.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(4.dp))
                                .background(LilacSlotBg)
                                .border(1.dp, ParchmentBorder, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (unlocked) {
                                MemoryArtworkCard(memory = memory, modifier = Modifier.fillMaxSize())
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Sin recuperar",
                                    tint = LilacIcon,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                    }

                    // Top-left & Bottom-right Washi Tape Strips
                    WashiTapeStrip(
                        angleDegrees = -28f,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = (-10).dp, y = (-8).dp)
                            .size(width = 62.dp, height = 22.dp)
                    )
                    WashiTapeStrip(
                        angleDegrees = 24f,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 8.dp, y = 6.dp)
                            .size(width = 56.dp, height = 20.dp)
                    )
                }
            }

            // Right: Title, ★ Date, Message, Edit link & 🐾 Cerrar pill
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (unlocked) memory.title else "Recuerdo #${memory.order}",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = WoodDark,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StorybookStarIcon(modifier = Modifier.size(16.dp))
                        Text(
                            text = if (unlocked) memory.dateLabel else (GameContent.zoneThemes[memory.zone]?.title ?: ""),
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = WoodMuted,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (unlocked) {
                            "${memory.message} ♡"
                        } else {
                            "Esta fotografía todavía está perdida. Explora ${GameContent.zoneThemes[memory.zone]?.title ?: "esta zona"} junto a la gatita para devolver este recuerdo al álbum."
                        },
                        style = MaterialTheme.typography.bodyLarge.copy(color = WoodDark)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (unlocked) {
                        Text(
                            text = "Personalizar →",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = AmberText,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .clickable(onClick = onEditPage)
                                .padding(vertical = 8.dp)
                                .testTag("customize_page_link")
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    PixelLightButton(
                        onClick = onCloseDetail,
                        minHeight = 40.dp,
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("detail_close_button")
                    ) {
                        PawPrintIcon(modifier = Modifier.size(14.dp), color = WoodDark)
                        Text("Cerrar", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun SecretsBody(
    saveState: SaveState,
    unlockAll: Boolean
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(GameContent.secrets, key = { it.id }) { secret ->
            val found = unlockAll || saveState.storyCompleted || secret.id in saveState.foundSecretIds
            val zoneTitle = GameContent.zoneThemes[secret.zone]?.shortTitle ?: ""
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (found) ParchmentCard else ParchmentChip)
                    .border(1.2.dp, if (found) AmberPrimary else ParchmentBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (found) BlushBg else LilacSlotBg),
                    contentAlignment = Alignment.Center
                ) {
                    if (found) {
                        PawPrintIcon(modifier = Modifier.size(16.dp), color = AmberText)
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = LilacIcon,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (found) "${secret.title} · $zoneTitle" else "Secreto sin descubrir · $zoneTitle",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = WoodDark,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = if (found) secret.note else "Explora cajas, cojines tibios y rincones altos en esta zona.",
                        style = MaterialTheme.typography.bodySmall.copy(color = WoodMuted),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioBody(
    memories: List<MemoryPhoto>,
    selectedMemory: MemoryPhoto?,
    onSelectMemory: (MemoryPhoto) -> Unit,
    onSaveCustomMemory: (memoryId: String, title: String, dateLabel: String, message: String) -> Unit,
    onPickCustomPhoto: (memoryId: String, uri: Uri) -> Unit
) {
    val active = selectedMemory ?: memories.firstOrNull() ?: return

    var titleText by remember(active.id) { mutableStateOf(active.title) }
    var dateText by remember(active.id) { mutableStateOf(active.dateLabel) }
    var messageText by remember(active.id) { mutableStateOf(active.message) }
    var statusMessage by remember(active.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(active.title, active.dateLabel, active.message) {
        titleText = active.title
        dateText = active.dateLabel
        messageText = active.message
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickCustomPhoto(active.id, uri)
            statusMessage = "Foto personal añadida a «${active.title}»."
        }
    }

    // Horizontal 2-column Studio for Landscape
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Left column: selector + photo preview + gallery picker
        Column(
            modifier = Modifier
                .weight(0.42f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                memories.forEach { mem ->
                    PixelLightButton(
                        onClick = { onSelectMemory(mem) },
                        selected = mem.id == active.id,
                        minHeight = 32.dp,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("#${mem.order}", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.5.dp, ParchmentBorder, RoundedCornerShape(12.dp))
            ) {
                MemoryArtworkCard(memory = active, modifier = Modifier.fillMaxSize())
            }

            PixelLightButton(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                minHeight = 38.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pick_custom_photo_button")
            ) {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                Text("Elegir foto", style = MaterialTheme.typography.labelLarge)
            }
        }

        // Right column: Title, Date, Message inputs & Save Pill
        Column(
            modifier = Modifier
                .weight(0.58f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            statusMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SageBg)
                        .border(1.dp, SageSuccess, RoundedCornerShape(12.dp))
                        .padding(8.dp)
                ) {
                    Text(text = msg, style = MaterialTheme.typography.bodySmall.copy(color = SageText))
                }
            }

            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = WoodDark,
                unfocusedTextColor = WoodDark,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = AmberPrimary,
                unfocusedBorderColor = ParchmentBorder,
                focusedLabelColor = AmberText,
                unfocusedLabelColor = WoodSubtle
            )
            val inputShape = RoundedCornerShape(12.dp)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = titleText,
                    onValueChange = { titleText = it },
                    label = { Text("Título") },
                    singleLine = true,
                    shape = inputShape,
                    colors = fieldColors,
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("custom_title_input")
                )
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("Fecha") },
                    singleLine = true,
                    shape = inputShape,
                    colors = fieldColors,
                    modifier = Modifier
                        .weight(0.8f)
                        .testTag("custom_date_input")
                )
            }

            OutlinedTextField(
                value = messageText,
                onValueChange = { messageText = it },
                label = { Text("Dedicatoria") },
                minLines = 2,
                maxLines = 3,
                shape = inputShape,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_message_input")
            )

            PixelPrimaryButton(
                onClick = {
                    onSaveCustomMemory(
                        active.id,
                        titleText.trim().ifBlank { active.title },
                        dateText.trim().ifBlank { active.dateLabel },
                        messageText.trim().ifBlank { active.message }
                    )
                    statusMessage = "Guardado en «${titleText.trim().ifBlank { active.title }}»."
                },
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_custom_memory_button")
            ) {
                PawPrintIcon(modifier = Modifier.size(14.dp), color = WoodDark)
                Text("Guardar cambios", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}
