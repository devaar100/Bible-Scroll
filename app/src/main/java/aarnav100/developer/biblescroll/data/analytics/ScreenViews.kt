package aarnav100.developer.biblescroll.data.analytics

import aarnav100.developer.biblescroll.BuildConfig
import android.content.Context
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent

/**
 * Firebase Analytics screen views (decision 2026-11-28). Only the screen's name is sent, e.g. "DeepStudy" or "Home":
 * never route arguments (which verse, plan or note). The store build only; debug and qa log nothing.
 */
object ScreenViews {

    /** "aarnav100…navigation.DeepStudyRoute/{bookId}/{chapter}/{verse}" → "DeepStudy". */
    fun screenName(route: String): String =
        route.substringBefore('/').substringBefore('?').substringAfterLast('.').removeSuffix("Route")

    fun log(context: Context, route: String?) {
        if (!BuildConfig.FIREBASE_COLLECTION || route.isNullOrBlank()) return
        val name = screenName(route)
        FirebaseAnalytics.getInstance(context).logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
            param(FirebaseAnalytics.Param.SCREEN_NAME, name)
            param(FirebaseAnalytics.Param.SCREEN_CLASS, name)
        }
    }
}
