package aarnav100.developer.biblescroll.feature.library

import aarnav100.developer.biblescroll.R
import aarnav100.developer.biblescroll.ui.components.SectionHeader
import aarnav100.developer.biblescroll.ui.theme.AppShapes
import aarnav100.developer.biblescroll.ui.theme.AppText
import aarnav100.developer.biblescroll.ui.theme.BibleScrollTheme
import aarnav100.developer.biblescroll.ui.theme.Literata
import aarnav100.developer.biblescroll.ui.theme.Spacing
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** H3 Library: a 2×2 grid of count tiles (tap to open the list), then History (Studied). */
@Composable
fun LibraryScreen(onBack: () -> Unit, onOpen: (LibraryScreen) -> Unit, viewModel: LibraryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val counts = state.counts
    Scaffold(contentWindowInsets = WindowInsets(0)) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = Spacing.xl),
        ) {
            IconButton(onClick = onBack, modifier = Modifier.padding(start = Spacing.xs, top = Spacing.xs)) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.settings_back),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(Modifier.padding(horizontal = Spacing.gutter)) {
                Text(
                    stringResource(R.string.library_title),
                    style = AppText.screenTitle,
                    modifier = Modifier.padding(top = Spacing.s).semantics { heading() },
                )
                Text(
                    pluralStringResource(R.plurals.library_total, state.total, state.total),
                    style = AppText.screenSubtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = Spacing.xs),
                )
                Spacer(Modifier.height(Spacing.l))
                val accent = MaterialTheme.colorScheme.primary
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
                    Tile(Icons.Filled.Favorite, BibleScrollTheme.extendedColors.like, counts?.liked, stringResource(R.string.library_liked)) {
                        onOpen(LibraryScreen.LIKED_AND_BOOKMARKED)
                    }
                    Tile(Icons.Filled.Bookmark, accent, counts?.bookmarked, stringResource(R.string.home_library_bookmarks)) {
                        onOpen(LibraryScreen.LIKED_AND_BOOKMARKED)
                    }
                }
                Spacer(Modifier.height(Spacing.m))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
                    Tile(Icons.AutoMirrored.Outlined.Notes, accent, counts?.notes, stringResource(R.string.library_notes)) {
                        onOpen(LibraryScreen.NOTES)
                    }
                    if (!state.studiesHidden) {
                        Tile(Icons.Outlined.School, accent, counts?.saved, stringResource(R.string.library_saved_studies)) {
                            onOpen(LibraryScreen.SAVED_STUDIES)
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
                if (!state.studiesHidden) {
                    SectionHeader(stringResource(R.string.library_group_history), modifier = Modifier.padding(top = Spacing.l))
                    StudiedRow(counts?.studied) { onOpen(LibraryScreen.STUDIED) }
                }
            }
        }
    }
}

@Composable
private fun RowScope.Tile(icon: ImageVector, tint: Color, count: Int?, label: String, onClick: () -> Unit) {
    val spoken = stringResource(R.string.two_parts, label, count?.toString().orEmpty())
    Surface(
        onClick = onClick,
        shape = AppShapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.weight(1f).semantics(mergeDescendants = true) { contentDescription = spoken },
    ) {
        Column(Modifier.padding(Spacing.l)) {
            Icon(icon, contentDescription = null, tint = tint)
            Text(
                count?.toString() ?: "",
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = Literata,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = Spacing.s),
            )
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StudiedRow(studied: Int?, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = AppShapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.heightIn(min = 64.dp).padding(horizontal = Spacing.l, vertical = Spacing.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.TaskAlt, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(Spacing.l))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.library_studied), style = MaterialTheme.typography.titleMedium)
                if (studied != null) {
                    Text(
                        pluralStringResource(R.plurals.library_studied_summary, studied, studied),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
