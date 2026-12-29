package fr.pilmil.sillon.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import fr.pilmil.sillon.data.HardinessZone
import fr.pilmil.sillon.data.HardinessZoneCatalog
import fr.pilmil.sillon.model.FrostDate
import fr.pilmil.sillon.shared.resources.*
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

/**
 * Saisie de la date moyenne de dernière gelée de printemps, hors France : zone de rusticité indicative
 * puis réglage manuel jour / mois. Une date impossible (31 avril) est refusée ; le 29 février est accepté.
 */
@Composable
fun CustomFrostDialog(
    initialMonth: Int,
    initialDay: Int,
    onConfirm: (month: Int, day: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var month by rememberSaveable { mutableStateOf(initialMonth.coerceIn(1, 12)) }
    var day by rememberSaveable { mutableStateOf(initialDay.coerceIn(1, 31)) }
    var selectedZoneCode by rememberSaveable { mutableStateOf<String?>(null) }
    val valid = FrostDate.isValid(month, day)

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(4.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        title = {
            Text(
                text = stringResource(Res.string.custom_frost_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() },
            )
        },
        text = {
            CustomFrostPanel(
                month = month,
                day = day,
                selectedZoneCode = selectedZoneCode,
                onMonthChange = { month = it },
                onDayChange = { day = it },
                onSelectZone = { zone ->
                    selectedZoneCode = zone.code
                    month = zone.medianLastFrost.month
                    day = zone.medianLastFrost.day
                },
                modifier = Modifier.verticalScroll(rememberScrollState()),
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(month, day) },
                enabled = valid,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Text(stringResource(Res.string.hardiness_save_button))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Text(stringResource(Res.string.action_cancel))
            }
        },
    )
}

/** Contenu réutilisable (dialogue & captures d'écran) : zone de rusticité + date manuelle. */
@Composable
fun CustomFrostPanel(
    month: Int,
    day: Int,
    selectedZoneCode: String?,
    onMonthChange: (Int) -> Unit,
    onDayChange: (Int) -> Unit,
    onSelectZone: (HardinessZone) -> Unit,
    modifier: Modifier = Modifier,
) {
    val monthNames = stringArrayResource(Res.array.month_names)
    val valid = FrostDate.isValid(month, day)
    val selectedZone = remember(selectedZoneCode) { selectedZoneCode?.let(HardinessZoneCatalog::byCode) }
    val estimatedZone = remember(month, day, valid) {
        if (valid) HardinessZoneCatalog.estimateZoneForFrostDate(FrostDate(month, day)) else null
    }
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(Res.string.custom_frost_help),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)

        Text(
            text = stringResource(Res.string.hardiness_section_label).uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                letterSpacing = 0.08.em,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics { heading() },
        )

        ZoneSelector(
            selectedZone = selectedZone,
            monthNames = monthNames,
            onSelect = { zone ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSelectZone(zone)
            },
        )

        Text(
            text = stringResource(Res.string.hardiness_apply_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (selectedZone != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(0.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(
                            Res.string.hardiness_zone_meta,
                            selectedZone.winterMinRange,
                            "${selectedZone.medianLastFrost.day} ${monthNames.getOrElse(selectedZone.medianLastFrost.month - 1) { "" }}",
                        ),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = selectedZone.localizedRegions(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)

        Text(
            text = stringResource(Res.string.hardiness_manual_label).uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                letterSpacing = 0.08.em,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics { heading() },
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Selector(
                label = stringResource(Res.string.day_of_month),
                options = (1..31).map { it.toString() },
                selectedIndex = day - 1,
                onSelect = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDayChange(it + 1)
                },
                useMonospace = true,
                modifier = Modifier.weight(1f),
            )
            Selector(
                label = stringResource(Res.string.custom_frost_month),
                options = monthNames,
                selectedIndex = month - 1,
                onSelect = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onMonthChange(it + 1)
                },
                useMonospace = false,
                modifier = Modifier.weight(1.3f),
            )
        }

        if (estimatedZone != null) {
            Text(
                text = stringResource(
                    Res.string.hardiness_estimated,
                    estimatedZone.code,
                    estimatedZone.winterMinRange,
                ),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
        }

        if (!valid) {
            Text(
                text = stringResource(Res.string.custom_frost_invalid),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun ZoneSelector(
    selectedZone: HardinessZone?,
    monthNames: List<String>,
    onSelect: (HardinessZone) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val label = selectedZone?.let { "${it.code} (${it.winterMinRange.replace(" °C", "\u00A0°C")})" }
        ?: stringResource(Res.string.hardiness_none)
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { open = true },
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize(),
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
        ) {
            Text(
                text = stringResource(Res.string.hardiness_picker_button, label),
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
            )
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            modifier = Modifier.heightIn(max = 320.dp),
        ) {
            HardinessZoneCatalog.ALL.forEach { zone ->
                val frostText = "${zone.medianLastFrost.day} ${monthNames.getOrElse(zone.medianLastFrost.month - 1) { "" }}"
                DropdownMenuItem(
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${zone.code} · ${zone.winterMinRange} · $frostText",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = zone.localizedRegions(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    onClick = {
                        onSelect(zone)
                        open = false
                    },
                )
            }
        }
    }
}

/** Liste déroulante compacte (≤ 4 dp, ≥ 48 dp), lisible au lecteur d'écran. */
@Composable
private fun Selector(
    label: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    useMonospace: Boolean,
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedButton(
            onClick = { open = true },
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize(),
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
        ) {
            val baseStyle = MaterialTheme.typography.labelMedium
            Text(
                text = "$label : ${options.getOrElse(selectedIndex) { "" }}",
                style = if (useMonospace) baseStyle.copy(fontFamily = FontFamily.Monospace) else baseStyle,
                textAlign = TextAlign.Center,
            )
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            modifier = Modifier.heightIn(max = 320.dp),
        ) {
            options.forEachIndexed { index, text ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = text,
                            style = if (useMonospace) {
                                MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
                            } else {
                                MaterialTheme.typography.bodyMedium
                            },
                        )
                    },
                    onClick = {
                        onSelect(index)
                        open = false
                    },
                )
            }
        }
    }
}
