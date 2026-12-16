package dev.anilbeesetti.nextplayer.feature.player.ui.controls

import androidx.annotation.OptIn
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util.getStringForTime
import androidx.media3.ui.compose.state.ProgressStateWithTickInterval
import androidx.media3.ui.compose.state.rememberProgressStateWithTickInterval
import dev.anilbeesetti.nextplayer.core.common.extensions.isTelevision
import dev.anilbeesetti.nextplayer.core.model.VideoContentScale
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.components.thenIf
import dev.anilbeesetti.nextplayer.core.ui.extensions.copy
import dev.anilbeesetti.nextplayer.core.ui.theme.NextPlayerTheme
import dev.anilbeesetti.nextplayer.core.ui.theme.PlayerControl
import dev.anilbeesetti.nextplayer.core.ui.theme.StyleState
import dev.anilbeesetti.nextplayer.core.ui.theme.glassSurface
import dev.anilbeesetti.nextplayer.feature.player.buttons.NextButton
import dev.anilbeesetti.nextplayer.feature.player.buttons.PlayPauseButton
import dev.anilbeesetti.nextplayer.feature.player.buttons.PlaybackSpeedButton
import dev.anilbeesetti.nextplayer.feature.player.buttons.PlayerButton
import dev.anilbeesetti.nextplayer.feature.player.buttons.PlayerButtonBlackAlpha
import dev.anilbeesetti.nextplayer.feature.player.buttons.PreviousButton
import dev.anilbeesetti.nextplayer.feature.player.buttons.RotateButton
import dev.anilbeesetti.nextplayer.feature.player.state.ChaptersState
import dev.anilbeesetti.nextplayer.feature.player.state.rememberChaptersState
import dev.anilbeesetti.nextplayer.feature.player.ui.preview.rememberPreviewPlayer
import dev.anilbeesetti.nextplayer.feature.player.ui.titleOrDefault

private const val MILLISECONDS_PER_SECOND = 1_000L

