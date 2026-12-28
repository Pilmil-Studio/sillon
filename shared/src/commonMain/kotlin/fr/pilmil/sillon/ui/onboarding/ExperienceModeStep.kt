package fr.pilmil.sillon.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.pilmil.sillon.data.ExperienceMode
import fr.pilmil.sillon.shared.resources.*
import fr.pilmil.sillon.ui.labelRes
import org.jetbrains.compose.resources.stringResource

/** Les deux niveaux côte à côte, avec ce que chacun affiche. */
@Composable
internal fun ExperienceModeChoices(selected: ExperienceMode, onSelect: (ExperienceMode) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        ExperienceMode.entries.forEach { mode ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(selected = selected == mode, role = Role.RadioButton, onClick = { onSelect(mode) })
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RadioButton(selected = selected == mode, onClick = null)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(mode.labelRes()), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(
                            if (mode == ExperienceMode.ESSENTIAL) {
                                Res.string.custom_mode_essential_text
                            } else {
                                Res.string.custom_mode_complete_text
                            },
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        }
    }
}
