package aarnav100.developer.biblescroll.widget

import aarnav100.developer.biblescroll.MainActivity
import aarnav100.developer.biblescroll.R
import aarnav100.developer.biblescroll.data.bible.model.VerseRef
import aarnav100.developer.biblescroll.data.settings.AppSettings
import aarnav100.developer.biblescroll.data.settings.SettingsRepository
import aarnav100.developer.biblescroll.data.user.UserDataRepository
import aarnav100.developer.biblescroll.ui.navigation.StudyLinks
import aarnav100.developer.biblescroll.ui.navigation.VerseLinks
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontFamily
import androidx.glance.text.FontStyle
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.floor

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun widgetVerses(): WidgetVerseRepository
    fun userData(): UserDataRepository
    fun settings(): SettingsRepository
}

/**
 * Home-screen verse widget (B11): a fixed verse or the Verse of the Day, in three layouts by size: small (2x1, two
 * lines and the reference), medium (3x2, the default) and large (4x3, the verse plus Like / Next / Study). Colours
 * follow the feed's reading background and the accent; tapping the verse opens it in the feed.
 */
class VerseWidget : GlanceAppWidget() {

    /** Exact sizes, so the verse gets as many lines as the space really holds. */
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(context, WidgetEntryPoint::class.java)
        val repo = entryPoint.widgetVerses()
        // Verse of the Day mode: pick up a date (or zone) change whenever the widget is drawn.
        repo.refreshDate()
        val settingsFlow = entryPoint.settings().settings
        val likedFlow = entryPoint.userData().likedVerses().safe()
        // First values up front, so the first frame already has the right colours and heart.
        val initialSettings = settingsFlow.first()
        val initialLiked = likedFlow.first()
        provideContent {
            val display by repo.display.collectAsState(initial = null)
            val settings by settingsFlow.collectAsState(initial = initialSettings)
            val liked by likedFlow.collectAsState(initial = initialLiked)
            WidgetContent(
                context = context,
                display = display,
                settings = settings,
                liked = display?.ref?.let { it in liked } == true,
            )
        }
    }

    companion object {
        /** At least this big (both ways) for the large layout with the action tiles. */
        val LARGE_WIDTH = 250.dp
        val LARGE_HEIGHT = 180.dp

        /** Below either of these, the small layout (no label, no translation). */
        val MEDIUM_WIDTH = 180.dp
        val MEDIUM_HEIGHT = 100.dp
    }
}

/** user.db that won't open shouldn't break the widget: draw it without hearts instead. */
private fun Flow<Set<VerseRef>>.safe(): Flow<Set<VerseRef>> = catch { e ->
    Log.e("VerseWidget", "Couldn't read liked verses", e)
    emit(emptySet())
}

private enum class WidgetLayout { Small, Medium, Large }

