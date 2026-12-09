package aarnav100.developer.biblescroll.ui.navigation

import aarnav100.developer.biblescroll.data.bible.model.VerseRef
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * `biblescroll://study/<book>/<chapter>/<verse>`: opens the D2 study page for a verse. Sent only as an explicit
 * intent to MainActivity (the widget's Study button), so no exported intent filter is needed.
 */
object StudyLinks {
    private const val PREFIX = "biblescroll://study/"
    private val PATTERN = Regex("""^biblescroll://study/(\d{1,2})/(\d{1,3})/(\d{1,3})/?$""")

    fun build(ref: VerseRef): String = "$PREFIX${ref.bookId}/${ref.chapter}/${ref.verse}"

    /** Null for anything that isn't a well-formed study link with book 1-66 and positive numbers. */
    fun parse(link: String?): VerseRef? {
        val match = PATTERN.matchEntire(link ?: return null) ?: return null
        val (book, chapter, verse) = match.destructured.toList().map { it.toInt() }
        if (book !in 1..66 || chapter < 1 || verse < 1) return null
        return VerseRef(book, chapter, verse)
    }
}

/** A study link waiting to be opened; the app UI pushes the study page and consumes it. */
@Singleton
class PendingStudyLink @Inject constructor() {
    private val _ref = MutableStateFlow<VerseRef?>(null)
    val ref: StateFlow<VerseRef?> = _ref.asStateFlow()

    /**
     * Whether the link started the app (MainActivity was created for it). Back from that study then leaves the app
     * instead of showing the tab underneath; if the app was already open, Back returns to where the reader was.
     */
    @Volatile
    var startedApp: Boolean = false
        private set

    fun post(ref: VerseRef, startedApp: Boolean) {
        this.startedApp = startedApp
        _ref.value = ref
    }

    /** Clears [ref] only if it's still the pending one, so a newer link isn't lost. */
    fun consume(ref: VerseRef) {
        _ref.compareAndSet(ref, null)
    }
}
