package fr.pilmil.sillon

import fr.pilmil.sillon.engine.DiagnosticJournal
import fr.pilmil.sillon.model.FollowUpAnswer
import fr.pilmil.sillon.model.FrostDate
import fr.pilmil.sillon.model.Garden
import fr.pilmil.sillon.model.JournalDraft
import fr.pilmil.sillon.model.JournalStatus
import fr.pilmil.sillon.model.Parcel
import fr.pilmil.sillon.model.ParcelSlot
import fr.pilmil.sillon.model.ParcelType
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Deux plants fictifs identiques côte à côte : un seul rappel par plant et par problème, sans rien supprimer. */
class DiagnosticJournalDuplicateTest {
    private val day1 = LocalDate(2026, 6, 1)
    private val day3 = LocalDate(2026, 6, 3)
    private val planted = 1_778_414_400_000L

    private fun garden(): Garden = Garden(
        id = "g",
        name = "Test",
        frostDate = FrostDate(5, 1),
        parcels = listOf(
            Parcel(
                "p1",
                "Carré",
                ParcelType.RAISED_BED_SQUARES,
                3,
                3,
                listOf(ParcelSlot(0, 0, "tomate", planted), ParcelSlot(0, 1, "tomate", planted)),
            ),
        ),
    )

    private fun draft(id: String, col: Int, disease: String? = "mildiou", action: String? = null) =
        JournalDraft(id, "p1", 0, col, disease, action)

    private fun noted(g: Garden, id: String, col: Int, day: LocalDate, days: Int?, disease: String? = "mildiou", action: String? = null): Garden {
        var next = DiagnosticJournal.add(g, draft(id, col, disease, action), day)
        if (days != null) next = next.copy(diagnosticJournal = DiagnosticJournal.setFollowUp(next.diagnosticJournal, id, days, day))
        return next
    }

    @Test
    fun secondReminderOfTheSameProblemMovesTheReminderAndKeepsEveryNote() {
        var g = noted(garden(), "a", 1, day1, 7, action = "Feuilles retirées")
        g = noted(g, "b", 1, day3, 3, action = "Bouillie bordelaise")
        assertEquals(listOf("a", "b"), g.diagnosticJournal.map { it.id })
        assertEquals(listOf("Feuilles retirées", "Bouillie bordelaise"), g.diagnosticJournal.map { it.action })
        assertEquals(listOf(day1, day3), g.diagnosticJournal.map { it.noticedOn })
        assertNull(g.diagnosticJournal[0].followUpOn)
        assertEquals(LocalDate(2026, 6, 6), g.diagnosticJournal[1].followUpOn)
        assertEquals(listOf("b"), DiagnosticJournal.reminderEntries(g).map { it.id })
    }

    @Test
    fun existingReminderSurvivesUntilANewOneIsChosen() {
        var g = noted(garden(), "a", 1, day1, 7)
        g = noted(g, "b", 1, day3, null)
        assertEquals(listOf("a"), DiagnosticJournal.reminderEntries(g).map { it.id })
    }

    @Test
    fun removingAReminderLeavesTheOthersAlone() {
        var g = noted(garden(), "a", 1, day1, 7)
        g = noted(g, "b", 1, day3, 3)
        g = g.copy(diagnosticJournal = DiagnosticJournal.setFollowUp(g.diagnosticJournal, "a", null, day3))
        assertEquals(listOf("b"), DiagnosticJournal.reminderEntries(g).map { it.id })
    }

    @Test
    fun duplicatesAlreadySavedWithTwoRemindersAreReducedToOne() {
        var g = noted(garden(), "a", 1, day1, 7)
        g = DiagnosticJournal.add(g, draft("b", 1), day3)
        g = g.copy(diagnosticJournal = g.diagnosticJournal.map { if (it.id == "b") it.copy(followUpOn = day3, followUpDays = 3) else it })
        assertEquals(2, DiagnosticJournal.reminderEntries(g).size)
        g = g.copy(diagnosticJournal = DiagnosticJournal.setFollowUp(g.diagnosticJournal, "b", 5, day3))
        assertEquals(listOf("b"), DiagnosticJournal.reminderEntries(g).map { it.id })
    }

    @Test
    fun goodNewsClosesEveryOpenNoteOfTheSameProblemOnThatPlantOnly() {
        var g = noted(garden(), "a", 1, day1, 7)
        g = noted(g, "b", 1, day3, 3)
        g = noted(g, "n", 0, day3, 3)
        g = g.copy(diagnosticJournal = DiagnosticJournal.answer(g.diagnosticJournal, "b", FollowUpAnswer.BETTER, day3))
        val status = g.diagnosticJournal.associate { it.id to it.status }
        assertEquals(JournalStatus.BETTER, status["a"])
        assertEquals(JournalStatus.BETTER, status["b"])
        assertEquals(JournalStatus.OPEN, status["n"])
        assertEquals(setOf(0 to 0), DiagnosticJournal.damagedCells(g.parcels.single(), g.diagnosticJournal))
    }

