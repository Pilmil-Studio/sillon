@file:OptIn(ExperimentalLayoutApi::class)

package fr.pilmil.sillon.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import fr.pilmil.sillon.data.CompanionEvidenceFilter
import fr.pilmil.sillon.data.DoctorEntryPreference
import fr.pilmil.sillon.data.ExperienceMode
import fr.pilmil.sillon.model.SoilType
import fr.pilmil.sillon.model.WateringSystem
import fr.pilmil.sillon.shared.resources.*
import fr.pilmil.sillon.ui.components.FlatSection
import fr.pilmil.sillon.ui.components.SectionLabel
import fr.pilmil.sillon.ui.components.SelectPill
import fr.pilmil.sillon.ui.components.ToggleRow
import fr.pilmil.sillon.ui.labelRes
import org.jetbrains.compose.resources.stringResource

@Composable
private fun <T> Choices(label: String, options: List<T>, selected: T, text: @Composable (T) -> String, onSelect: (T) -> Unit) {
    SectionLabel(label)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option -> SelectPill(text(option), option == selected) { onSelect(option) } }
    }
}

@Composable
fun PersonalizationSection(
    experienceMode: ExperienceMode,
    onExperienceModeChange: (ExperienceMode) -> Unit,
    enableSeedlingTrays: Boolean,
    onEnableSeedlingTraysChange: (Boolean) -> Unit,
    enableHarvestLog: Boolean,
    onEnableHarvestLogChange: (Boolean) -> Unit,
    enableStaggeredSowing: Boolean,
    onEnableStaggeredSowingChange: (Boolean) -> Unit,
    companionEvidenceFilter: CompanionEvidenceFilter,
    onCompanionEvidenceFilterChange: (CompanionEvidenceFilter) -> Unit,
    doctorEntryPreference: DoctorEntryPreference,
    onDoctorEntryPreferenceChange: (DoctorEntryPreference) -> Unit,
) {
    FlatSection(stringResource(Res.string.custom_section_modules)) {
        Choices(
            stringResource(Res.string.custom_mode),
            ExperienceMode.entries,
            experienceMode,
            { stringResource(it.labelRes()) },
            onExperienceModeChange,
        )
        ToggleRow(stringResource(Res.string.custom_module_trays), enableSeedlingTrays, onEnableSeedlingTraysChange)
        ToggleRow(stringResource(Res.string.custom_module_harvest), enableHarvestLog, onEnableHarvestLogChange)
        ToggleRow(stringResource(Res.string.custom_module_staggered), enableStaggeredSowing, onEnableStaggeredSowingChange)
        Choices(
            stringResource(Res.string.custom_companion),
            CompanionEvidenceFilter.entries,
            companionEvidenceFilter,
            { stringResource(it.labelRes()) },
            onCompanionEvidenceFilterChange,
        )
        Choices(
            stringResource(Res.string.custom_doctor_entry),
            DoctorEntryPreference.entries,
            doctorEntryPreference,
            { stringResource(it.labelRes()) },
            onDoctorEntryPreferenceChange,
        )
    }
}

@Composable
fun TerrainSection(
    soilType: SoilType?,
    wateringSystem: WateringSystem,
    hasShelterWeeksGain: Int,
    rotationYears: Int?,
    onChange: (SoilType?, WateringSystem, Int, Int?) -> Unit,
) {
    FlatSection(stringResource(Res.string.custom_section_terrain)) {
        Choices(
            stringResource(Res.string.custom_soil),
            listOf<SoilType?>(null) + SoilType.entries,
            soilType,
            { stringResource(it?.labelRes() ?: Res.string.custom_unset) },
        ) { onChange(it, wateringSystem, hasShelterWeeksGain, rotationYears) }
        Choices(
            stringResource(Res.string.custom_watering),
            WateringSystem.entries,
            wateringSystem,
            { stringResource(it.labelRes()) },
        ) { onChange(soilType, it, hasShelterWeeksGain, rotationYears) }
        Choices(
            stringResource(Res.string.custom_shelter),
            listOf(0, 2, 3, 4),
            hasShelterWeeksGain,
            { if (it == 0) stringResource(Res.string.custom_shelter_none) else stringResource(Res.string.custom_shelter_weeks, it) },
        ) { onChange(soilType, wateringSystem, it, rotationYears) }
        Choices(
            stringResource(Res.string.custom_rotation),
            listOf<Int?>(null, 3, 4, 5),
            rotationYears,
            { if (it == null) stringResource(Res.string.custom_rotation_by_family) else stringResource(Res.string.custom_rotation_years, it) },
        ) { onChange(soilType, wateringSystem, hasShelterWeeksGain, it) }
    }
}
