package dev.anilbeesetti.nextplayer.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.anilbeesetti.nextplayer.core.ui.theme.SeekbarStyle
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.sin

private const val SEGMENT_COUNT = 24

/**
 * Material3 [Slider] with a custom track and thumb per [SeekbarStyle]. It keeps the slider's own
 * gesture, semantics and focus handling, so seeking behaves exactly like the default seekbar.
 * [SeekbarStyle.DEFAULT] falls back to the thin line look; callers that want the original
 * seekbar draw their own for that style.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StyledSeekSlider(
    style: SeekbarStyle,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onValueChangeFinished: () -> Unit = {},
    isFocused: Boolean = false,
    trackModifier: Modifier = Modifier,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveColor: Color = Color.White.copy(alpha = 0.35f),
) {
    val rowHeight = if (style == SeekbarStyle.WAVY) 32.dp else 28.dp
    Slider(
        value = value.coerceIn(valueRange.start, valueRange.endInclusive),
        valueRange = valueRange,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        modifier = modifier.height(rowHeight),
        thumb = { StyledThumb(style = style, activeColor = activeColor, isFocused = isFocused) },
        track = { sliderState ->
            val trackHeight: Dp = when (style) {
                SeekbarStyle.THICK_BAR -> 14.dp
                SeekbarStyle.WAVY -> 20.dp
                SeekbarStyle.SEGMENTED -> 10.dp
                SeekbarStyle.DOT_THUMB -> 4.dp
                else -> 2.dp
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(trackHeight)
                    .then(trackModifier),
            ) {
                val fraction = sliderState.playedFraction()
                when (style) {
                    SeekbarStyle.THICK_BAR -> drawBar(fraction, activeColor, inactiveColor)
                    SeekbarStyle.WAVY -> drawWave(fraction, activeColor, inactiveColor)
                    SeekbarStyle.SEGMENTED -> drawSegments(fraction, activeColor, inactiveColor)
                    else -> drawBar(fraction, activeColor, inactiveColor)
                }
            }
        },
    )
}

@Composable
private fun StyledThumb(style: SeekbarStyle, activeColor: Color, isFocused: Boolean) {
    when (style) {
        SeekbarStyle.THICK_BAR -> Box(
            modifier = Modifier
                .padding(horizontal = 2.dp)
                .size(width = if (isFocused) 8.dp else 5.dp, height = 24.dp)
                .background(Color.White, RoundedCornerShape(50)),
        )

        SeekbarStyle.WAVY -> Box(
            modifier = Modifier
                .size(if (isFocused) 18.dp else 14.dp)
                .background(activeColor, CircleShape),
        )

        SeekbarStyle.DOT_THUMB -> Box(
            modifier = Modifier
                .size(if (isFocused) 26.dp else 22.dp)
                .background(Color.White, CircleShape)
                .padding(4.dp)
                .background(activeColor, CircleShape),
        )

        SeekbarStyle.SEGMENTED -> Box(
            modifier = Modifier
                .padding(horizontal = 2.dp)
                .size(width = 4.dp, height = if (isFocused) 22.dp else 18.dp)
                .background(Color.White, RoundedCornerShape(50)),
        )

        else -> Box(
            modifier = Modifier
                .size(if (isFocused) 14.dp else 10.dp)
                .background(activeColor, CircleShape),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
private fun SliderState.playedFraction(): Float {
    val range = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: return 0f
    return ((value - valueRange.start) / range).coerceIn(0f, 1f)
}

private fun DrawScope.drawBar(fraction: Float, active: Color, inactive: Color) {
    val radius = CornerRadius(size.height / 2f, size.height / 2f)
    drawRoundRect(color = inactive, size = size, cornerRadius = radius)
    if (fraction > 0f) {
        drawRoundRect(
            color = active,
            size = Size(width = size.width * fraction, height = size.height),
            cornerRadius = radius,
        )
    }
}

private fun DrawScope.drawWave(fraction: Float, active: Color, inactive: Color) {
    val stroke = 3.dp.toPx()
    val midY = size.height / 2f
    val playedX = size.width * fraction
    drawLine(
        color = inactive,
        start = Offset(playedX, midY),
        end = Offset(size.width, midY),
        strokeWidth = stroke,
        cap = StrokeCap.Round,
    )
    if (playedX <= 0f) return
    val amplitude = 4.dp.toPx()
    val wavelength = 18.dp.toPx()
    val step = 3.dp.toPx()
    val path = Path().apply {
        moveTo(0f, midY)
        var x = step
        while (x < playedX) {
            lineTo(x, midY + amplitude * sin(2.0 * PI * x / wavelength).toFloat())
            x += step
        }
        lineTo(playedX, midY)
    }
    drawPath(path = path, color = active, style = Stroke(width = stroke, cap = StrokeCap.Round))
}

private fun DrawScope.drawSegments(fraction: Float, active: Color, inactive: Color) {
    val gap = 3.dp.toPx()
    val segmentWidth = ((size.width - gap * (SEGMENT_COUNT - 1)) / SEGMENT_COUNT).coerceAtLeast(1f)
    val activeCount = ceil(fraction * SEGMENT_COUNT).toInt()
    val radius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
    for (index in 0 until SEGMENT_COUNT) {
        drawRoundRect(
            color = if (index < activeCount) active else inactive,
            topLeft = Offset(index * (segmentWidth + gap), 0f),
            size = Size(segmentWidth, size.height),
            cornerRadius = radius,
        )
    }
}
