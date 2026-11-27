package aarnav100.developer.biblescroll.widget

import aarnav100.developer.biblescroll.data.settings.SettingsRepository
import aarnav100.developer.biblescroll.data.user.UserDataRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Redraws placed widgets when something they draw changes in the app: the reading background, the accent, "Hide AI
 * studies" (the Study tile) or the like on the widget's verse. A Glance session only lives briefly after a redraw,
 * so the widget can't watch these itself. Runs only while the app process is alive and does nothing between
 * changes (DataStore and Room flows); the first value is skipped, since the widget already drew it.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class WidgetRedraws @Inject constructor(
    private val settings: SettingsRepository,
    private val userData: UserDataRepository,
    private val widgetVerses: WidgetVerseRepository,
    private val homeScreen: HomeScreenWidgets,
    private val refresher: WidgetRefresher,
) {
    /** What the widget shows that can change from inside the app (the verse itself redraws through its own setters). */
    internal val drawn: Flow<Any> = combine(
        settings.settings.map { Triple(it.readingBackground, it.accent, it.hideAiStudies) }.distinctUntilChanged(),
        widgetVerses.display.map { it.ref }.distinctUntilChanged()
            .flatMapLatest { ref -> userData.likedVerses().map { ref in it } }
            .distinctUntilChanged(),
    ) { appearance, liked -> appearance to liked }.distinctUntilChanged()

    /** Collect for the life of the process (BibleScrollApplication). */
    suspend fun run() {
        drawn.drop(1).collect {
            if (homeScreen.hasWidget()) refresher.refresh()
        }
    }
}
