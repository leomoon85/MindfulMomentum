package com.mindfulmomentum.app.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mindfulmomentum.app.data.local.EvidenceLevel
import com.mindfulmomentum.app.ui.theme.MindfulTheme

@Composable
fun CalmCard(
    modifier: Modifier = Modifier,
    containerColor: androidx.compose.ui.graphics.Color = MindfulTheme.colors.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, MindfulTheme.colors.border)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

@Composable
fun StarBalancePill(
    balance: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MindfulTheme.colors
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(c.starSoft)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = "Stars",
            tint = c.star,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = balance.toString(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.SemiBold
            ),
            color = c.textPrimary
        )
    }
}

@Composable
fun EvidenceBadgePill(
    level: EvidenceLevel,
    modifier: Modifier = Modifier
) {
    val c = MindfulTheme.colors
    val (bg, fg) = when (level) {
        EvidenceLevel.ESTABLISHED -> c.sageSoft to c.sage
        EvidenceLevel.EMERGING -> c.slateSoft to c.slate
        EvidenceLevel.PRELIMINARY -> c.starSoft to c.star
    }
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = level.badgeLabel,
            style = MaterialTheme.typography.labelMedium,
            color = fg
        )
    }
}

@Composable
fun BreathingRing(
    reducedMotion: Boolean,
    size: Dp = 156.dp,
    modifier: Modifier = Modifier
) {
    val c = MindfulTheme.colors
    val scale = if (reducedMotion) {
        0.78f
    } else {
        val transition = rememberInfiniteTransition(label = "breathing_ring")
        val animated by transition.animateFloat(
            initialValue = 0.62f,
            targetValue = 0.96f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 2000,
                    easing = CubicBezierEasing(0.37f, 0f, 0.63f, 1f)
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ring_scale"
        )
        animated
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val maxR = this.size.minDimension / 2f
            drawCircle(
                color = c.sageSoft.copy(alpha = 0.55f),
                radius = maxR * scale,
                center = center
            )
            drawCircle(
                color = c.sage.copy(alpha = 0.35f),
                radius = maxR * scale,
                center = center,
                style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(
                color = c.sage.copy(alpha = 0.18f),
                radius = maxR * 0.42f,
                center = center
            )
        }
    }
}

@Composable
fun TrendPill(text: String, modifier: Modifier = Modifier) {
    val c = MindfulTheme.colors
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(c.slateSoft)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = c.slate
        )
    }
}

@Composable
fun ScreenHeaderRow(
    title: String,
    subtitle: String? = null,
    trailing: @Composable () -> Unit
) {
    val c = MindfulTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = c.textPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textSecondary
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        trailing()
    }
}
