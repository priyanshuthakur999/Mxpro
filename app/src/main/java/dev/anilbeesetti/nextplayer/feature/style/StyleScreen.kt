package dev.anilbeesetti.nextplayer.feature.style

import dev.anilbeesetti.nextplayer.feature.player.LayoutEditorActivity
import dev.anilbeesetti.nextplayer.core.ui.designsystem.NextIcons
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.components.ListSectionTitle
import dev.anilbeesetti.nextplayer.core.ui.components.LocalNavigationBottomPadding
import dev.anilbeesetti.nextplayer.core.ui.components.NextTopAppBar
import dev.anilbeesetti.nextplayer.core.ui.components.StyledSeekSlider
import dev.anilbeesetti.nextplayer.core.ui.theme.ControlStyle
import dev.anilbeesetti.nextplayer.core.ui.theme.FolderCardStyle
import dev.anilbeesetti.nextplayer.core.ui.theme.GestureIndicatorStyle
import dev.anilbeesetti.nextplayer.core.ui.theme.NavTab
import dev.anilbeesetti.nextplayer.core.ui.theme.PlayerControl
import dev.anilbeesetti.nextplayer.core.ui.theme.SeekbarStyle
import dev.anilbeesetti.nextplayer.core.ui.theme.StyleFont
import dev.anilbeesetti.nextplayer.core.ui.theme.StylePalette
import dev.anilbeesetti.nextplayer.core.ui.theme.StylePalettes
import dev.anilbeesetti.nextplayer.core.ui.theme.StyleState
import dev.anilbeesetti.nextplayer.core.ui.theme.glassSurface
import dev.anilbeesetti.nextplayer.core.ui.theme.supportsWindowBlur

