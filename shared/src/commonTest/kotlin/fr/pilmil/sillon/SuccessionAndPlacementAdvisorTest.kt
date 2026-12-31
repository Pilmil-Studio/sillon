package fr.pilmil.sillon

import fr.pilmil.sillon.data.VegetableCatalog
import fr.pilmil.sillon.engine.PlacementCompanionVerdict
import fr.pilmil.sillon.engine.SuccessionAndPlacementAdvisor
import fr.pilmil.sillon.engine.SuccessionReason
import fr.pilmil.sillon.model.BotanicalFamily
import fr.pilmil.sillon.model.Climate
import fr.pilmil.sillon.model.CropHistoryEntry
import fr.pilmil.sillon.model.DiagnosticJournalEntry
import fr.pilmil.sillon.model.JournalStatus
import fr.pilmil.sillon.model.Parcel
import fr.pilmil.sillon.model.ParcelSlot
import fr.pilmil.sillon.model.ParcelType
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SuccessionAndPlacementAdvisorTest {
    @Test
    fun livePlacementDetectsGoodAndAvoidNeighborsWithPriority() {
        val parcel = Parcel(
            id = "p1",
            name = "Carré 1",
            type = ParcelType.RAISED_BED_SQUARES,
            rows = 3,
            cols = 3,
            slots = listOf(
                // bon voisin tomate
                ParcelSlot(0, 1, "basilic"),
                // mauvais voisin tomate
                ParcelSlot(1, 0, "fenouil"),
            ),
        )

        val feedback = SuccessionAndPlacementAdvisor.evaluatePlacement(
            candidate = VegetableCatalog.TOMATE,
            parcel = parcel,
            row = 1,
            col = 1,
            targetYear = 2026,
            history = emptyList(),
        )
        assertEquals(PlacementCompanionVerdict.AVOID, feedback.verdict)
        assertTrue(feedback.neighborInteractions.any { it.neighbor.id == "basilic" && it.verdict == PlacementCompanionVerdict.FAVORABLE })
        assertTrue(feedback.neighborInteractions.any { it.neighbor.id == "fenouil" && it.verdict == PlacementCompanionVerdict.AVOID })

        val spacing = SuccessionAndPlacementAdvisor.spacingGuideFor(VegetableCatalog.RADIS)
        assertEquals(16, spacing.plantsPerSquare)
        assertEquals(4, spacing.gridRows)
        assertEquals(4, spacing.gridCols)
        assertFalse(spacing.needsMultipleSquares)

        val squashSpacing = SuccessionAndPlacementAdvisor.spacingGuideFor(VegetableCatalog.COURGETTE)
        assertTrue(squashSpacing.needsMultipleSquares)
    }

    @Test
    fun successionExcludesFourYearRotationConflictsAndSoilDiseases() {
        val parcel = Parcel(
            id = "p1",
            name = "Planche A",
            type = ParcelType.RAISED_BED_SQUARES,
            rows = 2,
            cols = 2,
            slots = listOf(ParcelSlot(0, 0, "haricot_nain")),
        )
        val history = listOf(
            CropHistoryEntry("p1", 0, 1, 2024, BotanicalFamily.BRASSICACEAE, "chou_pomme"),
        )
        val journal = listOf(
            DiagnosticJournalEntry(
                id = "j1",
                parcelId = "p1",
                row = 0,
                col = 1,
                vegetableId = "tomate",
                diseaseId = "mildiou",
                noticedOn = LocalDate(2025, 7, 10),
                status = JournalStatus.BETTER,
            ),
        )

        val report = SuccessionAndPlacementAdvisor.suggestSuccessors(
            parcel = parcel,
            row = 0,
            col = 1,
            targetYear = 2026,
            history = history,
            journal = journal,
            limit = 10,
        )

        assertTrue(report.excludedByRotationOrDisease > 0)
        val ids = report.recommendations.map { it.vegetable.id }
        assertFalse("tomate" in ids, "Tomate doit être exclue (mildiou persistant 3 ans)")
        assertFalse("chou_pomme" in ids, "Chou doit être exclu (pause brassicacées 4 ans)")
    }

    @Test
    fun successionAfterLegumePrioritizesHeavyFeeders() {
        val parcel = Parcel(
            id = "p2",
            name = "Carré Fabacées",
            type = ParcelType.RAISED_BED_SQUARES,
            rows = 2,
            cols = 2,
            slots = emptyList(),
        )
        val history = listOf(
            CropHistoryEntry("p2", 0, 0, 2025, BotanicalFamily.FABACEAE, "haricot_nain"),
        )
        val report = SuccessionAndPlacementAdvisor.suggestSuccessors(
            parcel = parcel,
            row = 0,
            col = 0,
            targetYear = 2026,
            history = history,
            limit = 8,
        )
        assertTrue(report.recommendations.isNotEmpty())
        assertTrue(
            report.recommendations.any { SuccessionReason.AFTER_NITROGEN_FIXER in it.reasons },
            "Une culture gourmande après légumineuse doit être recommandée",
        )
    }

    @Test
    fun successionIncludesCurrentCropAndSameYearHistoryAndFiltersByClimate() {
        val parcel = Parcel(
            id = "p3",
            name = "Planche Solanacées",
            type = ParcelType.RAISED_BED_SQUARES,
            rows = 2,
            cols = 2,
            slots = listOf(ParcelSlot(0, 0, "tomate")),
        )
        val sameYearHistory = listOf(
            CropHistoryEntry("p3", 0, 1, 2026, BotanicalFamily.BRASSICACEAE, "chou_pomme"),
        )

        val onTomatoSlot = SuccessionAndPlacementAdvisor.suggestSuccessors(
            parcel = parcel,
            row = 0,
            col = 0,
            targetYear = 2026,
            history = emptyList(),
            limit = 40,
            climate = Climate.TEMPERATE,
        )
        val tomatoIds = onTomatoSlot.recommendations.map { it.vegetable.id }
        assertFalse("aubergine" in tomatoIds, "Aubergine doit être exclue après tomate en place")
        assertFalse("poivron" in tomatoIds, "Poivron doit être exclu après tomate en place")
        assertFalse("chouchou" in tomatoIds, "Culture tropicale exclue en climat tempéré")
        assertFalse("igname" in tomatoIds, "Culture tropicale exclue en climat tempéré")

        val onClearedBrassicaSlot = SuccessionAndPlacementAdvisor.suggestSuccessors(
            parcel = parcel,
            row = 0,
            col = 1,
            targetYear = 2026,
            history = sameYearHistory,
            limit = 40,
            climate = Climate.TEMPERATE,
        )
        val brassicaIds = onClearedBrassicaSlot.recommendations.map { it.vegetable.id }
        assertFalse("brocoli" in brassicaIds, "Brocoli doit être exclu après chou retiré dans l'année")
    }
}
