package fr.pilmil.sillon

import fr.pilmil.sillon.data.VegetableCatalog
import fr.pilmil.sillon.model.DiagnosticJournalEntry
import fr.pilmil.sillon.model.JournalStatus
import fr.pilmil.sillon.model.Parcel
import fr.pilmil.sillon.model.ParcelSlot
import fr.pilmil.sillon.model.ParcelType
import fr.pilmil.sillon.ui.garden.GardenFocus
import fr.pilmil.sillon.ui.garden.GardenViewMode
import fr.pilmil.sillon.ui.garden.SlotNeighborhoodState
import fr.pilmil.sillon.ui.garden.buildParcelListItems
import fr.pilmil.sillon.ui.garden.formatSpatialLandmark
import fr.pilmil.sillon.ui.garden.resolveParcelIndex
import fr.pilmil.sillon.ui.garden.slotNeighborhoodState
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GardenListModelTest {

    private val catalog = VegetableCatalog.ALL_VEGETABLES
    private val today = LocalDate(2026, 6, 15)

    @Test
    fun buildParcelListItemsPreservesRowMajorOrderAndNonChromaticPriorities() {
        val parcel = Parcel(
            id = "p1",
            name = "Carré Sud",
            type = ParcelType.RAISED_BED_SQUARES,
            rows = 2,
            cols = 2,
            slots = listOf(
                ParcelSlot(0, 0, "tomate"),
                ParcelSlot(0, 1, "basilic"),
                ParcelSlot(1, 0, "pomme_de_terre"),
            ),
        )
        val openEntry = DiagnosticJournalEntry(
            id = "diag_1",
            parcelId = "p1",
            row = 0,
            col = 0,
            vegetableId = "tomate",
            diseaseId = "mildiou",
            noticedOn = LocalDate(2026, 6, 10),
            followUpOn = LocalDate(2026, 6, 15),
            followUpDays = 5,
            status = JournalStatus.OPEN,
        )
        val closedEntry = DiagnosticJournalEntry(
            id = "diag_0",
            parcelId = "p1",
            row = 0,
            col = 1,
            vegetableId = "basilic",
            diseaseId = "pucerons",
            noticedOn = LocalDate(2026, 6, 1),
            status = JournalStatus.BETTER,
            closedOn = LocalDate(2026, 6, 4),
        )

        val items = buildParcelListItems(
            parcel = parcel,
            vegetables = catalog,
            journal = listOf(closedEntry, openEntry),
            today = today,
            now = LocalDateTime(2026, 6, 15, 10, 0),
        )

        assertEquals(4, items.size)
        assertEquals(listOf(0 to 0, 0 to 1, 1 to 0, 1 to 1), items.map { it.row to it.col })

        // (0,0) tomate a à la fois basilic (bon) et pomme_de_terre (mauvais) : priorité BAD > GOOD
        val tomato = items[0]
        assertEquals("tomate", tomato.vegetable?.id)
        assertEquals(SlotNeighborhoodState.BAD, tomato.neighborhood)
        assertNotNull(tomato.neighborNoteRes)
        assertEquals("diag_1", tomato.openProblem?.id)
        assertEquals(LocalDate(2026, 6, 15), tomato.nextFollowUpOn)
        assertTrue(tomato.followUpDue)

        // (0,1) basilic : entrée close ignorée, bon voisinage avec tomate
        val basil = items[1]
        assertEquals("basilic", basil.vegetable?.id)
        assertEquals(SlotNeighborhoodState.GOOD, basil.neighborhood)
        assertNull(basil.openProblem)
        assertFalse(basil.followUpDue)

        // (1,0) pomme de terre : alerte voisinage avec tomate
        val potato = items[2]
        assertEquals(SlotNeighborhoodState.BAD, potato.neighborhood)

        // (1,1) case libre
        val empty = items[3]
        assertNull(empty.vegetable)
        assertEquals(SlotNeighborhoodState.NONE, empty.neighborhood)
        assertNull(empty.neighborNoteRes)
        assertNull(empty.openProblem)
    }

    @Test
    fun followUpDueRespectsNineAmTriggerAndFutureDates() {
        val parcel = Parcel(
            id = "p1",
            name = "Carré 1",
            type = ParcelType.RAISED_BED_SQUARES,
            rows = 1,
            cols = 1,
            slots = listOf(ParcelSlot(0, 0, "tomate")),
        )
        val entry = DiagnosticJournalEntry(
            id = "diag_2",
            parcelId = "p1",
            row = 0,
            col = 0,
            vegetableId = "tomate",
            noticedOn = LocalDate(2026, 6, 10),
            followUpOn = LocalDate(2026, 6, 15),
            status = JournalStatus.OPEN,
        )

        val beforeNine = buildParcelListItems(parcel, catalog, listOf(entry), today, LocalDateTime(2026, 6, 15, 8, 30)).single()
        assertFalse(beforeNine.followUpDue)
        assertEquals(LocalDate(2026, 6, 15), beforeNine.nextFollowUpOn)

        val afterNine = buildParcelListItems(parcel, catalog, listOf(entry), today, LocalDateTime(2026, 6, 15, 9, 5)).single()
        assertTrue(afterNine.followUpDue)
    }

    @Test
    fun resolveParcelIndexKeepsActiveParcelAndFallsBackSafely() {
        val p1 = Parcel("p1", "Carré 1", ParcelType.RAISED_BED_SQUARES, 3, 3)
        val p2 = Parcel("p2", "Carré 2", ParcelType.RAISED_BED_SQUARES, 3, 3)
        val parcels = listOf(p1, p2)

        assertEquals(1, resolveParcelIndex(parcels, selectedParcelId = "p2", fallbackIndex = 0))
        assertEquals(0, resolveParcelIndex(parcels, selectedParcelId = "deleted", fallbackIndex = 0))
        assertEquals(1, resolveParcelIndex(parcels, selectedParcelId = "deleted", fallbackIndex = 5))
        assertEquals(0, resolveParcelIndex(emptyList(), selectedParcelId = "p1", fallbackIndex = 2))
    }

    @Test
    fun spatialLandmarkAndViewModeHelpersAreStable() {
        assertEquals("Carré Nord · Emplacement Ligne 2, Carré 3", formatSpatialLandmark("Carré Nord", "Emplacement Ligne 2, Carré 3"))
        assertEquals("Emplacement Ligne 2, Carré 3", formatSpatialLandmark("   ", "Emplacement Ligne 2, Carré 3"))
        assertEquals(GardenViewMode.LIST, GardenViewMode.fromNameOrDefault("LIST"))
        assertEquals(GardenViewMode.PERSPECTIVE, GardenViewMode.fromNameOrDefault("UNKNOWN"))
        assertEquals(SlotNeighborhoodState.BAD, slotNeighborhoodState(hasGood = true, hasBad = true))
        assertEquals(SlotNeighborhoodState.GOOD, slotNeighborhoodState(hasGood = true, hasBad = false))
        assertEquals(SlotNeighborhoodState.NONE, slotNeighborhoodState(hasGood = false, hasBad = false))

        val focusReturn = GardenFocus(parcelId = "p2", row = 1, col = 2, entryId = null, openSheet = false)
        assertFalse(focusReturn.openSheet)
        val focusSaved = GardenFocus(parcelId = "p2", row = 1, col = 2, entryId = "diag_9")
        assertTrue(focusSaved.openSheet)
    }
}