@Composable
private fun WidgetContent(context: Context, display: WidgetDisplay?, settings: AppSettings, liked: Boolean) {
    val size = LocalSize.current
    val layout = when {
        size.width >= VerseWidget.LARGE_WIDTH && size.height >= VerseWidget.LARGE_HEIGHT -> WidgetLayout.Large
        size.width < VerseWidget.MEDIUM_WIDTH || size.height < VerseWidget.MEDIUM_HEIGHT -> WidgetLayout.Small
        else -> WidgetLayout.Medium
    }
    val palette = widgetPalette(settings.readingBackground, settings.accent)
    val fontScale = context.resources.configuration.fontScale
    val padding = when (layout) {
        WidgetLayout.Small -> if (size.height < 70.dp) 8.dp else 12.dp
        WidgetLayout.Medium -> if (size.width >= 250.dp) 18.dp else 16.dp
        WidgetLayout.Large -> 18.dp
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(20.dp)
            // A tinted rounded shape rather than a plain colour, so the corners are round below Android 12 too.
            .background(ImageProvider(R.drawable.widget_shape_20), colorFilter = ColorFilter.tint(ColorProvider(palette.background)))
            .padding(horizontal = if (layout == WidgetLayout.Small) 12.dp else padding, vertical = padding)
            .clickable(actionStartActivity(openIntent(context, display?.let { VerseLinks.build(it.ref) }))),
        verticalAlignment = if (layout == WidgetLayout.Large) Alignment.Top else Alignment.CenterVertically,
    ) {
        if (display == null) return@Column
        val showLabel = display.isVerseOfTheDay && layout != WidgetLayout.Small
        when (layout) {
            WidgetLayout.Small -> {
                val verseSize = if (size.height < 64.dp) 12.sp else 13.sp
                val refHeight = lineHeight(12.sp, fontScale)
                val lines = linesThatFit(size.height - padding * 2 - refHeight - 2.dp, verseSize, fontScale, max = if (size.height >= 100.dp) 4 else 2)
                VerseText(display.text, palette, verseSize, lines, italic = true)
                Spacer(GlanceModifier.height(2.dp))
                ReferenceText(display.reference, palette, 12.sp)
            }
            WidgetLayout.Medium -> {
                val verseSize = if (size.height >= 140.dp) 17.sp else 15.sp
                val labelHeight = if (showLabel) lineHeight(12.sp, fontScale) + 6.dp else 0.dp
                val refHeight = lineHeight(13.sp, fontScale) + 10.dp
                val lines = linesThatFit(size.height - padding * 2 - labelHeight - refHeight, verseSize, fontScale, max = 10)
                if (showLabel) Label(context, palette)
                VerseText(display.text, palette, verseSize, lines, italic = false)
                Spacer(GlanceModifier.height(10.dp))
                ReferenceText(context.getString(R.string.two_parts, display.reference, display.translationId), palette, 13.sp)
            }
            WidgetLayout.Large -> {
                val verseSize = 20.sp
                val labelHeight = if (showLabel) lineHeight(12.sp, fontScale) + 6.dp else 0.dp
                val refHeight = lineHeight(13.sp, fontScale) + 10.dp
                val lines = linesThatFit(
                    size.height - padding * 2 - labelHeight - refHeight - TILE_GAP - tileHeight(fontScale),
                    verseSize, fontScale, max = 12,
                )
                if (showLabel) Label(context, palette)
                Box(GlanceModifier.defaultWeight().fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                    Column {
                        VerseText(display.text, palette, verseSize, lines, italic = true)
                        Spacer(GlanceModifier.height(10.dp))
                        ReferenceText(context.getString(R.string.two_parts, display.reference, display.translationId), palette, 13.sp)
                    }
                }
                Spacer(GlanceModifier.height(TILE_GAP))
                ActionTiles(context, display, palette, liked, showStudy = !settings.hideAiStudies, fontScale = fontScale)
            }
        }
    }
}

@Composable
private fun Label(context: Context, palette: WidgetPalette) {
    Text(
        text = context.getString(R.string.votd_title),
        maxLines = 1,
        style = TextStyle(color = ColorProvider(palette.secondaryText), fontWeight = FontWeight.Medium, fontSize = 12.sp),
    )
    Spacer(GlanceModifier.height(6.dp))
}

/** Glance can't load bundled fonts, so Scripture uses the system serif here. */
@Composable
private fun VerseText(text: String, palette: WidgetPalette, fontSize: TextUnit, maxLines: Int, italic: Boolean) {
    Text(
        text = text,
        maxLines = maxLines,
        style = TextStyle(
            color = ColorProvider(palette.text),
            fontFamily = FontFamily.Serif,
            fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
            fontSize = fontSize,
        ),
    )
}

@Composable
private fun ReferenceText(text: String, palette: WidgetPalette, fontSize: TextUnit) {
    Text(
        text = text,
        maxLines = 1,
        style = TextStyle(color = ColorProvider(palette.accent), fontWeight = FontWeight.Medium, fontSize = fontSize),
    )
}

/** Large layout: Like (toggles here), Next (opens the following verse) and Study (opens the D2 study page). */
@Composable
private fun ActionTiles(context: Context, display: WidgetDisplay, palette: WidgetPalette, liked: Boolean, showStudy: Boolean, fontScale: Float) {
    val ref = display.ref
    Row(GlanceModifier.fillMaxWidth()) {
        Tile(
            icon = if (liked) R.drawable.ic_widget_heart_filled else R.drawable.ic_widget_heart,
            iconColor = if (liked) palette.like else palette.text,
            label = context.getString(R.string.widget_like),
            description = context.getString(if (liked) R.string.widget_unlike_cd else R.string.widget_like_cd, display.reference),
            action = actionRunCallback<ToggleLikeAction>(
                actionParametersOf(
                    ToggleLikeAction.Book to ref.bookId,
                    ToggleLikeAction.Chapter to ref.chapter,
                    ToggleLikeAction.Verse to ref.verse,
                    ToggleLikeAction.Like to !liked,
                ),
            ),
            palette = palette,
            fontScale = fontScale,
        )
        Spacer(GlanceModifier.width(8.dp))
        Tile(
            icon = R.drawable.ic_widget_next,
            iconColor = palette.text,
            label = context.getString(R.string.widget_next),
            description = context.getString(R.string.widget_next_cd),
            // No verse after this one (Revelation 22:21): open this verse instead.
            action = actionStartActivity(openIntent(context, VerseLinks.build(display.nextRef ?: ref))),
            palette = palette,
            fontScale = fontScale,
        )
        if (showStudy) {
            Spacer(GlanceModifier.width(8.dp))
            Tile(
                icon = R.drawable.ic_widget_study,
                iconColor = palette.text,
                label = context.getString(R.string.widget_study),
                description = context.getString(R.string.widget_study_cd, display.reference),
                action = actionStartActivity(openIntent(context, StudyLinks.build(ref))),
                palette = palette,
                fontScale = fontScale,
            )
        }
    }
}

