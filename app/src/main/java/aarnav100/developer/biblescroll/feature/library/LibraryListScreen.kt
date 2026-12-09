package aarnav100.developer.biblescroll.feature.library

import aarnav100.developer.biblescroll.R
import aarnav100.developer.biblescroll.data.bible.model.VerseRef
import aarnav100.developer.biblescroll.data.library.LibraryList
import aarnav100.developer.biblescroll.data.library.LibrarySort
import aarnav100.developer.biblescroll.ui.theme.AppShapes
import aarnav100.developer.biblescroll.ui.theme.AppText
import aarnav100.developer.biblescroll.ui.theme.BibleScrollTheme
import aarnav100.developer.biblescroll.ui.theme.Literata
import aarnav100.developer.biblescroll.ui.theme.Spacing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

/** H4 Saved studies, H5 Studied, H6 Liked & bookmarked, H7 Notes. */
@Composable
fun LibraryListScreen(
    onBack: () -> Unit,
    onOpenStudy: (VerseRef) -> Unit,
    onOpenDataBackup: () -> Unit,
    viewModel: LibraryListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val showNotesTip by viewModel.showNotesTip.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val removedMessage = stringResource(state.list.removedMessage)
    val undoLabel = stringResource(R.string.library_undo)

    fun remove(ref: VerseRef) {
        scope.launch {
            val removal = viewModel.remove(ref) ?: return@launch
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar(removedMessage, actionLabel = undoLabel, duration = SnackbarDuration.Long)
            if (result == SnackbarResult.ActionPerformed) viewModel.undo(removal)
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            IconButton(onClick = onBack, modifier = Modifier.padding(start = Spacing.xs, top = Spacing.xs)) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.settings_back),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                stringResource(state.screen.title),
                style = AppText.screenTitle,
                modifier = Modifier.padding(horizontal = Spacing.gutter, vertical = Spacing.s).semantics { heading() },
            )
            if (state.screen == LibraryScreen.NOTES) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::setQuery,
                    placeholder = { Text(stringResource(R.string.library_search_notes)) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setQuery("") }) {
                                Icon(Icons.Outlined.Clear, contentDescription = stringResource(R.string.library_clear_search))
                            }
                        }
                    },
                    singleLine = true,
                    shape = AppShapes.medium,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.gutter, vertical = Spacing.xs),
                )
            }
            Row(
                Modifier.fillMaxWidth().padding(start = Spacing.gutter, end = Spacing.s),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (state.screen == LibraryScreen.LIKED_AND_BOOKMARKED) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                        MarkFilter.entries.forEach { f ->
                            Pill(
                                text = stringResource(if (f == MarkFilter.LIKED) R.string.library_liked else R.string.library_bookmarked),
                                selected = state.filter == f,
                                onClick = { viewModel.setFilter(f) },
                            )
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                SortMenu(state.sort, viewModel::setSort)
            }
            if (showNotesTip) NotesExportTip(onExport = onOpenDataBackup, onDismiss = viewModel::dismissNotesTip)
            when {
                state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                state.rows.isEmpty() -> EmptyState(
                    icon = state.list.emptyIcon,
                    text = if (state.screen == LibraryScreen.NOTES && state.query.isNotBlank()) {
                        stringResource(R.string.library_no_matches, state.query.trim())
                    } else {
                        stringResource(state.list.emptyHint)
                    },
                )
                else -> LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = Spacing.gutter, end = Spacing.gutter, top = Spacing.s, bottom = Spacing.xl),
                    verticalArrangement = Arrangement.spacedBy(Spacing.m),
                ) {
                    items(state.rows, key = { "${state.list}:${it.ref.bookId}.${it.ref.chapter}.${it.ref.verse}" }) { row ->
                        SwipeRow(
                            row = row,
                            mark = state.list.mark(),
                            removeLabel = stringResource(R.string.library_remove),
                            onOpen = {
                                when (val target = viewModel.open(row.ref)) {
                                    is LibraryOpen.Study -> onOpenStudy(target.ref)
                                    is LibraryOpen.Verse -> Unit // the Bible tab opens on the verse
                                }
                            },
                            onRemove = { remove(row.ref) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }
}

/** A filter pill: accent fill when selected, neutral tonal otherwise. */
@Composable
private fun Pill(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        selected = selected,
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) colors.primary else colors.surfaceContainerHigh,
        contentColor = if (selected) colors.onPrimary else colors.onSurface,
        modifier = Modifier.semantics { role = Role.Tab },
    ) {
        Text(
            text,
            style = AppText.button,
            modifier = Modifier.heightIn(min = 36.dp).padding(horizontal = Spacing.l, vertical = Spacing.s),
        )
    }
}

