package aarnav100.developer.biblescroll.data.widgetask

import aarnav100.developer.biblescroll.data.rating.AskLock
import aarnav100.developer.biblescroll.data.rating.RatingAsks
import aarnav100.developer.biblescroll.widget.HomeScreenWidgets
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/** The places that may suggest adding the verse widget (docs/spec.md "Widget asks"). */
enum class WidgetAsk(val key: String, val allowedOnRatingDay: Boolean = false) {
    /** A full-page card over the feed after the 10th verse of a session. */
    FEED_CARD("feed", allowedOnRatingDay = true),

    /** A card between the Discover cards, after the 5th one of a visit. */
    DISCOVER_CARD("discover", allowedOnRatingDay = true),

    /** Moments: the 3rd liked verse, a finished plan day, a 3-day streak. */
    LIKES("likes"),
    PLAN_DAY("plan_day"),
    STREAK("streak"),

    /** A line on the verse the daily reminder opened, the 3rd time the app is opened from it. */
    REMINDER("reminder"),

    /** Home fallback card, from day 7 if no other ask has been shown. */
    HOME_CARD("home"),
}

/**
 * The shared limit on widget asks, so they never feel like nagging: at most [MAX_ASKS] in total, never two on one
 * day, each moment at most once, nothing but the feed and Discover cards on a day a rating ask showed
 * (data/rating/RatingAsks.kt: Play often shows no sheet, so that must not hide those two), and none once a widget is on the home screen (or the launcher can't add one in a
 * tap). The always-there "Add to home screen" in Verse actions isn't an ask and isn't counted.
 *
 * Everything is kept in the settings DataStore on the phone (a count, a date, which asks were used, how often the
 * reminder opened the app). Nothing leaves the device. Not in export/import (BackupSettings.NOT_EXPORTED).
 *
 * Auto Backup copies the whole settings file to a new phone, so the counts are tied to this install's
 * firstInstallTime: on a new phone (or a reinstall) they start again. "Don't ask again" is kept.
 */
@Singleton
class WidgetAsks internal constructor(
    private val dataStore: DataStore<Preferences>,
    private val widgets: HomeScreenWidgets,
    private val today: () -> LocalDate,
    private val installTime: () -> Long,
) {
    @Inject
    constructor(dataStore: DataStore<Preferences>, widgets: HomeScreenWidgets, @ApplicationContext context: Context) :
        this(dataStore, widgets, LocalDate::now, { firstInstallTime(context) })

    private val lock = AskLock
    private var installChecked = false

    private val prefs = flow {
        resetIfNewInstall()
        emitAll(dataStore.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it })
    }

    /** Counts restored by Auto Backup from another install start again; "Don't ask again" stays. */
    private suspend fun resetIfNewInstall() {
        if (installChecked) return
        val install = installTime()
        try {
            dataStore.edit {
                if (it[INSTALL] != install) {
                    it.remove(SHOWN); it.remove(LAST_DAY); it.remove(USED); it.remove(REMINDER_OPENS)
                    it[INSTALL] = install
                }
            }
            installChecked = true
        } catch (_: IOException) {
            // Try again next time; the asks just use what's stored meanwhile.
        }
    }

    /** Whether an ask may be shown now (doesn't use one up). */
    suspend fun canAsk(): Boolean = canAsk(prefs.first(), null)

    /** Whether [ask] in particular may be shown now: the shared limit, and not already used. */
    suspend fun canAsk(ask: WidgetAsk): Boolean = prefs.first().let { canAsk(it, ask) && ask.key !in used(it) }

    /**
     * Uses one ask for [ask] if allowed. Returns true when the caller should show it. Checked and recorded under one
     * lock, so two screens can't both win on the same day.
     */
    suspend fun claim(ask: WidgetAsk): Boolean = lock.withLock {
        val p = prefs.first()
        if (!canAsk(p, ask) || ask.key in used(p)) return false
        dataStore.edit {
            it[SHOWN] = (p[SHOWN] ?: 0) + 1
            it[LAST_DAY] = today().toEpochDay().toInt()
            it[USED] = (used(p) + ask.key).joinToString(",")
        }
        true
    }

    /** Whether any ask has ever been shown (the Home fallback card waits for none). */
    suspend fun anyShown(): Boolean = (prefs.first()[SHOWN] ?: 0) > 0

    /** The daily reminder opened the app; returns how many times it has. */
    suspend fun recordReminderOpen(): Int = lock.withLock {
        resetIfNewInstall()
        var count = 0
        dataStore.edit { count = (it[REMINDER_OPENS] ?: 0) + 1; it[REMINDER_OPENS] = count }
        count
    }

    /** "Don't ask again" from any ask. */
    suspend fun stopAsking() {
        dataStore.edit { it[NEVER] = true }
    }

    private fun canAsk(p: Preferences, ask: WidgetAsk?): Boolean =
        p[NEVER] != true &&
            (p[SHOWN] ?: 0) < MAX_ASKS &&
            p[LAST_DAY] != today().toEpochDay().toInt() &&
            (ask?.allowedOnRatingDay == true || p[RatingAsks.LAST_DAY] != today().toEpochDay().toInt()) &&
            widgets.canPin() &&
            !widgets.hasWidget()

    private fun used(p: Preferences): Set<String> = p[USED]?.split(',')?.filter { it.isNotEmpty() }?.toSet().orEmpty()

    companion object {
        const val MAX_ASKS = 3

        /** The reminder line shows on this open (decided with the user, 2026-11-25). */
        const val REMINDER_OPENS_BEFORE_ASK = 3

        /** The feed card shows after this many verses in one session. */
        const val FEED_VERSES_BEFORE_ASK = 10

        /** The Discover card shows after this many cards in one visit. */
        const val DISCOVER_CARDS_BEFORE_ASK = 5

        /** The streak moment: this many days in a row. */
        const val STREAK_DAYS = 3

        /** The likes moment: this many liked verses. */
        const val LIKES = 3

        /** The Home fallback card: days since install. */
        const val HOME_CARD_AFTER_DAYS = 7L

        internal val SHOWN = intPreferencesKey("widget_asks_shown")
        internal val LAST_DAY = intPreferencesKey("widget_ask_last_day")
        internal val USED = stringPreferencesKey("widget_asks_used")
        internal val NEVER = booleanPreferencesKey("widget_asks_never")
        internal val REMINDER_OPENS = intPreferencesKey("widget_reminder_opens")
        internal val INSTALL = longPreferencesKey("widget_asks_install")

        private fun firstInstallTime(context: Context): Long =
            context.packageManager.getPackageInfo(context.packageName, 0).firstInstallTime
    }
}
