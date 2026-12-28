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

    override var preferredUnit: SpacingUnit
        get() = enumValueOrDefault(prefs.getString(KEY_PREFERRED_UNIT, null), SpacingUnit.SQUARES)
        set(value) = prefs.edit().putString(KEY_PREFERRED_UNIT, value.name).apply()

    override var preferredGardeningDayOfWeek: Int?
        get() = prefs.getInt(KEY_GARDENING_DAY, 0).takeIf { it in 1..7 }
        set(value) = prefs.edit().putInt(KEY_GARDENING_DAY, value?.takeIf { it in 1..7 } ?: 0).apply()

    override var companionEvidenceFilter: CompanionEvidenceFilter
        get() = enumValueOrDefault(prefs.getString(KEY_COMPANION_FILTER, null), CompanionEvidenceFilter.ALL_WITH_BADGE)
        set(value) = prefs.edit().putString(KEY_COMPANION_FILTER, value.name).apply()

    override var doctorEntryPreference: DoctorEntryPreference
        get() = enumValueOrDefault(prefs.getString(KEY_DOCTOR_ENTRY, null), DoctorEntryPreference.PHOTO_FIRST)
        set(value) = prefs.edit().putString(KEY_DOCTOR_ENTRY, value.name).apply()

    override var enableSeedBox: Boolean
        get() = prefs.getBoolean(KEY_ENABLE_SEED_BOX, false)
        set(value) = prefs.edit().putBoolean(KEY_ENABLE_SEED_BOX, value).apply()

    override var enableSeedlingTrays: Boolean
        get() = prefs.getBoolean(KEY_ENABLE_SEEDLING_TRAYS, false)
        set(value) = prefs.edit().putBoolean(KEY_ENABLE_SEEDLING_TRAYS, value).apply()

    override var enableHarvestLog: Boolean
        get() = prefs.getBoolean(KEY_ENABLE_HARVEST_LOG, false)
        set(value) = prefs.edit().putBoolean(KEY_ENABLE_HARVEST_LOG, value).apply()

    override var enableStaggeredSowing: Boolean
        get() = prefs.getBoolean(KEY_ENABLE_STAGGERED_SOWING, false)
        set(value) = prefs.edit().putBoolean(KEY_ENABLE_STAGGERED_SOWING, value).apply()

    override var voluntaryPhotoDonationEnabled: Boolean
        get() = prefs.getBoolean(KEY_PHOTO_DONATION, false)
        set(value) = prefs.edit().putBoolean(KEY_PHOTO_DONATION, value).apply()

    private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, fallback: T): T =
        raw?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: fallback

    private companion object {
        const val KEY_ONBOARDED = "onboarded"
        const val KEY_DEPARTMENT = "department"
        const val KEY_REMINDERS = "sowing_reminders"
        const val KEY_SMART_VIEWFINDER = "smart_viewfinder"
        const val KEY_DASHBOARD_VISITS = "dashboard_visits"
        const val KEY_EXPERIENCE_MODE = "experience_mode"
        const val KEY_PREFERRED_UNIT = "preferred_unit"
        const val KEY_GARDENING_DAY = "gardening_day_of_week"
        const val KEY_COMPANION_FILTER = "companion_evidence_filter"
        const val KEY_DOCTOR_ENTRY = "doctor_entry_preference"
        const val KEY_ENABLE_SEED_BOX = "enable_seed_box"
        const val KEY_ENABLE_SEEDLING_TRAYS = "enable_seedling_trays"
        const val KEY_ENABLE_HARVEST_LOG = "enable_harvest_log"
        const val KEY_ENABLE_STAGGERED_SOWING = "enable_staggered_sowing"
        const val KEY_PHOTO_DONATION = "voluntary_photo_donation"
    }
}

fun SillonPrefs(context: Context): SillonPrefs = AndroidSillonPrefs(context)

@Composable
actual fun rememberSillonPrefs(): SillonPrefs {
    val context = LocalContext.current
    return remember { AndroidSillonPrefs(context) }
}
