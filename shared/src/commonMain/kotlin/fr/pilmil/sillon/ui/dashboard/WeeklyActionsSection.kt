package fr.pilmil.sillon.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Spa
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import fr.pilmil.sillon.data.VegetableCatalog
import fr.pilmil.sillon.data.WeeklyJournalEntry
import fr.pilmil.sillon.data.localizedName6
import fr.pilmil.sillon.engine.WeeklyActionCategory
import fr.pilmil.sillon.engine.WeeklyActionItem
import fr.pilmil.sillon.engine.WeeklyActionPlan
import fr.pilmil.sillon.engine.WeeklyDetailKind
import fr.pilmil.sillon.shared.resources.*
import fr.pilmil.sillon.ui.formatDayMonth
import fr.pilmil.sillon.ui.theme.SillonTheme
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

enum class WeeklyFilter {
    ALL,
    SOW,
    CARE,
    HARVEST,
    ;

    fun matches(category: WeeklyActionCategory): Boolean = when (this) {
        ALL -> true
        SOW ->
            category == WeeklyActionCategory.SOW_INDOORS ||
                category == WeeklyActionCategory.SOW_OUTDOORS ||
                category == WeeklyActionCategory.TRANSPLANT
        CARE -> category == WeeklyActionCategory.MAINTENANCE
        HARVEST -> category == WeeklyActionCategory.HARVEST
    }
}

/**
 * Instrument de progression hebdomadaire dessiné sur Canvas : barre segmentée plate
 * (zéro ombre, zéro dégradé), doublée d'une description textuelle et sémantique.
 */
@Composable
fun WeeklyActionProgressCanvas(
    completed: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(Res.string.weekly_progress_cd, completed, total)
    val fillColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outline
    val segments = total.coerceIn(1, 16)
    val filledSegments = if (total <= 0) 0 else ((completed.toFloat() / total.toFloat()) * segments).toInt().coerceIn(0, segments)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .semantics { contentDescription = description },
    ) {
        val gap = 3.dp.toPx()
        val segWidth = ((size.width - gap * (segments - 1)) / segments).coerceAtLeast(2f)
        for (i in 0 until segments) {
            val left = i * (segWidth + gap)
            drawRect(
                color = if (i < filledSegments) fillColor else trackColor,
                topLeft = Offset(left, 0f),
                size = Size(segWidth, size.height),
            )
            drawRect(
                color = borderColor,
                topLeft = Offset(left, 0f),
                size = Size(segWidth, size.height),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
            )
        }
    }
}

