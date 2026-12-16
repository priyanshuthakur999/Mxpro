package dev.anilbeesetti.nextplayer.feature.player.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import dev.anilbeesetti.nextplayer.core.ui.theme.GestureIndicatorStyle

private const val NORMAL_MAX = 100
private const val FILL_ANIMATION_MILLIS = 90
private const val STEP_SIZE = 10
private val BoostColor = Color(0xFFFC6E6E)

/** Picks the indicator for the chosen [style]; the default style is the original side bar. */
@Composable
internal fun StyledGestureIndicator(
    style: GestureIndicatorStyle,
    icon: Painter,
    value: Int,
    maxValue: Int = NORMAL_MAX,
) {
    when (style) {
        GestureIndicatorStyle.DEFAULT -> VerticalProgressView(
            value = value,
            maxValue = maxValue,
            icon = icon,
        )

        GestureIndicatorStyle.PILL -> PillGestureIndicator(icon = icon, value = value, maxValue = maxValue)
        GestureIndicatorStyle.RING -> RingGestureIndicator(icon = icon, value = value, maxValue = maxValue)
        GestureIndicatorStyle.STEPS -> StepsGestureIndicator(icon = icon, value = value, maxValue = maxValue)
        GestureIndicatorStyle.MINIMAL_TEXT -> MinimalTextGestureIndicator(icon = icon, value = value, maxValue = maxValue)
        GestureIndicatorStyle.MINIMAL_BAR -> MinimalBarGestureIndicator(value = value, maxValue = maxValue)
    }
}

/** Thick translucent pill that fills from the bottom, with the icon sitting at its foot (iOS). */
@Composable
private fun PillGestureIndicator(icon: Painter, value: Int, maxValue: Int) {
    val fraction = animateFloatAsState(
        targetValue = value.coerceIn(0, maxValue).toFloat() / maxValue.toFloat(),
        animationSpec = tween(durationMillis = FILL_ANIMATION_MILLIS),
        label = "gesture_pill_fill",
    )
    val boosting = maxValue > NORMAL_MAX && value > NORMAL_MAX
    val fillColor = if (boosting) BoostColor else Color.White.copy(alpha = 0.95f)
    // The icon sits on the fill once the fill reaches it, so it flips to a dark tint.
    val iconOnFill by remember { derivedStateOf { fraction.value > 0.14f } }
    val iconTint = if (iconOnFill) Color.Black.copy(alpha = 0.65f) else Color.White

    Box(
        modifier = Modifier
            .size(width = 56.dp, height = 190.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.38f))
            // Reading the animation while drawing avoids a recomposition on every frame.
            .drawBehind {
                val fillHeight = size.height * fraction.value
                drawRect(
                    color = fillColor,
                    topLeft = Offset(0f, size.height - fillHeight),
                    size = Size(size.width, fillHeight),
                )
            },
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
                .size(24.dp),
        )
    }
}

/** Round gauge: the arc grows clockwise from the top, with the icon and value in the middle. */
@Composable
private fun RingGestureIndicator(icon: Painter, value: Int, maxValue: Int) {
    val fraction = animateFloatAsState(
        targetValue = value.coerceIn(0, maxValue).toFloat() / maxValue.toFloat(),
        animationSpec = tween(durationMillis = FILL_ANIMATION_MILLIS),
        label = "gesture_ring_fill",
    )
    val boosting = maxValue > NORMAL_MAX && value > NORMAL_MAX
    val arcColor = if (boosting) BoostColor else Color.White
    val trackColor = Color.White.copy(alpha = 0.22f)

    Box(
        modifier = Modifier
            .size(104.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.38f)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(84.dp)) {
            val strokeWidth = 8.dp.toPx()
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth),
            )
            if (fraction.value > 0f) {
                drawArc(
                    color = arcColor,
                    startAngle = -90f,
                    sweepAngle = 360f * fraction.value,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = value.coerceIn(0, maxValue).toString(),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
            )
        }
    }
}

/** One small block per 10 points, like the system volume bar; blocks in the boost range turn red. */
@Composable
private fun StepsGestureIndicator(icon: Painter, value: Int, maxValue: Int) {
    val steps = (maxValue / STEP_SIZE).coerceAtLeast(1)
    val filled = (value.coerceIn(0, maxValue) + STEP_SIZE - 1) / STEP_SIZE
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.Black.copy(alpha = 0.38f))
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        for (step in steps downTo 1) {
            val active = step <= filled
            val color = when {
                !active -> Color.White.copy(alpha = 0.22f)
                step * STEP_SIZE > NORMAL_MAX -> BoostColor
                else -> Color.White
            }
            Box(
                modifier = Modifier
                    .size(width = 28.dp, height = 8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color),
            )
        }
        Icon(
            painter = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.padding(top = 6.dp).size(22.dp),
        )
    }
}

/** Small pill with just the icon and the number. */
@Composable
private fun MinimalTextGestureIndicator(icon: Painter, value: Int, maxValue: Int) {
    val boosting = maxValue > NORMAL_MAX && value > NORMAL_MAX
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.38f))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = value.coerceIn(0, maxValue).toString(),
            style = MaterialTheme.typography.labelLarge,
            color = if (boosting) BoostColor else Color.White,
        )
    }
}

/** Only a thin line that fills from the bottom, with no icon and no background. */
@Composable
private fun MinimalBarGestureIndicator(value: Int, maxValue: Int) {
    val fraction = animateFloatAsState(
        targetValue = value.coerceIn(0, maxValue).toFloat() / maxValue.toFloat(),
        animationSpec = tween(durationMillis = FILL_ANIMATION_MILLIS),
        label = "gesture_line_fill",
    )
    val boosting = maxValue > NORMAL_MAX && value > NORMAL_MAX
    val fillColor = if (boosting) BoostColor else Color.White
    Box(
        modifier = Modifier
            .size(width = 4.dp, height = 140.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.25f))
            .drawBehind {
                val fillHeight = size.height * fraction.value
                drawRect(
                    color = fillColor,
                    topLeft = Offset(0f, size.height - fillHeight),
                    size = Size(size.width, fillHeight),
                )
            },
    )
}
