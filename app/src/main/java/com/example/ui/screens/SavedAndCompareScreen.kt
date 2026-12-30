package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.CompareItem
import com.example.data.model.SavedProfile
import com.example.data.model.UiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecBadge
import com.example.ui.components.TacticalCard
import com.example.ui.components.copyToClipboard
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonOrange

@Composable
fun SavedAndCompareScreen(
    savedState: UiState<List<SavedProfile>>,
    slotA: CompareItem?,
    slotB: CompareItem?,
    initialTab: Int = 0,
    onToggleFavorite: (SavedProfile) -> Unit,
    onDeleteSaved: (String) -> Unit,
    onLoadIntoGenerator: (SavedProfile) -> Unit,
    onPinCompare: (CompareItem, Char?) -> Unit,
    onClearCompare: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var tabIndex by remember(initialTab) { mutableIntStateOf(initialTab) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            SectionHeader(
                title = "Vault & Compare",
                subtitle = "Favorites and side-by-side diffs"
            )
            Spacer(Modifier.height(10.dp))
            TabRow(
                selectedTabIndex = tabIndex,
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = tabIndex == 0,
                    onClick = { tabIndex = 0 },
                    text = { Text("Favorites") },
                    modifier = Modifier.testTag("tab_favorites")
                )
                Tab(
                    selected = tabIndex == 1,
                    onClick = { tabIndex = 1 },
                    text = { Text("Compare (2)") },
                    modifier = Modifier.testTag("tab_compare")
                )
            }
        }

        if (tabIndex == 0) {
            when (savedState) {
                is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GoldPrimary)
                }
                is UiState.Error -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(savedState.message, color = MaterialTheme.colorScheme.error)
                }
                is UiState.Success -> {
                    val profiles = savedState.data.sortedByDescending { it.favorite }
                    if (profiles.isEmpty()) {
                        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(48.dp))
                                Spacer(Modifier.height(10.dp))
                                Text("No saved presets yet", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Generate a sensitivity profile and tap Save to keep it here.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(profiles, key = { it.id }) { p ->
                                SavedProfileCard(
                                    profile = p,
                                    onToggleFavorite = { onToggleFavorite(p) },
                                    onDelete = { onDeleteSaved(p.id) },
                                    onLoad = { onLoadIntoGenerator(p) },
                                    onCopy = {
                                        copyToClipboard(
                                            context,
                                            p.label,
                                            p.numbers.toClipboardText(p.deviceName, p.ramGb.toInt(), p.parsedPlaystyle)
                                        )
                                        onNotify("Copied \"${p.label}\"")
                                    },
                                    onCompareA = {
                                        onPinCompare(p.toCompareItem(), 'A')
                                    },
                                    onCompareB = {
                                        onPinCompare(p.toCompareItem(), 'B')
                                        tabIndex = 1
                                    }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            CompareView(
                slotA = slotA,
                slotB = slotB,
                onClear = onClearCompare
            )
        }
    }
}

private fun SavedProfile.toCompareItem() = CompareItem(
    id = "saved_$id",
    label = label.take(20),
    deviceName = deviceName,
    ramGb = ramGb.toInt(),
    playstyle = parsedPlaystyle,
    numbers = numbers
)

@Composable
private fun SavedProfileCard(
    profile: SavedProfile,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    onLoad: () -> Unit,
    onCopy: () -> Unit,
    onCompareA: () -> Unit,
    onCompareB: () -> Unit
) {
    TacticalCard(
        borderColor = if (profile.favorite) GoldPrimary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(profile.label, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${profile.deviceName} • ${profile.ramGb}GB • ${profile.parsedPlaystyle.displayName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    if (profile.favorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = if (profile.favorite) "Unfavorite" else "Favorite",
                    tint = if (profile.favorite) GoldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (!profile.notes.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(profile.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Spacer(Modifier.height(8.dp))
        Text(
            "GEN ${profile.general}  •  RED ${profile.redDot}  •  2X ${profile.scope2x}  •  4X ${profile.scope4x}  •  SNP ${profile.sniperScope}  •  FREE ${profile.freeLook}",
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = ChakraPetchFamily),
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SmallSlotButton("A", onCompareA)
                SmallSlotButton("B", onCompareB)
            }
            Row {
                IconButton(onClick = onLoad) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Open in generator", modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onCopy) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = NeonCrimson, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun SmallSlotButton(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        border = BorderStroke(1.dp, NeonOrange.copy(alpha = 0.45f)),
        modifier = Modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text("vs $label", style = MaterialTheme.typography.labelLarge, color = NeonOrange)
        }
    }
}

@Composable
private fun CompareView(
    slotA: CompareItem?,
    slotB: CompareItem?,
    onClear: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompareSlotHeader("SLOT A", slotA, GoldPrimary, Modifier.weight(1f))
                CompareSlotHeader("SLOT B", slotB, NeonOrange, Modifier.weight(1f))
            }
        }

        if (slotA != null && slotB != null) {
            item {
                TacticalCard {
                    Text(
                        "SIDE-BY-SIDE COMPARISON",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(10.dp))
                    CompareMetricRow("General", slotA.numbers.general, slotB.numbers.general)
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    CompareMetricRow("Red Dot", slotA.numbers.redDot, slotB.numbers.redDot)
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    CompareMetricRow("2X Scope", slotA.numbers.scope2x, slotB.numbers.scope2x)
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    CompareMetricRow("4X Scope", slotA.numbers.scope4x, slotB.numbers.scope4x)
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    CompareMetricRow("Sniper Scope", slotA.numbers.sniperScope, slotB.numbers.sniperScope)
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    CompareMetricRow("Free Look", slotA.numbers.freeLook, slotB.numbers.freeLook)
                }
            }
            item {
                Surface(
                    onClick = onClear,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.Clear, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Clear Comparison", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        } else {
            item {
                TacticalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.CompareArrows, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(44.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("Pick 2 Profiles to Compare", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Tap Compare in the Generator, on any Community post, or tap vs A / vs B on Saved Favorites.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareSlotHeader(
    tag: String,
    item: CompareItem?,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier
) {
    TacticalCard(borderColor = accent.copy(alpha = 0.55f), modifier = modifier) {
        SpecBadge(tag, accent)
        Spacer(Modifier.height(6.dp))
        Text(
            item?.label ?: "Empty",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            maxLines = 1
        )
        Text(
            if (item != null) "${item.ramGb}GB • ${item.playstyle.shortCode}" else "Select a profile",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun CompareMetricRow(label: String, valA: Int, valB: Int) {
    val diff = valB - valA
    val diffColor = when {
        diff > 0 -> EmeraldSuccess
        diff < 0 -> NeonCrimson
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            modifier = Modifier.weight(1.3f)
        )
        Text(
            "$valA",
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = ChakraPetchFamily),
            color = GoldPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(0.7f)
        )
        Surface(
            color = diffColor.copy(alpha = 0.14f),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.width(56.dp)
        ) {
            Text(
                text = if (diff > 0) "+$diff" else "$diff",
                style = MaterialTheme.typography.labelMedium,
                color = diffColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 3.dp)
            )
        }
        Text(
            "$valB",
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = ChakraPetchFamily),
            color = NeonOrange,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(0.7f)
        )
    }
}
