package fr.pilmil.sillon.data

import androidx.compose.runtime.Composable
import fr.pilmil.sillon.engine.WeeklyActionCategory
import fr.pilmil.sillon.engine.WeeklyActionItem
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class WeeklyJournalEntry(
    val actionId: String,
    val weekKey: String,
    val category: String,
    val vegetableId: String? = null,
    val parcelName: String? = null,
    val completedOn: String,
)

interface WeeklyJournalStorage {
    fun read(): String?

    fun write(raw: String)
}

class InMemoryWeeklyJournalStorage(initial: String? = null) : WeeklyJournalStorage {
    private var content: String? = initial

    override fun read(): String? = content

    override fun write(raw: String) {
        content = raw
    }
}

object WeeklyJournalCodec {
    const val MAX_ENTRIES = 120
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
    }

    fun decode(raw: String?): List<WeeklyJournalEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { json.decodeFromString<List<WeeklyJournalEntry>>(raw) }.getOrDefault(emptyList())
    }

    fun encode(entries: List<WeeklyJournalEntry>): String =
        json.encodeToString(entries.take(MAX_ENTRIES))
}

/**
 * Stockage local indépendant du schéma de jardin principal pour les validations hebdomadaires
 * (« Cette semaine au potager »). Aucune permission réseau ni modification de GardenCodec.
 */
class WeeklyActionJournalStore(private val storage: WeeklyJournalStorage) {
    fun loadEntries(): List<WeeklyJournalEntry> = WeeklyJournalCodec.decode(storage.read())

    fun entriesForWeek(weekKey: String): List<WeeklyJournalEntry> =
        loadEntries().filter { it.weekKey == weekKey }

    fun completedIdsForWeek(weekKey: String): Set<String> =
        entriesForWeek(weekKey).map { it.actionId }.toSet()

    fun toggle(item: WeeklyActionItem, weekKey: String, completedOn: LocalDate): List<WeeklyJournalEntry> {
        val current = loadEntries()
        val exists = current.any { it.actionId == item.id }
        val next = if (exists) {
            current.filterNot { it.actionId == item.id }
        } else {
            val newEntry = WeeklyJournalEntry(
                actionId = item.id,
                weekKey = weekKey,
                category = item.category.name,
                vegetableId = item.vegetableId,
                parcelName = item.parcelName,
                completedOn = completedOn.toString(),
            )
            (listOf(newEntry) + current).take(WeeklyJournalCodec.MAX_ENTRIES)
        }
        storage.write(WeeklyJournalCodec.encode(next))
        return next
    }

    fun removeById(actionId: String): List<WeeklyJournalEntry> {
        val next = loadEntries().filterNot { it.actionId == actionId }
        storage.write(WeeklyJournalCodec.encode(next))
        return next
    }

    fun categoryOf(entry: WeeklyJournalEntry): WeeklyActionCategory =
        WeeklyActionCategory.entries.firstOrNull { it.name == entry.category } ?: WeeklyActionCategory.MAINTENANCE
}

@Composable
expect fun rememberWeeklyActionJournalStore(): WeeklyActionJournalStore
