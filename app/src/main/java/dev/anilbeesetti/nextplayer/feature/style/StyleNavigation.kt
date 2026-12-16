package dev.anilbeesetti.nextplayer.feature.style

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
object StyleRoute : NavKey

fun EntryProviderScope<NavKey>.styleEntry() {
    entry<StyleRoute> { StyleScreen() }
}
