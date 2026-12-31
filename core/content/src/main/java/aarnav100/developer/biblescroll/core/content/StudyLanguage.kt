package aarnav100.developer.biblescroll.core.content

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The language studies are shown in: the app's UI language when studies are published in it, else English.
 * The app sets it (AppLanguage); the content module only reads it.
 */
@Singleton
class StudyLanguage @Inject constructor() {
    private val _current = MutableStateFlow(ENGLISH)
    val current: StateFlow<String> = _current.asStateFlow()

    fun set(language: String) {
        _current.value = if (language in OFFSETS) language else ENGLISH
    }

    companion object {
        const val ENGLISH = "en"

        /**
         * A translated copy of a book is stored, downloaded and refreshed as its own book, under the book id plus its
         * language's offset. Offsets are persisted in content.db: never change one.
         */
        private val OFFSETS = mapOf("es" to 100)

        fun isTranslated(language: String) = language in OFFSETS
        fun storageId(bookId: Int, language: String): Int = bookId + (OFFSETS[language] ?: 0)

        /** The Bible book id (1-66) of a stored book. */
        fun bookId(storageId: Int): Int = storageId % 100

        /** The language of a stored book. */
        fun languageOf(storageId: Int): String =
            OFFSETS.entries.firstOrNull { it.value == storageId - bookId(storageId) }?.key ?: ENGLISH
    }
}
