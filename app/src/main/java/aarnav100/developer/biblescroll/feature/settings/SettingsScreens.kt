package aarnav100.developer.biblescroll.feature.settings

import aarnav100.developer.biblescroll.R
import aarnav100.developer.biblescroll.data.settings.AccentPreset
import aarnav100.developer.biblescroll.data.settings.ReadingBackground
import aarnav100.developer.biblescroll.data.settings.ScriptureSize
import aarnav100.developer.biblescroll.data.settings.ThemeMode
import aarnav100.developer.biblescroll.ui.theme.colors
import aarnav100.developer.biblescroll.ui.theme.isDark
import aarnav100.developer.biblescroll.ui.theme.tones
import android.os.Build
import aarnav100.developer.biblescroll.ui.theme.Spacing
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.ListItemDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Slideshow
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.ui.semantics.Role
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.fillMaxWidth
import aarnav100.developer.biblescroll.data.settings.ScrubberMode

/** S1: every Settings section (S2 General, S6 Notifications, Storage, S9 Data & backup, S5 Widget guide, S7 Help, S8 Legal). */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenGeneral: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenStorage: () -> Unit,
    onOpenDataBackup: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenWidgetGuide: () -> Unit,
    onOpenLegal: () -> Unit,
    onOpenTour: () -> Unit = {},
) {
    SettingsPage(title = stringResource(R.string.settings_title), onBack = onBack) {
        SettingsGroup(
            stringResource(R.string.settings_group_reading),
            {
                NavRow(Icons.Outlined.Tune, stringResource(R.string.settings_general), stringResource(R.string.settings_general_summary), onOpenGeneral)
            },
            {
                NavRow(
                    Icons.Outlined.Notifications,
                    stringResource(R.string.settings_notifications),
                    stringResource(R.string.settings_notifications_summary),
                    onOpenNotifications,
                )
            },
        )
        SettingsGroup(
            stringResource(R.string.settings_group_data),
            {
                NavRow(Icons.Outlined.Storage, stringResource(R.string.settings_storage), stringResource(R.string.settings_storage_summary), onOpenStorage)
            },
            {
                NavRow(
                    Icons.Outlined.Backup,
                    stringResource(R.string.settings_data_backup),
                    stringResource(R.string.settings_data_backup_summary),
                    onOpenDataBackup,
                )
            },
        )
        SettingsGroup(
            stringResource(R.string.settings_group_help),
            { NavRow(Icons.Outlined.Widgets, stringResource(R.string.widget_guide_title), onClick = onOpenWidgetGuide) },
            { NavRow(Icons.Outlined.Slideshow, stringResource(R.string.settings_tour), onClick = onOpenTour) },
            { NavRow(Icons.AutoMirrored.Outlined.HelpOutline, stringResource(R.string.help_title), onClick = onOpenHelp) },
            { NavRow(Icons.Outlined.Gavel, stringResource(R.string.legal_title), onClick = onOpenLegal) },
        )
    }
}

/** S2: "Look" (Appearance, Font size, Language, each with its current value) and "Reading" (switches, verse scrubber). */
@Composable
fun GeneralSettingsScreen(
    onBack: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenFontSize: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    SettingsPage(title = stringResource(R.string.settings_general), onBack = onBack) {
        SettingsGroup(
            stringResource(R.string.settings_group_look),
            {
                NavRow(
                    Icons.Outlined.Palette,
                    stringResource(R.string.settings_appearance),
                    onClick = onOpenAppearance,
                    value = stringResource(settings.readingBackground.label),
                )
            },
            {
                NavRow(
                    Icons.Outlined.FormatSize,
                    stringResource(R.string.settings_font_size),
                    onClick = onOpenFontSize,
                    value = stringResource(settings.scriptureSize.label),
                )
            },
            { LanguageNavRow() },
        )
        SettingsGroup(
            stringResource(R.string.settings_group_reading),
            {
                SwitchRow(
                    stringResource(R.string.settings_red_letters),
                    stringResource(R.string.settings_red_letters_summary),
                    checked = settings.redLetters,
                    onCheckedChange = viewModel::setRedLetters,
                )
            },
            {
                SwitchRow(
                    stringResource(R.string.settings_hide_ai_studies),
                    stringResource(R.string.settings_hide_ai_studies_summary),
                    checked = settings.hideAiStudies,
                    onCheckedChange = viewModel::setHideAiStudies,
                )
            },
            { VerseScrubberRow(settings.verseScrubber, viewModel::setVerseScrubber) },
        )
    }
}

