package aarnav100.developer.biblescroll.data.rating

import aarnav100.developer.biblescroll.data.widgetask.WidgetAsk
import aarnav100.developer.biblescroll.data.widgetask.WidgetAsks
import aarnav100.developer.biblescroll.testing.FakeHomeScreenWidgets
import aarnav100.developer.biblescroll.testing.FakePreferencesDataStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class RatingAsksTest {
    private var today = LocalDate.of(2026, 11, 28)
    private val store = FakePreferencesDataStore()
    private val asks = RatingAsks(store, { today }, { 1L })
    private val shown = mutableListOf<RatingMoment>()

    /** MainActivity on screen. */
    private fun TestScope.listen() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { asks.requests.collect { shown += it } }
    }

    @Test
    fun nothingWhileTheAppIsntOnScreen() = runTest {
        assertFalse(asks.onMoment(RatingMoment.FIRST_LIKE))
        listen()
        // Not used up by the widget's like: the first like in the app still asks.
        assertTrue(asks.onMoment(RatingMoment.FIRST_LIKE))
        assertEquals(listOf(RatingMoment.FIRST_LIKE), shown)
    }

    @Test
    fun eachFirstTimeMomentOnlyOnce() = runTest {
        listen()
        assertTrue(asks.onMoment(RatingMoment.FIRST_BOOKMARK))
        today = today.plusDays(1)
        assertFalse(asks.onMoment(RatingMoment.FIRST_BOOKMARK))
    }

    @Test
    fun oneAskADayAndABlockedMomentIsUsedUp() = runTest {
        listen()
        assertTrue(asks.onMoment(RatingMoment.ONBOARDING))
        assertFalse(asks.onMoment(RatingMoment.FIRST_LIKE))
        today = today.plusDays(1)
        assertFalse(asks.onMoment(RatingMoment.FIRST_LIKE))
        assertTrue(asks.onMoment(RatingMoment.FIRST_NOTE))
    }

    @Test
    fun launchAsksRepeatWithNoCap() = runTest {
        listen()
        repeat(5) {
            assertTrue(asks.onMoment(RatingMoment.LAUNCH))
            today = today.plusDays(1)
        }
        assertEquals(5, shown.size)
    }

    @Test
    fun launchAsksAreTheThirdFifthSeventh() {
        assertEquals(listOf(3, 5, 7, 9), (1..10).filter(RatingAsks::isLaunchAsk))
    }

    @Test
    fun launchesAreCountedPerInstall() = runTest {
        assertEquals(1, asks.recordLaunch())
        assertEquals(2, asks.recordLaunch())
        assertEquals(1, RatingAsks(store, { today }, { 2L }).recordLaunch())
    }

    @Test
    fun widgetAndRatingAsksNeverShareADay() = runTest {
        listen()
        val widgets = WidgetAsks(store, FakeHomeScreenWidgets(), { today }, { 1L })
        assertTrue(widgets.claim(WidgetAsk.PLAN_DAY))
        assertFalse(asks.onMoment(RatingMoment.FIRST_PLAN_DAY))
        today = today.plusDays(1)
        assertTrue(asks.onMoment(RatingMoment.FIRST_SHARE_IMAGE))
        assertFalse(widgets.claim(WidgetAsk.LIKES))
    }
}
