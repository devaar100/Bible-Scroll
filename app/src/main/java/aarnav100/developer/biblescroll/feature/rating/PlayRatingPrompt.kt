package aarnav100.developer.biblescroll.feature.rating

import aarnav100.developer.biblescroll.data.rating.RatingAsks
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.android.play.core.ktx.launchReview
import com.google.android.play.core.ktx.requestReview
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Shows Google Play's in-app rating sheet for each moment [RatingAsks] lets through, while this activity is on
 * screen. Google's sheet straight away, with no "Enjoying the app?" question first (Play's guidelines). Play decides
 * whether it really appears (quota, sideloaded builds), and never tells the app whether the person rated.
 */
fun ComponentActivity.showPlayRatingOnRequest(asks: RatingAsks) {
    val manager = ReviewManagerFactory.create(this)
    lifecycleScope.launch {
        repeatOnLifecycle(Lifecycle.State.STARTED) {
            asks.requests.collect { moment ->
                Log.i("PlayRating", "Rating ask: $moment")
                // Let the moment land first (the heart animation, the page after onboarding).
                delay(SETTLE_MILLIS)
                try {
                    val info = manager.requestReview()
                    manager.launchReview(this@showPlayRatingOnRequest, info)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w("PlayRating", "Rating sheet not available", e)
                }
            }
        }
    }
}

private const val SETTLE_MILLIS = 1_200L
