package aarnav100.developer.biblescroll.data.rating

import kotlinx.coroutines.sync.Mutex

/**
 * Held by [RatingAsks] and WidgetAsks while each checks and records "asked today", so a widget ask and a rating ask
 * set off by the same moment (the first plan day read) can't both show.
 */
internal val AskLock = Mutex()
