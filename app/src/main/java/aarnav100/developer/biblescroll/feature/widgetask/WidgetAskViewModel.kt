package aarnav100.developer.biblescroll.feature.widgetask

import aarnav100.developer.biblescroll.data.bible.model.VerseRef
import aarnav100.developer.biblescroll.data.settings.ReaderPreferences
import aarnav100.developer.biblescroll.data.user.UserDataRepository
import aarnav100.developer.biblescroll.data.widgetask.WidgetAsk
import aarnav100.developer.biblescroll.data.widgetask.WidgetAsks
import aarnav100.developer.biblescroll.widget.HomeScreenWidgets
import aarnav100.developer.biblescroll.widget.WidgetVerseRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/** A widget ask on screen. [ref] is the verse the widget would show; null means the Verse of the Day. */
data class WidgetAskUi(val ask: WidgetAsk, val ref: VerseRef?)

/**
 * The in-app widget asks for one screen (feed, Home, plan reader): decides when each may show, under the shared
 * limit in [WidgetAsks], and adds the widget. Scoped to the screen's back-stack entry, so the feed's "session" is the
 * Bible tab's lifetime.
 */
@HiltViewModel
class WidgetAskViewModel @Inject constructor(
    private val asks: WidgetAsks,
    private val widgets: HomeScreenWidgets,
    private val widgetVerses: WidgetVerseRepository,
    private val userData: UserDataRepository,
    private val readerPreferences: ReaderPreferences,
    private val reminderAsk: ReminderWidgetAsk,
) : ViewModel() {

    private val _shown = MutableStateFlow<WidgetAskUi?>(null)

    /** The ask showing now (a sheet, the feed card, the reminder line or the Home card), or null. */
    val shown: StateFlow<WidgetAskUi?> = _shown.asStateFlow()

    private val seenInFeed = HashSet<VerseRef>()

    /** Main feed: a verse settled. After every 10th different verse this session, the feed card may show. */
    fun onFeedVerseSettled(ref: VerseRef) {
        // On the verse after the 10th, 20th, ..., so the card doesn't cover the 10th before it's read.
        if (seenInFeed.add(ref) && seenInFeed.size > 1 && (seenInFeed.size - 1) % WidgetAsks.FEED_VERSES_BETWEEN_ASKS == 0) {
            claim(WidgetAsk.FEED_CARD, ref)
        }
    }

    private val seenInDiscover = HashSet<VerseRef>()

    /** Discover: a card settled. After every 10th different card, the widget card may follow it. */
    fun onDiscoverCardSettled(ref: VerseRef) {
        if (seenInDiscover.add(ref) && seenInDiscover.size % WidgetAsks.DISCOVER_CARDS_BETWEEN_ASKS == 0) {
            claim(WidgetAsk.DISCOVER_CARD, ref)
        }
    }

    /** A verse was just liked (feed or plan reader; not Discover). On the 3rd liked verse, after the heart animation. */
    fun onLiked(ref: VerseRef) {
        viewModelScope.launch {
            delay(LIKE_ANIMATION_MILLIS)
            if (userData.likedVerses().first().size >= WidgetAsks.LIKES) claim(WidgetAsk.LIKES, ref)
        }
    }

    /** A plan day was marked read (not the plan's last day, which has its own screen). */
    fun onPlanDayFinished() = claim(WidgetAsk.PLAN_DAY, null)

    /** Home: the current streak, whenever it changes. */
    fun onStreak(days: Int) {
        if (days >= WidgetAsks.STREAK_DAYS) claim(WidgetAsk.STREAK, null)
    }

    /** Home: the fallback card, from day 7 after install if no other ask has been shown. */
    fun onHomeShown(daysSinceInstall: Long) {
        if (daysSinceInstall < WidgetAsks.HOME_CARD_AFTER_DAYS) return
        viewModelScope.launch { if (!asks.anyShown()) claimNow(WidgetAsk.HOME_CARD, null) }
    }

    /** Feed: the reminder line, when the daily reminder opened the app on [current] and it's that line's turn. */
    fun onFeedVerse(current: VerseRef?) {
        val pending = reminderAsk.pending.value
        when {
            pending != null && pending == current -> {
                reminderAsk.consume()
                _shown.value = WidgetAskUi(WidgetAsk.REMINDER, pending)
            }
            // Moving to another verse puts the line, or the feed card (scrubbing past it), away.
            current != null && _shown.value?.ref != current &&
                (_shown.value?.ask == WidgetAsk.REMINDER || _shown.value?.ask == WidgetAsk.FEED_CARD) -> _shown.value = null
        }
    }

    /** "Add widget": sets what the widget shows, then the launcher's add-widget prompt. */
    fun add() {
        val ask = _shown.value ?: return
        _shown.value = null
        viewModelScope.launch {
            if (ask.ref != null) widgetVerses.setWidgetVerse(ask.ref, readerPreferences.translationId.first())
            else widgetVerses.setVerseOfTheDay()
            widgets.requestPin()
        }
    }

    /** "Not now", the close button, or swiping the feed card away. */
    fun dismiss() {
        _shown.value = null
    }

    /** "Don't ask again". */
    fun stopAsking() {
        _shown.value = null
        viewModelScope.launch { asks.stopAsking() }
    }

    private fun claim(ask: WidgetAsk, ref: VerseRef?) {
        if (_shown.value != null) return
        viewModelScope.launch { claimNow(ask, ref) }
    }

    private suspend fun claimNow(ask: WidgetAsk, ref: VerseRef?) {
        if (_shown.value == null && asks.claim(ask)) _shown.value = WidgetAskUi(ask, ref)
    }

    private companion object {
        /** The like burst on a verse page runs about this long; the sheet waits for it. */
        const val LIKE_ANIMATION_MILLIS = 900L
    }
}
