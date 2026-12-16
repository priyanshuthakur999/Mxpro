package dev.anilbeesetti.nextplayer.feature.style

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.components.ListSectionTitle
import dev.anilbeesetti.nextplayer.core.ui.components.LocalNavigationBottomPadding
import dev.anilbeesetti.nextplayer.core.ui.components.NextTopAppBar
import dev.anilbeesetti.nextplayer.core.ui.components.StyledSeekSlider
import dev.anilbeesetti.nextplayer.core.ui.theme.SeekbarStyle
import dev.anilbeesetti.nextplayer.core.ui.theme.StyleFont
import dev.anilbeesetti.nextplayer.core.ui.theme.StylePalette
import dev.anilbeesetti.nextplayer.core.ui.theme.StylePalettes
import dev.anilbeesetti.nextplayer.core.ui.theme.StyleState
import dev.anilbeesetti.nextplayer.core.ui.theme.glassSurface
import dev.anilbeesetti.nextplayer.core.ui.theme.supportsWindowBlur

@Composable
fun StyleScreen() {
    Scaffold(
        topBar = {
            NextTopAppBar(
                title = stringResource(R.string.style),
                fontWeight = FontWeight.Bold,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) { scaffoldPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = scaffoldPadding.calculateTopPadding())
                .padding(horizontal = 16.dp),
        ) {
            PreviewCard()

            ListSectionTitle(text = "Theme")
            PaletteGrid()

            ListSectionTitle(text = "Accent colour")
            AccentSection()

            ListSectionTitle(text = "Shape")
            LabeledSlider(
                label = "Corner roundness",
                valueText = "${(StyleState.shapeScale * 100).toInt()}%",
                value = StyleState.shapeScale,
                range = 0f..2f,
                onChange = StyleState::setShapeScale,
            )

            ListSectionTitle(text = "Text")
            LabeledSlider(
                label = "Text size",
                valueText = "${(StyleState.fontScale * 100).toInt()}%",
                value = StyleState.fontScale,
                range = 0.8f..1.3f,
                onChange = StyleState::setFontScale,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp),
            ) {
                StyleFont.entries.forEach { option ->
                    FilterChip(
                        selected = StyleState.font == option,
                        onClick = { StyleState.setFont(option) },
                        label = { Text(text = option.label) },
                    )
                }
            }

            ListSectionTitle(text = stringResource(R.string.dynamic_video_color))
            SwitchRow(
                title = stringResource(R.string.dynamic_video_color),
                description = stringResource(R.string.dynamic_video_color_desc),
                checked = StyleState.dynamicVideoColor,
                onCheckedChange = StyleState::applyDynamicVideoColor,
            )

            ListSectionTitle(text = stringResource(R.string.seekbar_style))
            SeekbarSection()

            ListSectionTitle(text = stringResource(R.string.amoled_black))
            SwitchRow(
                title = stringResource(R.string.amoled_black),
                description = stringResource(R.string.amoled_black_desc),
                checked = StyleState.amoledBlack,
                onCheckedChange = StyleState::applyAmoledBlack,
            )

            ListSectionTitle(text = stringResource(R.string.glass_mode))
            GlassSection()

            OutlinedButton(
                onClick = StyleState::reset,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
            ) {
                Text(text = "Reset style")
            }
            Spacer(
                modifier = Modifier.height(
                    scaffoldPadding.calculateBottomPadding() +
                        LocalNavigationBottomPadding.current + 32.dp,
                ),
            )
        }
    }
}

@Composable
private fun PreviewCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Live preview",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Every change applies instantly across the whole app.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 12.dp),
            ) {
                Button(onClick = {}) { Text(text = "Primary") }
                OutlinedButton(onClick = {}) { Text(text = "Outline") }
                Switch(checked = true, onCheckedChange = {})
            }
        }
    }
}

@Composable
private fun PaletteGrid() {
    val darkUi = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PaletteSwatch(
            name = "Default",
            background = MaterialTheme.colorScheme.surfaceContainerHighest,
            dot = MaterialTheme.colorScheme.primary,
            selected = StyleState.paletteId == StylePalettes.DEFAULT_ID,
            onClick = { StyleState.setPalette(StylePalettes.DEFAULT_ID) },
        )
        StylePalettes.all.forEach { palette: StylePalette ->
            val colors = if (darkUi) palette.dark else palette.light
            PaletteSwatch(
                name = palette.name,
                background = colors.background,
                dot = colors.primary,
                selected = StyleState.paletteId == palette.id,
                onClick = { StyleState.setPalette(palette.id) },
            )
        }
    }
}

@Composable
private fun PaletteSwatch(
    name: String,
    background: Color,
    dot: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(76.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(64.dp)
                .clip(MaterialTheme.shapes.large)
                .background(background)
                .border(
                    border = BorderStroke(if (selected) 3.dp else 1.dp, borderColor),
                    shape = MaterialTheme.shapes.large,
                )
                .clickable(onClick = onClick),
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(dot),
            )
        }
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun AccentSection() {
    val enabled = StyleState.accentHue >= 0f
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "Custom accent",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = enabled,
            onCheckedChange = { on ->
                StyleState.setAccentHue(if (on) 200f else StyleState.NO_ACCENT)
            },
        )
    }
    if (enabled) {
        LabeledSlider(
            label = "Hue",
            valueText = "${StyleState.accentHue.toInt()}°",
            value = StyleState.accentHue,
            range = 0f..360f,
            onChange = StyleState::setAccentHue,
        )
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
        )
    }
}

@Composable
private fun SwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SeekbarSection() {
    var previewValue by remember { mutableFloatStateOf(0.4f) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SeekbarStyle.entries.forEach { option ->
            FilterChip(
                selected = StyleState.seekbarStyle == option,
                onClick = { StyleState.applySeekbarStyle(option) },
                label = { Text(text = stringResource(option.labelRes)) },
            )
        }
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.seekbar_preview),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (StyleState.seekbarStyle == SeekbarStyle.DEFAULT) {
                Slider(
                    value = previewValue,
                    onValueChange = { previewValue = it },
                    modifier = Modifier.padding(top = 8.dp),
                )
            } else {
                StyledSeekSlider(
                    style = StyleState.seekbarStyle,
                    value = previewValue,
                    valueRange = 0f..1f,
                    onValueChange = { previewValue = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                )
            }
        }
    }
}

@Composable
private fun GlassSection() {
    SwitchRow(
        title = stringResource(R.string.glass_mode),
        description = stringResource(R.string.glass_mode_desc),
        checked = StyleState.glassMode,
        onCheckedChange = StyleState::applyGlassMode,
    )
    if (StyleState.glassMode) {
        LabeledSlider(
            label = stringResource(R.string.glass_intensity),
            valueText = "${(StyleState.glassIntensity * 100).toInt()}%",
            value = StyleState.glassIntensity,
            range = 0f..1f,
            onChange = StyleState::applyGlassIntensity,
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary,
                        ),
                    ),
                ),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(180.dp)
                    .height(48.dp)
                    .glassSurface(shape = RoundedCornerShape(24.dp)),
            ) {
                Text(text = stringResource(R.string.glass_mode), color = Color.White)
            }
        }
        if (!supportsWindowBlur(LocalContext.current)) {
            Text(
                text = stringResource(R.string.glass_blur_unavailable),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}
