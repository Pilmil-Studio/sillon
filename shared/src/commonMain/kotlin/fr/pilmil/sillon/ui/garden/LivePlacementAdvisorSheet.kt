package fr.pilmil.sillon.ui.garden

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import fr.pilmil.sillon.data.VegetableCatalog
import fr.pilmil.sillon.data.localizedLabel6
import fr.pilmil.sillon.data.localizedName6
import fr.pilmil.sillon.engine.LivePlacementFeedback
import fr.pilmil.sillon.engine.PlacementAdjacency
import fr.pilmil.sillon.engine.PlacementCompanionVerdict
import fr.pilmil.sillon.engine.RotationSeverity
import fr.pilmil.sillon.engine.SuccessionAndPlacementAdvisor
import fr.pilmil.sillon.engine.SuccessionReason
import fr.pilmil.sillon.model.Climate
import fr.pilmil.sillon.model.Garden
import fr.pilmil.sillon.model.Vegetable
import fr.pilmil.sillon.model.todayLocalDate
import fr.pilmil.sillon.shared.resources.*
import fr.pilmil.sillon.ui.evidenceLabelRes
import fr.pilmil.sillon.ui.theme.SillonTheme
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

/**
 * Feuille modale autonome de planification d'une case : successions culturales (rotation 4 ans
 * et maladies du sol), indicateurs visuels de compagnonnage en direct et guide d'espacement 30×30 cm.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LivePlacementAdvisorModalSheet(
    garden: Garden,
    vegetables: List<Vegetable> = VegetableCatalog.ALL_VEGETABLES,
    today: LocalDate = remember { todayLocalDate() },
    climate: Climate = Climate.TEMPERATE,
    onPlaceVegetable: suspend (parcelId: String, row: Int, col: Int, vegetableId: String) -> Boolean,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp),
        tonalElevation = 0.dp,
    ) {
        LivePlacementAdvisorContent(
            garden = garden,
            vegetables = vegetables,
            today = today,
            climate = climate,
            onPlaceVegetable = onPlaceVegetable,
            onClose = onDismiss,
        )
    }
}

/** Contenu réutilisable (feuille modale & captures Paparazzi), strictement conforme aux règles UI Pilmil. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LivePlacementAdvisorContent(
    garden: Garden,
    vegetables: List<Vegetable> = VegetableCatalog.ALL_VEGETABLES,
    today: LocalDate = remember { todayLocalDate() },
    climate: Climate = Climate.TEMPERATE,
    initialRow: Int = 0,
    initialCol: Int = 0,
    initialCandidateId: String? = null,
    onPlaceVegetable: suspend (parcelId: String, row: Int, col: Int, vegetableId: String) -> Boolean,
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val parcels = garden.parcels
    var parcelIndex by rememberSaveable { mutableIntStateOf(0) }
    val activeParcel = parcels.getOrNull(parcelIndex.coerceIn(0, (parcels.size - 1).coerceAtLeast(0)))
    var selectedRow by rememberSaveable { mutableIntStateOf(initialRow) }
    var selectedCol by rememberSaveable { mutableIntStateOf(initialCol) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCandidateId by rememberSaveable { mutableStateOf(initialCandidateId) }
    var placedNotice by remember { mutableStateOf<String?>(null) }
    var placedError by remember { mutableStateOf(false) }
    var pendingReplaceTarget by remember { mutableStateOf<Pair<Vegetable, Vegetable>?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val largeFont = LocalDensity.current.fontScale >= 1.5f

    if (activeParcel == null) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(Res.string.placement_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(Res.string.garden_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    val safeRow = selectedRow.coerceIn(0, (activeParcel.rows - 1).coerceAtLeast(0))
    val safeCol = selectedCol.coerceIn(0, (activeParcel.cols - 1).coerceAtLeast(0))
    val catalogMap = remember(vegetables) { vegetables.associateBy { it.id } }

    val climateVegetables = remember(vegetables, climate) {
        vegetables.filter { climate in it.climates }
    }

    val successionReport = remember(activeParcel, safeRow, safeCol, today.year, garden.history, garden.diagnosticJournal, vegetables, climate) {
        SuccessionAndPlacementAdvisor.suggestSuccessors(
            parcel = activeParcel,
            row = safeRow,
            col = safeCol,
            targetYear = today.year,
            history = garden.history,
            journal = garden.diagnosticJournal,
            catalog = vegetables,
            limit = 5,
            climate = climate,
        )
    }

    val candidate = remember(selectedCandidateId, successionReport, catalogMap, climateVegetables) {
        selectedCandidateId?.let { catalogMap[it] }
            ?: successionReport.recommendations.firstOrNull()?.vegetable
            ?: climateVegetables.firstOrNull()
    }

    val currentSlotVeg = remember(activeParcel, safeRow, safeCol, catalogMap) {
        activeParcel.getSlot(safeRow, safeCol)?.vegetableId?.let { catalogMap[it] }
    }

    val feedback = remember(candidate, activeParcel, safeRow, safeCol, today.year, garden.history, garden.diagnosticJournal, catalogMap) {
        candidate?.let {
            SuccessionAndPlacementAdvisor.evaluatePlacement(
                candidate = it,
                parcel = activeParcel,
                row = safeRow,
                col = safeCol,
                targetYear = today.year,
                history = garden.history,
                journal = garden.diagnosticJournal,
                catalogMap = catalogMap,
            )
        }
    }

    val filteredCatalog = remember(searchQuery, climateVegetables) {
        if (searchQuery.isBlank()) {
            climateVegetables.take(12)
        } else {
            val q = searchQuery.trim()
            climateVegetables.filter {
                it.localizedName6().contains(q, ignoreCase = true) ||
                    it.name.contains(q, ignoreCase = true) ||
                    it.latinName.contains(q, ignoreCase = true)
            }.take(16)
        }
    }

    val saveFailedText = stringResource(Res.string.placement_save_failed)
    val placeTargetLabel = "${activeParcel.name} · ${stringResource(Res.string.garden_slot_title, safeRow + 1, safeCol + 1)}"

    fun performPlace(targetVeg: Vegetable) {
        if (isSaving) return
        isSaving = true
        selectedCandidateId = targetVeg.id
        placedNotice = null
        placedError = false
        val targetNotice = "$placeTargetLabel"
        scope.launch {
            val saved = onPlaceVegetable(activeParcel.id, safeRow, safeCol, targetVeg.id)
            isSaving = false
            if (saved) {
                placedNotice = targetNotice
                placedError = false
            } else {
                placedNotice = saveFailedText
                placedError = true
            }
        }
    }

    val replacePair = pendingReplaceTarget
    if (replacePair != null) {
        val (existingVeg, nextVeg) = replacePair
        AlertDialog(
            onDismissRequest = { pendingReplaceTarget = null },
            shape = RoundedCornerShape(4.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            title = {
                Text(
                    text = stringResource(Res.string.placement_replace_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() },
                )
            },
            text = {
                Text(
                    text = stringResource(
                        Res.string.placement_replace_body,
                        existingVeg.localizedName6(),
                        nextVeg.localizedName6(),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingReplaceTarget = null
                        performPlace(nextVeg)
                    },
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Text(stringResource(Res.string.placement_replace_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingReplaceTarget = null },
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Text(stringResource(Res.string.action_cancel))
                }
            },
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // En-tête
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.placement_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                )
                TextButton(
                    onClick = onClose,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Text(stringResource(Res.string.placement_close))
                }
            }
        }

        // Sélection parcelle si plusieurs
        if (parcels.size > 1) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionMonoLabel(stringResource(Res.string.placement_parcel_label))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        parcels.forEachIndexed { index, parcel ->
                            val selected = index == parcelIndex
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .selectable(
                                        selected = selected,
                                        role = Role.Tab,
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            parcelIndex = index
                                            selectedRow = 0
                                            selectedCol = 0
                                            placedNotice = null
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
                                    text = parcel.name,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Mini-grille tactile pour choisir la case
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val slotCoordLabel = stringResource(Res.string.garden_slot_title, safeRow + 1, safeCol + 1)
                SectionMonoLabel("${stringResource(Res.string.placement_grid_label)} · $slotCoordLabel")
                val needsHorizontalScroll = activeParcel.cols > 4 || (largeFont && activeParcel.cols >= 3)
                val minCellWidth = if (largeFont) 128.dp else 64.dp
                Column(
                    modifier = if (needsHorizontalScroll) {
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    } else {
                        Modifier.fillMaxWidth()
                    },
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    for (r in 0 until activeParcel.rows) {
                        Row(
                            modifier = if (needsHorizontalScroll) Modifier else Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            for (c in 0 until activeParcel.cols) {
                                val slot = activeParcel.getSlot(r, c)
                                val cellVeg = slot?.vegetableId?.let { catalogMap[it] }
                                val isSelected = r == safeRow && c == safeCol
                                val cellName = cellVeg?.localizedName6() ?: stringResource(Res.string.placement_cell_empty)
                                val cd = stringResource(Res.string.placement_cell_cd, cellName, r + 1, c + 1)
                                Surface(
                                    modifier = (if (needsHorizontalScroll) Modifier.widthIn(min = minCellWidth) else Modifier.weight(1f))
                                        .minimumInteractiveComponentSize()
                                        .selectable(
                                            selected = isSelected,
                                            role = Role.Button,
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedRow = r
                                                selectedCol = c
                                                placedNotice = null
                                                placedError = false
                                            },
                                        )
                                        .semantics { contentDescription = cd },
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        if (isSelected) 2.dp else 1.dp,
                                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    ),
                                    tonalElevation = 0.dp,
                                    shadowElevation = 0.dp,
                                ) {
                                    Text(
                                        text = cellName,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline) }

        // Aperçu au placement : compagnonnage en direct + rotation + espacement Canvas
        if (candidate != null && feedback != null) {
            item {
                val placedNoticeFormatted = stringResource(
                    Res.string.placement_placed_notice,
                    candidate.localizedName6(),
                    placeTargetLabel,
                )
                PlacementPreviewSection(
                    candidate = candidate,
                    feedback = feedback,
                    enabled = !isSaving,
                    onPlace = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        val existing = currentSlotVeg
                        if (existing != null && existing.id != candidate.id) {
                            pendingReplaceTarget = existing to candidate
                        } else {
                            performPlace(candidate)
                        }
                    },
                )
                val notice = placedNotice
                if (notice != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (placedError) notice else placedNoticeFormatted,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                        color = if (placedError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            item { HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline) }
        }

        // Successions recommandées (rotation 4 ans + persistance sol)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionMonoLabel(stringResource(Res.string.placement_succession_label))
                if (successionReport.excludedByRotationOrDisease > 0) {
                    Text(
                        text = stringResource(
                            Res.string.placement_succession_excluded,
                            successionReport.excludedByRotationOrDisease,
                        ),
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (successionReport.recommendations.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.placement_succession_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    successionReport.recommendations.forEachIndexed { idx, rec ->
                        val isSelected = candidate?.id == rec.vegetable.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedCandidateId = rec.vegetable.id
                                    placedNotice = null
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            VerdictIcon(rec.placementFeedback.verdict)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = rec.vegetable.localizedName6(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    rec.reasons.forEach { reason ->
                                        Text(
                                            text = stringResource(reason.labelRes()),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${rec.vegetable.squareFootDensity}/c",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (idx < successionReport.recommendations.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            }
        }

        item { HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline) }

        // Recherche dans tout le catalogue avec indicateur compagnonnage en direct
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(Res.string.placement_search_label)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = stringResource(Res.string.catalog_clear))
                        }
                    }
                } else {
                    null
                },
                singleLine = true,
                shape = RoundedCornerShape(4.dp),
            )
        }

        items(filteredCatalog, key = { it.id }) { veg ->
            val quickFeedback = remember(veg.id, activeParcel, safeRow, safeCol, today.year, garden.history, garden.diagnosticJournal) {
                SuccessionAndPlacementAdvisor.evaluatePlacement(
                    candidate = veg,
                    parcel = activeParcel,
                    row = safeRow,
                    col = safeCol,
                    targetYear = today.year,
                    history = garden.history,
                    journal = garden.diagnosticJournal,
                    catalogMap = catalogMap,
                )
            }
            val isSelected = candidate?.id == veg.id
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable(role = Role.Button) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedCandidateId = veg.id
                            placedNotice = null
                        }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    VerdictIcon(quickFeedback.verdict)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = veg.localizedName6(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${veg.family.localizedLabel6()} · ${stringResource(quickFeedback.verdict.labelRes())}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (quickFeedback.hasSoilDiseaseWarning || quickFeedback.hasRotationConflict) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = SillonTheme.colors.alert,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}

@Composable
private fun PlacementPreviewSection(
    candidate: Vegetable,
    feedback: LivePlacementFeedback,
    enabled: Boolean = true,
    onPlace: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionMonoLabel(stringResource(Res.string.placement_preview_label))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = candidate.localizedName6(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = candidate.family.localizedLabel6(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            VerdictBadge(feedback.verdict)
        }

        // Alertes rotation & persistance sol
        feedback.rotationIssues.forEach { issue ->
            val label = when (issue.severity) {
                RotationSeverity.SOIL_DISEASE ->
                    stringResource(Res.string.placement_rotation_soil_alert, issue.targetYear + issue.requiredPauseYears - (issue.yearsElapsed ?: 0))
                RotationSeverity.CONFLICT_ERROR ->
                    stringResource(Res.string.placement_rotation_conflict, issue.requiredPauseYears)
                RotationSeverity.EXHAUSTION_WARNING ->
                    stringResource(Res.string.placement_rotation_exhaustion)
                RotationSeverity.BENEFICIAL ->
                    stringResource(Res.string.placement_reason_nitrogen)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = if (issue.severity == RotationSeverity.BENEFICIAL) Icons.Filled.Eco else Icons.Filled.Warning,
                    contentDescription = null,
                    tint = if (issue.severity == RotationSeverity.BENEFICIAL) MaterialTheme.colorScheme.primary else SillonTheme.colors.alert,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (issue.severity == RotationSeverity.BENEFICIAL) MaterialTheme.colorScheme.onSurface else SillonTheme.colors.alert,
                    fontWeight = FontWeight.Medium,
                )
            }
        }

        // Interactions avec les voisins directs et diagonaux
        feedback.neighborInteractions.forEach { inter ->
            val adjText = stringResource(
                if (inter.adjacency == PlacementAdjacency.ORTHOGONAL) {
                    Res.string.placement_adj_ortho
                } else {
                    Res.string.placement_adj_diag
                },
            )
            val line = stringResource(
                if (inter.verdict == PlacementCompanionVerdict.AVOID) {
                    Res.string.placement_neighbor_avoid
                } else {
                    Res.string.placement_neighbor_good
                },
                inter.neighbor.localizedName6(),
                adjText,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                VerdictIcon(inter.verdict, decorative = true)
                val evidenceText = inter.evidence?.let { " (${stringResource(evidenceLabelRes(it))})" }.orEmpty()
                Text(
                    text = "$line$evidenceText",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (inter.verdict == PlacementCompanionVerdict.AVOID) SillonTheme.colors.alert else MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        // Guide d'espacement 30 × 30 cm dessiné en Canvas
        SpacingGuideCanvas(guide = feedback.spacingGuide)

        Button(
            onClick = onPlace,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize(),
            shape = RoundedCornerShape(4.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        ) {
            Text(
                text = stringResource(Res.string.placement_action_place),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun VerdictBadge(verdict: PlacementCompanionVerdict) {
    val bg = when (verdict) {
        PlacementCompanionVerdict.FAVORABLE -> MaterialTheme.colorScheme.primaryContainer
        PlacementCompanionVerdict.AVOID -> SillonTheme.colors.alertContainer
        PlacementCompanionVerdict.NEUTRAL -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = when (verdict) {
        PlacementCompanionVerdict.FAVORABLE -> MaterialTheme.colorScheme.onPrimaryContainer
        PlacementCompanionVerdict.AVOID -> SillonTheme.colors.onAlertContainer
        PlacementCompanionVerdict.NEUTRAL -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.5f)),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            VerdictIcon(verdict, size = 14.dp, decorative = true)
            Text(
                text = stringResource(verdict.labelRes()),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = fg,
            )
        }
    }
}

@Composable
private fun VerdictIcon(
    verdict: PlacementCompanionVerdict,
    size: androidx.compose.ui.unit.Dp = 18.dp,
    decorative: Boolean = false,
) {
    when (verdict) {
        PlacementCompanionVerdict.FAVORABLE -> Icon(
            imageVector = Icons.Filled.Eco,
            contentDescription = if (decorative) null else stringResource(Res.string.placement_verdict_good),
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(size),
        )
        PlacementCompanionVerdict.AVOID -> Icon(
            imageVector = Icons.Filled.Warning,
            contentDescription = if (decorative) null else stringResource(Res.string.placement_verdict_avoid),
            tint = SillonTheme.colors.alert,
            modifier = Modifier.size(size),
        )
        PlacementCompanionVerdict.NEUTRAL -> Icon(
            imageVector = Icons.Filled.Remove,
            contentDescription = if (decorative) null else stringResource(Res.string.placement_verdict_neutral),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(size),
        )
    }
}

@Composable
private fun SectionMonoLabel(text: String) {
    Spacer(modifier = Modifier.height(2.dp))
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            letterSpacing = 0.08.em,
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.semantics { heading() },
    )
}

private fun PlacementCompanionVerdict.labelRes() = when (this) {
    PlacementCompanionVerdict.FAVORABLE -> Res.string.placement_verdict_good
    PlacementCompanionVerdict.AVOID -> Res.string.placement_verdict_avoid
    PlacementCompanionVerdict.NEUTRAL -> Res.string.placement_verdict_neutral
}

private fun SuccessionReason.labelRes() = when (this) {
    SuccessionReason.AFTER_NITROGEN_FIXER -> Res.string.placement_reason_nitrogen
    SuccessionReason.RECOMMENDED_FAMILY -> Res.string.placement_reason_family
    SuccessionReason.GOOD_NEIGHBOR -> Res.string.placement_reason_companion
    SuccessionReason.CONTAINER_SUITABLE -> Res.string.placement_reason_container
    SuccessionReason.ROTATION_CLEAR -> Res.string.placement_reason_rotation_clear
}
