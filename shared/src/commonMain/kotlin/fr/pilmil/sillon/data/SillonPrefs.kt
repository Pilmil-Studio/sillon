package fr.pilmil.sillon.data

import androidx.compose.runtime.Composable
import fr.pilmil.sillon.model.Climate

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
    var voluntaryPhotoDonation: Boolean
        get() = false
        set(_) {}

    val department: DepartmentFrost?
        get() = departmentCode?.let(FrenchFrostCatalog::getByCode)

    /** Climat du jardin, déduit du département ; tempéré tant qu'aucun département n'est choisi. */
    val climate: Climate
        get() = department?.climate ?: Climate.TEMPERATE
}

@Composable
expect fun rememberSillonPrefs(): SillonPrefs
