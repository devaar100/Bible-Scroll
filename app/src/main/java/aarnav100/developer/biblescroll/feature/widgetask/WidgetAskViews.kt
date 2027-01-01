package aarnav100.developer.biblescroll.feature.widgetask

import aarnav100.developer.biblescroll.ui.components.scrubber.ScrubberVisibility
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.minimumInteractiveComponentSize
import aarnav100.developer.biblescroll.ui.theme.scriptureSp
import aarnav100.developer.biblescroll.ui.theme.ScriptureTextStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.shape.CircleShape
import aarnav100.developer.biblescroll.R
import aarnav100.developer.biblescroll.data.bible.References
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import aarnav100.developer.biblescroll.data.settings.ThemeMode
import aarnav100.developer.biblescroll.data.widgetask.WidgetAsk
import aarnav100.developer.biblescroll.ui.theme.AppShapes
import aarnav100.developer.biblescroll.ui.theme.AppText
import aarnav100.developer.biblescroll.ui.theme.BibleScrollTheme
import aarnav100.developer.biblescroll.ui.theme.Literata
import aarnav100.developer.biblescroll.ui.theme.Spacing
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * A small copy of the home-screen widget: the verse in serif italic and the reference in the accent. Drawn in the
 * opposite theme to what's around it, so it reads as "a thing on your home screen".
 */
@Composable
fun WidgetPreviewTile(verseText: String, reference: String, dark: Boolean, modifier: Modifier = Modifier, maxLines: Int = 4) {
    val settings = BibleScrollTheme.settings
    BibleScrollTheme(settings.copy(themeMode = if (dark) ThemeMode.Dark else ThemeMode.Light)) {
        Column(
            modifier
                .background(MaterialTheme.colorScheme.background, AppShapes.medium)
                .padding(Spacing.l),
        ) {
            Text(
                verseText,
                fontFamily = Literata,
                fontStyle = FontStyle.Italic,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(Spacing.s))
            Text(reference, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, maxLines = 1)
        }
    }
}

/**
 * Feed card (after every 10th verse of a session): looks like one more verse page (pill, the verse just read, reference,
 * side buttons), with "Add" and "Not now" as the side buttons. Swiping up (or "Not now") slides it away onto the verse
 * underneath; it never blocks the scroll. The feed's top bar is drawn over it, and while the scrubber is showing the
 * card leaves its strip uncovered. [textStartInset] is the verse page's. Call inside ReadingTheme.
 */
