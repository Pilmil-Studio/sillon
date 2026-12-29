@file:OptIn(ExperimentalResourceApi::class)

package fr.pilmil.sillon.ui.dashboard

import fr.pilmil.sillon.data.localizedName6
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.foundation.clickable
import fr.pilmil.sillon.data.GardenFile
import fr.pilmil.sillon.data.GardenSyncBridge
import fr.pilmil.sillon.data.rememberGardenStore
import fr.pilmil.sillon.data.rememberWeeklyActionJournalStore
import fr.pilmil.sillon.engine.FrostEngine
import fr.pilmil.sillon.engine.WeeklyActionPlanner
import fr.pilmil.sillon.model.Garden
import fr.pilmil.sillon.model.todayLocalDate
import fr.pilmil.sillon.ui.doctor.SeedlingGuideModalSheet
import fr.pilmil.sillon.ui.garden.LivePlacementAdvisorModalSheet
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import fr.pilmil.sillon.engine.GardenSeedAutonomy
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import fr.pilmil.sillon.engine.DashboardPlan
import fr.pilmil.sillon.engine.FrostStatus
import fr.pilmil.sillon.engine.DiagnosticJournal
import fr.pilmil.sillon.model.Climate
import fr.pilmil.sillon.model.DiagnosticJournalEntry
import fr.pilmil.sillon.shared.resources.*
import fr.pilmil.sillon.ui.components.SillonBadge
import fr.pilmil.sillon.ui.components.SillonCard
import fr.pilmil.sillon.ui.seeds.AutonomyGaugeCanvas
import fr.pilmil.sillon.ui.theme.SillonTheme
import kotlinx.coroutines.launch
import fr.pilmil.sillon.ui.formatDayMonth
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Horizon temporel affiché dans le carrousel prévisionnel de l'accueil. */
data class ForecastHorizon(
    val label: String,
    val rangeHint: String,
    val plan: DashboardPlan,
)

/** Surcharge de compatibilité pour les aperçus et tests passant un [DashboardPlan] unique. */
@Composable
fun DashboardScreen(
    plan: DashboardPlan,
    placeLabel: String?,
    tip: Pair<String, String>?,
    onNavigateToGarden: () -> Unit = {},
    onNavigateToCatalog: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
) {
    DashboardScreen(
        horizons = listOf(ForecastHorizon(stringResource(Res.string.horizon_today), stringResource(Res.string.horizon_today_hint), plan)),
        placeLabel = placeLabel,
        tip = tip,
        onNavigateToGarden = onNavigateToGarden,
        onNavigateToCatalog = onNavigateToCatalog,
        onOpenSettings = onOpenSettings,
    )
}

data class DiscoveryStep(
    val title: String,
    val done: Boolean,
    val onClick: () -> Unit,
)

/**
 * Accueil : les travaux calculés à partir de la date de gelée du jardin,
 * avec glissement horizontal sur les prochains jours.
 */