@Composable
fun StyleScreen(onNavigateUp: (() -> Unit)? = null) {
    Scaffold(
        topBar = {
            NextTopAppBar(
                title = stringResource(R.string.style),
                fontWeight = FontWeight.Bold,
                navigationIcon = {
                    if (onNavigateUp != null) {
                        IconButton(onClick = onNavigateUp) {
                            Icon(imageVector = NextIcons.ArrowBack, contentDescription = null)
                        }
                    }
                },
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

            ListSectionTitle(text = stringResource(R.string.style_theme))
            PaletteGrid()

            ListSectionTitle(text = stringResource(R.string.style_accent))
            AccentSection()

            ListSectionTitle(text = stringResource(R.string.style_shape))
            LabeledSlider(
                label = stringResource(R.string.style_corner_roundness),
                valueText = { "${(it * 100).toInt()}%" },
                value = StyleState.shapeScale,
                range = 0f..2f,
                onChange = StyleState::applyShapeScale,
            )

            ListSectionTitle(text = stringResource(R.string.style_text))
            LabeledSlider(
                label = stringResource(R.string.style_text_size),
                valueText = { "${(it * 100).toInt()}%" },
                value = StyleState.fontScale,
                range = 0.8f..1.3f,
                onChange = StyleState::applyFontScale,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp),
            ) {
                StyleFont.entries.forEach { option ->
                    FilterChip(
                        selected = StyleState.font == option,
                        onClick = { StyleState.applyFont(option) },
                        label = { Text(text = stringResource(option.labelRes)) },
                    )
                }
            }

            SwitchRow(
                title = stringResource(R.string.amoled_black),
                description = stringResource(R.string.amoled_black_desc),
                checked = StyleState.amoledBlack,
                onCheckedChange = StyleState::applyAmoledBlack,
            )

            SwitchRow(
                title = stringResource(R.string.dynamic_video_color),
                description = stringResource(R.string.dynamic_video_color_desc),
                checked = StyleState.dynamicVideoColor,
                onCheckedChange = StyleState::applyDynamicVideoColor,
            )

            ListSectionTitle(text = stringResource(R.string.style_effects))
            GlassSection()
            SwitchRow(
                title = stringResource(R.string.liquid_glass),
                description = stringResource(R.string.liquid_glass_desc),
                checked = StyleState.liquidGlass && StyleState.glassMode,
                onCheckedChange = StyleState::applyLiquidGlass,
            )
            SwitchRow(
                title = stringResource(R.string.ambient_glow),
                description = stringResource(R.string.ambient_glow_desc),
                checked = StyleState.ambientGlow,
                onCheckedChange = StyleState::applyAmbientGlow,
            )

            ListSectionTitle(text = stringResource(R.string.style_home))
            Text(
                text = stringResource(R.string.folder_card_style),
                style = MaterialTheme.typography.bodyLarge,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp),
            ) {
                FolderCardStyle.entries.forEach { option ->
                    FilterChip(
                        selected = StyleState.folderCardStyle == option,
                        onClick = { StyleState.applyFolderCardStyle(option) },
                        label = { Text(text = stringResource(option.labelRes)) },
                    )
                }
            }
            SwitchRow(
                title = stringResource(R.string.resume_card),
                description = stringResource(R.string.resume_card_desc),
                checked = StyleState.resumeCard,
                onCheckedChange = StyleState::applyResumeCard,
            )
            ThumbnailCornersSection()
            ListSectionTitle(text = stringResource(R.string.style_nav_bar))
            NavBarSection()

            ListSectionTitle(text = stringResource(R.string.style_player_look))
            Text(
                text = stringResource(R.string.seekbar_style),
                style = MaterialTheme.typography.bodyLarge,
            )
            SeekbarSection()

            ControlButtonStyleSection()
            Text(
                text = stringResource(R.string.gesture_indicator_style),
                style = MaterialTheme.typography.bodyLarge,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp),
            ) {
                GestureIndicatorStyle.entries.forEach { option ->
                    FilterChip(
                        selected = StyleState.gestureIndicatorStyle == option,
                        onClick = { StyleState.applyGestureIndicatorStyle(option) },
                        label = { Text(text = stringResource(option.labelRes)) },
                    )
                }
            }

            SwitchRow(
                title = stringResource(R.string.match_frame_rate),
                description = stringResource(R.string.match_frame_rate_desc),
                checked = StyleState.matchFrameRate,
                onCheckedChange = StyleState::applyMatchFrameRate,
            )

            ListSectionTitle(text = stringResource(R.string.style_player_controls))
            PlayerControlsSection()

            ListSectionTitle(text = stringResource(R.string.style_player_layout))
            SwitchRow(
                title = stringResource(R.string.mx_layout),
                description = stringResource(R.string.mx_layout_desc),
                checked = StyleState.mxLayout,
                onCheckedChange = StyleState::applyMxLayout,
            )
            SwitchRow(
                title = stringResource(R.string.controls_panel),
                description = stringResource(R.string.controls_panel_desc),
                checked = StyleState.controlsPanel,
                onCheckedChange = StyleState::applyControlsPanel,
            )
            SwitchRow(
                title = stringResource(R.string.minimal_mode),
                description = stringResource(R.string.minimal_mode_desc),
                checked = StyleState.minimalMode,
                onCheckedChange = StyleState::applyMinimalMode,
            )
            SwitchRow(
                title = stringResource(R.string.compact_transport),
                description = stringResource(R.string.compact_transport_desc),
                checked = StyleState.compactTransport,
                onCheckedChange = StyleState::applyCompactTransport,
            )
            SwitchRow(
                title = stringResource(R.string.collapsible_controls),
                description = stringResource(R.string.collapsible_controls_desc),
                checked = StyleState.collapsibleControls,
                onCheckedChange = StyleState::applyCollapsibleControls,
            )

            ListSectionTitle(text = stringResource(R.string.style_player_arrange))
            val context = LocalContext.current
            TextButton(onClick = { context.startActivity(Intent(context, LayoutEditorActivity::class.java)) }) {
                Text(text = stringResource(R.string.move_controls))
            }
            if (StyleState.controlOffsets.isNotEmpty()) {
                TextButton(onClick = { StyleState.applyControlOffsets(emptyMap()) }) {
                    Text(text = stringResource(R.string.reset_positions))
                }
            }
            SwitchRow(
                title = stringResource(R.string.rotate_controls_with_video),
                description = stringResource(R.string.rotate_controls_with_video_desc),
                checked = StyleState.rotateControlsWithVideo,
                onCheckedChange = StyleState::applyRotateControlsWithVideo,
            )

            ListSectionTitle(text = stringResource(R.string.style_app_icon))
            AppIconSection()

            OutlinedButton(
                onClick = {
                    StyleState.reset()
                    AppIconManager.apply(context, AppIcon.DEFAULT)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
            ) {
                Text(text = stringResource(R.string.style_reset))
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
                text = stringResource(R.string.style_live_preview),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.style_live_preview_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 12.dp),
            ) {
                Button(onClick = {}) { Text(text = stringResource(R.string.style_preview_primary)) }
                OutlinedButton(onClick = {}) { Text(text = stringResource(R.string.style_preview_outline)) }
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
            name = stringResource(R.string.font_default),
            background = MaterialTheme.colorScheme.surfaceContainerHighest,
            dot = MaterialTheme.colorScheme.primary,
            selected = StyleState.paletteId == StylePalettes.DEFAULT_ID,
            onClick = { StyleState.applyPalette(StylePalettes.DEFAULT_ID) },
        )
        StylePalettes.all.forEach { palette: StylePalette ->
            val colors = if (darkUi) palette.dark else palette.light
            PaletteSwatch(
                name = palette.name,
                background = colors.background,
                dot = colors.primary,
                selected = StyleState.paletteId == palette.id,
                onClick = { StyleState.applyPalette(palette.id) },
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
            text = stringResource(R.string.style_custom_accent),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = enabled,
            onCheckedChange = { on ->
                StyleState.applyAccentHue(if (on) 200f else StyleState.NO_ACCENT)
            },
        )
    }
    if (enabled) {
        LabeledSlider(
            label = stringResource(R.string.style_hue),
            valueText = { "${it.toInt()}°" },
            value = StyleState.accentHue,
            range = 0f..360f,
            onChange = StyleState::applyAccentHue,
        )
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: (Float) -> String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    // The value is applied (and saved) only when the finger lifts. Applying it on every drag tick
    // re-themes and re-lays-out the whole app each frame and writes preferences each time.
    var dragValue by remember { mutableStateOf<Float?>(null) }
    val shownValue = dragValue ?: value
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = valueText(shownValue),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Slider(
            value = shownValue,
            onValueChange = { dragValue = it },
            onValueChangeFinished = {
                dragValue?.let(onChange)
                dragValue = null
            },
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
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
            valueText = { "${(it * 100).toInt()}%" },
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

@Composable
private fun NavBarSection() {
    Text(
        text = stringResource(R.string.style_nav_bar_desc),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 8.dp),
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NavTab.entries.forEach { tab ->
            val shown = tab !in StyleState.hiddenNavTabs
            FilterChip(
                selected = shown,
                enabled = !tab.locked,
                onClick = {
                    StyleState.applyHiddenNavTabs(
                        if (shown) StyleState.hiddenNavTabs + tab else StyleState.hiddenNavTabs - tab,
                    )
                },
                label = { Text(text = stringResource(tab.labelRes)) },
            )
        }
    }
}

@Composable
private fun PlayerControlsSection() {
    SwitchRow(
        title = stringResource(R.string.all_controls_on_top),
        description = stringResource(R.string.all_controls_on_top_desc),
        checked = StyleState.topControls.containsAll(PlayerControl.entries),
        onCheckedChange = StyleState::applyAllControlsOnTop,
    )
    Text(
        text = stringResource(R.string.style_player_controls_desc),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 8.dp),
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PlayerControl.entries.forEach { control ->
            val onTop = control in StyleState.topControls
            FilterChip(
                selected = onTop,
                onClick = {
                    StyleState.applyTopControls(
                        if (onTop) StyleState.topControls - control else StyleState.topControls + control,
                    )
                },
                label = { Text(text = stringResource(control.labelRes)) },
            )
        }
    }
}

@Composable
private fun AppIconSection() {
    val context = LocalContext.current
    Text(
        text = stringResource(R.string.style_app_icon_desc),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 8.dp),
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppIcon.entries.forEach { icon ->
            AppIconOption(
                icon = icon,
                selected = StyleState.appIconKey == icon.key,
                onClick = {
                    StyleState.applyAppIconKey(icon.key)
                    AppIconManager.apply(context, icon)
                },
            )
        }
    }
}

