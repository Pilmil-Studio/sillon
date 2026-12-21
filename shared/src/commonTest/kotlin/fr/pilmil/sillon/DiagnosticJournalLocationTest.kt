package fr.pilmil.sillon

import fr.pilmil.sillon.engine.DiagnosticJournalLocation
import fr.pilmil.sillon.model.FrostDate
import fr.pilmil.sillon.model.Garden
import fr.pilmil.sillon.model.Parcel
import fr.pilmil.sillon.model.ParcelType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DiagnosticJournalLocationTest {

    @Test
    fun formatLocationCombinesParcelAndSlotWhenBothPresent() {
        assertEquals(
            "Potager Nord · Emplacement Ligne 2, Carré 3",
            DiagnosticJournalLocation.formatLocation("Potager Nord", "Emplacement Ligne 2, Carré 3"),
        )
    }

    @Test
    fun formatLocationOmitsBlankOrMissingParcelName() {
        assertEquals(
            "Emplacement Ligne 1, Carré 1",
            DiagnosticJournalLocation.formatLocation("   ", "Emplacement Ligne 1, Carré 1"),
        )
        assertEquals(
            "Emplacement Ligne 1, Carré 1",
            DiagnosticJournalLocation.formatLocation(null, "Emplacement Ligne 1, Carré 1"),
        )
    }

    @Test
    fun parcelNameForResolvesParcelOrNull() {
        val garden = Garden(
            id = "g1",
            name = "Jardin",
            frostDate = FrostDate(5, 1),
            parcels = listOf(
                Parcel("p1", "  Carré Sud  ", ParcelType.RAISED_BED_SQUARES, 3, 3),
                Parcel("p2", "   ", ParcelType.RAISED_BED_SQUARES, 2, 2),
            ),
        )
        assertEquals("Carré Sud", DiagnosticJournalLocation.parcelNameFor(garden, "p1"))
        assertNull(DiagnosticJournalLocation.parcelNameFor(garden, "p2"))
        assertNull(DiagnosticJournalLocation.parcelNameFor(garden, "inconnue"))
        assertNull(DiagnosticJournalLocation.parcelNameFor(null, "p1"))
    }

    @Test
    fun formatFollowUpSubjectDistinguishesNeighborsInGrid() {
        val a = DiagnosticJournalLocation.formatFollowUpSubject(
            plantName = "Tomate",
            diseaseName = "Mildiou",
            parcelName = "Planche A",
            slotLabel = "Emplacement Ligne 1, Carré 1",
        )
        val b = DiagnosticJournalLocation.formatFollowUpSubject(
            plantName = "Tomate",
            diseaseName = "Mildiou",
            parcelName = "Planche A",
            slotLabel = "Emplacement Ligne 1, Carré 2",
        )
        assertEquals("Tomate (Mildiou) · Planche A · Emplacement Ligne 1, Carré 1", a)
        assertEquals("Tomate (Mildiou) · Planche A · Emplacement Ligne 1, Carré 2", b)
    }

    @Test
    fun formatFollowUpSubjectHandlesMissingDiseaseOrLocation() {
        assertEquals(
            "Tomate · Planche A · Emplacement Ligne 2, Carré 3",
            DiagnosticJournalLocation.formatFollowUpSubject(
                plantName = "Tomate",
                diseaseName = null,
                parcelName = "Planche A",
                slotLabel = "Emplacement Ligne 2, Carré 3",
            ),
        )
        assertEquals(
            "Tomate (Mildiou)",
            DiagnosticJournalLocation.formatFollowUpSubject(
                plantName = "Tomate",
                diseaseName = "Mildiou",
                parcelName = "Planche A",
                slotLabel = null,
            ),
        )
    }
}
