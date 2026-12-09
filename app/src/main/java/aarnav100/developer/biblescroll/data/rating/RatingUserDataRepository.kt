package aarnav100.developer.biblescroll.data.rating

import aarnav100.developer.biblescroll.data.bible.model.VerseRef
import aarnav100.developer.biblescroll.data.user.LocalUserDataRepository
import aarnav100.developer.biblescroll.data.user.UserDataRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The app's [UserDataRepository]: the local one, plus the first-like and first-bookmark rating moments
 * wherever they happen (feed, Discover, plan reader). (The first note is asked when the note sheet closes, in VerseNoteViewModel.) A like from the home-screen widget doesn't count: the app
 * isn't on screen, so [RatingAsks] ignores it.
 */
@Singleton
class RatingUserDataRepository @Inject constructor(
    private val local: LocalUserDataRepository,
    private val ratingAsks: RatingAsks,
) : UserDataRepository by local {

    override suspend fun setLiked(ref: VerseRef, liked: Boolean) {
        local.setLiked(ref, liked)
        if (liked) ratingAsks.onMoment(RatingMoment.FIRST_LIKE)
    }

    override suspend fun setBookmarked(ref: VerseRef, bookmarked: Boolean) {
        local.setBookmarked(ref, bookmarked)
        if (bookmarked) ratingAsks.onMoment(RatingMoment.FIRST_BOOKMARK)
    }
}