/**
 * Section « Cette semaine au potager » conforme aux règles Pilmil (surface plate continue,
 * séparateurs 1 dp, angles ≤ 4 dp, mono MAJUSCULES 11.sp, zéro emoji, cibles ≥ 48 dp).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WeeklyActionsSection(
    plan: WeeklyActionPlan,
    journalEntries: List<WeeklyJournalEntry>,
    onToggleItem: (WeeklyActionItem) -> Unit,
    onRemoveJournalEntry: (String) -> Unit,
    onOpenPlanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var filterName by rememberSaveable { mutableStateOf(WeeklyFilter.ALL.name) }
    var journalExpanded by rememberSaveable { mutableStateOf(false) }
    val selectedFilter = WeeklyFilter.entries.firstOrNull { it.name == filterName } ?: WeeklyFilter.ALL
    val filtered = plan.items.filter { selectedFilter.matches(it.category) }
    val haptics = LocalHapticFeedback.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(0.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // En-tête de section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.weekly_section_label).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            letterSpacing = 0.08.em,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                    Text(
                        text = "${formatDayMonth(plan.weekStart)} – ${formatDayMonth(plan.weekEnd)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Text(
                    text = stringResource(Res.string.weekly_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.weekly_progress_label, plan.completedCount, plan.totalCount),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                WeeklyActionProgressCanvas(
                    completed = plan.completedCount,
                    total = plan.totalCount,
                )

                // Filtres par catégorie (≤ 4 dp, ≥ 48 dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    WeeklyFilter.entries.forEach { filter ->
                        val selected = selectedFilter == filter
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .selectable(
                                    selected = selected,
                                    role = Role.Tab,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        filterName = filter.name
                                    },
                                ),
                            shape = RoundedCornerShape(4.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            ),
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp,
                        ) {
                            Text(
                                text = stringResource(filter.labelRes()),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)

            if (filtered.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.weekly_empty_title),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = onOpenPlanner,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                    ) {
                        Text(stringResource(Res.string.weekly_empty_action))
                    }
                }
            } else {
                filtered.forEachIndexed { index, item ->
                    WeeklyActionRow(
                        item = item,
                        onToggle = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleItem(item)
                        },
                    )
                    if (index < filtered.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)

            // Volet journal des validations de la semaine
            val journalStateText = stringResource(
                if (journalExpanded) Res.string.weekly_journal_expanded else Res.string.weekly_journal_collapsed,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(role = Role.Button) { journalExpanded = !journalExpanded }
                    .semantics { stateDescription = journalStateText }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.weekly_journal_toggle, journalEntries.size).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        letterSpacing = 0.08.em,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.rotate(if (journalExpanded) 180f else 0f),
                )
            }

            AnimatedVisibility(visible = journalExpanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
                    if (journalEntries.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.weekly_journal_empty),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    } else {
                        journalEntries.forEachIndexed { idx, entry ->
                            val vegName = entry.vegetableId?.let { VegetableCatalog.getById(it)?.localizedName6() }
                            val label = listOfNotNull(vegName, entry.parcelName).joinToString(" · ")
                                .ifEmpty { stringResource(Res.string.weekly_detail_maintenance_label) }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                val formattedDate = runCatching {
                                    formatDayMonth(LocalDate.parse(entry.completedOn))
                                }.getOrDefault(entry.completedOn)
                                val undoLabel = stringResource(Res.string.weekly_mark_undo)
                                val undoCd = stringResource(Res.string.weekly_action_button_cd, undoLabel, label)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = formattedDate,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onRemoveJournalEntry(entry.actionId)
                                    },
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .semantics { contentDescription = undoCd },
                                ) {
                                    Text(undoLabel)
                                }
                            }
                            if (idx < journalEntries.lastIndex) {
                                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyActionRow(
    item: WeeklyActionItem,
    onToggle: () -> Unit,
) {
    val stateText = stringResource(if (item.done) Res.string.weekly_state_done else Res.string.weekly_state_todo)
    val vegetableName = item.vegetableId?.let { VegetableCatalog.getById(it)?.localizedName6() }
    val headline = vegetableName ?: stringResource(Res.string.weekly_detail_maintenance_label)
    val categoryLabel = stringResource(item.category.labelRes())
    val detailText = weeklyDetailText(item)
    val locationText = if (item.parcelName != null && item.row != null && item.col != null) {
        "${item.parcelName} · ${stringResource(Res.string.garden_slot_title, item.row + 1, item.col + 1)}"
    } else {
        item.parcelName
    }

    val actionLabel = stringResource(if (item.done) Res.string.weekly_mark_undo else Res.string.weekly_mark_done)
    val actionCd = stringResource(Res.string.weekly_action_button_cd, actionLabel, "$headline · $categoryLabel")
    val largeFont = LocalDensity.current.fontScale >= 1.5f
    val buttonBorder = BorderStroke(
        1.dp,
        if (item.done) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary,
    )
    val buttonColors = ButtonDefaults.outlinedButtonColors(
        containerColor = if (item.done) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
        contentColor = if (item.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
    )

    if (largeFont) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .semantics { stateDescription = stateText },
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = if (item.done) Icons.Filled.Check else item.category.iconVector(item.detailKind),
                    contentDescription = null,
                    tint = if (item.done) SillonTheme.colors.synergy else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "$headline · $categoryLabel",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (item.done) FontWeight.Normal else FontWeight.SemiBold,
                        color = if (item.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (item.done) TextDecoration.LineThrough else null,
                    )
                    Text(
                        text = detailText,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (locationText != null) {
                        Text(
                            text = locationText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            OutlinedButton(
                onClick = onToggle,
                shape = RoundedCornerShape(4.dp),
                border = buttonBorder,
                colors = buttonColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .semantics { contentDescription = actionCd },
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        return
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .semantics { stateDescription = stateText },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = if (item.done) Icons.Filled.Check else item.category.iconVector(item.detailKind),
            contentDescription = null,
            tint = if (item.done) SillonTheme.colors.synergy else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp),
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "$headline · $categoryLabel",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (item.done) FontWeight.Normal else FontWeight.SemiBold,
                color = if (item.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                textDecoration = if (item.done) TextDecoration.LineThrough else null,
            )
            Text(
                text = detailText,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (locationText != null) {
                Text(
                    text = locationText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.width(4.dp))

        OutlinedButton(
            onClick = onToggle,
            shape = RoundedCornerShape(4.dp),
            border = buttonBorder,
            colors = buttonColors,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .semantics { contentDescription = actionCd },
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun weeklyDetailText(item: WeeklyActionItem): String = when (item.detailKind) {
    WeeklyDetailKind.SOW_INDOORS -> stringResource(Res.string.weekly_detail_sow_indoors, item.detailValue ?: 15)
    WeeklyDetailKind.SOW_OUTDOORS -> stringResource(Res.string.weekly_detail_sow_outdoors, item.detailValue ?: 20)
    WeeklyDetailKind.TRANSPLANT -> stringResource(Res.string.weekly_detail_transplant, item.detailValue ?: 1)
    WeeklyDetailKind.HARVEST_SLOT -> stringResource(Res.string.weekly_detail_harvest_slot, item.detailValue ?: 0)
    WeeklyDetailKind.HARVEST_SEASON -> stringResource(Res.string.weekly_detail_harvest_season)
    WeeklyDetailKind.THIN_SEEDLINGS -> stringResource(Res.string.weekly_detail_thin)
    WeeklyDetailKind.SUPPORT_OR_EARTH_UP -> stringResource(Res.string.weekly_detail_support)
    WeeklyDetailKind.CHECK_MOISTURE_DRY -> stringResource(Res.string.weekly_detail_moisture_dry)
    WeeklyDetailKind.CHECK_DRAINAGE_RAIN -> stringResource(Res.string.weekly_detail_moisture_rain)
    WeeklyDetailKind.FOLLOWUP_DIAGNOSIS -> stringResource(Res.string.weekly_detail_followup)
}

private fun WeeklyFilter.labelRes() = when (this) {
    WeeklyFilter.ALL -> Res.string.weekly_filter_all
    WeeklyFilter.SOW -> Res.string.weekly_filter_sow
    WeeklyFilter.CARE -> Res.string.weekly_filter_care
    WeeklyFilter.HARVEST -> Res.string.weekly_filter_harvest
}

private fun WeeklyActionCategory.labelRes() = when (this) {
    WeeklyActionCategory.SOW_INDOORS -> Res.string.weekly_cat_sow_indoors
    WeeklyActionCategory.SOW_OUTDOORS -> Res.string.weekly_cat_sow_outdoors
    WeeklyActionCategory.TRANSPLANT -> Res.string.weekly_cat_transplant
    WeeklyActionCategory.MAINTENANCE -> Res.string.weekly_cat_maintenance
    WeeklyActionCategory.HARVEST -> Res.string.weekly_cat_harvest
}

private fun WeeklyActionCategory.iconVector(detailKind: WeeklyDetailKind): ImageVector = when {
    detailKind == WeeklyDetailKind.FOLLOWUP_DIAGNOSIS -> Icons.Filled.Healing
    this == WeeklyActionCategory.SOW_INDOORS -> Icons.Filled.Spa
    this == WeeklyActionCategory.SOW_OUTDOORS -> Icons.Filled.Grass
    this == WeeklyActionCategory.TRANSPLANT -> Icons.Filled.LocalFlorist
    this == WeeklyActionCategory.MAINTENANCE -> Icons.Filled.Build
    else -> Icons.Filled.Eco
}
