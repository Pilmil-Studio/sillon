package fr.pilmil.sillon.shared

import fr.pilmil.sillon.engine.DiagnosticJournal
import fr.pilmil.sillon.engine.DiagnosticJournalLocation
import fr.pilmil.sillon.data.DiseaseCatalog
import fr.pilmil.sillon.engine.FollowUpSchedule
import fr.pilmil.sillon.model.DiagnosticJournalEntry
import fr.pilmil.sillon.model.Garden
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import platform.Foundation.NSDateComponents
import platform.Foundation.NSLocale
import platform.Foundation.preferredLanguages
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotification
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

/**
 * Rappels « Revérifier » d'un problème noté au potager, sur iOS (UNUserNotificationCenter, hors-ligne).
 * Un rappel par entrée ouverte qui a une date de revérification future, à 9 h ce jour-là.
 * L'ensemble est recalculé depuis le potager à chaque changement : rien n'est gardé à part.
 */
object IosFollowUpReminders {
    private const val PREFIX = "fr.pilmil.sillon.followup."
    private var generation = 0

    fun requestAuthorization(onResult: (Boolean) -> Unit) {
        UNUserNotificationCenter.currentNotificationCenter().requestAuthorizationWithOptions(
            UNAuthorizationOptionAlert or UNAuthorizationOptionSound,
        ) { granted, _ -> dispatch_async(dispatch_get_main_queue()) { onResult(granted) } }
    }

    // Appelée sur le fil principal par Compose.
    fun sync(garden: Garden) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        val version = ++generation
        val entries = DiagnosticJournal.reminderEntries(garden).associateBy { PREFIX + it.id }
        center.getPendingNotificationRequestsWithCompletionHandler { requests ->
            center.getDeliveredNotificationsWithCompletionHandler { notifications ->
                dispatch_async(dispatch_get_main_queue()) {
                    if (version == generation) {
                        val pending = requests.orEmpty().filterIsInstance<UNNotificationRequest>()
                            .filter { it.identifier.startsWith(PREFIX) }.associateBy { it.identifier }
                        val delivered = notifications.orEmpty().filterIsInstance<UNNotification>()
                            .map { it.request }.associateBy { it.identifier }
                        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                        val kept = mutableSetOf<String>()
                        entries.forEach { (id, entry) ->
                            val due = entry.followUpOn ?: return@forEach
                            if (matches(delivered[id], due)) return@forEach
                            val existing = pending[id]
                            val sameTime = matches(existing, due)
                            val at = FollowUpSchedule.triggerAt(due, now, alreadyScheduled = sameTime) ?: return@forEach
                            kept += id
                            val expected = notificationText(garden, entry)
                            val sameText = existing?.content?.title == expected.first && existing.content.body == expected.second
                            if (!sameTime || (at > now && (!sameText || existing?.content?.userInfo?.get("followUpEntryId") == null))) {
                                schedule(center, entry, at, expected)
                            }
                        }
                        val obsolete = pending.keys - kept
                        if (obsolete.isNotEmpty()) center.removePendingNotificationRequestsWithIdentifiers(obsolete.toList())
                    }
                }
            }
        }
    }

    private fun notificationText(garden: Garden, entry: DiagnosticJournalEntry): Pair<String, String> {
        val language = NSLocale.preferredLanguages.firstOrNull() as? String
        val strings = textFor(language)
        val subject = DiagnosticJournalLocation.formatFollowUpSubject(
            plantName = DiagnosticJournal.vegetableName(entry),
            diseaseName = entry.diseaseId?.let(DiseaseCatalog::getById)?.name,
            parcelName = DiagnosticJournalLocation.parcelNameFor(garden, entry.parcelId),
            slotLabel = slotLabelFor(language, entry.row + 1, entry.col + 1),
        )
        return strings.first to strings.second.replace("%s", subject)
    }

    private fun matches(request: UNNotificationRequest?, day: LocalDate): Boolean {
        val date = (request?.trigger as? UNCalendarNotificationTrigger)?.dateComponents ?: return false
        return date.year == day.year.toLong() && date.month == day.monthNumber.toLong() &&
            date.day == day.dayOfMonth.toLong() && date.hour == FollowUpSchedule.time.hour.toLong() &&
            date.minute == FollowUpSchedule.time.minute.toLong()
    }

    private fun schedule(
        center: UNUserNotificationCenter,
        entry: DiagnosticJournalEntry,
        at: LocalDateTime,
        text: Pair<String, String>,
    ) {
        val content = UNMutableNotificationContent().apply {
            setTitle(text.first)
            setBody(text.second)
            setSound(UNNotificationSound.defaultSound())
            setUserInfo(mapOf("followUpEntryId" to entry.id))
            setThreadIdentifier("$PREFIX${entry.parcelId}.${entry.row}.${entry.col}")
        }
        val components = NSDateComponents().apply {
            year = at.year.toLong()
            month = at.monthNumber.toLong()
            day = at.dayOfMonth.toLong()
            hour = at.hour.toLong()
            minute = at.minute.toLong()
            second = 0
        }
        val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, repeats = false)
        center.addNotificationRequest(UNNotificationRequest.requestWithIdentifier(PREFIX + entry.id, content, trigger), withCompletionHandler = null)
    }

    /** Titre et corps (avec %s pour la plante) dans la langue du téléphone, anglais par défaut. */
    private fun textFor(language: String?): Pair<String, String> = when (language?.take(2)) {
        "fr" -> "Revérifier au potager" to "%s : ça va mieux ?"
        "de" -> "Noch einmal nachsehen" to "%s: geht es besser?"
        "es" -> "Revisar en el huerto" to "%s: ¿va mejor?"
        "it" -> "Ricontrollare nell’orto" to "%s: va meglio?"
        "nl" -> "Nog eens kijken in de moestuin" to "%s: gaat het beter?"
        else -> "Time for a second look" to "%s: is it getting better?"
    }

    private fun slotLabelFor(language: String?, row: Int, col: Int): String = when (language?.take(2)) {
        "fr" -> "Emplacement Ligne $row, Carré $col"
        "de" -> "Platz: Reihe $row, Feld $col"
        "es" -> "Lugar: fila $row, cuadro $col"
        "it" -> "Posizione: riga $row, quadrato $col"
        "nl" -> "Plek: rij $row, vak $col"
        else -> "Slot: row $row, square $col"
    }
}