@Composable
private fun androidx.glance.layout.RowScope.Tile(
    icon: Int,
    iconColor: Color,
    label: String,
    description: String,
    action: Action,
    palette: WidgetPalette,
    fontScale: Float,
) {
    Column(
        modifier = GlanceModifier
            .defaultWeight()
            .height(tileHeight(fontScale))
            .background(ImageProvider(R.drawable.widget_shape_12), colorFilter = ColorFilter.tint(ColorProvider(palette.tile)))
            .clickable(action)
            .semantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            provider = ImageProvider(icon),
            contentDescription = null,
            modifier = GlanceModifier.size(20.dp),
            colorFilter = ColorFilter.tint(ColorProvider(iconColor)),
        )
        Spacer(GlanceModifier.height(3.dp))
        Text(
            text = label,
            maxLines = 1,
            style = TextStyle(color = ColorProvider(palette.secondaryText), fontWeight = FontWeight.Medium, fontSize = 11.sp),
        )
    }
}

private val TILE_GAP = 12.dp

/** Icon, gap and an 11 sp label, with padding; grows with the font scale so the label isn't clipped. */
private fun tileHeight(fontScale: Float): Dp = 20.dp + 3.dp + lineHeight(11.sp, fontScale) + 18.dp

/** Roughly one line of text at [fontSize] (sp ≈ dp before the font scale), with the font's extra leading. */
private fun lineHeight(fontSize: TextUnit, fontScale: Float): Dp = (fontSize.value * fontScale * LINE_FACTOR).dp

private fun linesThatFit(height: Dp, fontSize: TextUnit, fontScale: Float, max: Int): Int =
    floor(height.value / lineHeight(fontSize, fontScale).value).toInt().coerceIn(1, max)

private const val LINE_FACTOR = 1.32f

/** Opens MainActivity on [link], reusing the running activity (onNewIntent) instead of stacking a new one. */
private fun openIntent(context: Context, link: String?) = Intent(context, MainActivity::class.java).apply {
    link?.let { data = Uri.parse(it) }
    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
}

/** Large widget's heart: likes or unlikes the widget's verse in user.db (the same like as the feed's), then redraws. */
class ToggleLikeAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val book = parameters[Book] ?: return
        val chapter = parameters[Chapter] ?: return
        val verse = parameters[Verse] ?: return
        val like = parameters[Like] ?: return
        val entryPoint = EntryPointAccessors.fromApplication(context.applicationContext, WidgetEntryPoint::class.java)
        try {
            entryPoint.userData().setLiked(VerseRef(book, chapter, verse), like)
        } catch (e: Exception) {
            Log.e("VerseWidget", "Couldn't change the like", e)
        }
        VerseWidget().update(context, glanceId)
    }

    companion object {
        val Book = ActionParameters.Key<Int>("book")
        val Chapter = ActionParameters.Key<Int>("chapter")
        val Verse = ActionParameters.Key<Int>("verse")
        val Like = ActionParameters.Key<Boolean>("like")
    }
}

class VerseWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = VerseWidget()

    /** First widget placed: arm the Verse of the Day midnight redraw if that mode is on. */
    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        syncMidnightUpdate(context)
    }

    /** Last widget removed: drop the midnight alarm. */
    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        syncMidnightUpdate(context)
    }

    private fun syncMidnightUpdate(context: Context) {
        val repo = EntryPointAccessors.fromApplication(context.applicationContext, WidgetEntryPoint::class.java).widgetVerses()
        // Not goAsync: GlanceAppWidgetReceiver may already hold this broadcast. The work is one DataStore read.
        widgetScope.launch {
            try {
                repo.syncMidnightUpdate()
            } catch (e: Exception) {
                Log.e("VerseWidget", "Couldn't sync the Verse of the Day redraw", e)
            }
        }
    }

    private companion object {
        val widgetScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }
}
