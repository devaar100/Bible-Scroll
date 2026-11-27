package aarnav100.developer.biblescroll.ui.navigation

import aarnav100.developer.biblescroll.data.bible.model.VerseRef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyLinksTest {

    @Test
    fun roundTrips() {
        val ref = VerseRef(43, 3, 16)
        assertEquals("biblescroll://study/43/3/16", StudyLinks.build(ref))
        assertEquals(ref, StudyLinks.parse(StudyLinks.build(ref)))
    }

    @Test
    fun rejectsAnythingElse() {
        listOf(
            null, "", "biblescroll://verse/43/3/16", "biblescroll://study/43/3", "biblescroll://study/0/1/1",
            "biblescroll://study/67/1/1", "biblescroll://study/43/3/0", "biblescroll://study/43/3/16?x=1",
        ).forEach { assertNull(it, StudyLinks.parse(it)) }
        // A study link isn't a verse link either, so it never also opens the feed.
        assertNull(VerseLinks.parse(StudyLinks.build(VerseRef(43, 3, 16))))
    }

    @Test
    fun consumeOnlyClearsTheMatchingLinkAndKeepsWhetherItStartedTheApp() {
        val pending = PendingStudyLink()
        pending.post(VerseRef(1, 1, 1), startedApp = true)
        assertTrue(pending.startedApp)
        pending.post(VerseRef(1, 1, 2), startedApp = false)
        assertFalse(pending.startedApp)
        pending.consume(VerseRef(1, 1, 1))
        assertEquals(VerseRef(1, 1, 2), pending.ref.value)
        pending.consume(VerseRef(1, 1, 2))
        assertNull(pending.ref.value)
    }
}
