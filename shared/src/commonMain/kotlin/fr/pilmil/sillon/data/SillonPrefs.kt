package fr.pilmil.sillon.data

import androidx.compose.runtime.Composable
import fr.pilmil.sillon.model.Climate

enum class ExperienceMode(val frenchLabel: String) {
    ESSENTIAL("Essentiel"),
    COMPLETE("Complet"),
}

enum class SpacingUnit(val frenchLabel: String) {
    SQUARES("Carrés (30 cm)"),
    CENTIMETERS("Centimètres"),
}

enum class CompanionEvidenceFilter(val frenchLabel: String) {
    ALL_WITH_BADGE("Toutes (avec niveau de preuve)"),
    SCIENTIFIC_ONLY("Étayées uniquement"),
}

enum class DoctorEntryPreference(val frenchLabel: String) {
    PHOTO_FIRST("Photo d'abord"),
    KEY_FIRST("Clé de symptômes d'abord"),
}

interface SillonPrefs {
    var onboarded: Boolean
    var departmentCode: String?
    var sowingReminders: Boolean
    var smartViewfinderEnabled: Boolean
    var dashboardVisits: Int

    var experienceMode: ExperienceMode
    var preferredUnit: SpacingUnit
    var preferredGardeningDayOfWeek: Int?
    var companionEvidenceFilter: CompanionEvidenceFilter
    var doctorEntryPreference: DoctorEntryPreference
    var enableSeedBox: Boolean
    var enableSeedlingTrays: Boolean
    var enableHarvestLog: Boolean
    var enableStaggeredSowing: Boolean
    var voluntaryPhotoDonationEnabled: Boolean

    fun applyExperienceMode(mode: ExperienceMode) {
        experienceMode = mode
        val complete = mode == ExperienceMode.COMPLETE
        enableSeedBox = complete
        enableSeedlingTrays = complete
        enableHarvestLog = complete
        enableStaggeredSowing = complete
    }

    val department: DepartmentFrost?
        get() = departmentCode?.let(FrenchFrostCatalog::getByCode)

    /** Climat du jardin, déduit du département ; tempéré tant qu'aucun département n'est choisi. */
    val climate: Climate
        get() = department?.climate ?: Climate.TEMPERATE
}

@Composable
expect fun rememberSillonPrefs(): SillonPrefs
