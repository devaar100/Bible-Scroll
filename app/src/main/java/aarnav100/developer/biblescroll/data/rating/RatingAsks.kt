package aarnav100.developer.biblescroll.data.rating

import aarnav100.developer.biblescroll.data.widgetask.WidgetAsks
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/** The moments that may bring up Google Play's rating sheet (docs/spec.md "Rating asks"). */
enum class RatingMoment(val key: String) {
    /** Onboarding just finished (the user lands on Home). */
    ONBOARDING("onboarding"),
    FIRST_LIKE("like"),
    FIRST_BOOKMARK("bookmark"),
    FIRST_NOTE("note"),
    FIRST_PLAN_DAY("plan_day"),
    FIRST_SHARE_IMAGE("share_image"),

    /** The 3rd, 5th, 7th… fresh launch. The only moment that repeats. */
    LAUNCH("launch"),
}

/**
 * When to ask for a Play rating (decided with the user, 2026-11-28): each first-time moment at most once, the
 * 3rd/5th/7th… fresh launch every time, never two rating asks on one day and never on a day a widget ask showed
 * (and widget asks skip a day a rating ask showed). No overall cap. A first-time moment that lands on a day
 * that already had an ask is used up and skipped. Google's own quota then decides whether the sheet really shows,
 * and the app can't tell whether anyone rated.
 *
 * Kept in the settings DataStore on this phone only (BackupSettings.NOT_EXPORTED). Like [WidgetAsks], the counts
 * are tied to this install's firstInstallTime, so an Auto Backup restore on a new phone starts them again.
 *
 * A moment only counts while the app is on screen ([listening]); a like from the home-screen widget is ignored.
 */
@Singleton
class RatingAsks internal constructor(
    private val dataStore: DataStore<Preferences>,
    private val today: () -> LocalDate,
    private val installTime: () -> Long,
) {
    @Inject
    constructor(dataStore: DataStore<Preferences>, @ApplicationContext context: Context) :
        this(dataStore, LocalDate::now, { firstInstallTime(context) })

    private val lock = AskLock
    private var installChecked = false

    private val _requests = MutableSharedFlow<RatingMoment>(extraBufferCapacity = 1)

    /** Moments that passed the rules: MainActivity shows the Play rating sheet for each. */
    val requests: SharedFlow<RatingMoment> = _requests.asSharedFlow()

    private val listening get() = _requests.subscriptionCount.value > 0

    private suspend fun prefs(): Preferences {
        resetIfNewInstall()
        return try {
            dataStore.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }.first()
        } catch (_: IOException) {
            emptyPreferences()
        }
    }

    private suspend fun resetIfNewInstall() {
        if (installChecked) return
        val install = installTime()
        try {
            dataStore.edit {
                if (it[INSTALL] != install) {
                    it.remove(USED); it.remove(LAST_DAY); it.remove(LAUNCHES)
                    it[INSTALL] = install
                }
            }
            installChecked = true
        } catch (_: IOException) {
            // Try again next time.
        }
    }

    /** [moment] happened. Asks for a rating if the rules allow; returns whether it did. */
    suspend fun onMoment(moment: RatingMoment): Boolean = lock.withLock {
        if (!listening) return false
        val p = prefs()
        val used = used(p)
        if (moment != RatingMoment.LAUNCH && moment.key in used) return false
        val day = today().toEpochDay().toInt()
        val blocked = p[LAST_DAY] == day || p[WidgetAsks.LAST_DAY] == day
        try {
            dataStore.edit {
                if (moment != RatingMoment.LAUNCH) it[USED] = (used + moment.key).joinToString(",")
                if (!blocked) it[LAST_DAY] = day
            }
        } catch (_: IOException) {
            return false
        }
        if (blocked) return false
        _requests.tryEmit(moment)
    }

    /** A fresh launch (not a rotation, not back from recent apps). Returns this install's launch count. */
    suspend fun recordLaunch(): Int = lock.withLock {
        resetIfNewInstall()
        var count = 0
        try {
            dataStore.edit { count = (it[LAUNCHES] ?: 0) + 1; it[LAUNCHES] = count }
        } catch (_: IOException) {
        }
        count
    }

    private fun used(p: Preferences): Set<String> = p[USED]?.split(',')?.filter { it.isNotEmpty() }?.toSet().orEmpty()

    companion object {
        /** Launch asks: the 3rd launch, then every second one (5th, 7th…). */
        fun isLaunchAsk(count: Int): Boolean = count >= 3 && count % 2 == 1

        internal val USED = stringPreferencesKey("rating_asks_used")
        internal val LAST_DAY = intPreferencesKey("rating_ask_last_day")
        internal val LAUNCHES = intPreferencesKey("app_launches")
        internal val INSTALL = longPreferencesKey("rating_asks_install")

        private fun firstInstallTime(context: Context): Long =
            context.packageManager.getPackageInfo(context.packageName, 0).firstInstallTime
    }
}
