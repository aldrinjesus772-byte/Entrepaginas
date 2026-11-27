package com.example.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.game.data.GameContent
import com.example.game.model.MicroMemorySession
import com.example.game.model.MicroMemoryType
import com.example.ui.components.PawPrintIcon
import com.example.ui.components.PeekingCatHeader
import com.example.ui.components.PixelLightButton
import com.example.ui.components.PixelPaperPanel
import com.example.ui.components.PixelPrimaryButton
import com.example.ui.theme.AmberText
import com.example.ui.theme.BlushBg
import com.example.ui.theme.CreamBody
import com.example.ui.theme.DuskPanel
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.MugJesusAmber
import com.example.ui.theme.MugWesBlue
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentCard
import com.example.ui.theme.WoodDark
import com.example.ui.theme.WoodInk
import com.example.ui.theme.WoodMid
import com.example.ui.theme.WoodMuted

@Composable
fun MicroMemoryModal(
    session: MicroMemorySession,
    onInteractSound: () -> Unit,
    onPageSound: () -> Unit,
    onCompleteSound: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var bulbs by remember(session.memoryId) { mutableStateOf(List(5) { false }) }
    var clinks by remember(session.memoryId) { mutableIntStateOf(0) }
    var notesOpened by remember(session.memoryId) { mutableStateOf(List(3) { false }) }

    val isDone = when (session.type) {
        MicroMemoryType.TERRACE_LIGHTS -> bulbs.all { it }
        MicroMemoryType.COFFEE_CLINK -> clinks >= 3
        MicroMemoryType.STARLIGHT_NOTES -> notesOpened.all { it }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xD4231B36))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 700.dp)
                .padding(top = 34.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            PixelPaperPanel(modifier = Modifier.fillMaxWidth()) {
                // Horizontal 2-column landscape layout
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp, start = 20.dp, end = 20.dp, bottom = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Interactive Twilight Stage
                    Box(
                        modifier = Modifier
                            .weight(1.15f)
                            .defaultMinSize(minHeight = 196.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF423461), DuskPanel)))
                            .border(1.8.dp, WoodInk, RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        when (session.type) {
                            MicroMemoryType.TERRACE_LIGHTS -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(18.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Enciende las cinco luces de la terraza",
                                        style = MaterialTheme.typography.titleSmall.copy(color = CreamBody),
                                        textAlign = TextAlign.Center
                                    )
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.84f)
                                                .height(2.dp)
                                                .background(Color(0x66F5D4A0))
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            bulbs.forEachIndexed { idx, lit ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(46.dp)
                                                        .shadow(if (lit) 10.dp else 2.dp, CircleShape)
                                                        .clip(CircleShape)
                                                        .background(if (lit) GoldGlow else Color(0xFF534370))
                                                        .border(
                                                            2.dp,
                                                            if (lit) Color(0xFFFFFCE6) else Color(0x66D6BEA6),
                                                            CircleShape
                                                        )
                                                        .clickable {
                                                            if (!lit) {
                                                                val next = bulbs.toMutableList()
                                                                next[idx] = true
                                                                bulbs = next
                                                                if (next.all { it }) onCompleteSound() else onInteractSound()
                                                            }
                                                        }
                                                        .testTag("terrace_bulb_$idx"),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(12.dp)
                                                            .clip(CircleShape)
                                                            .background(if (lit) Color.White else Color(0xFF8C7AA6))
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            MicroMemoryType.COFFEE_CLINK -> {
                                val shift by animateDpAsState(targetValue = (clinks * 6).dp, label = "clinkShift")
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Text(
                                        text = "Toca las tazas ($clinks/3) para brindar",
                                        style = MaterialTheme.typography.titleSmall.copy(color = CreamBody),
                                        textAlign = TextAlign.Center
                                    )
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(Color(0xFF4D3C6B))
                                            .border(1.5.dp, Color(0x88F2C28B), RoundedCornerShape(18.dp))
                                            .clickable {
                                                if (clinks < 3) {
                                                    clinks++
                                                    if (clinks >= 3) onCompleteSound() else onInteractSound()
                                                }
                                            }
                                            .padding(horizontal = 20.dp, vertical = 14.dp)
                                            .testTag("coffee_clink_button"),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .offset(x = shift)
                                                .size(58.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(MugWesBlue)
                                                .border(2.dp, Color(0xFFFFF4E0), RoundedCornerShape(16.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Wes",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }

                                        Text(
                                            text = if (clinks > 0) "♥" else "·",
                                            style = MaterialTheme.typography.headlineMedium.copy(color = Color(0xFFFFD98F))
                                        )

                                        Box(
                                            modifier = Modifier
                                                .offset(x = -shift)
                                                .size(58.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(MugJesusAmber)
                                                .border(2.dp, Color(0xFFFFF4E0), RoundedCornerShape(16.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Jesús",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    color = WoodDark,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            MicroMemoryType.STARLIGHT_NOTES -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Abre las tres notitas entre los libros",
                                        style = MaterialTheme.typography.titleSmall.copy(color = CreamBody),
                                        textAlign = TextAlign.Center
                                    )
                                    notesOpened.forEachIndexed { idx, opened ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 46.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (opened) ParchmentCard else Color(0xFF4F3E6E))
                                                .border(
                                                    1.5.dp,
                                                    if (opened) WoodMid else Color(0x88E6BE95),
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .clickable {
                                                    if (!opened) {
                                                        val next = notesOpened.toMutableList()
                                                        next[idx] = true
                                                        notesOpened = next
                                                        if (next.all { it }) onCompleteSound() else onPageSound()
                                                    }
                                                }
                                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                                .testTag("starlight_note_$idx"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (opened) GameContent.starlightNoteMessages[idx] else "Abrir nota ${idx + 1}",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = if (opened) WoodDark else Color(0xFFF5E3C8),
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Right: Title, Dedication & Action Pill
                    Column(
                        modifier = Modifier
                            .weight(0.85f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(BlushBg)
                                .border(1.dp, ParchmentBorder, CircleShape)
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Recuerdo jugable",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = AmberText,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Text(
                            text = session.title,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = WoodDark,
                                fontWeight = FontWeight.Bold
                            )
                        )

                        Text(
                            text = session.message,
                            style = MaterialTheme.typography.bodyMedium.copy(color = WoodMuted)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        if (isDone) {
                            PixelPrimaryButton(
                                onClick = onComplete,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("micro_memory_complete_button")
                            ) {
                                PawPrintIcon(modifier = Modifier.size(14.dp), color = WoodDark)
                                Text("Continuar", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            }
                        } else {
                            PixelLightButton(
                                onClick = onComplete,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("micro_memory_skip_button")
                            ) {
                                Text("Volver", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
            }

            PeekingCatHeader(
                showStars = true,
                modifier = Modifier
                    .offset(y = (-36).dp)
                    .size(width = 160.dp, height = 66.dp)
            )
        }
    }
}
