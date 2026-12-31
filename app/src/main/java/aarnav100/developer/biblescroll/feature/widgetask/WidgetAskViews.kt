package aarnav100.developer.biblescroll.feature.widgetask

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
fun WidgetPreviewTile(verseText: String, reference: String, dark: Boolean, modifier: Modifier = Modifier) {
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
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(Spacing.s))
            Text(reference, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, maxLines = 1)
        }
    }
}

/**
 * Feed card (after the 10th verse of a session): a full page over the feed, in the reading theme, with the verse just
 * read as the widget preview. Swiping up (or "Not now") slides it away onto the verse underneath; it never blocks
 * the scroll. Call inside ReadingTheme.
 */
@Composable
fun WidgetFeedCard(verseText: String, reference: String, onAdd: () -> Unit, onDismiss: () -> Unit) {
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
        Column(
            Modifier
                .fillMaxSize()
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
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = Spacing.gutter, vertical = Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f))
            Text(
                stringResource(R.string.widget_ask_feed_label).uppercase(),
                style = AppText.sectionLabel,
                color = reading.secondaryText,
            )
            Spacer(Modifier.height(Spacing.l))
            WidgetPreviewTile(verseText, reference, dark = !reading.isDark, modifier = Modifier.widthIn(max = 260.dp).fillMaxWidth(0.72f))
            Spacer(Modifier.height(Spacing.xxl))
            Text(
                stringResource(R.string.widget_ask_feed_title),
                fontFamily = Literata,
                fontWeight = FontWeight.SemiBold,
                fontSize = 26.sp,
                lineHeight = 32.sp,
                color = reading.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(Spacing.m))
            Text(
                stringResource(R.string.widget_ask_feed_body),
                style = MaterialTheme.typography.bodyLarge,
                color = reading.secondaryText,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.weight(1.2f))
            Button(onClick = onAdd, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                Text(stringResource(R.string.widget_ask_add), style = MaterialTheme.typography.titleMedium)
            }
            TextButton(onClick = slideAway, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.widget_ask_feed_swipe), style = AppText.button, color = reading.secondaryText)
            }
        }
    }
}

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
    body: String = stringResource(R.string.widget_ask_home_body),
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
                            body,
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
