package aarnav100.developer.biblescroll.widget

import aarnav100.developer.biblescroll.data.settings.AccentPreset
import aarnav100.developer.biblescroll.data.settings.ReadingBackground
import aarnav100.developer.biblescroll.ui.theme.Crimson
import aarnav100.developer.biblescroll.ui.theme.LikeRedDark
import aarnav100.developer.biblescroll.ui.theme.colors
import aarnav100.developer.biblescroll.ui.theme.tones
import androidx.compose.ui.graphics.Color

/**
 * Widget colours. The widget follows the reader's feed background (S3), not the phone's light/dark mode, so it
 * matches the verse feed it opens. Accent: the preset's tone for that background (dynamic colour isn't used here).
 */
data class WidgetPalette(
    val isDark: Boolean,
    val background: Color,
    val text: Color,
    val secondaryText: Color,
    val accent: Color,
    /** The Like / Next / Study tiles: a slightly raised neutral of [background]. */
    val tile: Color,
    /** A liked heart: always red (Crimson on light backgrounds, LikeRedDark on dark ones). */
    val like: Color,
)

fun widgetPalette(background: ReadingBackground, accent: AccentPreset): WidgetPalette {
    val reading = background.colors()
    return WidgetPalette(
        isDark = reading.isDark,
        background = reading.background,
        text = reading.text,
        secondaryText = reading.secondaryText,
        accent = accent.tones().on(reading.isDark),
        tile = reading.container,
        like = if (reading.isDark) LikeRedDark else Crimson,
    )
}
