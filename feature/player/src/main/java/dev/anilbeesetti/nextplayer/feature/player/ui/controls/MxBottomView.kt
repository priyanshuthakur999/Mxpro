package dev.anilbeesetti.nextplayer.feature.player.ui.controls

import androidx.annotation.OptIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import dev.anilbeesetti.nextplayer.core.ui.extensions.copy
import dev.anilbeesetti.nextplayer.core.ui.theme.PlayerControl
import dev.anilbeesetti.nextplayer.core.ui.theme.StyleState
import dev.anilbeesetti.nextplayer.core.ui.theme.controlsPanelSurface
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
    PlayerControl.SETTINGS,
)

/** Row of labelled buttons under the title bar, spread evenly over the full width. */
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
    val startPadding = systemBars.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr)
    val endPadding = systemBars.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr)
    if (isLandscapeWindow()) {
        // Like MX Player in landscape: plain round buttons from the left edge, the expander right after them.
        Row(
            modifier = modifier
                .padding(horizontal = 16.dp)
                .padding(start = startPadding, end = endPadding)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (!collapsed) {
                controls.forEach { control ->
                    Box(modifier = Modifier.movable("control_${control.name}")) {
                        PlayerControlButton(control = control, player = player, actions = actions)
                    }
                }
            }
            if (StyleState.collapsibleControls) ControlsExpanderButton()
        }
        return
    }
    // Every item gets an equal share of the width, so nothing overlaps, scrolls or sits off-center.
    Row(
        modifier = modifier
            .padding(horizontal = 8.dp)
            .padding(start = startPadding, end = endPadding)
            .fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        if (!collapsed) {
            controls.forEach { control ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .movable("control_${control.name}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    PlayerControlButton(control = control, player = player, actions = actions)
                    Text(
                        text = stringResource(control.labelRes),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        // At the end of the row, pointing left or right. Collapsed, it stays at the start, like MX Player.
        if (StyleState.collapsibleControls) {
            Box(
                modifier = if (collapsed) Modifier else Modifier.weight(1f),
                contentAlignment = Alignment.TopCenter,
            ) {
                ControlsExpanderButton()
            }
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
        val showPanel = (StyleState.controlsPanel || StyleState.glassBox) && !StyleState.minimalMode
        // The panel only paints behind the controls (it does not clip), so dragged controls stay visible.
        Column(
            modifier = Modifier
                .then(
                    if (showPanel) {
                        Modifier.controlsPanelSurface(shape = RoundedCornerShape(28.dp))
                    } else {
                        Modifier
                    },
                )
                .padding(12.dp),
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
            // Previous, play and next sit in the exact middle, whatever the width of the side groups.
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Row(
                    modifier = Modifier.align(Alignment.CenterStart),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MovablePlayerControl(PlayerControl.LOCK, player, actions)
                }
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    PreviousButton(
                        player = player,
                        modifier = Modifier.movable("previous").size(40.dp),
                    )
                    PlayPauseButton(
                        player = player,
                        modifier = Modifier.movable("play_pause").size(52.dp),
                    )
                    NextButton(player = player, modifier = Modifier.movable("next").size(40.dp))
                }
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    MovablePlayerControl(PlayerControl.CONTENT_SCALE, player, actions)
                    if (actions.isPipSupported) {
                        MovablePlayerControl(PlayerControl.PIP, player, actions)
                    }
                }
            }
        }
    }
}
