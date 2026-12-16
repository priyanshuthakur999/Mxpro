package dev.anilbeesetti.nextplayer.settings.extensions

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.anilbeesetti.nextplayer.core.model.LongPressZone
import dev.anilbeesetti.nextplayer.core.ui.R

@Composable
fun LongPressZone.name(): String {
    val stringRes = when (this) {
        LongPressZone.ANYWHERE -> R.string.long_press_zone_anywhere
        LongPressZone.RIGHT_SIDE -> R.string.long_press_zone_right
        LongPressZone.BOTH_SIDES -> R.string.long_press_zone_both
    }

    return stringResource(id = stringRes)
}
