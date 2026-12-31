package fr.pilmil.sillon.data

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

private class AndroidWeeklyJournalStorage(context: Context) : WeeklyJournalStorage {
    private val appContext = context.applicationContext ?: context
    private val prefs = runCatching {
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }.getOrNull()
    private val fallback = InMemoryWeeklyJournalStorage()

    override fun read(): String? = prefs?.getString(KEY_ENTRIES, null) ?: fallback.read()

    override fun write(raw: String) {
        val target = prefs
        if (target != null) {
            target.edit().putString(KEY_ENTRIES, raw).apply()
        } else {
            fallback.write(raw)
        }
    }

    private companion object {
        const val PREFS_NAME = "sillon_weekly_journal"
        const val KEY_ENTRIES = "weekly_entries_v1"
    }
}

@Composable
actual fun rememberWeeklyActionJournalStore(): WeeklyActionJournalStore {
    val context = LocalContext.current
    return remember(context) { WeeklyActionJournalStore(AndroidWeeklyJournalStorage(context)) }
}
