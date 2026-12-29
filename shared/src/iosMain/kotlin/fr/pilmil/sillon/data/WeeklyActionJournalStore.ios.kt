package fr.pilmil.sillon.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSUserDefaults

private class IosWeeklyJournalStorage : WeeklyJournalStorage {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun read(): String? = defaults.stringForKey(KEY_ENTRIES)

    override fun write(raw: String) {
        defaults.setObject(raw, forKey = KEY_ENTRIES)
    }

    private companion object {
        const val KEY_ENTRIES = "sillon_weekly_journal_v1"
    }
}

@Composable
actual fun rememberWeeklyActionJournalStore(): WeeklyActionJournalStore =
    remember { WeeklyActionJournalStore(IosWeeklyJournalStorage()) }
