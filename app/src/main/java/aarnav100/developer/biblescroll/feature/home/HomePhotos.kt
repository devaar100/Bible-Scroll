package aarnav100.developer.biblescroll.feature.home

import aarnav100.developer.biblescroll.R
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable

/**
 * Stock photos bundled for Home and onboarding (devotional cover, plan cards, the welcome screen). Free-licence photos from Unsplash (Unsplash License),
 * chosen 2026-11-25 by the user as an exception to "original art". The Unsplash License needs no credit, and the user
 * asked for none in the app (2026-11-25); [Photo.photographer] and [Photo.source] are kept here as the record of where
 * each photo came from. WebP in res/drawable-nodpi, about 870 KB together. No network: they ship with the app.
 */
object HomePhotos {
    @Immutable
    data class Photo(@DrawableRes val res: Int, val photographer: String, val source: String)

    /** One photo per devotional cover style, so a devotional's photo matches its drawn cover's mood. */
    private val byCoverStyle = mapOf(
        "dawn" to Photo(R.drawable.photo_sunset_field, "Kenneth Thewissen", "https://unsplash.com/photos/D76DklsG-5U"),
        "meadow" to Photo(R.drawable.photo_green_hills, "Andrew Ridley", "https://unsplash.com/photos/Kt5hRENuotI"),
        "ocean" to Photo(R.drawable.photo_calm_coast, "Paul Jarvis", "https://unsplash.com/photos/gkT4FfgHO5o"),
        "ember" to Photo(R.drawable.photo_red_rocks, "Philippe Wuyts", "https://unsplash.com/photos/_h7aBovKia4"),
        "dusk" to Photo(R.drawable.photo_mountain_peaks, "Go Wild", "https://unsplash.com/photos/V0yAek6BgGk"),
        "stone" to Photo(R.drawable.photo_forest_cliffs, "Christian Joudrey", "https://unsplash.com/photos/mWRR1xj95hg"),
        "linen" to Photo(R.drawable.photo_field_path, "Paul Jarvis", "https://unsplash.com/photos/Ven2CV8IJ5A"),
        "night" to Photo(R.drawable.photo_northern_lights, "Vashishtha Jogi", "https://unsplash.com/photos/bClr95glx6k"),
    )

