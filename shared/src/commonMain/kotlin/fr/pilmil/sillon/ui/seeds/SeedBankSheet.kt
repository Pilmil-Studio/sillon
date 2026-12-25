@file:OptIn(ExperimentalResourceApi::class, ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package fr.pilmil.sillon.ui.seeds

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.pilmil.sillon.data.SeedSavingCatalog
import fr.pilmil.sillon.data.VegetableCatalog
import fr.pilmil.sillon.engine.SeedAutonomyEngine
import fr.pilmil.sillon.engine.SeedViabilityStatus
import fr.pilmil.sillon.model.Garden
import fr.pilmil.sillon.model.SeedLot
import fr.pilmil.sillon.model.SeedLotOrigin
import fr.pilmil.sillon.model.Vegetable
import fr.pilmil.sillon.model.todayLocalDate
import fr.pilmil.sillon.shared.resources.*
import fr.pilmil.sillon.ui.components.SillonBadge
import fr.pilmil.sillon.ui.components.SillonButton
import fr.pilmil.sillon.ui.components.SillonCard
import fr.pilmil.sillon.ui.components.SillonStepper
import fr.pilmil.sillon.ui.components.VegetableIcon
import fr.pilmil.sillon.ui.theme.SillonTheme
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Grainothèque personnelle : suivi des semences récoltées ou conservées, alertes de pouvoir germinatif
 * et indicateur d'autonomie semencière du potager.
 */
@Composable
fun SeedBankModalSheet(
    garden: Garden,
    vegetables: List<Vegetable>,
    onAddSeedLot: (SeedLot) -> Unit,
    onRemoveSeedLot: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val currentYear = remember { todayLocalDate().year }
    val autonomy = remember(garden, currentYear) { SeedAutonomyEngine.analyze(garden, currentYear) }
    val assessments = remember(garden.seedLots, currentYear) {
        garden.seedLots.map { SeedAutonomyEngine.evaluateViability(it, currentYear) }
    }
    var addingVegetable by remember { mutableStateOf<Vegetable?>(null) }
    var pickingVegetable by remember { mutableStateOf(false) }

    if (pickingVegetable) {
        var search by remember { mutableStateOf("") }
        val filtered = remember(vegetables, search) {
            vegetables.filter { search.isBlank() || it.name.contains(search, ignoreCase = true) }
        }
        AlertDialog(
            onDismissRequest = { pickingVegetable = false },
            title = { Text(stringResource(Res.string.seedbank_pick_vegetable)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text(stringResource(Res.string.catalog_search_hint)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    LazyColumn(
                        modifier = Modifier.height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(filtered, key = { it.id }) { veg ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        pickingVegetable = false
                                        addingVegetable = veg
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    VegetableIcon(veg, modifier = Modifier.size(24.dp))
                                    Text(veg.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { pickingVegetable = false }) {
                    Text(stringResource(Res.string.action_cancel))
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
        )
    }

    addingVegetable?.let { veg ->
        HarvestSeedDialog(
            vegetable = veg,
            parcelId = null,
            currentYear = currentYear,
            onSave = { lot ->
                onAddSeedLot(lot)
                addingVegetable = null
            },
            onDismiss = { addingVegetable = null },
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 44.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(Res.string.seedbank_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = stringResource(Res.string.seedbank_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                SillonCard(
                    backgroundColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(Res.string.seedbank_autonomy_score, autonomy.autonomyPercent),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = pluralStringResource(
                                Res.plurals.seedbank_autonomy_summary,
                                autonomy.plantedVegetableIds.size,
                                autonomy.coveredBySavedSeeds.size,
                                autonomy.plantedVegetableIds.size,
                                autonomy.seedBearingSlots,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            if (autonomy.easyToSavePlanted.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(Res.string.seedbank_easy_planted_title),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            autonomy.easyToSavePlanted.forEach { id ->
                                val veg = VegetableCatalog.getById(id) ?: return@forEach
                                Surface(
                                    modifier = Modifier.clickable { addingVegetable = veg },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                        Text(veg.name, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                SillonButton(
                    text = stringResource(Res.string.seedbank_add_button),
                    icon = Icons.Filled.Add,
                    onClick = { pickingVegetable = true },
                )
            }

            if (assessments.isEmpty()) {
                item {
                    SillonCard(
                        backgroundColor = MaterialTheme.colorScheme.background,
                        borderColor = MaterialTheme.colorScheme.outline,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(Res.string.seedbank_empty_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = stringResource(Res.string.seedbank_empty_text),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(assessments, key = { it.lot.id }) { item ->
                    val veg = VegetableCatalog.getById(item.lot.vegetableId)
                    val (badgeText, badgeContainer, badgeTextColor) = when (item.status) {
                        SeedViabilityStatus.FRESH -> Triple(
                            stringResource(Res.string.seedbank_status_fresh),
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        SeedViabilityStatus.USE_SOON -> Triple(
                            stringResource(Res.string.seedbank_status_soon),
                            MaterialTheme.colorScheme.secondaryContainer,
                            MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        SeedViabilityStatus.TEST_GERMINATION -> Triple(
                            stringResource(Res.string.seedbank_status_test),
                            SillonTheme.colors.alert.copy(alpha = 0.16f),
                            SillonTheme.colors.alert,
                        )
                        SeedViabilityStatus.EXPIRED -> Triple(
                            stringResource(Res.string.seedbank_status_expired),
                            SillonTheme.colors.alert.copy(alpha = 0.16f),
                            SillonTheme.colors.alert,
                        )
                    }
                    SillonCard(
                        backgroundColor = MaterialTheme.colorScheme.background,
                        borderColor = MaterialTheme.colorScheme.outline,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (veg != null) {
                                    VegetableIcon(veg, modifier = Modifier.size(28.dp))
                                } else {
                                    Icon(Icons.Filled.Grass, contentDescription = null, modifier = Modifier.size(28.dp))
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    val title = buildString {
                                        append(veg?.name ?: item.lot.vegetableId)
                                        if (item.lot.varietyName.isNotBlank()) {
                                            append(" · ")
                                            append(item.lot.varietyName)
                                        }
                                    }
                                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = buildString {
                                            append(stringResource(Res.string.seedbank_lot_year, item.lot.harvestYear))
                                            if (item.lot.quantityNote.isNotBlank()) {
                                                append(" · ")
                                                append(item.lot.quantityNote)
                                            }
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    SillonBadge(text = badgeText, containerColor = badgeContainer, textColor = badgeTextColor)
                                }
                            }
                            IconButton(onClick = { onRemoveSeedLot(item.lot.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = stringResource(Res.string.seedbank_delete_lot),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HarvestSeedDialog(
    vegetable: Vegetable,
    parcelId: String?,
    currentYear: Int,
    onSave: (SeedLot) -> Unit,
    onDismiss: () -> Unit,
) {
    val profile = remember(vegetable.id) { SeedSavingCatalog.forVegetable(vegetable) }
    var variety by remember { mutableStateOf(vegetable.heirloomVarieties.firstOrNull().orEmpty()) }
    var year by remember { mutableIntStateOf(currentYear) }
    var quantity by remember { mutableStateOf("") }
    var origin by remember { mutableStateOf(SeedLotOrigin.HARVESTED) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.seedbank_harvest_dialog_title, vegetable.name)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "${profile.pollination.frenchLabel} · ${profile.difficulty.frenchLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = profile.extractionMethod,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (vegetable.heirloomVarieties.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        vegetable.heirloomVarieties.forEach { v ->
                            Surface(
                                modifier = Modifier.clickable { variety = v },
                                shape = RoundedCornerShape(8.dp),
                                color = if (variety == v) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (variety == v) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                ),
                            ) {
                                Text(
                                    text = v,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = variety,
                    onValueChange = { variety = it },
                    label = { Text(stringResource(Res.string.seedbank_variety_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                SillonStepper(
                    value = year,
                    onValueChange = { year = it },
                    min = 2000,
                    max = currentYear + 1,
                    label = stringResource(Res.string.seedbank_year_label),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text(stringResource(Res.string.seedbank_quantity_label)) },
                    placeholder = { Text(stringResource(Res.string.seedbank_quantity_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SeedLotOrigin.entries.forEach { candidate ->
                        val selected = origin == candidate
                        Surface(
                            modifier = Modifier.clickable { origin = candidate },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                            Text(
                                text = candidate.frenchLabel,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        SeedLot(
                            id = "",
                            vegetableId = vegetable.id,
                            varietyName = variety.trim(),
                            harvestYear = year,
                            quantityNote = quantity.trim(),
                            origin = origin,
                            parcelId = parcelId,
                        ),
                    )
                },
            ) {
                Text(stringResource(Res.string.seedbank_save_button), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.action_cancel))
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
    )
}
