package fr.pilmil.sillon.data

import androidx.compose.runtime.Composable
import fr.pilmil.sillon.model.Climate

enum class ExperienceMode {
    ESSENTIAL,
    COMPLETE,
}

enum class CompanionEvidenceFilter {
    ALL_WITH_BADGE,
    SCIENTIFIC_ONLY,
}

enum class DoctorEntryPreference {
    PHOTO_FIRST,
    KEY_FIRST,
}

interface SillonPrefs {
    var onboarded: Boolean
    var departmentCode: String?
    var sowingReminders: Boolean
    var smartViewfinderEnabled: Boolean
    var dashboardVisits: Int
    var discoveryDismissed: Boolean
        get() = false
        set(_) {}
    var visitedCatalog: Boolean
        get() = false
        set(_) {}
    var visitedDoctor: Boolean
        get() = false
        set(_) {}

    var experienceMode: ExperienceMode
    var companionEvidenceFilter: CompanionEvidenceFilter
    var doctorEntryPreference: DoctorEntryPreference
    var enableSeedlingTrays: Boolean
    var enableHarvestLog: Boolean
    var enableStaggeredSowing: Boolean

    fun applyExperienceMode(mode: ExperienceMode) {
        experienceMode = mode
        val complete = mode == ExperienceMode.COMPLETE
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