@Composable
fun DashboardScreen(
    horizons: List<ForecastHorizon>,
    placeLabel: String?,
    tip: Pair<String, String>?,
    showIntroHints: Boolean = true,
    activeGardenMarker: String? = null,
    followUps: List<DiagnosticJournalEntry> = emptyList(),
    parcelNames: Map<String, String> = emptyMap(),
    seedAutonomy: GardenSeedAutonomy? = null,
    discoverySteps: List<DiscoveryStep> = emptyList(),
    onDismissDiscovery: () -> Unit = {},
    onOpenSeedBank: () -> Unit = {},
    onOpenFollowUp: (DiagnosticJournalEntry) -> Unit = {},
    onNavigateToGarden: () -> Unit = {},
    onNavigateToCatalog: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    garden: Garden? = null,
    today: LocalDate? = null,
) {
    val currentPlan = horizons.first().plan
    val tropical = currentPlan.climate == Climate.TROPICAL
    val pagerState = rememberPagerState(pageCount = { horizons.size })
    val scope = rememberCoroutineScope()
    val gardenStore = if (garden == null) rememberGardenStore() else null
    val weeklyJournalStore = rememberWeeklyActionJournalStore()
    var localGarden by remember(garden) { mutableStateOf(garden) }
    var weeklyEntries by remember { mutableStateOf(weeklyJournalStore.loadEntries()) }
    var showPlacementSheet by remember { mutableStateOf(false) }
    var showSeedlingSheet by remember { mutableStateOf(false) }
    var observedToday by remember(today) { mutableStateOf(today ?: todayLocalDate()) }

    LaunchedEffect(today) {
        if (today != null) {
            observedToday = today
        } else {
            observedToday = todayLocalDate()
            while (true) {
                delay(60_000L)
                val now = todayLocalDate()
                if (now != observedToday) observedToday = now
            }
        }
    }

    LaunchedEffect(garden, activeGardenMarker, showPlacementSheet, seedAutonomy, placeLabel, followUps, horizons) {
        if (garden != null) {
            localGarden = garden
        } else if (gardenStore != null) {
            val fresh = withContext(Dispatchers.IO) { gardenStore.read() }
            if (fresh is GardenFile.Found) localGarden = fresh.garden
        }
    }

    val effectiveToday = today ?: observedToday
    val activeGarden = localGarden
    val weekKey = remember(effectiveToday) { WeeklyActionPlanner.weekKey(effectiveToday) }
    val weeklyPlan = remember(activeGarden, effectiveToday, currentPlan.climate, weeklyEntries) {
        activeGarden?.let { g ->
            val completedIds = weeklyEntries.filter { it.weekKey == weekKey }.map { it.actionId }.toSet()
            WeeklyActionPlanner.plan(
                garden = g,
                today = effectiveToday,
                frostEngine = FrostEngine(climate = currentPlan.climate),
                completedIds = completedIds,
            )
        }
    }

    if (showPlacementSheet && activeGarden != null) {
        LivePlacementAdvisorModalSheet(
            garden = activeGarden,
            today = effectiveToday,
            climate = currentPlan.climate,
            onPlaceVegetable = { parcelId, row, col, vegId ->
                if (gardenStore == null) {
                    false
                } else {
                    val result = withContext(Dispatchers.IO) {
                        GardenSyncBridge.reloadAndUpdateSlot(gardenStore, parcelId, row, col, vegId)
                    }
                    if (result.saved && !result.refused) {
                        localGarden = result.garden
                        GardenSyncBridge.publish(result.garden)
                        true
                    } else {
                        false
                    }
                }
            },
            onDismiss = { showPlacementSheet = false },
        )
    }

    if (showSeedlingSheet) {
        SeedlingGuideModalSheet(onDismiss = { showSeedlingSheet = false })
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.11f),
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.background,
        ),
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                Text(
                    text = stringResource(Res.string.dashboard_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(modifier = Modifier.height(4.dp))
                val subtitle = when {
                    activeGardenMarker != null -> activeGardenMarker
                    showIntroHints -> stringResource(if (tropical) Res.string.dashboard_subtitle_tropical else Res.string.dashboard_subtitle_frost)
                    else -> null
                }
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Plantes dont la revérification, choisie par la personne, est arrivée : une seule carte, sans compteur ni insistance.
        if (followUps.isNotEmpty()) {
            item {
                SillonCard(
                    backgroundColor = MaterialTheme.colorScheme.surface,
                    borderColor = MaterialTheme.colorScheme.outline,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = pluralStringResource(Res.plurals.dashboard_followup_title, followUps.size, followUps.size),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.semantics { heading() },
                        )
                        val summary = summarizeFollowUps(followUps)
                        summary.visible.forEach { entry ->
                            val slotLabel = stringResource(Res.string.garden_slot_title, entry.row + 1, entry.col + 1)
                            val location = formatFollowUpLocation(parcelNames[entry.parcelId], slotLabel)
                            TextButton(
                                onClick = { onOpenFollowUp(entry) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = stringResource(
                                        Res.string.dashboard_followup_line,
                                        DiagnosticJournal.vegetableName(entry),
                                        location,
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                        if (summary.hiddenCount > 0) {
                            Text(
                                text = pluralStringResource(Res.plurals.tasks_more, summary.hiddenCount, summary.hiddenCount),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
        }

        item { FrostCard(currentPlan.frost, placeLabel, tropical, onOpenSettings) }

        if (weeklyPlan != null) {
            item {
                WeeklyActionsSection(
                    plan = weeklyPlan,
                    journalEntries = weeklyEntries.filter { it.weekKey == weeklyPlan.weekKey },
                    onToggleItem = { item ->
                        weeklyEntries = weeklyJournalStore.toggle(item, weeklyPlan.weekKey, effectiveToday)
                    },
                    onRemoveJournalEntry = { actionId ->
                        weeklyEntries = weeklyJournalStore.removeById(actionId)
                    },
                    onOpenPlanner = { showPlacementSheet = true },
                )
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(0.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.dashboard_tools_label),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            letterSpacing = 0.08.em,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.semantics { heading() },
                    )
                    val largeFont = LocalDensity.current.fontScale >= 1.5f
                    if (largeFont) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { showPlacementSheet = true },
                                enabled = activeGarden != null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize(),
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                            ) {
                                Text(stringResource(Res.string.dashboard_tools_planner))
                            }
                            OutlinedButton(
                                onClick = { showSeedlingSheet = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize(),
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                            ) {
                                Text(stringResource(Res.string.dashboard_tools_seedlings))
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { showPlacementSheet = true },
                                enabled = activeGarden != null,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize(),
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                            ) {
                                Text(stringResource(Res.string.dashboard_tools_planner))
                            }
                            OutlinedButton(
                                onClick = { showSeedlingSheet = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize(),
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                            ) {
                                Text(stringResource(Res.string.dashboard_tools_seedlings))
                            }
                        }
                    }
                }
            }
        }

        if (tropical) {
            item {
                Text(
                    text = stringResource(Res.string.dashboard_tropical_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp,
                )
            }
        }

        currentPlan.wateringReminderNote?.let { note ->
            item {
                SillonCard(
                    backgroundColor = MaterialTheme.colorScheme.surface,
                    borderColor = MaterialTheme.colorScheme.outline,
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 19.sp,
                        )
                    }
                }
            }
        }

        currentPlan.altitudeNote?.let { note ->
            item {
                SillonCard(
                    backgroundColor = MaterialTheme.colorScheme.surface,
                    borderColor = MaterialTheme.colorScheme.outline,
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 19.sp,
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.dashboard_forecasts),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.semantics { heading() },
                    )
                    Row(
                        modifier = Modifier.clearAndSetSemantics { },
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        horizons.indices.forEach { index ->
                            val selected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .height(7.dp)
                                    .width(if (selected) 20.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    ),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    horizons.forEachIndexed { index, horizon ->
                        val selected = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(20.dp))
                                .selectable(
                                    selected = selected,
                                    role = Role.Tab,
                                    onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    )
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                            ) {
                                Text(
                                    text = horizon.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    pageSpacing = 12.dp,
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth(),
                ) { page ->
                    HorizonPageContent(
                        horizon = horizons[page],
                        onNavigateToGarden = onNavigateToGarden,
                        onNavigateToCatalog = onNavigateToCatalog,
                    )
                }
            }
        }

        if (tip != null && (showIntroHints || activeGardenMarker != null)) {
            val (title, text) = tip
            item {
                SillonCard(
                    backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                    borderColor = MaterialTheme.colorScheme.outline,
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, lineHeight = 20.sp)
                        }
                    }
                }
            }
        }

        if (discoverySteps.isNotEmpty()) {
            item {
                val doneLabel = stringResource(Res.string.discovery_state_done)
                val todoLabel = stringResource(Res.string.discovery_state_todo)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(0.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(Res.string.discovery_title).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 0.08.em,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.semantics { heading() },
                            )
                            TextButton(
                                onClick = onDismissDiscovery,
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Text(stringResource(Res.string.discovery_dismiss))
                            }
                        }
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
                        discoverySteps.forEach { step ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable(role = Role.Button, onClick = step.onClick)
                                    .semantics(mergeDescendants = true) {
                                        stateDescription = if (step.done) doneLabel else todoLabel
                                    }
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = if (step.done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (step.done) SillonTheme.colors.synergy else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (step.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (step.done) FontWeight.Normal else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (seedAutonomy != null) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(0.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(Res.string.seedbank_dashboard_title).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 0.08.em,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.semantics { heading() },
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (seedAutonomy.autonomyPercent > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            ) {
                                Text(
                                    text = "${seedAutonomy.autonomyPercent} %",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = if (seedAutonomy.autonomyPercent > 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                        AutonomyGaugeCanvas(percent = seedAutonomy.autonomyPercent)
                        Text(
                            text = if (seedAutonomy.lotsToResowSoon.isNotEmpty()) {
                                pluralStringResource(
                                    Res.plurals.seedbank_resow_alert,
                                    seedAutonomy.lotsToResowSoon.size,
                                    seedAutonomy.lotsToResowSoon.size,
                                )
                            } else {
                                stringResource(Res.string.seedbank_dashboard_hint)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = if (seedAutonomy.lotsToResowSoon.isNotEmpty()) FontFamily.Monospace else null,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
                        OutlinedButton(
                            onClick = onOpenSeedBank,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize(),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                        ) {
                            Icon(Icons.Filled.Spa, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(Res.string.seedbank_open_button))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HorizonPageContent(
    horizon: ForecastHorizon,
    onNavigateToGarden: () -> Unit,
    onNavigateToCatalog: () -> Unit,
) {
    val plan = horizon.plan
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = horizon.rangeHint,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (plan.isEmpty) {
            RestCard(plan.nextWorkFrom, onNavigateToCatalog)
        } else {
            if (plan.gardenHarvest.isNotEmpty()) {
                TaskCard(
                    title = stringResource(Res.string.task_harvest_parcels),
                    names = plan.gardenHarvest.map { "${it.vegetable.localizedName6()} (${it.parcelName})" },
                    icon = Icons.Filled.Eco,
                    accent = SillonTheme.colors.synergy,
                    onClick = onNavigateToGarden,
                )
            }
            if (plan.sowIndoors.isNotEmpty()) {
                TaskCard(
                    title = stringResource(Res.string.task_sow_indoors),
                    names = plan.sowIndoors.map { it.vegetable.localizedName6() },
                    icon = Icons.Filled.Spa,
                    accent = MaterialTheme.colorScheme.secondary,
                    onClick = onNavigateToCatalog,
                )
            }
            if (plan.sowOutdoors.isNotEmpty()) {
                TaskCard(
                    title = stringResource(Res.string.task_sow_outdoors),
                    names = plan.sowOutdoors.map { it.vegetable.localizedName6() },
                    icon = Icons.Filled.Grass,
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = onNavigateToCatalog,
                )
            }
            if (plan.transplant.isNotEmpty()) {
                TaskCard(
                    title = stringResource(Res.string.task_transplant),
                    names = plan.transplant.map { it.vegetable.localizedName6() },
                    icon = Icons.Filled.LocalFlorist,
                    accent = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = onNavigateToGarden,
                )
            }
            if (plan.harvest.isNotEmpty()) {
                TaskCard(
                    title = stringResource(Res.string.task_harvest_season),
                    names = plan.harvest.map { it.vegetable.localizedName6() },
                    icon = Icons.Filled.Eco,
                    accent = SillonTheme.colors.synergy,
                    onClick = onNavigateToCatalog,
                )
            }
        }
    }
}

@Composable
private fun FrostCard(
    frost: FrostStatus,
    placeLabel: String?,
    tropical: Boolean,
    onOpenSettings: () -> Unit,
) {
    SillonCard(
        backgroundColor = MaterialTheme.colorScheme.surface,
        borderColor = MaterialTheme.colorScheme.outline,
    ) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconBubble(if (tropical) Icons.Filled.WbSunny else Icons.Filled.AcUnit, MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            frost is FrostStatus.FrostFree -> stringResource(Res.string.frost_indoor)
                            tropical -> stringResource(Res.string.season_start)
                            else -> stringResource(Res.string.frost_landmark)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val subtitleText = when (frost) {
                        is FrostStatus.Upcoming -> listOfNotNull(formatDayMonth(frost.date), placeLabel).joinToString(" · ")
                        is FrostStatus.Passed -> listOfNotNull(formatDayMonth(frost.date), placeLabel).joinToString(" · ")
                        FrostStatus.FrostFree -> stringResource(Res.string.frost_continuous)
                    }
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                when (frost) {
                    is FrostStatus.Upcoming -> SillonBadge(
                        text = if (frost.days == 0L) stringResource(Res.string.horizon_today) else stringResource(Res.string.badge_in_days, frost.days),
                        containerColor = SillonTheme.colors.alertContainer,
                        textColor = SillonTheme.colors.onAlertContainer,
                    )
                    is FrostStatus.Passed -> SillonBadge(
                        text = stringResource(Res.string.badge_passed),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    FrostStatus.FrostFree -> SillonBadge(
                        text = stringResource(Res.string.badge_all_year),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
            if (placeLabel == null && frost !is FrostStatus.FrostFree) {
                TextButton(onClick = onOpenSettings) { Text(stringResource(Res.string.adjust_department)) }
            }
        }
    }
}

@Composable
private fun RestCard(nextWorkFrom: LocalDate?, onNavigateToCatalog: () -> Unit) {
    SillonCard(
        backgroundColor = MaterialTheme.colorScheme.surface,
        borderColor = MaterialTheme.colorScheme.outline,
    ) {
        Column {
            Text(
                text = stringResource(Res.string.rest_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (nextWorkFrom != null) {
                    stringResource(Res.string.rest_next_work, formatDayMonth(nextWorkFrom))
                } else {
                    stringResource(Res.string.rest_no_work)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 20.sp,
            )
            TextButton(onClick = onNavigateToCatalog) { Text(stringResource(Res.string.rest_prepare)) }
        }
    }
}

@Composable
private fun TaskCard(
    title: String,
    names: List<String>,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
) {
    val shown = names.take(5)
    val more = names.size - shown.size
    val moreText = if (more > 0) " " + pluralStringResource(Res.plurals.tasks_more, more, more) else ""
    SillonCard(
        backgroundColor = MaterialTheme.colorScheme.surface,
        borderColor = MaterialTheme.colorScheme.outline,
        onClick = onClick,
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconBubble(icon, accent)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = shown.joinToString(", ") + moreText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            SillonBadge(text = "${names.size}", containerColor = accent.copy(alpha = 0.15f), textColor = accent)
        }
    }
}

@Composable
private fun IconBubble(icon: ImageVector, accent: Color) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
    }
}
