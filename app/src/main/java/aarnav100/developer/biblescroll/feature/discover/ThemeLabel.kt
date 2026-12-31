package aarnav100.developer.biblescroll.feature.discover

import aarnav100.developer.biblescroll.R
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringArrayResource

/** A discover.json theme in the app's language; a theme this version doesn't know is shown as published. */
@Composable
fun themeLabel(theme: String): String {
    val index = stringArrayResource(R.array.discover_theme_ids).indexOf(theme)
    return stringArrayResource(R.array.discover_themes).getOrNull(index) ?: theme
}
