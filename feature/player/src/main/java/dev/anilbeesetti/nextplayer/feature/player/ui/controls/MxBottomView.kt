package dev.anilbeesetti.nextplayer.feature.player.ui.controls

import androidx.annotation.OptIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.extensions.copy
import dev.anilbeesetti.nextplayer.core.ui.theme.PlayerControl
import dev.anilbeesetti.nextplayer.core.ui.theme.StyleState
import dev.anilbeesetti.nextplayer.core.ui.theme.glassSurface
import dev.anilbeesetti.nextplayer.feature.player.buttons.NextButton
import dev.anilbeesetti.nextplayer.feature.player.buttons.PlayPauseButton
import dev.anilbeesetti.nextplayer.feature.player.buttons.PlayerButton
import dev.anilbeesetti.nextplayer.feature.player.buttons.PreviousButton

private val MxQuickControls = listOf(
    PlayerControl.SPEED,
    PlayerControl.BACKGROUND_PLAY,
    PlayerControl.ROTATE,
    PlayerControl.LOOP,
    PlayerControl.SHUFFLE,
)

/** Row of labelled buttons under the title bar. */
@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
fun MxQuickRow(
    player: Player?,
    actions: PlayerControlActions,
    modifier: Modifier = Modifier,
) {
    val systemBars = WindowInsets.systemBars.union(WindowInsets.displayCutout).asPaddingValues()
    val collapsed = StyleState.collapsibleControls && StyleState.controlsCollapsed &&
        !StyleState.layoutEditing
    val controls = MxQuickControls.filter {
        it in availablePlayerControls(isPipSupported = actions.isPipSupported, isTv = false)
    }
    val content: @Composable () -> Unit = {
        if (StyleState.collapsibleControls) {
            PlayerButton(
                modifier = Modifier.movable("collapse"),
                onClick = { StyleState.applyControlsCollapsed(!StyleState.controlsCollapsed) },
            ) {
                Icon(
                    imageVector = if (collapsed) {
                        Icons.Rounded.KeyboardArrowDown
                    } else {
                        Icons.Rounded.KeyboardArrowUp
                    },
                    contentDescription = stringResource(
                        if (collapsed) R.string.show_controls else R.string.hide_controls,
                    ),
                )
            }
        }
        if (!collapsed) {
            controls.forEach { control ->
                Column(
                    modifier = Modifier
                        .width(68.dp)
                        .movable("control_${control.name}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    PlayerControlButton(control = control, player = player, actions = actions)
                    Text(
                        text = stringResource(control.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                    )
                }
            }
        }
    }
    val rowModifier = modifier
        .padding(horizontal = 16.dp)
        .padding(
            start = systemBars.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr),
            end = systemBars.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr),
        )
        .fillMaxWidth()
    if (isCustomControlLayout()) {
        FlowRow(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            content()
        }
    } else {
        Row(
            modifier = rowModifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            content()
        }
    }
}

/** Time, seekbar and duration on one line; lock, playback, scale and PiP below. */
@OptIn(UnstableApi::class)
@Composable
fun MxBottomView(
    player: Player?,
    actions: PlayerControlActions,
    positionMs: Long,
    durationMs: Long,
    showRemainingTime: Boolean,
    onToggleTimeDisplay: () -> Unit,
    chapterTitle: String?,
    onChaptersClick: () -> Unit,
    modifier: Modifier = Modifier,
    seekbar: @Composable () -> Unit,
) {
    val systemBars = WindowInsets.systemBars.union(WindowInsets.displayCutout).asPaddingValues()
    Box(
        modifier = modifier
            .padding(systemBars.copy(top = 0.dp))
            .padding(horizontal = 12.dp)
            .padding(bottom = 8.dp),
    ) {
        // A separate layer, so dragged controls are not clipped by the glass.
        if (StyleState.glassMode && !StyleState.minimalMode) {
            Box(
                Modifier
                    .matchParentSize()
                    .glassSurface(shape = RoundedCornerShape(28.dp)),
            )
        }
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (chapterTitle != null) {
                PlayerButton(modifier = Modifier.movable("chapters"), onClick = onChaptersClick) {
                    Text(text = chapterTitle, maxLines = 1)
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val timeStyle = MaterialTheme.typography.labelLarge
                Text(
                    text = Util.getStringForTime(positionMs),
                    modifier = Modifier.movable("time"),
                    style = timeStyle,
                    color = Color.White,
                )
                Box(
                    Modifier
                        .weight(1f)
                        .movable("seekbar"),
                ) {
                    seekbar()
                }
                PlayerButton(
                    modifier = Modifier.movable("duration"),
                    onClick = onToggleTimeDisplay,
                ) {
                    val remaining = showRemainingTime && durationMs != C.TIME_UNSET
                    Text(
                        text = if (remaining) {
                            Util.getStringForTime(positionMs - durationMs)
                        } else {
                            Util.getStringForTime(durationMs)
                        },
                        style = timeStyle,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MovablePlayerControl(PlayerControl.LOCK, player, actions)
                Spacer(Modifier.weight(1f))
                PreviousButton(
                    player = player,
                    modifier = Modifier.movable("previous").size(40.dp),
                )
                PlayPauseButton(
                    player = player,
                    modifier = Modifier.movable("play_pause").size(52.dp),
                )
                NextButton(player = player, modifier = Modifier.movable("next").size(40.dp))
                Spacer(Modifier.weight(1f))
                MovablePlayerControl(PlayerControl.CONTENT_SCALE, player, actions)
                if (actions.isPipSupported) {
                    MovablePlayerControl(PlayerControl.PIP, player, actions)
                }
            }
        }
    }
}