/** S2 "Verse scrubber": Always (default) / Only while scrolling / Off. */
@Composable
private fun VerseScrubberRow(selected: ScrubberMode, onSelect: (ScrubberMode) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    NavRow(
        icon = null,
        title = stringResource(R.string.settings_verse_scrubber),
        onClick = { open = true },
        value = stringResource(selected.label),
        chevron = false,
    )
    if (open) {
        ChoiceDialog(
            title = stringResource(R.string.settings_verse_scrubber),
            options = ScrubberMode.entries,
            selected = selected,
            label = { stringResource(it.label) },
            onSelect = {
                onSelect(it)
                open = false
            },
            onDismiss = { open = false },
        )
    }
}

/**
 * S2 → Language, as a Look-card row with the current language on the right. Same behaviour as [LanguageRow]:
 * Android 13+ opens the system per-app language screen; Android 8–12 (or a device without that screen) gets a dialog.
 */
@Composable
private fun LanguageNavRow(viewModel: LanguageViewModel = hiltViewModel()) {
    val context = LocalContext.current
    viewModel.locale.collectAsStateWithLifecycle().value // recompose when the language changes
    var choosing by rememberSaveable { mutableStateOf(false) }
    val selected = viewModel.selected()
    val system = stringResource(R.string.settings_language_system)

    NavRow(
        Icons.Outlined.Language,
        stringResource(R.string.settings_language),
        onClick = { if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || !context.openAppLanguageScreen()) choosing = true },
        value = selected?.let(::nativeName) ?: system,
    )

    if (choosing) {
        ChoiceDialog(
            title = stringResource(R.string.settings_language),
            options = listOf<String?>(null) + viewModel.supported(),
            selected = selected,
            label = { it?.let(::nativeName) ?: system },
            onSelect = { tag ->
                choosing = false
                if (tag != selected) {
                    viewModel.select(tag)
                    // Below Android 13 nothing else redraws the open screens: recreate so they inflate in the new language.
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) context.activity()?.recreate()
                }
            },
            onDismiss = { choosing = false },
        )
    }
}

private fun Context.openAppLanguageScreen(): Boolean = try {
    startActivity(Intent(Settings.ACTION_APP_LOCALE_SETTINGS, Uri.fromParts("package", packageName, null)))
    true
} catch (e: ActivityNotFoundException) {
    false
}

private tailrec fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}

/** A single-choice dialog with radio rows (radio-group semantics) and Cancel. */
@Composable
private fun <T> ChoiceDialog(
    title: String,
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.selectableGroup()) {
                options.forEach { option ->
                    ListItem(
                        headlineContent = { Text(label(option)) },
                        leadingContent = { RadioButton(selected = option == selected, onClick = null) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.fillMaxWidth().selectable(
                            selected = option == selected,
                            role = Role.RadioButton,
                            onClick = { onSelect(option) },
                        ),
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.notifications_cancel)) } },
    )
}

