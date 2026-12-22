package fr.pilmil.sillon

import fr.pilmil.sillon.model.DiagnosticJournalEntry
import fr.pilmil.sillon.ui.dashboard.MAX_FOLLOW_UPS_SHOWN
import fr.pilmil.sillon.ui.dashboard.formatFollowUpLocation
import fr.pilmil.sillon.ui.dashboard.summarizeFollowUps
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class DashboardFollowUpsTest {

    private fun sampleEntry(id: String, parcelId: String = "p1", row: Int = 0, col: Int = 0) =
        DiagnosticJournalEntry(
            id = id,
            parcelId = parcelId,
            row = row,
            col = col,
            vegetableId = "tomate",
            noticedOn = LocalDate(2026, 5, 1),
            followUpOn = LocalDate(2026, 5, 4),
            followUpDays = 3,
        )

    @Test
    fun formatFollowUpLocationPrefixesTrimmedParcelNameWhenPresent() {
        assertEquals(
            "Carré Sud · Ligne 1, Carré 2",
            formatFollowUpLocation("Carré Sud", "Ligne 1, Carré 2"),
        )
        assertEquals(
            "Balcon · Ligne 2, Carré 1",
            formatFollowUpLocation("  Balcon  ", "Ligne 2, Carré 1"),
        )
    }

    @Test
    fun formatFollowUpLocationFallsBackToSlotLabelWhenParcelNameMissingOrBlank() {
        assertEquals("Ligne 1, Carré 1", formatFollowUpLocation(null, "Ligne 1, Carré 1"))
        assertEquals("Ligne 1, Carré 1", formatFollowUpLocation("", "Ligne 1, Carré 1"))
        assertEquals("Ligne 1, Carré 1", formatFollowUpLocation("   ", "Ligne 1, Carré 1"))
    }

    @Test
    fun summarizeFollowUpsKeepsOrderAndCountsHiddenBeyondLimit() {
        val entries = (1..5).map { sampleEntry("e$it") }
        val summary = summarizeFollowUps(entries)
        assertEquals(MAX_FOLLOW_UPS_SHOWN, summary.visible.size)
        assertEquals(listOf("e1", "e2", "e3"), summary.visible.map { it.id })
        assertEquals(2, summary.hiddenCount)
    }

    @Test
    fun summarizeFollowUpsHandlesEmptySmallAndNonPositiveLimits() {
        val empty = summarizeFollowUps(emptyList())
        assertEquals(emptyList(), empty.visible)
        assertEquals(0, empty.hiddenCount)

        val two = listOf(sampleEntry("e1"), sampleEntry("e2"))
        val withinLimit = summarizeFollowUps(two)
        assertEquals(two, withinLimit.visible)
        assertEquals(0, withinLimit.hiddenCount)

        val exact = (1..MAX_FOLLOW_UPS_SHOWN).map { sampleEntry("e$it") }
        val atLimit = summarizeFollowUps(exact)
        assertEquals(exact, atLimit.visible)
        assertEquals(0, atLimit.hiddenCount)

        val zeroLimit = summarizeFollowUps(two, maxShown = 0)
        assertEquals(emptyList(), zeroLimit.visible)
        assertEquals(2, zeroLimit.hiddenCount)

        val negativeLimit = summarizeFollowUps(two, maxShown = -1)
        assertEquals(emptyList(), negativeLimit.visible)
        assertEquals(2, negativeLimit.hiddenCount)
    }
}
