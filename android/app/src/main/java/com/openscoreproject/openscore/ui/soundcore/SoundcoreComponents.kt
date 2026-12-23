package com.openscoreproject.openscore.ui.soundcore

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.openscoreproject.openscore.R

@Composable
fun SoundcoreCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .then(onClick?.let { Modifier.clickable(onClick = it) } ?: Modifier)
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun SoundcoreNavCard(
    @DrawableRes icon: Int,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
) {
    SoundcoreCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(26.dp),
            )
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            ChevronRight()
        }
    }
}

@Composable
fun SoundcoreToggleCard(
    @DrawableRes icon: Int,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    SoundcoreCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(26.dp),
            )
            Spacer(Modifier.width(18.dp))
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    checkedBorderColor = Color.Transparent,
                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurface,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    uncheckedBorderColor = Color.Transparent,
                ),
            )
        }
    }
}

@Composable
fun ChevronRight(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(modifier.size(18.dp)) {
        val stroke = 2.dp.toPx()
        drawLine(
            color = color,
            start = Offset(size.width * 0.32f, size.height * 0.18f),
            end = Offset(size.width * 0.68f, size.height * 0.5f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(size.width * 0.68f, size.height * 0.5f),
            end = Offset(size.width * 0.32f, size.height * 0.82f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun BatteryIndicator(
    label: String,
    percentText: String?,
    isCharging: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val percent = percentText?.filter(Char::isDigit)?.toIntOrNull()?.coerceIn(0, 100)
    val fraction = (percent ?: 0) / 100f
    val outlineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
    val fillColor = MaterialTheme.colorScheme.primary
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (label.isNotEmpty()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Canvas(Modifier.width(26.dp).height(13.dp)) {
            val stroke = 1.2.dp.toPx()
            val bodyWidth = size.width * 0.86f
            val bodyHeight = size.height
            drawRoundRect(
                color = outlineColor,
                size = Size(bodyWidth, bodyHeight),
                cornerRadius = CornerRadius(bodyHeight * 0.3f),
                style = Stroke(width = stroke),
            )
            drawRoundRect(
                color = outlineColor,
                topLeft = Offset(bodyWidth + stroke, bodyHeight * 0.32f),
                size = Size(size.width - bodyWidth - stroke, bodyHeight * 0.36f),
                cornerRadius = CornerRadius(stroke),
            )
            if (fraction > 0f) {
                val inset = stroke + 1.dp.toPx()
                drawRoundRect(
                    color = fillColor,
                    topLeft = Offset(inset, inset),
                    size = Size((bodyWidth - inset * 2) * fraction, bodyHeight - inset * 2),
                    cornerRadius = CornerRadius(bodyHeight * 0.18f),
                )
            }
        }
        Text(
            text = percentText ?: "--",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (isCharging) {
            Text(
                text = "⚡",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
fun EarbudsArt(
    modifier: Modifier = Modifier,
    leftActive: Boolean = true,
    rightActive: Boolean = true,
) {
    val activeColor = MaterialTheme.colorScheme.onSurface
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val accentColor = MaterialTheme.colorScheme.primary
    Canvas(modifier) {
        val unit = size.minDimension
        drawEarbud(
            center = Offset(size.width * 0.36f, size.height * 0.44f),
            unit = unit,
            rotation = -16f,
            bodyColor = if (leftActive) activeColor else inactiveColor,
            accentColor = accentColor,
            showAccent = leftActive,
        )
        drawEarbud(
            center = Offset(size.width * 0.64f, size.height * 0.38f),
            unit = unit,
            rotation = 16f,
            bodyColor = if (rightActive) activeColor else inactiveColor,
            accentColor = accentColor,
            showAccent = rightActive,
        )
    }
}

private fun DrawScope.drawEarbud(
    center: Offset,
    unit: Float,
    rotation: Float,
    bodyColor: Color,
    accentColor: Color,
    showAccent: Boolean,
) {
    rotate(rotation, pivot = center) {
        val stemWidth = unit * 0.10f
        val stemHeight = unit * 0.30f
        drawRoundRect(
            color = bodyColor,
            topLeft = Offset(center.x - stemWidth / 2f, center.y),
            size = Size(stemWidth, stemHeight),
            cornerRadius = CornerRadius(stemWidth / 2f),
        )
        drawCircle(color = bodyColor, radius = unit * 0.105f, center = center)
        drawCircle(
            color = if (showAccent) accentColor else bodyColor.copy(alpha = 0.5f),
            radius = unit * 0.042f,
            center = Offset(center.x, center.y - unit * 0.012f),
        )
    }
}

@Composable
fun SoundcoreSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(4.dp),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (selected) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent,
                    )
                    .clickable { onSelected(index) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

@Composable
fun ConnectingScreen(onBack: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "connecting")
    val glowAlpha by transition.animateFloat(
        initialValue = 0.16f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowAlpha",
    )
    val dotPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "dotPhase",
    )
    val dots = ".".repeat((dotPhase.toInt() % 3) + 1)

    // Geometry intentionally mirrors the home hero (top bar offset, 230dp hero box,
    // 160dp art) so the swap to the device home does not jump.
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onBack?.invoke() }, enabled = onBack != null) {
                Icon(
                    painter = painterResource(R.drawable.arrow_back_24px),
                    contentDescription = stringResource(R.string.back),
                )
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = {}, enabled = false) {
                Icon(painterResource(R.drawable.headphones_24px), contentDescription = null)
            }
            IconButton(onClick = {}, enabled = false) {
                Icon(painterResource(R.drawable.settings_24px), contentDescription = null)
            }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(230.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .size(210.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = glowAlpha),
                                Color.Transparent,
                            ),
                        ),
                        shape = CircleShape,
                    ),
            )
            EarbudsArt(Modifier.size(160.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.connecting) + dots,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        }
    }
}