/** S3 Appearance (proposal #5). */
@Composable
fun AppearanceScreen(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val verse by viewModel.previewVerse.collectAsStateWithLifecycle()
    SettingsPage(title = stringResource(R.string.settings_appearance), onBack = onBack) {
        VersePreviewCard(
            verse = verse,
            reference = stringResource(R.string.settings_preview_reference),
            modifier = Modifier.padding(horizontal = Spacing.gutter),
        )

        SectionHeader(stringResource(R.string.settings_app_mode))
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = Spacing.gutter)) {
            ThemeMode.entries.forEachIndexed { i, mode ->
                SegmentedButton(
                    selected = settings.themeMode == mode,
                    onClick = { viewModel.setThemeMode(mode) },
                    shape = SegmentedButtonDefaults.itemShape(i, ThemeMode.entries.size),
                ) { Text(stringResource(mode.label)) }
            }
        }

        SectionHeader(stringResource(R.string.settings_reading_background))
        SwatchRow {
            ReadingBackground.entries.forEach { bg ->
                val c = bg.colors()
                ColorSwatch(
                    color = c.background,
                    sampleTextColor = c.text,
                    label = stringResource(bg.label),
                    selected = settings.readingBackground == bg,
                    onClick = { viewModel.setReadingBackground(bg) },
                )
            }
        }

        SectionHeader(stringResource(R.string.settings_accent))
        val dynamicOn = settings.dynamicColor && DynamicColorSupported
        val appDark = settings.themeMode.isDark()
        Column(Modifier.selectableGroup()) {
            AccentPreset.entries.chunked(3).forEach { row ->
                SwatchRow {
                    row.forEach { accent ->
                        ColorSwatch(
                            color = accent.tones().on(appDark),
                            label = stringResource(accent.label),
                            selected = !dynamicOn && settings.accent == accent,
                            enabled = !dynamicOn,
                            onClick = { viewModel.setAccent(accent) },
                        )
                    }
                }
                Spacer(Modifier.height(Spacing.s))
            }
        }
        if (DynamicColorSupported) {
            SwitchRow(
                stringResource(R.string.settings_dynamic_color),
                stringResource(R.string.settings_dynamic_color_summary),
                checked = settings.dynamicColor,
                onCheckedChange = viewModel::setDynamicColor,
            )
        }
    }
}

/** S4. The multiplier sits on top of the system font scale and only affects Scripture text. */
@Composable
fun FontSizeScreen(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val verse by viewModel.previewVerse.collectAsStateWithLifecycle()
    SettingsPage(title = stringResource(R.string.settings_font_size), onBack = onBack) {
        VersePreviewCard(
            verse = verse,
            reference = stringResource(R.string.settings_preview_reference),
            modifier = Modifier.padding(horizontal = Spacing.gutter),
        )
        Text(
            stringResource(R.string.settings_font_size_summary),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = Spacing.gutter, vertical = Spacing.l),
        )
        Column(Modifier.selectableGroup()) {
            ScriptureSize.entries.forEach { size ->
                ListItem(
                    headlineContent = { Text(stringResource(size.label)) },
                    leadingContent = { RadioButton(selected = settings.scriptureSize == size, onClick = null) },
                    modifier = Modifier.selectable(
                        selected = settings.scriptureSize == size,
                        role = Role.RadioButton,
                        onClick = { viewModel.setScriptureSize(size) },
                    ),
                )
            }
        }
    }
}

private val DynamicColorSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@get:StringRes
private val ThemeMode.label get() = when (this) {
    ThemeMode.Light -> R.string.settings_mode_light
    ThemeMode.Dark -> R.string.settings_mode_dark
    ThemeMode.System -> R.string.settings_mode_system
}

@get:StringRes
private val ReadingBackground.label get() = when (this) {
    ReadingBackground.Paper -> R.string.settings_bg_paper
    ReadingBackground.Sepia -> R.string.settings_bg_sepia
    ReadingBackground.Charcoal -> R.string.settings_bg_charcoal
    ReadingBackground.TrueBlack -> R.string.settings_bg_true_black
}

@get:StringRes
private val AccentPreset.label get() = when (this) {
    AccentPreset.Crimson -> R.string.settings_accent_crimson
    AccentPreset.Rose -> R.string.settings_accent_rose
    AccentPreset.Amber -> R.string.settings_accent_amber
    AccentPreset.Sage -> R.string.settings_accent_sage
    AccentPreset.Teal -> R.string.settings_accent_teal
    AccentPreset.Indigo -> R.string.settings_accent_indigo
}

@get:StringRes
private val ScrubberMode.label get() = when (this) {
    ScrubberMode.Always -> R.string.settings_verse_scrubber_always
    ScrubberMode.WhileScrolling -> R.string.settings_verse_scrubber_while_scrolling
    ScrubberMode.Off -> R.string.settings_verse_scrubber_off
}

@get:StringRes
private val ScriptureSize.label get() = when (this) {
    ScriptureSize.Default -> R.string.settings_size_default
    ScriptureSize.Large -> R.string.settings_size_large
    ScriptureSize.Larger -> R.string.settings_size_larger
    ScriptureSize.Largest -> R.string.settings_size_largest
}
