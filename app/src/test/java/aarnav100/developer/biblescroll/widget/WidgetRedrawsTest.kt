package aarnav100.developer.biblescroll.widget

import aarnav100.developer.biblescroll.data.bible.model.VerseRef
import aarnav100.developer.biblescroll.data.settings.AccentPreset
import aarnav100.developer.biblescroll.data.settings.ReadingBackground
import aarnav100.developer.biblescroll.data.settings.ScriptureSize
import aarnav100.developer.biblescroll.data.settings.SettingsRepository
import aarnav100.developer.biblescroll.data.user.LocalUserDataRepository
import aarnav100.developer.biblescroll.testing.FakeHomeScreenWidgets
import aarnav100.developer.biblescroll.testing.FakePreferencesDataStore
import aarnav100.developer.biblescroll.testing.FakeUserDao
import aarnav100.developer.biblescroll.testing.FakeWidgetRefresher
import aarnav100.developer.biblescroll.testing.widgetVerseRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WidgetRedrawsTest {

    private val dataStore = FakePreferencesDataStore()
    private val settings = SettingsRepository(dataStore)
    private val userData = LocalUserDataRepository(FakeUserDao()) { 1L }
    private val home = FakeHomeScreenWidgets(placed = true)
    private val refresher = FakeWidgetRefresher()
    private val redraws = WidgetRedraws(
        settings, userData, widgetVerseRepository(dataStore, homeScreen = home), home, refresher,
    )

    /** The widget's default verse, Psalm 119:105. */
    private val widgetVerse = VerseRef(19, 119, 105)

    @Test
    fun redrawsWhenTheReadingBackgroundAccentOrWidgetVerseLikeChanges() = runTest {
        backgroundScope.launch { redraws.run() }
        runCurrent()
        assertEquals(0, refresher.refreshes) // the first value is what the widget already shows

        settings.setReadingBackground(ReadingBackground.Paper)
        runCurrent()
        assertEquals(1, refresher.refreshes)

        settings.setAccent(AccentPreset.Teal)
        runCurrent()
        assertEquals(2, refresher.refreshes)

        userData.setLiked(widgetVerse, true)
        runCurrent()
        assertEquals(3, refresher.refreshes)
    }

    @Test
    fun ignoresChangesTheWidgetDoesNotDraw() = runTest {
        backgroundScope.launch { redraws.run() }
        runCurrent()

        settings.setScriptureSize(ScriptureSize.Larger)
        userData.setLiked(VerseRef(43, 3, 16), true)
        runCurrent()
        assertEquals(0, refresher.refreshes)
    }

    @Test
    fun noRedrawWithoutAPlacedWidget() = runTest {
        home.placed = false
        backgroundScope.launch { redraws.run() }
        runCurrent()

        settings.setReadingBackground(ReadingBackground.Sepia)
        runCurrent()
        assertEquals(0, refresher.refreshes)
    }
}
