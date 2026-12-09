package aarnav100.developer.biblescroll.feature.rating

import aarnav100.developer.biblescroll.data.rating.RatingAsks
import aarnav100.developer.biblescroll.data.rating.RatingMoment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** For screens that report a rating moment themselves (plan day read, image shared). */
@HiltViewModel
class RatingViewModel @Inject constructor(private val asks: RatingAsks) : ViewModel() {
    fun onMoment(moment: RatingMoment) {
        viewModelScope.launch { asks.onMoment(moment) }
    }
}