    @Test
    fun notBetterOnBothNotesLeavesASingleReminderAndKeepsEveryNote() {
        var g = noted(garden(), "a", 1, day1, 7, action = "Feuilles retirées")
        g = noted(g, "b", 1, day3, 7, action = "Bouillie bordelaise")
        g = g.copy(diagnosticJournal = DiagnosticJournal.answer(g.diagnosticJournal, "a", FollowUpAnswer.NOT_BETTER, day3))
        g = g.copy(diagnosticJournal = DiagnosticJournal.answer(g.diagnosticJournal, "b", FollowUpAnswer.NOT_BETTER, day3))
        assertEquals(listOf("b"), DiagnosticJournal.reminderEntries(g).map { it.id })
        assertEquals(listOf(JournalStatus.OPEN, JournalStatus.OPEN), g.diagnosticJournal.map { it.status })
        assertEquals(listOf("Feuilles retirées", "Bouillie bordelaise"), g.diagnosticJournal.map { it.action })
        assertEquals(LocalDate(2026, 6, 10), g.diagnosticJournal[1].followUpOn)
    }

    @Test
    fun notBetterReducesAnAlreadySavedDoubleReminder() {
        var g = noted(garden(), "a", 1, day1, 7)
        g = DiagnosticJournal.add(g, draft("b", 1), day3)
        g = g.copy(diagnosticJournal = g.diagnosticJournal.map { if (it.id == "b") it.copy(followUpOn = day3, followUpDays = 3) else it })
        assertEquals(2, DiagnosticJournal.reminderEntries(g).size)
        g = g.copy(diagnosticJournal = DiagnosticJournal.answer(g.diagnosticJournal, "b", FollowUpAnswer.NOT_BETTER, day3))
        assertEquals(listOf("b"), DiagnosticJournal.reminderEntries(g).map { it.id })
        assertEquals(7, g.diagnosticJournal.first { it.id == "a" }.followUpDays)
    }

    @Test
    fun unknownIdChangesNothing() {
        val g = noted(garden(), "a", 1, day1, 7)
        assertEquals(g.diagnosticJournal, DiagnosticJournal.answer(g.diagnosticJournal, "zz", FollowUpAnswer.BETTER, day3))
        assertEquals(g.diagnosticJournal, DiagnosticJournal.setFollowUp(g.diagnosticJournal, "zz", 3, day3))
    }

    @Test
    fun neighbourPlantKeepsItsOwnReminder() {
        var g = noted(garden(), "a", 0, day1, 7)
        g = noted(g, "b", 1, day3, 3)
        assertEquals(setOf("a", "b"), DiagnosticJournal.reminderEntries(g).map { it.id }.toSet())
    }

    @Test
    fun differentOrUncertainCausesKeepTheirOwnReminders() {
        var g = noted(garden(), "a", 1, day1, 7, "mildiou")
        g = noted(g, "b", 1, day1, 7, "alternariose")
        g = noted(g, "c", 1, day1, 7, null)
        g = noted(g, "d", 1, day3, 3, null)
        assertEquals(4, DiagnosticJournal.reminderEntries(g).size)
    }

    @Test
    fun aClosedNoteIsNeverTouched() {
        var g = noted(garden(), "a", 1, day1, 7)
        g = g.copy(diagnosticJournal = DiagnosticJournal.answer(g.diagnosticJournal, "a", FollowUpAnswer.BETTER, day1))
        g = noted(g, "b", 1, day3, 3)
        g = g.copy(diagnosticJournal = DiagnosticJournal.answer(g.diagnosticJournal, "b", FollowUpAnswer.LOST, day3))
        assertEquals(listOf(JournalStatus.BETTER, JournalStatus.LOST), g.diagnosticJournal.map { it.status })
        assertEquals(day1, g.diagnosticJournal[0].closedOn)
    }

    @Test
    fun replantingStillEndsEveryNoteOfThePreviousPlant() {
        var g = noted(garden(), "a", 1, day1, 7)
        g = noted(g, "b", 1, day3, 3)
        val ended = DiagnosticJournal.endForSlot(g.diagnosticJournal, "p1", 0, 1, day3)
        assertEquals(listOf(JournalStatus.ENDED, JournalStatus.ENDED), ended.map { it.status })
    }
}
