package fr.pilmil.sillon.engine

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

object FollowUpSchedule {
    val time = LocalTime(9, 0)

    fun triggerAt(day: LocalDate, now: LocalDateTime, alreadyScheduled: Boolean = false): LocalDateTime? {
        val at = LocalDateTime(day, time)
        // Un rappel encore en attente aujourd’hui peut être en cours de livraison par le système.
        return at.takeIf { it > now || (alreadyScheduled && day == now.date) }
    }
}
