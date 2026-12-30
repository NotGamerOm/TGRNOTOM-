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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.DeviceSubmission
import com.example.data.model.SubmissionStatus
import com.example.data.model.UiState
import com.example.ui.components.DisclaimerPill
import com.example.ui.components.GoldNeonButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecBadge
import com.example.ui.components.TacticalCard
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonOrange
import com.google.firebase.auth.FirebaseUser

@Composable
fun ProfileScreen(
    user: FirebaseUser,
    isAdmin: Boolean,
    isDarkMode: Boolean,
    savedCount: Int,
    mySubmissionsState: UiState<List<DeviceSubmission>>,
    onToggleTheme: (Boolean) -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    val mySubmissions = (mySubmissionsState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(title = "Profile Dashboard", subtitle = "Account, theme & device requests")
        }

        // Identity Card
        item {
            TacticalCard(borderColor = GoldPrimary.copy(alpha = 0.5f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (user.photoUrl != null) {
                        AsyncImage(
                            model = user.photoUrl,
                            contentDescription = "Profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(30.dp))
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                user.displayName?.takeIf { it.isNotBlank() } ?: "Player",
                                style = MaterialTheme.typography.titleLarge
                            )
                            if (isAdmin) {
                                Spacer(Modifier.width(8.dp))
                                SpecBadge("ADMIN", NeonOrange)
                            }
                        }
                        Text(
                            user.email ?: "Google Account",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileStat("Saved", "$savedCount", GoldPrimary, Modifier.weight(1f))
                    ProfileStat("Requests", "${mySubmissions.size}", NeonOrange, Modifier.weight(1f))
                }
            }
        }

        // Admin Panel Entry
        if (isAdmin) {
            item {
                GoldNeonButton(
                    text = "Open Admin Panel",
                    testTag = "profile_open_admin_button",
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = androidx.compose.ui.graphics.Color(0xFF140D00),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = onOpenAdmin
                )
            }
        }

        // Appearance Toggle
        item {
            TacticalCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (isDarkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                            contentDescription = null,
                            tint = GoldPrimary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Dark Gaming Theme", style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (isDarkMode) "Obsidian & Gold active" else "Light Arena active",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = onToggleTheme,
                        modifier = Modifier.testTag("profile_theme_switch")
                    )
                }
            }
        }

        // My Device Submissions
        item {
            SectionHeader(title = "My Phone Requests", subtitle = "Status updates from admin")
        }
        if (mySubmissions.isEmpty()) {
            item {
                TacticalCard {
                    Text(
                        "You haven't requested any missing phone models yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(mySubmissions, key = { it.id }) { sub ->
                val badgeColor = when (sub.parsedStatus) {
                    SubmissionStatus.APPROVED -> EmeraldSuccess
                    SubmissionStatus.REJECTED -> NeonCrimson
                    SubmissionStatus.PENDING -> GoldPrimary
                }
                TacticalCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${sub.brand} ${sub.model}", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${sub.ramGb}GB • ${sub.refreshRateHz}Hz • ${sub.touchSamplingHz}Hz Touch",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SpecBadge(sub.parsedStatus.label.uppercase(), badgeColor)
                    }
                }
            }
        }

        // Disclaimers & Info
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DisclaimerPill(stringResource(R.string.disclaimer_non_affiliation), warning = false)
                DisclaimerPill(
                    "FREE FIRE SENSITIVITY HUB BY TGRNOTOM runs on free-tier cloud services with no paid subscriptions required.",
                    warning = false
                )
            }
        }

        // Sign Out
        item {
            Surface(
                onClick = onSignOut,
                shape = RoundedCornerShape(16.dp),
                color = NeonCrimson.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, NeonCrimson.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("profile_sign_out_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = NeonCrimson, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("SIGN OUT", style = MaterialTheme.typography.labelLarge, color = NeonCrimson)
                }
            }
        }
    }
}

@Composable
private fun ProfileStat(label: String, value: String, accent: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineLarge.copy(fontFamily = ChakraPetchFamily), color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
