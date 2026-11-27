package aarnav100.developer.biblescroll.feature.widgetask

import aarnav100.developer.biblescroll.data.bible.model.VerseRef
import aarnav100.developer.biblescroll.data.widgetask.WidgetAsk
import aarnav100.developer.biblescroll.data.widgetask.WidgetAsks
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Counts app opens from the daily reminder (a number on the phone, nothing else). On the 3rd, if the shared limit
 * allows, the feed shows "Don't wait for the reminder" on the verse the reminder opened. MainActivity reports opens.
 */
@Singleton
class ReminderWidgetAsk @Inject constructor(private val asks: WidgetAsks) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _pending = MutableStateFlow<VerseRef?>(null)

    /** The reminder's verse, waiting for the feed to show the line on it. */
    val pending: StateFlow<VerseRef?> = _pending.asStateFlow()

    fun onOpenedFromReminder(ref: VerseRef) {
        scope.launch {
            val opens = asks.recordReminderOpen()
            if (opens >= WidgetAsks.REMINDER_OPENS_BEFORE_ASK && asks.claim(WidgetAsk.REMINDER)) _pending.value = ref
        }
    }

    fun consume() {
        _pending.value = null
    }
}
