package fr.pilmil.sillon.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSUserDefaults

class IosSillonPrefs : SillonPrefs {

    private val defaults = NSUserDefaults.standardUserDefaults

    override var onboarded: Boolean
        get() = defaults.boolForKey(KEY_ONBOARDED)
        set(value) {
            defaults.setBool(value, forKey = KEY_ONBOARDED)
        }

    override var departmentCode: String?
        get() = defaults.stringForKey(KEY_DEPARTMENT)
        set(value) {
            if (value == null) {
                defaults.removeObjectForKey(KEY_DEPARTMENT)
            } else {
                defaults.setObject(value, forKey = KEY_DEPARTMENT)
            }
        }

    override var sowingReminders: Boolean
        get() = defaults.boolForKey(KEY_REMINDERS)
        set(value) {
            defaults.setBool(value, forKey = KEY_REMINDERS)
        }

    override var smartViewfinderEnabled: Boolean
        get() = if (defaults.objectForKey(KEY_SMART_VIEWFINDER) == null) true else defaults.boolForKey(KEY_SMART_VIEWFINDER)
        set(value) {
            defaults.setBool(value, forKey = KEY_SMART_VIEWFINDER)
        }

    override var dashboardVisits: Int
        get() = defaults.integerForKey(KEY_DASHBOARD_VISITS).toInt()
        set(value) {
            defaults.setInteger(value.toLong(), forKey = KEY_DASHBOARD_VISITS)
        }

    override var experienceMode: ExperienceMode
        get() = enumValueOrDefault(defaults.stringForKey(KEY_EXPERIENCE_MODE), ExperienceMode.ESSENTIAL)
        set(value) {
            defaults.setObject(value.name, forKey = KEY_EXPERIENCE_MODE)
        }


    override var companionEvidenceFilter: CompanionEvidenceFilter
        get() = enumValueOrDefault(defaults.stringForKey(KEY_COMPANION_FILTER), CompanionEvidenceFilter.ALL_WITH_BADGE)
        set(value) {
            defaults.setObject(value.name, forKey = KEY_COMPANION_FILTER)
        }

    override var doctorEntryPreference: DoctorEntryPreference
        get() = enumValueOrDefault(defaults.stringForKey(KEY_DOCTOR_ENTRY), DoctorEntryPreference.PHOTO_FIRST)
        set(value) {
            defaults.setObject(value.name, forKey = KEY_DOCTOR_ENTRY)
        }


    override var enableSeedlingTrays: Boolean
        get() = defaults.boolForKey(KEY_ENABLE_SEEDLING_TRAYS)
        set(value) {
            defaults.setBool(value, forKey = KEY_ENABLE_SEEDLING_TRAYS)
        }

    override var enableHarvestLog: Boolean
        get() = defaults.boolForKey(KEY_ENABLE_HARVEST_LOG)
        set(value) {
            defaults.setBool(value, forKey = KEY_ENABLE_HARVEST_LOG)
        }

    override var enableStaggeredSowing: Boolean
        get() = defaults.boolForKey(KEY_ENABLE_STAGGERED_SOWING)
        set(value) {
            defaults.setBool(value, forKey = KEY_ENABLE_STAGGERED_SOWING)
        }


    private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, fallback: T): T =
        raw?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: fallback

    override var discoveryDismissed: Boolean
        get() = defaults.boolForKey(KEY_DISCOVERY_DISMISSED)
        set(value) {
            defaults.setBool(value, forKey = KEY_DISCOVERY_DISMISSED)
        }

    override var visitedCatalog: Boolean
        get() = defaults.boolForKey(KEY_VISITED_CATALOG)
        set(value) {
            defaults.setBool(value, forKey = KEY_VISITED_CATALOG)
        }

    override var visitedDoctor: Boolean
        get() = defaults.boolForKey(KEY_VISITED_DOCTOR)
        set(value) {
            defaults.setBool(value, forKey = KEY_VISITED_DOCTOR)
        }

    private companion object {
        const val KEY_ONBOARDED = "sillon_onboarded"
        const val KEY_DEPARTMENT = "sillon_department"
        const val KEY_REMINDERS = "sillon_sowing_reminders"
        const val KEY_SMART_VIEWFINDER = "sillon_smart_viewfinder"
        const val KEY_DASHBOARD_VISITS = "sillon_dashboard_visits"
        const val KEY_EXPERIENCE_MODE = "sillon_experience_mode"
        const val KEY_COMPANION_FILTER = "sillon_companion_filter"
        const val KEY_DOCTOR_ENTRY = "sillon_doctor_entry"
        const val KEY_ENABLE_SEEDLING_TRAYS = "sillon_enable_seedling_trays"
        const val KEY_ENABLE_HARVEST_LOG = "sillon_enable_harvest_log"
        const val KEY_ENABLE_STAGGERED_SOWING = "sillon_enable_staggered_sowing"
        const val KEY_DISCOVERY_DISMISSED = "sillon_discovery_dismissed"
        const val KEY_VISITED_CATALOG = "sillon_visited_catalog"
        const val KEY_VISITED_DOCTOR = "sillon_visited_doctor"
    }
}

@Composable
actual fun rememberSillonPrefs(): SillonPrefs = remember { IosSillonPrefs() }
