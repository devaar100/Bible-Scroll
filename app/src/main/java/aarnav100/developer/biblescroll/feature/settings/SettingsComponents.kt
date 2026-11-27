package aarnav100.developer.biblescroll.feature.settings

import aarnav100.developer.biblescroll.R
import aarnav100.developer.biblescroll.data.bible.model.Verse
import aarnav100.developer.biblescroll.feature.bible.redLetterText
import aarnav100.developer.biblescroll.ui.theme.AppShapes
import aarnav100.developer.biblescroll.ui.theme.AppText
import aarnav100.developer.biblescroll.ui.theme.BibleScrollTheme
import aarnav100.developer.biblescroll.ui.theme.Spacing
import aarnav100.developer.biblescroll.ui.theme.ReadingTheme
import aarnav100.developer.biblescroll.ui.theme.ScriptureTextStyle
import aarnav100.developer.biblescroll.ui.theme.relativeLuminance
import aarnav100.developer.biblescroll.ui.theme.scriptureSp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import java.util.Locale

/**
 * Shared settings page frame: a back arrow, then the page title in Literata (AppText.screenTitle) at the 20 dp gutter,
 * scrolling with the content. Insets are already handled by the app Scaffold.
 */
@Composable
fun SettingsPage(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.s, vertical = Spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.settings_back),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = Spacing.xl),
        ) {
            Text(
                title,
                style = AppText.screenTitle,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .padding(start = Spacing.gutter, end = Spacing.gutter, top = Spacing.xs, bottom = Spacing.l)
                    .semantics { heading() },
            )
            content()
        }
    }
}

/** A small spaced label above a settings group or section ("LOOK", "APP MODE"). Upper-cased here; the strings stay normal case. */
@Composable
fun SectionHeader(text: String) {
    Text(
        text = text.uppercase(Locale.getDefault()),
        style = AppText.sectionLabel,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Spacing.gutter + Spacing.xs, end = Spacing.gutter, top = Spacing.l, bottom = Spacing.s)
            .semantics { heading() },
    )
}

/**
 * A labelled group of rows on one tonal card (surfaceContainerLow, 20 dp corners, no border or shadow), with thin
 * outlineVariant dividers between the rows.
 */
@Composable
fun SettingsGroup(label: String?, vararg rows: @Composable () -> Unit) {
    // No label: the card sits right under the page title (e.g. Help's three actions).
    if (label != null) SectionHeader(label) else Spacer(Modifier.height(Spacing.s))
    Surface(
        shape = AppShapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.gutter),
    ) {
        Column {
            rows.forEachIndexed { i, row ->
                if (i > 0) HorizontalDivider(thickness = Dp.Hairline, color = MaterialTheme.colorScheme.outlineVariant)
                row()
            }
        }
    }
}

/** The row's icon in a quiet 36 dp circle. */
@Composable
private fun RowIcon(icon: ImageVector) {
    Box(
        Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
}

/** Title and optional muted summary, filling the row's free space. */
@Composable
private fun RowScope.RowText(title: String, summary: String?) {
    Column(Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        if (summary != null) {
            Text(
                summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

/** The current choice ("Charcoal", "Always"), muted, at the end of a row. Takes at most half the free space and wraps. */
@Composable
private fun RowScope.RowValue(value: String) {
    Text(
        value,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.End,
        modifier = Modifier
            .weight(1f, fill = false)
            .padding(start = Spacing.s),
    )
}

/** The shared row frame: 56 dp minimum height (48 dp touch target and then some), 16 dp side padding. */
@Composable
private fun SettingsRowFrame(modifier: Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = Spacing.l, vertical = Spacing.m),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.m),
        content = content,
    )
}

/**
 * A row that opens a page or a choice: optional icon in a circle, title, optional summary, optional current value on
 * the right, and a chevron (unless [chevron] is false). TalkBack reads it as one button.
 */
@Composable
fun NavRow(
    icon: ImageVector?,
    title: String,
    summary: String? = null,
    onClick: () -> Unit,
    value: String? = null,
    chevron: Boolean = true,
) {
    SettingsRowFrame(Modifier.clickable(role = Role.Button, onClick = onClick)) {
        if (icon != null) RowIcon(icon)
        RowText(title, summary)
        if (value != null) RowValue(value)
        if (chevron) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** A switch row: the whole row toggles (Role.Switch); the Switch keeps the default M3 colours (the accent when on). */
@Composable
fun SwitchRow(title: String, summary: String?, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    SettingsRowFrame(Modifier.toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)) {
        RowText(title, summary)
        Switch(checked = checked, onCheckedChange = null)
    }
}

/**
 * Live preview for S3/S4: a real red-letter verse on the chosen reading background, with the
 * accent-coloured bookmark (likes stay red, so a heart wouldn't show the accent), at the chosen Scripture size. Uses the same theming as the feed.
 */
@Composable
fun VersePreviewCard(verse: Verse?, reference: String, modifier: Modifier = Modifier) {
    ReadingTheme {
        val colors = BibleScrollTheme.readingColors
        val jesus = BibleScrollTheme.extendedColors.wordsOfJesus
        Surface(
            shape = AppShapes.medium,
            color = colors.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = modifier.fillMaxWidth(),
        ) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    val text = remember(verse, jesus) { verse?.redLetterText(jesus) }
                    Text(
                        text = text ?: return@Column,
                        style = ScriptureTextStyle.copy(
                            fontSize = scriptureSp(20.sp),
                            lineHeight = 1.45.em,
                            color = colors.text,
                        ),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(reference, style = MaterialTheme.typography.titleSmall, color = colors.secondaryText)
                }
                Icon(
                    Icons.Filled.Bookmark,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(start = 16.dp)
                        .size(28.dp),
                )
            }
        }
    }
}

/** A round colour choice with a label and a check when selected (radio semantics). */
@Composable
fun ColorSwatch(
    color: Color,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    /** Optional "Aa" sample for reading backgrounds. */
    sampleTextColor: Color? = null,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .alpha(if (enabled) 1f else 0.38f)
            .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = label }
            .padding(4.dp),
    ) {
        Box(
            Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(
                    if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant,
                )
                .padding(if (selected) 3.dp else 1.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(if (selected) 3.dp else 0.dp)
                .clip(CircleShape)
                .background(color),
            contentAlignment = Alignment.Center,
        ) {
            when {
                sampleTextColor != null -> Text("Aa", color = sampleTextColor, style = MaterialTheme.typography.titleMedium)
                selected -> Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    // Pastel (dark-mode) accents need a dark check.
                    tint = if (relativeLuminance(color) > 0.35) Color.Black else Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
fun SwatchRow(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) { content() }
}