/** The order as a compact "Bible order ⌄" menu at the end of the filter row. */
@Composable
private fun SortMenu(sort: LibrarySort, onSort: (LibrarySort) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    Box {
        TextButton(
            onClick = { open = true },
            contentPadding = PaddingValues(horizontal = Spacing.m),
            colors = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
        ) {
            Text(stringResource(sort.label), style = MaterialTheme.typography.bodyMedium)
            Icon(Icons.Outlined.ExpandMore, contentDescription = null, modifier = Modifier.padding(start = Spacing.xs).size(18.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            LibrarySort.entries.forEach { s ->
                DropdownMenuItem(
                    text = {
                        Text(
                            stringResource(s.label),
                            color = if (s == sort) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (s == sort) FontWeight.SemiBold else null,
                        )
                    },
                    onClick = { onSort(s); open = false },
                )
            }
        }
    }
}

private val LibrarySort.label: Int get() = if (this == LibrarySort.BIBLE) R.string.library_sort_bible else R.string.library_sort_recent

/** The small mark shown on a row: a red heart on Liked, an accent bookmark on Bookmarked; none elsewhere. */
private data class RowMark(val icon: ImageVector, val tint: Color)

@Composable
private fun LibraryList.mark(): RowMark? = when (this) {
    LibraryList.LIKED -> RowMark(Icons.Filled.Favorite, BibleScrollTheme.extendedColors.like)
    LibraryList.BOOKMARKED -> RowMark(Icons.Filled.Bookmark, MaterialTheme.colorScheme.primary)
    else -> null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeRow(row: LibraryRow, mark: RowMark?, removeLabel: String, onOpen: () -> Unit, onRemove: () -> Unit, modifier: Modifier) {
    val dismiss = rememberSwipeToDismissBoxState()
    SwipeToDismissBox(
        state = dismiss,
        modifier = modifier.clip(AppShapes.medium),
        enableDismissFromStartToEnd = false,
        onDismiss = { if (it == SwipeToDismissBoxValue.EndToStart) onRemove() },
        backgroundContent = {
            Box(
                Modifier.fillMaxSize().background(MaterialTheme.colorScheme.errorContainer).padding(horizontal = Spacing.xl),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
            }
        },
    ) {
        Surface(
            onClick = onOpen,
            shape = AppShapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                // Swiping isn't discoverable with TalkBack; offer the same as an action.
                .semantics { customActions = listOf(CustomAccessibilityAction(removeLabel) { onRemove(); true }) },
        ) {
            Column(Modifier.padding(horizontal = Spacing.card, vertical = Spacing.l)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        row.reference,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = Literata,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    if (mark != null) {
                        Spacer(Modifier.width(Spacing.s))
                        Icon(mark.icon, contentDescription = null, tint = mark.tint, modifier = Modifier.size(18.dp))
                    }
                }
                if (!row.verseText.isNullOrBlank()) {
                    Text(
                        row.verseText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = Literata,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = if (row.note != null) 2 else 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = Spacing.xs),
                    )
                }
                if (!row.note.isNullOrBlank()) {
                    Text(
                        row.note,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = Spacing.s),
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState(icon: ImageVector, text: String) {
    Column(
        Modifier.fillMaxSize().padding(Spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(32.dp))
        Spacer(Modifier.height(Spacing.s))
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private val LibraryList.emptyIcon: ImageVector get() = when (this) {
    LibraryList.SAVED_STUDIES -> Icons.Outlined.School
    LibraryList.STUDIED -> Icons.Outlined.TaskAlt
    LibraryList.LIKED -> Icons.Outlined.FavoriteBorder
    LibraryList.BOOKMARKED -> Icons.Outlined.BookmarkBorder
    LibraryList.NOTES -> Icons.AutoMirrored.Outlined.Notes
}

private val LibraryScreen.title: Int get() = when (this) {
    LibraryScreen.SAVED_STUDIES -> R.string.library_saved_studies
    LibraryScreen.STUDIED -> R.string.library_studied
    LibraryScreen.LIKED_AND_BOOKMARKED -> R.string.library_liked_bookmarked
    LibraryScreen.NOTES -> R.string.library_notes
}

private val LibraryList.emptyHint: Int get() = when (this) {
    LibraryList.SAVED_STUDIES -> R.string.library_empty_saved
    LibraryList.STUDIED -> R.string.library_empty_studied
    LibraryList.LIKED -> R.string.library_empty_liked
    LibraryList.BOOKMARKED -> R.string.library_empty_bookmarked
    LibraryList.NOTES -> R.string.library_empty_notes
}

private val LibraryList.removedMessage: Int get() = when (this) {
    LibraryList.SAVED_STUDIES -> R.string.library_removed_saved
    LibraryList.STUDIED -> R.string.library_removed_studied
    LibraryList.LIKED -> R.string.library_removed_liked
    LibraryList.BOOKMARKED -> R.string.library_removed_bookmarked
    LibraryList.NOTES -> R.string.library_removed_note
}

/** One-time tip on H7 once there are a few notes (dismissing it is permanent). */
@Composable
private fun NotesExportTip(onExport: () -> Unit, onDismiss: () -> Unit) {
    Surface(
        shape = AppShapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.gutter, vertical = Spacing.s),
    ) {
        Column(Modifier.padding(start = Spacing.l, top = Spacing.m, end = Spacing.s, bottom = Spacing.xs)) {
            Text(
                stringResource(R.string.notes_tip),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(end = Spacing.s),
            )
            Row(Modifier.align(Alignment.End)) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.tip_dismiss)) }
                TextButton(onClick = onExport) { Text(stringResource(R.string.notes_tip_export)) }
            }
        }
    }
}
