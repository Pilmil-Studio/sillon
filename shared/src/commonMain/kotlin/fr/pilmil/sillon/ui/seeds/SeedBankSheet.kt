@file:OptIn(ExperimentalResourceApi::class, ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package fr.pilmil.sillon.ui.seeds

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Remove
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import fr.pilmil.sillon.data.GardenCodec
import fr.pilmil.sillon.data.SeedSavingCatalog
import fr.pilmil.sillon.data.VegetableCatalog
import fr.pilmil.sillon.data.localizedExtractionMethod
import fr.pilmil.sillon.data.localizedHarvestStage
import fr.pilmil.sillon.data.localizedName
import fr.pilmil.sillon.engine.SeedAutonomyEngine
import fr.pilmil.sillon.engine.SeedViabilityStatus
import fr.pilmil.sillon.model.Garden
import fr.pilmil.sillon.model.PollinationType
import fr.pilmil.sillon.model.SeedDifficulty
import fr.pilmil.sillon.model.SeedLot
import fr.pilmil.sillon.model.SeedLotOrigin
import fr.pilmil.sillon.model.Vegetable
import fr.pilmil.sillon.model.todayLocalDate
import fr.pilmil.sillon.shared.resources.*
import fr.pilmil.sillon.ui.components.VegetableIcon
import fr.pilmil.sillon.ui.theme.SillonTheme
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun PollinationType.localizedLabel(): String = when (this) {
    PollinationType.AUTOGAME -> stringResource(Res.string.pollination_autogame)
    PollinationType.ALLOGAME -> stringResource(Res.string.pollination_allogame)
    PollinationType.VEGETATIVE -> stringResource(Res.string.pollination_vegetative)
}

@Composable
fun SeedDifficulty.localizedLabel(): String = when (this) {
    SeedDifficulty.FACILE -> stringResource(Res.string.seed_difficulty_easy)
    SeedDifficulty.INTERMEDIAIRE -> stringResource(Res.string.seed_difficulty_medium)
    SeedDifficulty.EXIGEANT -> stringResource(Res.string.seed_difficulty_hard)
}

@Composable
fun SeedLotOrigin.localizedLabel(): String = when (this) {
    SeedLotOrigin.HARVESTED -> stringResource(Res.string.seed_origin_harvested)
    SeedLotOrigin.BOUGHT -> stringResource(Res.string.seed_origin_bought)
    SeedLotOrigin.EXCHANGED -> stringResource(Res.string.seed_origin_exchanged)
}

/**
 * Jauge tactile d'autonomie semencière dessinée en [Canvas] avec repère gradué et libellé vocalisé.
 */
@Composable
fun AutonomyGaugeCanvas(
    percent: Int,
    modifier: Modifier = Modifier,
) {
    val clamped = percent.coerceIn(0, 100)
    val gaugeLabel = stringResource(Res.string.seedbank_autonomy_score, clamped)
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val fillColor = MaterialTheme.colorScheme.primary
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
            .semantics { contentDescription = gaugeLabel },
    ) {
        val barHeight = 8.dp.toPx()
        val y = (size.height - barHeight) / 2f
        val corner = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        drawRoundRect(
            color = trackColor,
            topLeft = Offset(0f, y),
            size = Size(size.width, barHeight),
            cornerRadius = corner,
        )
        val fillWidth = (size.width * (clamped / 100f)).coerceAtLeast(if (clamped > 0) 4.dp.toPx() else 0f)
        if (fillWidth > 0f) {
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(0f, y),
                size = Size(fillWidth, barHeight),
                cornerRadius = corner,
            )
        }
        for (step in 1..3) {
            val tickX = size.width * (step * 0.25f)
            drawLine(
                color = tickColor,
                start = Offset(tickX, 0f),
                end = Offset(tickX, size.height),
                strokeWidth = 1.dp.toPx(),
            )
        }
    }
}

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
    val haptics = LocalHapticFeedback.current
    val currentYear = remember { todayLocalDate().year }
    val autonomy = remember(garden, currentYear) { SeedAutonomyEngine.analyze(garden, currentYear) }
    val assessments = remember(garden.seedLots, currentYear) {
        garden.seedLots.map { SeedAutonomyEngine.evaluateViability(it, currentYear) }
    }
    var addingVegetable by remember { mutableStateOf<Vegetable?>(null) }
    var pickingVegetable by remember { mutableStateOf(false) }
    var deletingLot by remember { mutableStateOf<SeedLot?>(null) }

    deletingLot?.let { lot ->
        val vegName = VegetableCatalog.getById(lot.vegetableId)?.localizedName() ?: lot.vegetableId
        AlertDialog(
            onDismissRequest = { deletingLot = null },
            title = { Text(stringResource(Res.string.seedbank_delete_confirm_title)) },
            text = { Text(stringResource(Res.string.seedbank_delete_confirm_text, vegName)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onRemoveSeedLot(lot.id)
                        deletingLot = null
                    },
                ) {
                    Text(stringResource(Res.string.seedbank_delete_confirm_action), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingLot = null }) {
                    Text(stringResource(Res.string.action_cancel))
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(4.dp),
        )
    }

    if (pickingVegetable) {
        var search by remember { mutableStateOf("") }
        val filtered = remember(vegetables, search) {
            vegetables.filter {
                search.isBlank() ||
                    it.name.contains(search, ignoreCase = true) ||
                    it.localizedName().contains(search, ignoreCase = true)
            }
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
                        shape = RoundedCornerShape(4.dp),
                    )
                    LazyColumn(
                        modifier = Modifier.height(260.dp),
                    ) {
                        items(filtered, key = { it.id }) { veg ->
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            pickingVegetable = false
                                            addingVegetable = veg
                                        }
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    VegetableIcon(veg, modifier = Modifier.size(24.dp))
                                    Text(veg.localizedName(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                }
                                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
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
            shape = RoundedCornerShape(4.dp),
        )
    }

    addingVegetable?.let { veg ->
        HarvestSeedDialog(
            vegetable = veg,
            parcelId = null,
            currentYear = currentYear,
            onSave = { lot ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onAddSeedLot(lot)
                addingVegetable = null
            },
            onDismiss = { addingVegetable = null },
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(0.dp),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 44.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    text = stringResource(Res.string.seedbank_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() },
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .padding(vertical = 10.dp, horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.seedbank_autonomy_score, autonomy.autonomyPercent),
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    AutonomyGaugeCanvas(percent = autonomy.autonomyPercent)
                    Text(
                        text = pluralStringResource(
                            Res.plurals.seedbank_autonomy_summary,
                            autonomy.plantedVegetableIds.size,
                            autonomy.coveredBySavedSeeds.size,
                            autonomy.plantedVegetableIds.size,
                            autonomy.seedBearingSlots,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
            }

            if (autonomy.easyToSavePlanted.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(Res.string.seedbank_easy_planted_title).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.08.em,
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
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { addingVegetable = veg },
                                    shape = RoundedCornerShape(4.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                        Text(veg.localizedName(), style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { pickingVegetable = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize(),
                    shape = RoundedCornerShape(4.dp),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
                    Text(stringResource(Res.string.seedbank_add_button))
                }
            }

            if (assessments.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.seedbank_empty_text),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                items(assessments, key = { it.lot.id }) { item ->
                    val veg = VegetableCatalog.getById(item.lot.vegetableId)
                    val isVegetative = item.profile?.pollination == PollinationType.VEGETATIVE
                    val (badgeText, badgeContainer, badgeTextColor) = if (isVegetative) {
                        when (item.status) {
                            SeedViabilityStatus.FRESH -> Triple(
                                stringResource(Res.string.seedbank_status_vegetative_ready),
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            SeedViabilityStatus.USE_SOON -> Triple(
                                stringResource(Res.string.seedbank_status_vegetative_soon),
                                MaterialTheme.colorScheme.secondaryContainer,
                                MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            SeedViabilityStatus.TEST_GERMINATION, SeedViabilityStatus.EXPIRED -> Triple(
                                stringResource(Res.string.seedbank_status_vegetative_check),
                                SillonTheme.colors.alert.copy(alpha = 0.16f),
                                SillonTheme.colors.alert,
                            )
                        }
                    } else {
                        when (item.status) {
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
                    }
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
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
                                        append(veg?.localizedName() ?: item.lot.vegetableId)
                                        if (item.lot.varietyName.isNotBlank()) {
                                            append(" · ")
                                            append(item.lot.varietyName)
                                        }
                                    }
                                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = buildString {
                                            append(stringResource(Res.string.seedbank_lot_year, item.lot.harvestYear))
                                            append(" · ")
                                            append(item.lot.origin.localizedLabel())
                                            if (item.lot.quantityNote.isNotBlank()) {
                                                append(" · ")
                                                append(item.lot.quantityNote)
                                            }
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = FontFamily.Monospace,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = badgeContainer,
                                        border = BorderStroke(1.dp, badgeTextColor.copy(alpha = 0.35f)),
                                    ) {
                                        Text(
                                            text = badgeText,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = FontFamily.Monospace,
                                            color = badgeTextColor,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = { deletingLot = item.lot },
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = stringResource(Res.string.seedbank_delete_lot),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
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
    val haptics = LocalHapticFeedback.current
    val profile = remember(vegetable.id) { SeedSavingCatalog.forVegetable(vegetable) }
    var variety by remember { mutableStateOf(vegetable.heirloomVarieties.firstOrNull().orEmpty()) }
    var year by remember { mutableIntStateOf(currentYear) }
    var quantity by remember { mutableStateOf("") }
    var origin by remember { mutableStateOf(SeedLotOrigin.HARVESTED) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.seedbank_harvest_dialog_title, vegetable.localizedName())) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "${profile.pollination.localizedLabel()} · ${profile.difficulty.localizedLabel()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = profile.localizedHarvestStage(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = profile.localizedExtractionMethod(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (vegetable.heirloomVarieties.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        vegetable.heirloomVarieties.forEach { v ->
                            val selected = variety == v
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .selectable(
                                        selected = selected,
                                        role = Role.RadioButton,
                                        onClick = { variety = v },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    ),
                                ) {
                                    Text(
                                        text = v,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = variety,
                    onValueChange = { variety = it.take(GardenCodec.MAX_SEED_VARIETY_CHARS) },
                    label = { Text(stringResource(Res.string.seedbank_variety_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(4.dp),
                )
                val yearLabel = stringResource(Res.string.seedbank_year_label)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = yearLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.08.em,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            IconButton(
                                onClick = { if (year > 2000) year -= 1 },
                                enabled = year > 2000,
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "$yearLabel - 1")
                            }
                            Text(
                                text = year.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            IconButton(
                                onClick = { if (year < currentYear + 1) year += 1 },
                                enabled = year < currentYear + 1,
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "$yearLabel + 1")
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it.take(GardenCodec.MAX_SEED_QTY_CHARS) },
                    label = { Text(stringResource(Res.string.seedbank_quantity_label)) },
                    placeholder = { Text(stringResource(Res.string.seedbank_quantity_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(4.dp),
                )
                FlowRow(
                    modifier = Modifier.selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SeedLotOrigin.entries.forEach { candidate ->
                        val selected = origin == candidate
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .selectable(
                                    selected = selected,
                                    role = Role.RadioButton,
                                    onClick = { origin = candidate },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    text = candidate.localizedLabel(),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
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
        shape = RoundedCornerShape(4.dp),
    )
}
