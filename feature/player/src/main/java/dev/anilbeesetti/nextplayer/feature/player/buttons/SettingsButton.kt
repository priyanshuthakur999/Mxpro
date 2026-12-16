package dev.anilbeesetti.nextplayer.feature.player.buttons

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.designsystem.NextIcons
import dev.anilbeesetti.nextplayer.feature.player.utils.openAppSettings

/** Opens the app settings without leaving the player; Back returns to the video. */
@Composable
fun SettingsButton(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    PlayerButton(
        modifier = modifier,
        onClick = { context.openAppSettings() },
    ) {
        Icon(
            imageVector = NextIcons.Settings,
            contentDescription = stringResource(R.string.settings),
        )
    }
}
