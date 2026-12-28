@file:OptIn(ExperimentalLayoutApi::class)

package fr.pilmil.sillon.ui.garden

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.pilmil.sillon.data.localizedName
import fr.pilmil.sillon.model.HarvestLogEntry
import fr.pilmil.sillon.model.HarvestRating
import fr.pilmil.sillon.model.Parcel
import fr.pilmil.sillon.model.ParcelSlot
import fr.pilmil.sillon.model.SeedlingStage
import fr.pilmil.sillon.model.SeedlingTray
import fr.pilmil.sillon.model.Vegetable
import fr.pilmil.sillon.model.nowEpochMillis
import fr.pilmil.sillon.shared.resources.*
import fr.pilmil.sillon.ui.components.FlatSection
import fr.pilmil.sillon.ui.components.SelectPill
import fr.pilmil.sillon.ui.labelRes
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private const val MAX_ROWS = 8

@Composable
internal fun SeedlingTraysSection(
    trays: List<SeedlingTray>,
    vegetables: List<Vegetable>,
    today: LocalDate,
    onAdd: (SeedlingTray) -> Unit,
    onAdvance: (String, SeedlingStage) -> Unit,
) {
    var adding by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val active = trays.filter { it.stage != SeedlingStage.PLANTED_OUT }

    FlatSection(stringResource(Res.string.season_trays_title, active.size)) {
        if (active.isEmpty()) {
            Text(
                stringResource(Res.string.season_trays_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        active.takeLast(MAX_ROWS).forEach { tray ->
            val name = vegetables.find { it.id == tray.vegetableId }?.localizedName() ?: tray.vegetableId
            val next = SeedlingStage.entries.getOrNull(tray.stage.ordinal + 1)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "$name · ${stringResource(tray.stage.labelRes())}",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (next != null) {
                    TextButton(onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAdvance(tray.id, next)
                    }) { Text(stringResource(next.labelRes())) }
                }
            }
        }
        TextButton(onClick = { adding = true }) { Text(stringResource(Res.string.season_add)) }
    }

    if (adding) {
        var chosen by remember { mutableStateOf<Vegetable?>(null) }
        AlertDialog(
            onDismissRequest = { adding = false },
            title = { Text(stringResource(Res.string.season_tray_dialog_title)) },
            text = {
                LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    items(vegetables, key = { it.id }) { vegetable ->
                        ChoiceRow(vegetable.localizedName(), chosen?.id == vegetable.id) { chosen = vegetable }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = chosen != null,
                    onClick = {
                        chosen?.let {
                            onAdd(
                                SeedlingTray(
                                    id = "tray_${nowEpochMillis()}",
                                    vegetableId = it.id,
                                    sownDateEpochDay = today.toEpochDays().toLong(),
                                ),
                            )
                        }
                        adding = false
                    },
                ) { Text(stringResource(Res.string.season_add)) }
            },
            dismissButton = { TextButton(onClick = { adding = false }) { Text(stringResource(Res.string.action_cancel)) } },
        )
    }
}

@Composable
internal fun HarvestSection(
    entries: List<HarvestLogEntry>,
    parcel: Parcel,
    vegetables: List<Vegetable>,
    today: LocalDate,
    onLog: (HarvestLogEntry) -> Unit,
) {
    var logging by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val thisYear = entries.filter { it.year == today.year }
    val planted = parcel.slots.filter { it.vegetableId != null }.sortedWith(compareBy<ParcelSlot> { it.row }.thenBy { it.col })

    FlatSection(stringResource(Res.string.season_harvest_title, thisYear.size)) {
        if (thisYear.isEmpty()) {
            Text(
                stringResource(Res.string.season_harvest_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            val counts = thisYear.groupingBy { it.rating }.eachCount()
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HarvestRating.entries.forEach { rating ->
                    Text(
                        "${stringResource(rating.labelRes())} : ${counts[rating] ?: 0}",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
            thisYear.takeLast(MAX_ROWS).reversed().forEach { entry ->
                val name = vegetables.find { it.id == entry.vegetableId }?.localizedName() ?: entry.vegetableId
                val quantity = entry.quantityNote?.let { " · $it" }.orEmpty()
                Text(
                    "$name · ${stringResource(entry.rating.labelRes())}$quantity",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        if (planted.isNotEmpty()) {
            TextButton(onClick = { logging = true }) { Text(stringResource(Res.string.season_log)) }
        }
    }

    if (logging) {
        var slot by remember { mutableStateOf(planted.firstOrNull()) }
        var rating by remember { mutableStateOf(HarvestRating.OK) }
        var quantity by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { logging = false },
            title = { Text(stringResource(Res.string.season_harvest_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyColumn(Modifier.heightIn(max = 200.dp)) {
                        items(planted, key = { "${it.row}_${it.col}" }) { candidate ->
                            val name = vegetables.find { it.id == candidate.vegetableId }?.localizedName().orEmpty()
                            val place = stringResource(Res.string.garden_slot_title, candidate.row + 1, candidate.col + 1)
                            ChoiceRow("$name · $place", slot == candidate) { slot = candidate }
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HarvestRating.entries.forEach { option ->
                            SelectPill(stringResource(option.labelRes()), rating == option) { rating = option }
                        }
                    }
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it.take(80) },
                        label = { Text(stringResource(Res.string.season_quantity)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = slot != null,
                    onClick = {
                        val target = slot
                        val vegetableId = target?.vegetableId
                        if (target != null && vegetableId != null) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onLog(
                                HarvestLogEntry(
                                    id = "harvest_${nowEpochMillis()}",
                                    parcelId = parcel.id,
                                    row = target.row,
                                    col = target.col,
                                    vegetableId = vegetableId,
                                    year = today.year,
                                    dateEpochDay = today.toEpochDays().toLong(),
                                    rating = rating,
                                    quantityNote = quantity.trim().takeIf { it.isNotEmpty() },
                                ),
                            )
                        }
                        logging = false
                    },
                ) { Text(stringResource(Res.string.season_log)) }
            },
            dismissButton = { TextButton(onClick = { logging = false }) { Text(stringResource(Res.string.action_cancel)) } },
        )
    }
}

@Composable
private fun ChoiceRow(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Text(
        text = label,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { selected = isSelected }
            .padding(vertical = 12.dp),
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
    )
}
