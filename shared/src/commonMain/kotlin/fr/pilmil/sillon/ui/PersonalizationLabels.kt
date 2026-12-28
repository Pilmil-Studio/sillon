package fr.pilmil.sillon.ui

import fr.pilmil.sillon.data.CompanionEvidenceFilter
import fr.pilmil.sillon.data.DoctorEntryPreference
import fr.pilmil.sillon.data.ExperienceMode
import fr.pilmil.sillon.model.HarvestRating
import fr.pilmil.sillon.model.SeedlingStage
import fr.pilmil.sillon.model.SoilType
import fr.pilmil.sillon.model.WateringSystem
import fr.pilmil.sillon.shared.resources.*
import org.jetbrains.compose.resources.StringResource

fun ExperienceMode.labelRes(): StringResource = when (this) {
    ExperienceMode.ESSENTIAL -> Res.string.custom_mode_essential
    ExperienceMode.COMPLETE -> Res.string.custom_mode_complete
}

fun CompanionEvidenceFilter.labelRes(): StringResource = when (this) {
    CompanionEvidenceFilter.ALL_WITH_BADGE -> Res.string.custom_companion_all
    CompanionEvidenceFilter.SCIENTIFIC_ONLY -> Res.string.custom_companion_proven
}

fun DoctorEntryPreference.labelRes(): StringResource = when (this) {
    DoctorEntryPreference.PHOTO_FIRST -> Res.string.custom_doctor_photo
    DoctorEntryPreference.KEY_FIRST -> Res.string.custom_doctor_key
}

fun SoilType.labelRes(): StringResource = when (this) {
    SoilType.SANDY -> Res.string.custom_soil_sandy
    SoilType.LOAMY -> Res.string.custom_soil_loamy
    SoilType.CLAY -> Res.string.custom_soil_clay
}

fun WateringSystem.labelRes(): StringResource = when (this) {
    WateringSystem.MANUAL -> Res.string.custom_watering_manual
    WateringSystem.DRIP -> Res.string.custom_watering_drip
    WateringSystem.OLLA -> Res.string.custom_watering_olla
}

fun SeedlingStage.labelRes(): StringResource = when (this) {
    SeedlingStage.SOWN -> Res.string.season_stage_sown
    SeedlingStage.EMERGED -> Res.string.season_stage_emerged
    SeedlingStage.READY_TO_TRANSPLANT -> Res.string.season_stage_ready
    SeedlingStage.PLANTED_OUT -> Res.string.season_stage_planted
}

fun HarvestRating.labelRes(): StringResource = when (this) {
    HarvestRating.ABUNDANT -> Res.string.season_rating_abundant
    HarvestRating.OK -> Res.string.season_rating_ok
    HarvestRating.POOR -> Res.string.season_rating_poor
}
