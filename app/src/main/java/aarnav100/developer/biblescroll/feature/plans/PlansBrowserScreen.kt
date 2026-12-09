package aarnav100.developer.biblescroll.feature.plans

import aarnav100.developer.biblescroll.R
import aarnav100.developer.biblescroll.data.plans.MyPlan
import aarnav100.developer.biblescroll.data.plans.PlanCategory
import aarnav100.developer.biblescroll.data.plans.PlanImporter
import aarnav100.developer.biblescroll.feature.home.HomePhotos
import aarnav100.developer.biblescroll.feature.home.PlanCard
import aarnav100.developer.biblescroll.ui.components.SectionHeader
import aarnav100.developer.biblescroll.ui.theme.AppShapes
import aarnav100.developer.biblescroll.ui.theme.AppText
import aarnav100.developer.biblescroll.ui.theme.Spacing
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.outlined.Add
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate

/** H8: My plans (photo rows with progress), Build your own plan, then a photo-card row per category (Home's cards). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlansBrowserScreen(
    onBack: () -> Unit,
    onOpenPlan: (String) -> Unit,
    onBuildYourOwn: () -> Unit,
    viewModel: PlansBrowserViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.settings_back))
                    }
                },
                windowInsets = WindowInsets(0),
            )
        },
    ) { padding ->
        when (val s = state) {
            PlansBrowserUiState.Loading -> Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            is PlansBrowserUiState.Ready -> LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(bottom = Spacing.xl),
            ) {
                // Stable first item: LazyColumn keeps the first visible item's key in place, so without this a
                // "My plans" row added on return from a plan would be inserted above the screen, out of sight.
                item(key = "top") {
                    Text(
                        stringResource(R.string.plans_title),
                        style = AppText.screenTitle,
                        modifier = Modifier.padding(horizontal = Spacing.gutter).padding(bottom = Spacing.s).semantics { heading() },
                    )
                }
                if (s.myPlans.isNotEmpty()) {
                    item(key = "my-plans-title") { Label(stringResource(R.string.plans_my_plans)) }
                    items(s.myPlans, key = { it.enrollmentId }) {
                        MyPlanRow(it, onClick = { onOpenPlan(it.planId) }, modifier = Modifier.padding(bottom = Spacing.s))
                    }
                }
                item(key = "build") { BuildYourOwnRow(onBuildYourOwn) }
                s.categories.forEach { category -> categoryRow(category, onOpenPlan) }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.categoryRow(category: PlanCategory, onOpenPlan: (String) -> Unit) {
    item(key = "title-${category.id}") {
        Label(
            if (category.id == PlanImporter.START_HERE) stringResource(R.string.plans_start_here) else category.title,
            Modifier.padding(top = Spacing.m),
        )
    }
    item(key = "row-${category.id}") {
        LazyRow(contentPadding = PaddingValues(horizontal = Spacing.gutter), horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
            items(category.plans, key = { it.id }) { PlanCard(it, onClick = { onOpenPlan(it.id) }) }
        }
    }
}

@Composable
private fun Label(text: String, modifier: Modifier = Modifier) {
    SectionHeader(text, modifier.padding(horizontal = Spacing.gutter))
}

/** A started or finished plan: photo thumbnail, title, progress text and a thin accent bar. */
@Composable
private fun MyPlanRow(plan: MyPlan, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = AppShapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth().padding(horizontal = Spacing.gutter),
    ) {
        Row(Modifier.padding(Spacing.m), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painterResource(HomePhotos.forPlan(plan.planId).res),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(52.dp).clip(AppShapes.small),
            )
            Spacer(Modifier.width(Spacing.m))
            Column(Modifier.weight(1f)) {
                Text(plan.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(myPlanStatus(plan), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(Spacing.s))
                PlanProgressBar(plan)
            }
        }
    }
}

@Composable
internal fun myPlanStatus(plan: MyPlan, today: LocalDate = LocalDate.now()): String = when {
    plan.completed -> stringResource(R.string.plans_finished)
    plan.startDate.isAfter(today) -> stringResource(R.string.plans_starts_tomorrow)
    else -> pluralStringResource(R.plurals.plans_progress, plan.totalDays, plan.daysDone, plan.totalDays)
}

@Composable
internal fun planMeta(days: Int, minutes: Int): String =
    stringResource(
        R.string.two_parts,
        pluralStringResource(R.plurals.plans_days, days, days),
        pluralStringResource(R.plurals.plans_minutes_a_day, minutes, minutes),
    )

/** Outlined (hairline, no fill) with an accent + icon, so it reads as an action rather than another plan. */
@Composable
private fun BuildYourOwnRow(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = AppShapes.medium,
        color = Color.Transparent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.gutter, vertical = Spacing.xs),
    ) {
        Row(Modifier.padding(horizontal = Spacing.l, vertical = Spacing.m), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(Spacing.m))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.plans_build_title), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(R.string.plans_build_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Thin accent bar on a neutral track (on surfaceContainerLow cards). */
@Composable
internal fun PlanProgressBar(plan: MyPlan, modifier: Modifier = Modifier) {
    LinearProgressIndicator(
        progress = { plan.daysDone / plan.totalDays.toFloat() },
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        gapSize = 0.dp,
        drawStopIndicator = {},
        modifier = modifier.fillMaxWidth().height(4.dp),
    )
}
