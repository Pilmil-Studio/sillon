package fr.pilmil.sillon.data

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

class AndroidSillonPrefs(context: Context) : SillonPrefs {

    private val prefs = context.getSharedPreferences("sillon_prefs", Context.MODE_PRIVATE)

    override var onboarded: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDED, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDED, value).apply()

    override var departmentCode: String?
        get() = prefs.getString(KEY_DEPARTMENT, null)
        set(value) = prefs.edit().putString(KEY_DEPARTMENT, value).apply()

    override var sowingReminders: Boolean
        get() = prefs.getBoolean(KEY_REMINDERS, false)
        set(value) = prefs.edit().putBoolean(KEY_REMINDERS, value).apply()

    override var smartViewfinderEnabled: Boolean
        get() = prefs.getBoolean(KEY_SMART_VIEWFINDER, true)
        set(value) = prefs.edit().putBoolean(KEY_SMART_VIEWFINDER, value).apply()

    override var dashboardVisits: Int
        get() = prefs.getInt(KEY_DASHBOARD_VISITS, 0)
        set(value) = prefs.edit().putInt(KEY_DASHBOARD_VISITS, value).apply()

    override var experienceMode: ExperienceMode
        get() = enumValueOrDefault(prefs.getString(KEY_EXPERIENCE_MODE, null), ExperienceMode.ESSENTIAL)
        set(value) = prefs.edit().putString(KEY_EXPERIENCE_MODE, value.name).apply()


    override var companionEvidenceFilter: CompanionEvidenceFilter
        get() = enumValueOrDefault(prefs.getString(KEY_COMPANION_FILTER, null), CompanionEvidenceFilter.ALL_WITH_BADGE)
        set(value) = prefs.edit().putString(KEY_COMPANION_FILTER, value.name).apply()

    override var doctorEntryPreference: DoctorEntryPreference
        get() = enumValueOrDefault(prefs.getString(KEY_DOCTOR_ENTRY, null), DoctorEntryPreference.PHOTO_FIRST)
        set(value) = prefs.edit().putString(KEY_DOCTOR_ENTRY, value.name).apply()


    override var enableSeedlingTrays: Boolean
        get() = prefs.getBoolean(KEY_ENABLE_SEEDLING_TRAYS, false)
        set(value) = prefs.edit().putBoolean(KEY_ENABLE_SEEDLING_TRAYS, value).apply()

    override var enableHarvestLog: Boolean
        get() = prefs.getBoolean(KEY_ENABLE_HARVEST_LOG, false)
        set(value) = prefs.edit().putBoolean(KEY_ENABLE_HARVEST_LOG, value).apply()

    override var enableStaggeredSowing: Boolean
        get() = prefs.getBoolean(KEY_ENABLE_STAGGERED_SOWING, false)
        set(value) = prefs.edit().putBoolean(KEY_ENABLE_STAGGERED_SOWING, value).apply()


    private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, fallback: T): T =
        raw?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: fallback

    override var discoveryDismissed: Boolean
        get() = prefs.getBoolean(KEY_DISCOVERY_DISMISSED, false)
        set(value) = prefs.edit().putBoolean(KEY_DISCOVERY_DISMISSED, value).apply()

    override var visitedCatalog: Boolean
        get() = prefs.getBoolean(KEY_VISITED_CATALOG, false)
        set(value) = prefs.edit().putBoolean(KEY_VISITED_CATALOG, value).apply()

    override var visitedDoctor: Boolean
        get() = prefs.getBoolean(KEY_VISITED_DOCTOR, false)
        set(value) = prefs.edit().putBoolean(KEY_VISITED_DOCTOR, value).apply()

    private companion object {
        const val KEY_ONBOARDED = "onboarded"
        const val KEY_DEPARTMENT = "department"
        const val KEY_REMINDERS = "sowing_reminders"
        const val KEY_SMART_VIEWFINDER = "smart_viewfinder"
        const val KEY_DASHBOARD_VISITS = "dashboard_visits"
        const val KEY_EXPERIENCE_MODE = "experience_mode"
        const val KEY_COMPANION_FILTER = "companion_evidence_filter"
        const val KEY_DOCTOR_ENTRY = "doctor_entry_preference"
        const val KEY_ENABLE_SEEDLING_TRAYS = "enable_seedling_trays"
        const val KEY_ENABLE_HARVEST_LOG = "enable_harvest_log"
        const val KEY_ENABLE_STAGGERED_SOWING = "enable_staggered_sowing"
        const val KEY_DISCOVERY_DISMISSED = "discovery_dismissed"
        const val KEY_VISITED_CATALOG = "visited_catalog"
        const val KEY_VISITED_DOCTOR = "visited_doctor"
    }
}

fun SillonPrefs(context: Context): SillonPrefs = AndroidSillonPrefs(context)

@Composable
actual fun rememberSillonPrefs(): SillonPrefs {
    val context = LocalContext.current
    return remember { AndroidSillonPrefs(context) }
}