@Composable
fun WidgetFeedCard(
    verseText: String,
    reference: String,
    onAdd: () -> Unit,
    onDismiss: () -> Unit,
    styledVerse: AnnotatedString = AnnotatedString(verseText),
    textStartInset: Dp = ScrubberVisibility.DEFAULT_TEXT_START_DP.dp,
) {
    val strip = if (textStartInset > SCRUBBER_STRIP) SCRUBBER_STRIP else 0.dp
    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(0f) }
    val reading = BibleScrollTheme.readingColors
    // A fast flick through the feed shouldn't swipe the card away before it's seen: swipes count after a moment.
    var armed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(ARM_MILLIS)
        armed = true
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val height = constraints.maxHeight.toFloat()
        val slideAway: () -> Unit = {
            scope.launch {
                offset.animateTo(-height)
                onDismiss()
            }
        }
        Box(
            Modifier
                .fillMaxSize()
                .padding(start = strip)
                .offset { IntOffset(0, offset.value.roundToInt()) }
                .background(reading.background)
                .draggable(
                    orientation = Orientation.Vertical,
                    enabled = armed,
                    state = rememberDraggableState { delta -> scope.launch { offset.snapTo((offset.value + delta).coerceAtMost(0f)) } },
                    onDragStopped = { velocity ->
                        if (offset.value < -height * 0.2f || velocity < -1500f) slideAway() else scope.launch { offset.animateTo(0f) }
                    },
                )
        ) {
            val colors = MaterialTheme.colorScheme
            // The same insets as VersePage, so the verse sits where every verse does.
            Column(
                Modifier.fillMaxSize().padding(start = textStartInset - strip, end = 84.dp, top = 72.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.surfaceContainerHigh,
                    contentColor = colors.onSurfaceVariant,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(start = 10.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                    ) {
                        Icon(Icons.Outlined.Widgets, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(stringResource(R.string.widget_add_to_home), style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(Modifier.height(Spacing.l))
                BasicText(
                    text = styledVerse,
                    autoSize = TextAutoSize.StepBased(minFontSize = scriptureSp(14.sp), maxFontSize = scriptureSp(26.sp), stepSize = 1.sp),
                    style = ScriptureTextStyle.copy(color = colors.onBackground, lineHeight = 1.45.em),
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Spacer(Modifier.height(20.dp))
                Text(reference, style = MaterialTheme.typography.titleSmall, color = colors.onSurfaceVariant)
            }
            Column(
                Modifier.align(Alignment.CenterEnd).padding(end = 6.dp).width(72.dp),
                verticalArrangement = Arrangement.spacedBy(Spacing.l),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                FeedCardAction(Icons.Outlined.Widgets, stringResource(R.string.widget_ask_add_short), colors.primary, onAdd)
                FeedCardAction(Icons.Outlined.Close, stringResource(R.string.widget_ask_not_now), colors.onSurfaceVariant, slideAway)
            }
            Text(
                stringResource(R.string.widget_ask_feed_swipe),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = Spacing.gutter, vertical = Spacing.m),
            )
        }
    }
}

/** A side button like the verse page's like and share, with its name under the icon. */
@Composable
private fun FeedCardAction(icon: ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    Column(
        Modifier.clip(AppShapes.small).clickable(role = Role.Button, onClick = onClick).padding(vertical = Spacing.s).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(30.dp))
        Spacer(Modifier.height(Spacing.xs))
        Text(label, style = MaterialTheme.typography.labelSmall, color = tint, textAlign = TextAlign.Center)
    }
}

/**
 * The widget on a stand-in home screen (the widget and a row of blank app icons), in the same inset as Discover's "Did
 * you know?". Used by the Bible and Discover widget cards. The icons go at large font sizes to leave room for the verse.
 */
@Composable
internal fun HomeScreenPreview(verseText: String, reference: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier
            .fillMaxWidth()
            .clip(AppShapes.medium)
            .background(colors.surfaceContainerHigh)
            .padding(horizontal = Spacing.l, vertical = Spacing.m),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            Icon(Icons.Outlined.Widgets, contentDescription = null, tint = colors.primary, modifier = Modifier.size(14.dp))
            Text(stringResource(R.string.widget_ask_preview_label).uppercase(), style = AppText.sectionLabel, color = colors.primary)
        }
        Spacer(Modifier.height(Spacing.s))
        Column(Modifier.fillMaxWidth().clip(AppShapes.small).background(colors.background).padding(Spacing.m).clearAndSetSemantics { }) {
            WidgetPreviewTile(verseText, reference, dark = colors.background.luminance() > 0.5f, modifier = Modifier.fillMaxWidth(), maxLines = 1)
            if (LocalDensity.current.fontScale <= 1.3f) {
                Spacer(Modifier.height(Spacing.m))
                Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.s), horizontalArrangement = Arrangement.SpaceBetween) {
                    repeat(4) { Box(Modifier.size(34.dp).clip(AppShapes.small).background(colors.surfaceContainerHigh)) }
                }
            }
        }
        Spacer(Modifier.height(Spacing.s))
        Text(stringResource(R.string.widget_ask_preview_body), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    }
}

/** Left uncovered so the scrubber stays visible; less than the verse page's text inset while it shows. */
private val SCRUBBER_STRIP = 40.dp

