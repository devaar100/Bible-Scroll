package aarnav100.developer.biblescroll.feature.devotionals

import aarnav100.developer.biblescroll.data.bible.References
import aarnav100.developer.biblescroll.R
import aarnav100.developer.biblescroll.core.content.DevotionalState
import aarnav100.developer.biblescroll.feature.bible.clipText
import aarnav100.developer.biblescroll.feature.share.CardContent
import aarnav100.developer.biblescroll.feature.share.ShareImageSheet
import aarnav100.developer.biblescroll.feature.home.HomePhotos
import aarnav100.developer.biblescroll.ui.theme.AppText
import aarnav100.developer.biblescroll.ui.theme.Spacing
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale

/**
 * H15: the devotional's photo (HomePhotos, as on the Home card) with the series, title and theme in white over a dark
 * scrim, then the date, today's passages as chips, Start (or Read again), and the AI line. The photo carries round
 * translucent back and share-image buttons.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DevotionalDetailScreen(
    onBack: () -> Unit,
    onStart: (date: String) -> Unit,
    viewModel: DevotionalDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var sharing by rememberSaveable { mutableStateOf(false) }
    val devotional = (state.content as? DevotionalState.Available)?.devotional
    Surface(Modifier.fillMaxSize()) {
        if (devotional == null) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.xs, vertical = Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.settings_back)) }
                    Text(state.date.longLabel(), style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                }
                Column(Modifier.padding(horizontal = Spacing.gutter, vertical = Spacing.s)) {
                    DevotionalStateMessage(state.content, onRetry = viewModel::retry)
                }
            }
            return@Surface
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().height(260.dp)) {
                Image(
                    painterResource(HomePhotos.forDevotional(devotional.coverStyle).res),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                // Bottom scrim for the white type (as on the Home card), plus a faint top one for the buttons.
                Box(
                    Modifier.matchParentSize().background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.25f),
                            0.25f to Color.Transparent,
                            0.4f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.75f),
                        ),
                    ),
                )
                PhotoButton(
                    onClick = onBack,
                    icon = { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.settings_back), modifier = Modifier.size(20.dp)) },
                    modifier = Modifier.align(Alignment.TopStart).padding(Spacing.m),
                )
                if (state.shareVerse != null) {
                    PhotoButton(
                        onClick = { sharing = true },
                        icon = { Icon(Icons.Outlined.Image, contentDescription = stringResource(R.string.devo_share_verse), modifier = Modifier.size(20.dp)) },
                        modifier = Modifier.align(Alignment.TopEnd).padding(Spacing.m),
                    )
                }
                Column(Modifier.align(Alignment.BottomStart).padding(horizontal = Spacing.gutter, vertical = Spacing.l)) {
                    Text(
                        stringResource(R.string.devo_series_day, devotional.series.title, devotional.series.day, devotional.series.length)
                            .uppercase(Locale.getDefault()),
                        style = AppText.sectionLabel,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                    Spacer(Modifier.height(Spacing.xs))
                    Text(
                        devotional.title,
                        style = AppText.cardTitle,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(Modifier.height(Spacing.xs))
                    Text(devotional.theme, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
                }
            }
            Column(Modifier.padding(horizontal = Spacing.gutter, vertical = Spacing.l)) {
                Text(state.date.longLabel(), style = AppText.screenSubtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (state.passages.isNotEmpty()) {
                    Spacer(Modifier.height(Spacing.l))
                    Text(
                        stringResource(R.string.devo_passages_label).uppercase(Locale.getDefault()),
                        style = AppText.sectionLabel,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(Spacing.s))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s), verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                        state.passages.forEach { passage ->
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                                Text(
                                    passage,
                                    style = AppText.button,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = Spacing.m, vertical = Spacing.s),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(Spacing.xl))
                Button(onClick = { onStart(state.date.toString()) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                    Text(stringResource(if (state.read) R.string.devo_read_again else R.string.devo_start), style = AppText.button)
                }
                if (state.read) {
                    Text(stringResource(R.string.devo_read_already), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = Spacing.s))
                }
                if (!devotional.reviewed) {
                    Row(Modifier.padding(top = Spacing.l), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.ai_crafted), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
    val verse = state.shareVerse
    if (sharing && verse != null) {
        val reference = References.verse(state.bookNames[verse.ref.bookId].orEmpty(), verse.ref)
        ShareImageSheet(
            content = CardContent(verse.text, reference, verse.translationId, stringResource(R.string.app_name)),
            shareText = verse.clipText(reference),
            onDismiss = { sharing = false },
        )
    }
}

/** A round translucent icon button over a photo: white icon on a dark veil, readable on any photo. */
@Composable
private fun PhotoButton(onClick: () -> Unit, icon: @Composable () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(40.dp),
        colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = 0.35f), contentColor = Color.White),
    ) { icon() }
}
