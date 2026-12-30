package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppContent
import com.example.data.model.DeviceSpec
import com.example.data.model.GeneratedProfile
import com.example.ui.components.AnimatedEmberOverlay
import com.example.ui.components.BrandAccentBar
import com.example.ui.components.DisclaimerPill
import com.example.ui.components.GoldNeonButton
import com.example.ui.components.NeonOutlineButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecBadge
import com.example.ui.components.TacticalCard
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonOrange

@Composable
fun HomeScreen(
    content: AppContent,
    totalDevices: Int,
    brands: List<String>,
    savedCount: Int,
    postsCount: Int,
    activeProfile: GeneratedProfile,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onStartNow: () -> Unit,
    onSearchPhone: () -> Unit,
    onBrandClick: (String) -> Unit,
    onOpenGenerator: () -> Unit,
    onOpenCompare: () -> Unit
) {
    val previewBanner = if (LocalInspectionMode.current) painterResource(R.drawable.img_creator_banner) else null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF0A0A0F))
            ) {
                AsyncImage(
                    model = R.drawable.img_creator_banner,
                    contentDescription = "Free Fire Sensitivity Hub esports banner",
                    placeholder = previewBanner,
                    error = previewBanner,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 11f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color(0xCC07070A),
                                0.5f to Color(0x9907070A),
                                1f to Color(0xF507070A)
                            )
                        )
                )
                AnimatedEmberOverlay(modifier = Modifier.matchParentSize())

                Column(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SpecBadge(label = stringResource(R.string.creator_branding), accent = GoldBright)
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                                .testTag("home_theme_toggle")
                        ) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = if (isDarkMode) "Switch to light mode" else "Switch to dark mode",
                                tint = GoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column {
                        BrandAccentBar()
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "FREE FIRE",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = ChakraPetchFamily,
                                fontSize = 26.sp,
                                letterSpacing = 2.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "SENSITIVITY HUB",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = ChakraPetchFamily,
                                fontSize = 28.sp,
                                letterSpacing = 1.6.sp
                            ),
                            color = GoldPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.4.sp),
                            color = NeonOrange
                        )
                    }
                }
            }
        }

        // Primary CTAs
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldNeonButton(
                    text = stringResource(R.string.cta_start_now),
                    testTag = "home_start_now_button",
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = Color(0xFF140D00),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = onStartNow
                )
                NeonOutlineButton(
                    text = stringResource(R.string.cta_search_phone),
                    testTag = "home_search_phone_button",
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = onSearchPhone
                )
            }
        }

        // Live Stats Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile(
                    value = "$totalDevices+",
                    label = "Devices",
                    accent = GoldPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = "$savedCount",
                    label = "Saved",
                    accent = NeonOrange,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = "$postsCount",
                    label = "Posts",
                    accent = NeonCrimson,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Active Device Preview Card
        item {
            TacticalCard(
                onClick = onOpenGenerator,
                borderColor = GoldPrimary.copy(alpha = 0.5f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_active_device_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.PhoneAndroid,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "ACTIVE SETUP",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = activeProfile.device.fullName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${activeProfile.ramGb}GB • ${activeProfile.device.refreshRateHz}Hz • ${activeProfile.playstyle.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Open generator",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniMetric("GEN", activeProfile.numbers.general, GoldPrimary, Modifier.weight(1f))
                    MiniMetric("RED", activeProfile.numbers.redDot, NeonOrange, Modifier.weight(1f))
                    MiniMetric("2X", activeProfile.numbers.scope2x, NeonCrimson, Modifier.weight(1f))
                    MiniMetric("4X", activeProfile.numbers.scope4x, GoldPrimary, Modifier.weight(1f))
                }
            }
        }

        // Brand Explorer Row
        item {
            SectionHeader(
                title = "Browse Brands",
                subtitle = "${brands.size} popular brands ready to tune"
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                brands.forEach { brand ->
                    Surface(
                        onClick = { onBrandClick(brand) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("home_brand_$brand")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = brand,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Live Announcement & Tip Card (Admin-editable!)
        item {
            TacticalCard(
                borderColor = NeonOrange.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.Campaign,
                        contentDescription = null,
                        tint = NeonOrange,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = content.headline.uppercase(),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = NeonOrange
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = content.announcement,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (content.featuredTip.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                            .padding(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Rounded.TipsAndUpdates,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = content.featuredTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = content.creatorNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Quick Tools Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TacticalCard(
                    onClick = onOpenGenerator,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = GoldPrimary)
                    Spacer(Modifier.height(8.dp))
                    Text("Generator", style = MaterialTheme.typography.titleMedium)
                    Text("One-tap tune", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TacticalCard(
                    onClick = onOpenCompare,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.CompareArrows, contentDescription = null, tint = NeonOrange)
                    Spacer(Modifier.height(8.dp))
                    Text("Compare", style = MaterialTheme.typography.titleMedium)
                    Text("2 profiles", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Disclaimers
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DisclaimerPill(text = stringResource(R.string.disclaimer_starting_point), warning = true)
                DisclaimerPill(text = stringResource(R.string.disclaimer_non_affiliation), warning = false)
            }
        }
    }
}

@Composable
private fun StatTile(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    TacticalCard(
        borderColor = accent.copy(alpha = 0.35f),
        contentPadding = PaddingValues(12.dp),
        modifier = modifier
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFamily = ChakraPetchFamily,
                fontSize = 24.sp
            ),
            color = accent
        )
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MiniMetric(
    label: String,
    value: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$value",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
