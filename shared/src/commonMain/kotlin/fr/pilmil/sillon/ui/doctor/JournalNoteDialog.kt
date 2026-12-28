package fr.pilmil.sillon.ui.doctor

import fr.pilmil.sillon.data.localizedName
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.pilmil.sillon.engine.DiagnosticContext
import fr.pilmil.sillon.engine.DiagnosticJournal
import fr.pilmil.sillon.engine.DiagnosticJournalLocation
import fr.pilmil.sillon.model.Disease
import fr.pilmil.sillon.model.JournalDraft
import fr.pilmil.sillon.model.nowEpochMillis
import fr.pilmil.sillon.shared.resources.*
import fr.pilmil.sillon.ui.garden.formatSpatialLandmark
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * « Noter dans le journal de ce carré » en deux temps : on note la cause, la date, la plante et une action
 * facultative ; puis, une fois l'entrée enregistrée, on propose « Revérifier dans N jours ? » avec une durée
 * par défaut adaptée au problème. Le repère parcelle · case reste affiché aux deux étapes pour confirmer
 * l'emplacement avant et après enregistrement. La photo d'un diagnostic n'est jamais enregistrée : seul du texte
 * est gardé. Aucun des deux temps n'est obligatoire : on peut annuler, ou ne pas programmer de rappel.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JournalNoteDialog(
    context: DiagnosticContext,
    disease: Disease?,
    onNote: (JournalDraft) -> Unit,
    onFollowUp: (entryId: String, days: Int?) -> Unit,
    onDone: (entryId: String) -> Unit,
    onCancel: () -> Unit,
) {
    var savedId by remember { mutableStateOf<String?>(null) }
    var action by remember { mutableStateOf("") }
    var days by remember { mutableStateOf(DiagnosticJournal.defaultFollowUpDays(disease)) }
    val noted = savedId
    val locationLabel = formatSpatialLandmark(
        parcelName = context.parcelName,
        slotTitle = stringResource(Res.string.garden_slot_title, context.row + 1, context.col + 1),
    )

    if (noted == null) {
        AlertDialog(
            shape = RoundedCornerShape(4.dp),
            tonalElevation = 0.dp,
            onDismissRequest = onCancel,
            title = {
                Text(
                    text = stringResource(Res.string.journal_sheet_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SpatialLandmarkChip(location = locationLabel, plantName = context.vegetable.localizedName())
                    Text(
                        text = stringResource(
                            Res.string.journal_sheet_cause,
                            disease?.localizedName() ?: stringResource(Res.string.journal_cause_uncertain),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = stringResource(Res.string.journal_sheet_today),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedTextField(
                        value = action,
                        onValueChange = { action = it.take(DiagnosticJournal.MAX_ACTION_CHARS) },
                        label = { Text(stringResource(Res.string.journal_action_label)) },
                        placeholder = { Text(stringResource(Res.string.journal_action_hint)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = "diag_${nowEpochMillis()}"
                        onNote(JournalDraft(id, context.parcelId, context.row, context.col, disease?.id, action))
                        savedId = id
                    },
                ) { Text(stringResource(Res.string.journal_save)) }
            },
            dismissButton = {
                TextButton(onClick = onCancel) { Text(stringResource(Res.string.action_cancel)) }
            },
            containerColor = MaterialTheme.colorScheme.surface,
        )
    } else {
        AlertDialog(
            shape = RoundedCornerShape(4.dp),
            tonalElevation = 0.dp,
            onDismissRequest = { onDone(noted) },
            title = {
                Text(
                    text = stringResource(Res.string.journal_saved_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SpatialLandmarkChip(location = locationLabel, plantName = context.vegetable.localizedName())
                    Text(
                        text = pluralStringResource(Res.plurals.followup_question, days, days),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    FlowRow(
                        modifier = Modifier.selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        DiagnosticJournal.FOLLOW_UP_CHOICES.forEach { choice ->
                            val selectedChoice = choice == days
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .selectable(
                                        selected = selectedChoice,
                                        role = Role.RadioButton,
                                        onClick = { days = choice },
                                    ),
                                shape = RoundedCornerShape(4.dp),
                                color = if (selectedChoice) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                                border = BorderStroke(
                                    1.dp,
                                    if (selectedChoice) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                ),
                            ) {
                                Text(
                                    text = pluralStringResource(Res.plurals.followup_days_chip, choice, choice),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selectedChoice) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (selectedChoice) FontWeight.Bold else FontWeight.Normal,
                                )
                            }
                        }
                    }
                    Text(
                        text = stringResource(Res.string.followup_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onFollowUp(noted, days)
                        onDone(noted)
                    },
                ) { Text(stringResource(Res.string.followup_set)) }
            },
            dismissButton = {
                TextButton(onClick = { onDone(noted) }) { Text(stringResource(Res.string.followup_none)) }
            },
            containerColor = MaterialTheme.colorScheme.surface,
        )
    }
}

@Composable
private fun SpatialLandmarkChip(location: String, plantName: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Place,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = location,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = stringResource(Res.string.journal_sheet_plant, plantName),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}
