package aarnav100.developer.biblescroll.widget

import aarnav100.developer.biblescroll.data.settings.AccentPreset
import aarnav100.developer.biblescroll.data.settings.ReadingBackground
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetPaletteTest {

    @Test
    fun paperUsesTheLightAccentToneAndCrimsonLikes() {
        val palette = widgetPalette(ReadingBackground.Paper, AccentPreset.Amber)
        assertFalse(palette.isDark)
        assertEquals(Color(0xFFFAF6EF), palette.background)
        assertEquals(Color(0xFF1F1B17), palette.text)
        assertEquals(Color(0xFF5A524A), palette.secondaryText)
        assertEquals(Color(0xFF825400), palette.accent)
        assertEquals(Color(0xFFA4132E), palette.like)
        assertNotEquals(palette.background, palette.tile)
    }

    @Test
    fun darkBackgroundsUseTheBrightAccentToneAndLikeRedDark() {
        listOf(ReadingBackground.Charcoal, ReadingBackground.TrueBlack).forEach { background ->
            val palette = widgetPalette(background, AccentPreset.Amber)
            assertTrue(palette.isDark)
            assertEquals(Color(0xFFF0C062), palette.accent)
            assertEquals(Color(0xFFF04F57), palette.like)
            assertNotEquals(palette.background, palette.tile)
        }
        assertEquals(Color(0xFF1B1A19), widgetPalette(ReadingBackground.Charcoal, AccentPreset.Teal).background)
        assertEquals(Color.Black, widgetPalette(ReadingBackground.TrueBlack, AccentPreset.Teal).background)
    }

    @Test
    fun likesStayRedWhateverTheAccent() {
        AccentPreset.entries.forEach { accent ->
            assertEquals(Color(0xFFA4132E), widgetPalette(ReadingBackground.Sepia, accent).like)
        }
    }
}
