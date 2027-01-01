package aarnav100.developer.biblescroll.data.widgetask

import androidx.datastore.preferences.core.edit
import aarnav100.developer.biblescroll.data.rating.RatingAsks
import aarnav100.developer.biblescroll.testing.FakeHomeScreenWidgets
import aarnav100.developer.biblescroll.testing.FakePreferencesDataStore
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class WidgetAsksTest {
    private var today = LocalDate.of(2026, 11, 25)
    private val widgets = FakeHomeScreenWidgets()
    private val store = FakePreferencesDataStore()
    private val asks = WidgetAsks(store, widgets, { today }, { 1L })

    @Test
    fun atMostOneAskADay() = runTest {
        assertTrue(asks.claim(WidgetAsk.HOME_CARD))
        assertFalse(asks.claim(WidgetAsk.LIKES))
        today = today.plusDays(1)
        assertTrue(asks.claim(WidgetAsk.LIKES))
    }

    @Test
    fun eachAskOnlyOnce() = runTest {
        assertTrue(asks.claim(WidgetAsk.STREAK))
        today = today.plusDays(1)
        assertFalse(asks.claim(WidgetAsk.STREAK))
        assertFalse(asks.canAsk(WidgetAsk.STREAK))
    }

    @Test
    fun threeAsksInAll() = runTest {
        listOf(WidgetAsk.HOME_CARD, WidgetAsk.LIKES, WidgetAsk.PLAN_DAY).forEach {
            assertTrue(asks.claim(it))
            today = today.plusDays(1)
        }
        assertFalse(asks.canAsk())
        assertFalse(asks.claim(WidgetAsk.STREAK))
    }

    @Test
    fun noAskOnceAWidgetIsPlacedOrWhenTheLauncherCantAddOne() = runTest {
        widgets.placed = true
        assertFalse(asks.claim(WidgetAsk.HOME_CARD))
        widgets.placed = false
        widgets.pinSupported = false
        assertFalse(asks.claim(WidgetAsk.HOME_CARD))
        assertFalse(asks.anyShown())
    }

    @Test
    fun dontAskAgainStopsEverything() = runTest {
        asks.stopAsking()
        assertFalse(asks.canAsk())
        assertFalse(asks.claim(WidgetAsk.HOME_CARD))
    }

    @Test
    fun aRatingAskTodayHidesTheLimitedAsksButNotTheRepeatingCards() = runTest {
        store.edit { it[RatingAsks.LAST_DAY] = today.toEpochDay().toInt() }
        assertFalse(asks.claim(WidgetAsk.LIKES))
        assertTrue(asks.claim(WidgetAsk.FEED_CARD))
        assertTrue(asks.claim(WidgetAsk.DISCOVER_CARD))
    }

    @Test
    fun theFeedAndDiscoverCardsRepeatWithNoLimitAndUseNothingUp() = runTest {
        repeat(5) {
            assertTrue(asks.claim(WidgetAsk.FEED_CARD))
            assertTrue(asks.claim(WidgetAsk.DISCOVER_CARD))
        }
        assertFalse(asks.anyShown())
        assertTrue(asks.claim(WidgetAsk.LIKES))
        assertTrue(asks.claim(WidgetAsk.FEED_CARD))

        widgets.placed = true
        assertFalse(asks.claim(WidgetAsk.FEED_CARD))
        widgets.placed = false
        asks.stopAsking()
        assertFalse(asks.claim(WidgetAsk.DISCOVER_CARD))
    }

    @Test
    fun reminderOpensAreCounted() = runTest {
        assertEquals(1, asks.recordReminderOpen())
        assertEquals(2, asks.recordReminderOpen())
        assertEquals(3, asks.recordReminderOpen())
    }

    @Test
    fun aRestoreOnAnotherInstallStartsTheCountsAgainButKeepsDontAskAgain() = runTest {
        listOf(WidgetAsk.HOME_CARD, WidgetAsk.LIKES, WidgetAsk.PLAN_DAY).forEach {
            asks.claim(it)
            today = today.plusDays(1)
        }
        assertFalse(asks.canAsk())
        val newPhone = WidgetAsks(store, widgets, { today }, { 2L })
        assertTrue(newPhone.claim(WidgetAsk.HOME_CARD))

        newPhone.stopAsking()
        val another = WidgetAsks(store, widgets, { today.plusDays(1) }, { 3L })
        assertFalse(another.canAsk())
    }
}