@OptIn(UnstableApi::class)
@Composable
fun ControlsBottomView(
    modifier: Modifier = Modifier,
    player: Player?,
    progressState: ProgressStateWithTickInterval,
    chaptersState: ChaptersState,
    controlsAlignment: Alignment.Horizontal,
    videoContentScale: VideoContentScale,
    isPipSupported: Boolean,
    showRemainingTime: Boolean,
    onToggleTimeDisplay: () -> Unit,
    onChaptersClick: () -> Unit,
    onVideoContentScaleClick: () -> Unit,
    onVideoContentScaleLongClick: () -> Unit,
    onLockControlsClick: () -> Unit,
    onPictureInPictureClick: () -> Unit,
    onPlaybackSpeedClick: () -> Unit,
    onPlayInBackgroundClick: () -> Unit,
    onSeek: (Long) -> Unit,
    onSeekEnd: () -> Unit,
) {
    val systemBarsPadding = WindowInsets.systemBars.union(
        WindowInsets.displayCutout,
    ).asPaddingValues()
    val context = LocalContext.current
    val isTv = remember { context.isTelevision }
    val timeButtonFocusRequester = remember { FocusRequester() }
    val topControls = StyleState.topControls
    val bottomControls = availablePlayerControls(isPipSupported = isPipSupported, isTv = isTv)
        .filter { it !in topControls }
    val actions = PlayerControlActions(
        videoContentScale = videoContentScale,
        isPipSupported = isPipSupported,
        onLockControlsClick = onLockControlsClick,
        onVideoContentScaleClick = onVideoContentScaleClick,
        onVideoContentScaleLongClick = onVideoContentScaleLongClick,
        onPictureInPictureClick = onPictureInPictureClick,
        onPlayInBackgroundClick = onPlayInBackgroundClick,
        onPlaybackSpeedClick = onPlaybackSpeedClick,
    )
    val collapsed = StyleState.collapsibleControls && StyleState.controlsCollapsed &&
        !StyleState.layoutEditing
    BoxWithConstraints(modifier = modifier) {
        val useCompactControls = maxWidth < 600.dp && !isTv
        Box(
            modifier = Modifier
                .padding(systemBarsPadding.copy(top = 0.dp))
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp),
        ) {
            // The glass is a separate layer: it clips, so it must not be a parent of the controls.
            if (StyleState.glassMode && !StyleState.minimalMode) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .glassSurface(shape = RoundedCornerShape(28.dp)),
                )
            }
            Column(
                modifier = Modifier
                    .thenIf(condition = StyleState.glassMode) { padding(12.dp) }
                    .padding(
                        bottom =
                            16.dp.takeIf { systemBarsPadding.calculateBottomPadding() == 0.dp } ?: 0.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier
                        .focusProperties { onEnter = { timeButtonFocusRequester.requestFocus() } }
                        .focusGroup(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.weight(weight = 1f),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PlayerButton(
                            modifier = Modifier
                                .movable("time")
                                .focusRequester(focusRequester = timeButtonFocusRequester),
                            onClick = onToggleTimeDisplay,
                            containerColor = PlayerButtonBlackAlpha,
                            contentPadding = PaddingValues(
                                horizontal = 8.dp,
                                vertical = 1.dp,
                            ),
                        ) {
                            val timeTextPositionMs by remember(progressState) {
                                derivedStateOf {
                                    val wholeSeconds =
                                        progressState.currentPositionMs / MILLISECONDS_PER_SECOND
                                    wholeSeconds * MILLISECONDS_PER_SECOND
                                }
                            }
                            Text(
                                text = buildString {
                                    val positionText = when (showRemainingTime) {
                                        true -> if (progressState.durationMs != C.TIME_UNSET) {
                                            val remainingMs =
                                                timeTextPositionMs - progressState.durationMs
                                            getStringForTime(remainingMs)
                                        } else {
                                            getStringForTime(C.TIME_UNSET)
                                        }

                                        false -> getStringForTime(timeTextPositionMs)
                                    }
                                    append(positionText)
                                    append(" / ")
                                    append(getStringForTime(progressState.durationMs))
                                },
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }

                        if (chaptersState.chapters.isNotEmpty()) {
                            PlayerButton(
                                modifier = Modifier
                                    .weight(weight = 1f, fill = false)
                                    .movable("chapters"),
                                onClick = onChaptersClick,
                                containerColor = PlayerButtonBlackAlpha,
                                contentPadding = PaddingValues(
                                    vertical = 1.dp,
                                    horizontal = 8.dp,
                                ).copy(end = 2.dp),
                            ) {
                                Row(
                                    modifier = Modifier,
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text =
                                            chaptersState.chapters.getOrNull(
                                                chaptersState.currentChapterIndex,
                                            )
                                                ?.titleOrDefault(chaptersState.currentChapterIndex)
                                                ?: stringResource(R.string.chapters),
                                        modifier = Modifier.weight(
                                            weight = 1f,
                                            fill = false,
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }

                    if (!collapsed && !useCompactControls && (
                            PlayerControl.SPEED in bottomControls ||
                                PlayerControl.ROTATE in bottomControls
                            )
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (PlayerControl.SPEED in bottomControls) {
                                MovablePlayerControl(PlayerControl.SPEED, player, actions)
                            }
                            if (PlayerControl.ROTATE in bottomControls) {
                                MovablePlayerControl(PlayerControl.ROTATE, player, actions)
                            }
                        }
                    }
                    if (StyleState.collapsibleControls) {
                        PlayerButton(
                            modifier = Modifier.movable("collapse"),
                            onClick = { StyleState.applyControlsCollapsed(!StyleState.controlsCollapsed) },
                        ) {
                            Icon(
                                imageVector = if (collapsed) {
                                    Icons.Rounded.KeyboardArrowUp
                                } else {
                                    Icons.Rounded.KeyboardArrowDown
                                },
                                contentDescription = stringResource(
                                    if (collapsed) R.string.show_controls else R.string.hide_controls,
                                ),
                            )
                        }
                    }
                }
                Box(modifier = Modifier.movable("seekbar")) {
                    PlayerSeekbar(
                        position = progressState.currentPositionMs.toFloat(),
                        duration = progressState.durationMs.toFloat(),
                        chapters = chaptersState.chapters,
                        onSeek = { onSeek(it.toLong()) },
                        onSeekFinished = { onSeekEnd() },
                    )
                }
                // TV keeps the middle controls, which hold the initial D-pad focus.
            if (StyleState.compactTransport && !isTv) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        24.dp,
                        alignment = Alignment.CenterHorizontally,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PreviousButton(
                        player = player,
                        modifier = Modifier.movable("mini_previous").size(36.dp),
                    )
                    PlayPauseButton(
                        player = player,
                        modifier = Modifier.movable("mini_play_pause").size(44.dp),
                    )
                    NextButton(
                        player = player,
                        modifier = Modifier.movable("mini_next").size(36.dp),
                    )
                }
            }
            val rowControls = bottomControls.filter {
                    useCompactControls || (it != PlayerControl.SPEED && it != PlayerControl.ROTATE)
                }
                if (rowControls.isNotEmpty() && !collapsed) {
                    PlayerControlsRow(
                        controls = rowControls,
                        player = player,
                        actions = actions,
                        alignment = controlsAlignment,
                    )
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Preview
@Composable
private fun ControlsBottomViewPreview() {
    val player = rememberPreviewPlayer()
    val progressState = rememberProgressStateWithTickInterval(player = player)
    NextPlayerTheme(darkTheme = true) {
        Surface {
            ControlsBottomView(
                player = player,
                progressState = progressState,
                chaptersState = rememberChaptersState(
                    player = player,
                    progressState = progressState,
                ),
                controlsAlignment = Alignment.Start,
                videoContentScale = VideoContentScale.BEST_FIT,
                isPipSupported = true,
                showRemainingTime = false,
                onToggleTimeDisplay = {},
                onChaptersClick = {},
                onVideoContentScaleClick = {},
                onVideoContentScaleLongClick = {},
                onLockControlsClick = {},
                onPictureInPictureClick = {},
                onPlaybackSpeedClick = {},
                onPlayInBackgroundClick = {},
                onSeek = {},
                onSeekEnd = {},
            )
        }
    }
}
