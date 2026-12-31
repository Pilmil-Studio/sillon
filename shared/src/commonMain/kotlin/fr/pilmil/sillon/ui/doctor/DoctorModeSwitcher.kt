package fr.pilmil.sillon.ui.doctor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.pilmil.sillon.shared.resources.*
import org.jetbrains.compose.resources.stringResource

enum class DoctorMode {
    DISEASE,
    SEEDLING,
}

/**
 * Bascule intégrée à la zone photo de l'écran Diagnostic pour passer entre
 * « Maladie / ravageur » et la clé visuelle « Semis / adventice » (Extension B),
 * sans modifier DoctorScreen.kt ni PhotoDiagnosisCard.kt.
 */
@Composable
fun DoctorModeSwitcher(
    diseaseContent: @Composable () -> Unit,
    seedlingContent: @Composable () -> Unit = { SeedlingGuidePanel() },
    modifier: Modifier = Modifier,
) {
    var modeName by rememberSaveable { mutableStateOf(DoctorMode.DISEASE.name) }
    val mode = DoctorMode.entries.firstOrNull { it.name == modeName } ?: DoctorMode.DISEASE
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                DoctorMode.DISEASE to stringResource(Res.string.doctor_mode_disease),
                DoctorMode.SEEDLING to stringResource(Res.string.doctor_mode_seedling),
            ).forEach { (itemMode, label) ->
                val selected = mode == itemMode
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                modeName = itemMode.name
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
                        text = label,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        if (mode == DoctorMode.DISEASE) {
            diseaseContent()
        } else {
            seedlingContent()
        }
    }
}