/** The moment sheet (3rd liked verse, a finished plan day, a 3-day streak). The first line changes per moment. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetMomentSheet(ui: WidgetAskUi, reference: String?, onAdd: () -> Unit, onNotNow: () -> Unit, onStopAsking: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onNotNow, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        WidgetMomentContent(ui, reference, onAdd, onNotNow, onStopAsking)
    }
}

/** Stateless sheet content (PseudoLocaleScreenshotTest renders it). */
@Composable
fun WidgetMomentContent(ui: WidgetAskUi, reference: String?, onAdd: () -> Unit, onNotNow: () -> Unit, onStopAsking: () -> Unit) {
    val title = when (ui.ask) {
        WidgetAsk.LIKES -> R.string.widget_ask_likes_title
        WidgetAsk.PLAN_DAY -> R.string.widget_ask_plan_title
        else -> R.string.widget_ask_streak_title
    }
    Column(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = Spacing.gutter)
            .padding(bottom = Spacing.l),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (ui.ask == WidgetAsk.LIKES) {
                Icon(Icons.Filled.Favorite, contentDescription = null, tint = BibleScrollTheme.extendedColors.like, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(Spacing.m))
            }
            Text(stringResource(title), style = AppText.cardTitle, modifier = Modifier.semantics { heading() })
        }
        Spacer(Modifier.height(Spacing.s))
        Text(
            if (reference != null) stringResource(R.string.widget_ask_verse_body, reference) else stringResource(R.string.widget_ask_votd_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Spacing.l))
        Button(onClick = onAdd, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text(stringResource(R.string.widget_ask_add), style = MaterialTheme.typography.titleMedium)
        }
        // Stacked, so long translations never squeeze a button.
        TextButton(onClick = onNotNow, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(stringResource(R.string.widget_ask_not_now), style = AppText.button, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TextButton(onClick = onStopAsking, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(
                stringResource(R.string.widget_ask_stop),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * The reminder line: a quiet pill at the top of the verse the daily reminder opened, the 3rd time it does. Goes away
 * with the close button or when the reader swipes on. Call inside ReadingTheme.
 */
@Composable
fun ReminderWidgetLine(onAdd: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val reading = BibleScrollTheme.readingColors
    Surface(shape = AppShapes.small, color = reading.container, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(start = Spacing.l, end = Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.NotificationsNone, contentDescription = null, tint = reading.secondaryText, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(Spacing.m))
            Column(Modifier.weight(1f).padding(vertical = Spacing.s)) {
                Text(stringResource(R.string.widget_ask_reminder_text), style = MaterialTheme.typography.bodySmall, color = reading.text)
                Text(
                    stringResource(R.string.widget_ask_reminder_link),
                    style = AppText.button,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable(onClick = onAdd).padding(vertical = Spacing.xs),
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.widget_ask_close), tint = reading.secondaryText)
            }
        }
    }
}

/** Home fallback card (from day 7 if nothing else has asked): the widget preview with "Not now" and "Add widget". */
@Composable
fun HomeWidgetCard(
    verseText: String,
    reference: String,
    onAdd: () -> Unit,
    onNotNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(shape = AppShapes.medium, color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Box {
            Column(Modifier.padding(Spacing.l)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WidgetPreviewTile(verseText, reference, dark = MaterialTheme.colorScheme.background.luminance() > 0.5f, modifier = Modifier.width(116.dp))
                    Spacer(Modifier.width(Spacing.l))
                    Column(Modifier.weight(1f).padding(end = Spacing.xl)) {
                        Text(stringResource(R.string.widget_ask_home_title), style = AppText.itemTitle)
                        Spacer(Modifier.height(Spacing.xs))
                        Text(
                            stringResource(R.string.widget_ask_home_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = Spacing.s), horizontalArrangement = Arrangement.spacedBy(Spacing.xs, Alignment.End)) {
                    TextButton(onClick = onNotNow) {
                        Text(stringResource(R.string.widget_ask_not_now), style = AppText.button, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = onAdd) { Text(stringResource(R.string.widget_ask_add), style = AppText.button) }
                }
            }
            IconButton(onClick = onNotNow, modifier = Modifier.align(Alignment.TopEnd)) {
                Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.widget_ask_close), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Shows the moment sheet when [viewModel]'s ask is a moment (likes, plan day, streak). [bookNames] names its verse. */
@Composable
fun WidgetMomentHost(viewModel: WidgetAskViewModel, bookNames: Map<Int, String>) {
    val ui by viewModel.shown.collectAsStateWithLifecycle()
    val moment = ui?.takeIf { it.ask == WidgetAsk.LIKES || it.ask == WidgetAsk.PLAN_DAY || it.ask == WidgetAsk.STREAK } ?: return
    WidgetMomentSheet(
        ui = moment,
        reference = moment.ref?.let { References.verse(bookNames[it.bookId].orEmpty(), it) },
        onAdd = viewModel::add,
        onNotNow = viewModel::dismiss,
        onStopAsking = viewModel::stopAsking,
    )
}

/** The feed card ignores swipes for this long after it appears. */
private const val ARM_MILLIS = 800L
