package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CompareItem
import com.example.data.model.GeneratedProfile
import com.example.data.model.Playstyle
import com.example.ui.components.DisclaimerPill
import com.example.ui.components.GoldNeonButton
import com.example.ui.components.NeonOutlineButton
import com.example.ui.components.SensitivityGaugeRow
import com.example.ui.components.SpecBadge
import com.example.ui.components.TacticalCard
import com.example.ui.components.copyToClipboard
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.SkyInfo

@Composable
fun GeneratorScreen(
    profile: GeneratedProfile,
    onBack: () -> Unit,
    onSelectRam: (Int) -> Unit,
    onSelectPlaystyle: (Playstyle) -> Unit,
    onAdjustValue: (field: String, value: Int) -> Unit,
    onReset: () -> Unit,
    onCopyFeedback: (String) -> Unit,
    onSaveProfile: (label: String, notes: String) -> Unit,
    onShareToCommunity: (title: String, body: String) -> Unit,
    onPinCompare: (CompareItem) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var showSaveDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("generator_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text(
                            text = "SENSITIVITY GENERATOR",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = ChakraPetchFamily),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = profile.device.fullName,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                IconButton(onClick = onReset, modifier = Modifier.testTag("generator_reset_button")) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset to suggested values", tint = NeonOrange)
                }
            }
        }

        // Device Specs Summary
        item {
            TacticalCard(borderColor = GoldPrimary.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecBadge("${profile.device.refreshRateHz}Hz Display", GoldPrimary)
                    SpecBadge("${profile.device.touchSamplingHz}Hz Touch", NeonOrange)
                    SpecBadge("DPI ~${profile.dpiSuggestion}", SkyInfo)
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Select RAM Variant",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    profile.device.ramOptionsGb.forEach { ramLong ->
                        val ram = ramLong.toInt()
                        val active = profile.ramGb == ram
                        Surface(
                            onClick = { onSelectRam(ram) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text(
                                    "${ram}GB",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Playstyle Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Playstyle.entries.forEach { style ->
                    val active = style == profile.playstyle
                    Surface(
                        onClick = { onSelectPlaystyle(style) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) NeonOrange else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (active) NeonOrange else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("playstyle_${style.name}")
                    ) {
                        Column(
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Text(
                                style.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Mandatory Starting-Point Disclaimer
        item {
            DisclaimerPill(
                text = stringResource(R.string.disclaimer_starting_point),
                warning = true
            )
        }

        // 6 Sensitivity Sliders / Gauges (0–200)
        item {
            TacticalCard(borderColor = GoldPrimary.copy(alpha = 0.4f)) {
                Text(
                    text = "SUGGESTED STARTING VALUES (0–200 SCALE)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SensitivityGaugeRow(
                        label = "General",
                        value = profile.numbers.general,
                        accent = GoldPrimary,
                        editable = true,
                        onAdjust = { onAdjustValue("general", it) }
                    )
                    SensitivityGaugeRow(
                        label = "Red Dot",
                        value = profile.numbers.redDot,
                        accent = NeonOrange,
                        editable = true,
                        onAdjust = { onAdjustValue("redDot", it) }
                    )
                    SensitivityGaugeRow(
                        label = "2X Scope",
                        value = profile.numbers.scope2x,
                        accent = NeonCrimson,
                        editable = true,
                        onAdjust = { onAdjustValue("scope2x", it) }
                    )
                    SensitivityGaugeRow(
                        label = "4X Scope",
                        value = profile.numbers.scope4x,
                        accent = GoldPrimary,
                        editable = true,
                        onAdjust = { onAdjustValue("scope4x", it) }
                    )
                    SensitivityGaugeRow(
                        label = "Sniper Scope",
                        value = profile.numbers.sniperScope,
                        accent = SkyInfo,
                        editable = true,
                        onAdjust = { onAdjustValue("sniperScope", it) }
                    )
                    SensitivityGaugeRow(
                        label = "Free Look",
                        value = profile.numbers.freeLook,
                        accent = EmeraldSuccess,
                        editable = true,
                        onAdjust = { onAdjustValue("freeLook", it) }
                    )
                }
            }
        }

        // Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldNeonButton(
                    text = "Copy Sensitivity Settings",
                    testTag = "generator_copy_button",
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            tint = androidx.compose.ui.graphics.Color(0xFF140D00),
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = {
                        copyToClipboard(
                            context,
                            "FF Sensitivity",
                            profile.numbers.toClipboardText(profile.device.fullName, profile.ramGb, profile.playstyle)
                        )
                        onCopyFeedback("Copied ${profile.device.model} settings!")
                    }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NeonOutlineButton(
                        text = "Save",
                        testTag = "generator_save_button",
                        modifier = Modifier.weight(1f),
                        leadingIcon = {
                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        },
                        onClick = { showSaveDialog = true }
                    )
                    NeonOutlineButton(
                        text = "Compare",
                        testTag = "generator_compare_button",
                        accent = NeonOrange,
                        modifier = Modifier.weight(1f),
                        leadingIcon = {
                            Icon(Icons.Rounded.CompareArrows, contentDescription = null, tint = NeonOrange, modifier = Modifier.size(18.dp))
                        },
                        onClick = {
                            onPinCompare(
                                CompareItem(
                                    id = "gen_${profile.device.id}_${profile.ramGb}_${profile.playstyle.name}",
                                    label = "${profile.device.model} (${profile.playstyle.shortCode})",
                                    deviceName = profile.device.fullName,
                                    ramGb = profile.ramGb,
                                    playstyle = profile.playstyle,
                                    numbers = profile.numbers
                                )
                            )
                        }
                    )
                }
                NeonOutlineButton(
                    text = "Share to Community",
                    testTag = "generator_share_button",
                    accent = NeonCrimson,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(Icons.Rounded.Share, contentDescription = null, tint = NeonCrimson, modifier = Modifier.size(18.dp))
                    },
                    onClick = { showShareDialog = true }
                )
            }
        }

        // Spec Tuning Tips
        item {
            TacticalCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.TipsAndUpdates, contentDescription = null, tint = GoldPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text("Tuning Tips for ${profile.device.model}", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    profile.tuningTips.forEach { tip ->
                        Text(
                            text = "• $tip",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        var label by remember { mutableStateOf("${profile.device.model} ${profile.playstyle.displayName}") }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save to Favorites") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it.take(60) },
                        label = { Text("Preset Name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it.take(300) },
                        label = { Text("Personal note (optional)") },
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveProfile(label, notes)
                    showSaveDialog = false
                }) { Text("Save Preset") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showShareDialog) {
        var title by remember { mutableStateOf("${profile.device.model} ${profile.playstyle.displayName} Setup") }
        var body by remember { mutableStateOf("Suggested starting point for ${profile.ramGb}GB RAM, ${profile.device.refreshRateHz}Hz display. Works well after fine-tuning in Training Grounds.") }
        AlertDialog(
            onDismissRequest = { showShareDialog = false },
            title = { Text("Share to Community") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(80) },
                        label = { Text("Post Title") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it.take(600) },
                        label = { Text("How does it feel? (Tip for players)") },
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = title.trim().length >= 3 && body.trim().length >= 5,
                    onClick = {
                        onShareToCommunity(title, body)
                        showShareDialog = false
                    }
                ) { Text("Publish") }
            },
            dismissButton = {
                TextButton(onClick = { showShareDialog = false }) { Text("Cancel") }
            }
        )
    }
}
