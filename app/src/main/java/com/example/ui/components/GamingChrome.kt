package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonOrange
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

@Composable
fun AnimatedEmberOverlay(modifier: Modifier = Modifier) {
    val particles = remember {
        val rng = Random(42)
        List(28) {
            EmberParticle(
                x = rng.nextFloat(),
                startY = rng.nextFloat(),
                speed = 0.08f + rng.nextFloat() * 0.14f,
                radius = 1.6f + rng.nextFloat() * 3.0f,
                isCrimson = rng.nextFloat() > 0.65f,
                phase = rng.nextFloat() * 6.28f
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "embers")
    val tick by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "emberTick"
    )
    val sweepAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radarSweep"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w * 0.5f, h * 0.34f)
        val ringR = w.coerceAtMost(h) * 0.38f

        // Subtle rotating tactical crosshair arcs
        drawCircle(
            color = GoldPrimary.copy(alpha = 0.08f),
            radius = ringR,
            center = center,
            style = Stroke(width = 1.2f)
        )
        drawArc(
            color = GoldPrimary.copy(alpha = 0.22f),
            startAngle = sweepAngle,
            sweepAngle = 48f,
            useCenter = false,
            topLeft = Offset(center.x - ringR, center.y - ringR),
            size = androidx.compose.ui.geometry.Size(ringR * 2f, ringR * 2f),
            style = Stroke(width = 2.5f, cap = StrokeCap.Round)
        )
        drawArc(
            color = NeonCrimson.copy(alpha = 0.22f),
            startAngle = sweepAngle + 180f,
            sweepAngle = 32f,
            useCenter = false,
            topLeft = Offset(center.x - ringR * 0.78f, center.y - ringR * 0.78f),
            size = androidx.compose.ui.geometry.Size(ringR * 1.56f, ringR * 1.56f),
            style = Stroke(width = 2f, cap = StrokeCap.Round)
        )

        // Drifting golden & crimson embers
        particles.forEach { p ->
            val progress = (p.startY - tick * p.speed * 3.2f) % 1f
            val yFrac = if (progress < 0f) progress + 1f else progress
            val sway = sin((tick * 6.28f + p.phase).toDouble()).toFloat() * 14f
            val px = p.x * w + sway
            val py = yFrac * h
            val alpha = (1f - kotlin.math.abs(yFrac - 0.55f) * 1.6f).coerceIn(0f, 0.85f)
            val color = if (p.isCrimson) NeonOrange else GoldBright
            drawCircle(
                color = color.copy(alpha = alpha * 0.7f),
                radius = p.radius,
                center = Offset(px, py)
            )
        }
    }
}

private data class EmberParticle(
    val x: Float,
    val startY: Float,
    val speed: Float,
    val radius: Float,
    val isCrimson: Boolean,
    val phase: Float
)

@Composable
fun GoldNeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "gold_button",
    leadingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true
) {
    val brush = if (enabled) {
        Brush.horizontalGradient(listOf(GoldDeep, GoldPrimary, NeonOrange))
    } else {
        Brush.horizontalGradient(listOf(Color.Gray.copy(alpha = 0.4f), Color.Gray.copy(alpha = 0.4f)))
    }
    Box(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(brush)
            .testTag(testTag)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = ChakraPetchFamily,
                    fontSize = 15.sp,
                    letterSpacing = 1.1.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color(0xFF140D00)
            )
        }
    }
}

@Composable
fun NeonOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "outline_button",
    accent: Color = MaterialTheme.colorScheme.primary,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.08f),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.6f)),
        modifier = modifier
            .height(54.dp)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 18.dp)
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = ChakraPetchFamily,
                    fontSize = 14.sp,
                    letterSpacing = 0.9.sp
                ),
                color = accent
            )
        }
    }
}

@Composable
fun TacticalCard(
    modifier: Modifier = Modifier,
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(18.dp),
            color = backgroundColor,
            border = BorderStroke(1.dp, borderColor),
            tonalElevation = 2.dp,
            modifier = modifier
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = backgroundColor,
            border = BorderStroke(1.dp, borderColor),
            tonalElevation = 2.dp,
            modifier = modifier
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun SpecBadge(
    label: String,
    accent: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Surface(
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun DisclaimerPill(
    text: String,
    warning: Boolean = true,
    modifier: Modifier = Modifier
) {
    val accent = if (warning) NeonOrange else MaterialTheme.colorScheme.primary
    Surface(
        color = accent.copy(alpha = 0.11f),
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (warning) Icons.Rounded.WarningAmber else Icons.Rounded.Info,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
fun SensitivityGaugeRow(
    label: String,
    value: Int,
    accent: Color,
    editable: Boolean = false,
    onAdjust: (Int) -> Unit = {},
    testTagPrefix: String = "sensi"
) {
    val animatedFraction by animateFloatAsState(
        targetValue = (value / 200f).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "gauge_$label"
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (editable) {
                    IconButton(
                        onClick = { onAdjust((value - 2).coerceAtLeast(0)) },
                        modifier = Modifier.testTag("${testTagPrefix}_dec_$label")
                    ) {
                        Icon(
                            Icons.Rounded.Remove,
                            contentDescription = "Decrease $label",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = "$value",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = ChakraPetchFamily,
                        fontSize = 22.sp
                    ),
                    color = accent
                )
                Text(
                    text = "/200",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 2.dp, top = 4.dp)
                )
                if (editable) {
                    IconButton(
                        onClick = { onAdjust((value + 2).coerceAtMost(200)) },
                        modifier = Modifier.testTag("${testTagPrefix}_inc_$label")
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = "Increase $label",
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(accent.copy(alpha = 0.7f), accent, NeonOrange.copy(alpha = 0.9f))
                        )
                    )
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = ChakraPetchFamily,
                    letterSpacing = 0.8.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun BrandAccentBar(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(42.dp)
            .height(3.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Brush.horizontalGradient(listOf(GoldPrimary, NeonOrange, NeonCrimson)))
    )
}