@Composable
private fun AppIconOption(icon: AppIcon, selected: Boolean, onClick: () -> Unit) {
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
                .clip(CircleShape)
                .background(colorResource(icon.backgroundRes))
                .border(
                    border = BorderStroke(if (selected) 3.dp else 1.dp, borderColor),
                    shape = CircleShape,
                )
                .clickable(onClick = onClick),
        ) {
            Image(
                painter = painterResource(icon.foregroundRes),
                contentDescription = null,
                modifier = Modifier.size(64.dp),
            )
        }
        Text(
            text = stringResource(icon.labelRes),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun ControlButtonStyleSection() {
    ListSectionTitle(text = stringResource(R.string.control_button_style))
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        ControlStyle.entries.forEachIndexed { index, style ->
            SegmentedButton(
                selected = StyleState.controlStyle == style,
                onClick = { StyleState.applyControlStyle(style) },
                shape = SegmentedButtonDefaults.itemShape(index, ControlStyle.entries.size),
            ) {
                Text(
                    text = stringResource(
                        when (style) {
                            ControlStyle.DEFAULT -> R.string.control_style_default
                            ControlStyle.SOLID -> R.string.control_style_solid
                            ControlStyle.OUTLINE -> R.string.control_style_outline
                        },
                    ),
                )
            }
        }
    }
}

@Composable
private fun ThumbnailCornersSection() {
    ListSectionTitle(text = stringResource(R.string.thumbnail_corners))
    Slider(
        value = StyleState.thumbnailCorner.takeIf { it >= 0f } ?: 8f,
        onValueChange = StyleState::applyThumbnailCorner,
        valueRange = 0f..28f,
    )
}