    /** Plan cards: one photo per bundled plan, chosen to suit the book, so no two plans share one (2026-11-25). */
    private val byPlan = mapOf(
        "1-john-5-days" to Photo(R.drawable.photo_candle, "Sixteen Miles Out", "https://unsplash.com/photos/3CA_-xcpulY"),
        "1-peter-5-days" to Photo(R.drawable.photo_rock_coast, "Kirk Thornton", "https://unsplash.com/photos/K1cer9hyppY"),
        "1-samuel-31-days" to Photo(R.drawable.photo_sheep, "Rolf Schmidbauer", "https://unsplash.com/photos/JCSwIop6hNw"),
        "acts-28-days" to Photo(R.drawable.photo_sailboat, "Ilse Orsel", "https://unsplash.com/photos/H8t039oZe2U"),
        "bible-in-a-year" to Photo(R.drawable.photo_bible_page, "Aaron Burden", "https://unsplash.com/photos/9zsHNt5OpqE"),
        "colossians-4-days" to Photo(R.drawable.photo_old_oak, "Adam Kring", "https://unsplash.com/photos/onpoY1_ar24"),
        "daniel-12-days" to Photo(R.drawable.photo_lion, "Elie Khoury", "https://unsplash.com/photos/GidYc-pS9sM"),
        "ephesians-6-days" to Photo(R.drawable.photo_ruins, "Burak Oskay", "https://unsplash.com/photos/N7QZ3_85Mf8"),
        "esther-10-days" to Photo(R.drawable.photo_stone_arch, "Zoshua Colah", "https://unsplash.com/photos/woc89ooshIY"),
        "exodus-40-days" to Photo(R.drawable.photo_desert, "Fernando Paredes Murillo", "https://unsplash.com/photos/Xc6gtOwSMSA"),
        "galatians-6-days" to Photo(R.drawable.photo_birds, "Jakub Pabis", "https://unsplash.com/photos/GXtjXPCt0NM"),
        "genesis-50-days" to Photo(R.drawable.photo_night_sky, "Joshua Woroniecki", "https://unsplash.com/photos/0289jpHHk0o"),
        "gospels-30-days" to Photo(R.drawable.photo_boat_calm_sea, "Sylvain Brison", "https://unsplash.com/photos/X_aF9qf2lIk"),
        "hebrews-13-days" to Photo(R.drawable.photo_anchor, "W.S. Coda", "https://unsplash.com/photos/i71Uz2QPzpA"),
        "james-5-days" to Photo(R.drawable.photo_soil_hands, "Alicia Christin Gerald", "https://unsplash.com/photos/bQ9y93kdk4c"),
        "john-21-days" to Photo(R.drawable.photo_forest_light, "Michael Held", "https://unsplash.com/photos/gghk1DME6Cw"),
        "jonah-4-days" to Photo(R.drawable.photo_storm_waves, "Eric Prouzet", "https://unsplash.com/photos/qer0MSshAQ4"),
        "joshua-24-days" to Photo(R.drawable.photo_river_valley, "Bernhard", "https://unsplash.com/photos/lP7XURzQkO4"),
        "luke-24-days" to Photo(R.drawable.photo_sunset_sail, "Knut Troim", "https://unsplash.com/photos/tEjBzUns8SQ"),
        "mark-16-days" to Photo(R.drawable.photo_field_road, "Nikolett Emmert", "https://unsplash.com/photos/hlaHha8iq9g"),
        "matthew-28-days" to Photo(R.drawable.photo_hill_path, "Akshay Madivanan", "https://unsplash.com/photos/3CjWMBwaKlQ"),
        "new-testament-90-days" to Photo(R.drawable.photo_bible_coffee, "Sixteen Miles Out", "https://unsplash.com/photos/Iz6x7yHMkQA"),
        "philippians-4-days" to Photo(R.drawable.photo_sunrise_field, "Federico Respini", "https://unsplash.com/photos/sYffw0LNr7s"),
        "proverbs-31-days" to Photo(R.drawable.photo_forest_road, "Maksim Shutov", "https://unsplash.com/photos/H8vhhepiiaU"),
        "psalms-60-days" to Photo(R.drawable.photo_golden_mountains, "Artem Sapegin", "https://unsplash.com/photos/8c6eS43iq1o"),
        "psalms-and-proverbs-month" to Photo(R.drawable.photo_mountain_lake, "Ivana Cajina", "https://unsplash.com/photos/Pp9wrdcwUTM"),
        "revelation-22-days" to Photo(R.drawable.photo_sun_rays, "Diego PH", "https://unsplash.com/photos/vTitvl4O2kE"),
        "romans-16-days" to Photo(R.drawable.photo_columns, "Konstantin Dyadyun", "https://unsplash.com/photos/KWsK9GIck_E"),
        "ruth-4-days" to Photo(R.drawable.photo_wheat, "Melissa Askew", "https://unsplash.com/photos/y4xZxzN754M"),
    )

    /** Onboarding welcome (O1): an open Bible by the water at sunset. */
    val welcome = Photo(R.drawable.photo_bible_by_water, "Aaron Burden", "https://unsplash.com/photos/535Npq1wFG8")

    /** Unknown styles (a newer pipeline) fall back to linen's photo, as the drawn cover does. */
    fun forDevotional(coverStyle: String): Photo = byCoverStyle[coverStyle] ?: byCoverStyle.getValue("linen")

    private val planPhotos = byPlan.values.toList()

    /** A bundled plan's own photo; a plan the reader built gets one picked by its id (String.hashCode is defined by the JLS). */
    fun forPlan(planId: String): Photo = byPlan[planId] ?: planPhotos[Math.floorMod(planId.hashCode(), planPhotos.size)]

}
