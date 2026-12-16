package dev.anilbeesetti.nextplayer.feature.player.ui.controls

import androidx.annotation.OptIn
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import dev.anilbeesetti.nextplayer.core.common.extensions.isTelevision
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.extensions.copy
import dev.anilbeesetti.nextplayer.core.ui.theme.NextPlayerTheme
import dev.anilbeesetti.nextplayer.core.ui.theme.StyleState
import dev.anilbeesetti.nextplayer.feature.player.LocalControlsVisibilityState
import dev.anilbeesetti.nextplayer.feature.player.buttons.PlayerButton
import dev.anilbeesetti.nextplayer.feature.player.model.labelRes
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.DecoderMode
import kotlin.time.Duration

@OptIn(UnstableApi::class)
@Composable
fun ControlsTopView(
    modifier: Modifier = Modifier,
    title: String,
    videoDecoderMode: DecoderMode?,
    player: Player? = null,
    controlsAlignment: Alignment.Horizontal = Alignment.Start,
    controlActions: PlayerControlActions? = null,
    onBackClick: () -> Unit = {},
    onDecoderClick: () -> Unit = {},
    onAudioClick: () -> Unit = {},
    onSubtitleClick: () -> Unit = {},
    onPlaylistClick: () -> Unit = {},
    overflowMenu: Boolean = false,
) {
    val firstControlFocusRequester = remember { FocusRequester() }
    val systemBarsPadding = WindowInsets.systemBars.union(
        WindowInsets.displayCutout,
    ).asPaddingValues()
    val decoderDescription = stringResource(R.string.select_decoders)
    // Add top spacing only when the system bars don't already provide it (e.g. on TV / landscape).
    val extraTopPadding = if (systemBarsPadding.calculateTopPadding() == 0.dp) 16.dp else 0.dp
    val context = LocalContext.current
    val isTv = remember { context.isTelevision }
    val movedControls = if (controlActions == null) {
        emptyList()
    } else {
        availablePlayerControls(
            isPipSupported = controlActions.isPipSupported,
            isTv = isTv,
        ).filter { it in StyleState.topControls }
    }
    Column(
        modifier = modifier
            .padding(systemBarsPadding.copy(bottom = 0.dp))
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp)
            .padding(top = extraTopPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier
                .focusProperties { onEnter = { firstControlFocusRequester.requestFocus() } }
                .focusGroup(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PlayerButton(modifier = Modifier.movable("back"), onClick = onBackClick) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_left),
                    contentDescription = null,
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(lineBreak = LineBreak.Heading),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(weight = 1f).movable("title"),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PlayerButton(
                    modifier = Modifier
                        .movable("decoder")
                        .semantics { contentDescription = decoderDescription }
                        .focusRequester(focusRequester = firstControlFocusRequester),
                    onClick = onDecoderClick,
                ) {
                    Text(
                        text = stringResource((videoDecoderMode ?: DecoderMode.HARDWARE).labelRes),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }
                if (overflowMenu && !isLandscapeWindow()) {
                    OverflowMenu(
                        onPlaylistClick = onPlaylistClick,
                        onAudioClick = onAudioClick,
                        onSubtitleClick = onSubtitleClick,
                    )
                } else {
                    PlayerButton(modifier = Modifier.movable("playlist"), onClick = onPlaylistClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_playlist),
                            contentDescription = null,
                        )
                    }
                    PlayerButton(modifier = Modifier.movable("audio"), onClick = onAudioClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_audio_track),
                            contentDescription = null,
                        )
                    }
                    PlayerButton(modifier = Modifier.movable("subtitle"), onClick = onSubtitleClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_subtitle_track),
                            contentDescription = null,
                        )
                    }
                }
            }
        }
        val collapsed = StyleState.collapsibleControls && StyleState.controlsCollapsed &&
            !StyleState.layoutEditing
        if (!overflowMenu && controlActions != null && movedControls.isNotEmpty()) {
            // The expander sits at the end of this row; collapsed, it stays as the only button.
            PlayerControlsRow(
                controls = if (collapsed) emptyList() else movedControls,
                player = player,
                actions = controlActions,
                alignment = controlsAlignment,
                trailing = if (StyleState.collapsibleControls) {
                    { ControlsExpanderButton() }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun OverflowMenu(
    onPlaylistClick: () -> Unit,
    onAudioClick: () -> Unit,
    onSubtitleClick: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val visibility = LocalControlsVisibilityState.current

    fun close() {
        expanded = false
        visibility?.showControls()
    }

    Box(modifier = Modifier.movable("more")) {
        PlayerButton(
            onClick = {
                // Keeps the controls, and so the menu, on screen while it is open.
                visibility?.showControls(Duration.INFINITE)
                expanded = true
            },
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = stringResource(R.string.player_more_options),
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = ::close) {
            listOf(
                R.string.player_menu_playlist to onPlaylistClick,
                R.string.player_menu_audio to onAudioClick,
                R.string.player_menu_subtitles to onSubtitleClick,
            ).forEach { (label, action) ->
                DropdownMenuItem(
                    text = { Text(text = stringResource(label)) },
                    onClick = {
                        close()
                        action()
                    },
                )
            }
        }
    }
}

@Preview
@Composable
private fun ControlsTopViewPreview() {
    NextPlayerTheme(darkTheme = true) {
        Surface {
            ControlsTopView(
                title = "Title",
                videoDecoderMode = DecoderMode.HARDWARE,
                onBackClick = {},
            )
        }
    }
}
