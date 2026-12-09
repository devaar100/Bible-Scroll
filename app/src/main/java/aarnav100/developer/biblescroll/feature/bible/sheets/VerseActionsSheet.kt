package aarnav100.developer.biblescroll.feature.bible.sheets

import aarnav100.developer.biblescroll.ui.components.SheetDragHandle
import aarnav100.developer.biblescroll.R
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.clickable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.LocalContentColor

/**
 * B7: actions for one verse. "Study this verse" opens B8 (shown when [onStudy] is given: the Bible feed and the
 * Verse of the Day card). Swipe down / back calls [onDismiss] and the feed stays where it was.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerseActionsSheet(
    reference: String,
    onCopy: () -> Unit,
    onCompare: () -> Unit,
    onShareAsImage: () -> Unit,
    onSetWidgetVerse: () -> Unit,
    onDismiss: () -> Unit,
    onStudy: (() -> Unit)? = null,
    addToHome: Boolean = false,
) {
    ModalBottomSheet(onDismissRequest = onDismiss, dragHandle = { SheetDragHandle() }) {
        Column(Modifier.padding(bottom = 16.dp)) {
            Text(
                text = reference,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            )
            // No widget yet: "Add to home screen" leads, in the accent, and adds it in one tap.
            if (addToHome) {
                ActionRow(Icons.Outlined.Widgets, stringResource(R.string.widget_add_to_home), onSetWidgetVerse, accent = true)
            }
            onStudy?.let { ActionRow(Icons.Outlined.School, stringResource(R.string.actions_study), it) }
            ActionRow(Icons.Outlined.ContentCopy, stringResource(R.string.actions_copy), onCopy)
            ActionRow(Icons.AutoMirrored.Outlined.CompareArrows, stringResource(R.string.actions_compare), onCompare)
            ActionRow(Icons.Outlined.Image, stringResource(R.string.actions_share_image), onShareAsImage)
            if (!addToHome) ActionRow(Icons.Outlined.Widgets, stringResource(R.string.actions_widget_verse), onSetWidgetVerse)
        }
    }
}

@Composable
private fun ActionRow(icon: ImageVector, label: String, onClick: () -> Unit, accent: Boolean = false) {
    ListItem(
        headlineContent = { Text(label, fontWeight = if (accent) FontWeight.SemiBold else null) },
        leadingContent = { Icon(icon, contentDescription = null, tint = if (accent) MaterialTheme.colorScheme.primary else LocalContentColor.current) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
    )
}
