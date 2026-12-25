package fr.pilmil.sillon

import fr.pilmil.sillon.data.SeedSavingCatalog
import fr.pilmil.sillon.data.VegetableCatalog
import fr.pilmil.sillon.engine.SeedAutonomyEngine
import fr.pilmil.sillon.engine.SeedViabilityStatus
import fr.pilmil.sillon.model.FrostDate
import fr.pilmil.sillon.model.Garden
import fr.pilmil.sillon.model.Parcel
import fr.pilmil.sillon.model.ParcelSlot
import fr.pilmil.sillon.model.ParcelType
import fr.pilmil.sillon.model.PollinationType
import fr.pilmil.sillon.model.SeedDifficulty
import fr.pilmil.sillon.model.SeedLot
import fr.pilmil.sillon.model.SeedLotOrigin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SeedAutonomyAndCatalogTest {

    @Test
    fun everyVegetableHasCompleteSeedSavingProfile() {
        assertTrue(VegetableCatalog.ALL_VEGETABLES.isNotEmpty())
        for (veg in VegetableCatalog.ALL_VEGETABLES) {
            val profile = SeedSavingCatalog.forVegetable(veg)
            assertEquals(veg.id, profile.vegetableId)
            assertTrue(profile.viabilityYears in 1..6, veg.id)
            assertTrue(profile.minSeedPlants >= 1, veg.id)
            assertTrue(profile.isolationMeters >= 0, veg.id)
            assertTrue(profile.harvestStage.isNotBlank(), veg.id)
            assertTrue(profile.extractionMethod.isNotBlank(), veg.id)
            assertTrue(profile.storageTip.isNotBlank(), veg.id)
            assertTrue(profile.source.isNotBlank(), veg.id)
        }
    }

    @Test
    fun keyCropsHaveExpectedPollinationAndBiennialFlags() {
        val tomato = SeedSavingCatalog.getById("tomate")!!
        assertEquals(PollinationType.AUTOGAME, tomato.pollination)
        assertEquals(SeedDifficulty.FACILE, tomato.difficulty)
        assertFalse(tomato.isBiennial)

        val carrot = SeedSavingCatalog.getById("carotte")!!
        assertEquals(PollinationType.ALLOGAME, carrot.pollination)
        assertEquals(SeedDifficulty.EXIGEANT, carrot.difficulty)
        assertTrue(carrot.isBiennial)

        val potato = SeedSavingCatalog.getById("pomme_de_terre")!!
        assertEquals(PollinationType.VEGETATIVE, potato.pollination)
    }

    @Test
    fun viabilityAssessmentCoversAllStatusesAndBoundaryYears() {
        // Tomate : 4 ans de durée germinative
        val fresh = SeedLot("s1", "tomate", "Saint-Pierre", harvestYear = 2025)
        assertEquals(SeedViabilityStatus.FRESH, SeedAutonomyEngine.evaluateViability(fresh, 2026).status)
        assertEquals(SeedViabilityStatus.FRESH, SeedAutonomyEngine.evaluateViability(fresh, 2027).status)
        assertEquals(SeedViabilityStatus.USE_SOON, SeedAutonomyEngine.evaluateViability(fresh, 2028).status)
        assertEquals(SeedViabilityStatus.TEST_GERMINATION, SeedAutonomyEngine.evaluateViability(fresh, 2029).status)
        assertEquals(SeedViabilityStatus.EXPIRED, SeedAutonomyEngine.evaluateViability(fresh, 2030).status)

        // Année de récolte future ne donne pas d'âge négatif
        val future = SeedAutonomyEngine.evaluateViability(fresh, 2024)
        assertEquals(0, future.ageYears)
        assertEquals(SeedViabilityStatus.FRESH, future.status)
    }

    @Test
    fun gardenAutonomyComputesCoverageEasyCropsAndResowAlerts() {
        val garden = Garden(
            id = "g1",
            name = "Mon potager",
            frostDate = FrostDate(5, 15),
            parcels = listOf(
                Parcel(
                    id = "p1",
                    name = "Carré 1",
                    type = ParcelType.RAISED_BED_SQUARES,
                    rows = 2,
                    cols = 2,
                    slots = listOf(
                        ParcelSlot(0, 0, "tomate", seedBearing = true),
                        ParcelSlot(0, 1, "haricot_nain", seedBearing = false),
                        ParcelSlot(1, 0, "carotte", seedBearing = false),
                        ParcelSlot(1, 1, "oignon", seedBearing = false),
                    ),
                ),
            ),
            seedLots = listOf(
                SeedLot("l1", "tomate", "Saint-Pierre", harvestYear = 2025, origin = SeedLotOrigin.HARVESTED),
                // Oignon a une durée germinative d'1 an -> en 2026 (1 an) remaining=0 -> TEST_GERMINATION (still active, not EXPIRED)
                // En 2027 (2 ans) remaining=-1 -> EXPIRED (ne compte plus comme couverture active)
                SeedLot("l2", "oignon", "Jaune", harvestYear = 2024, origin = SeedLotOrigin.BOUGHT),
            ),
        )

        val autonomy = SeedAutonomyEngine.analyze(garden, currentYear = 2026)
        assertEquals(4, autonomy.plantedVegetableIds.size)
        assertEquals(setOf("tomate"), autonomy.coveredBySavedSeeds)
        assertEquals(25, autonomy.autonomyPercent)
        assertEquals(1, autonomy.seedBearingSlots)
        // haricot_nain est FACILE et non couvert ; carotte/oignon sont EXIGEANT
        assertEquals(setOf("haricot_nain"), autonomy.easyToSavePlanted)
        assertEquals(1, autonomy.lotsToResowSoon.size)
        assertEquals("l2", autonomy.lotsToResowSoon.single().lot.id)
    }

    @Test
    fun emptyGardenHasZeroAutonomy() {
        val empty = Garden("g0", "Vide", FrostDate(5, 1))
        val autonomy = SeedAutonomyEngine.analyze(empty, 2026)
        assertEquals(0, autonomy.autonomyPercent)
        assertTrue(autonomy.plantedVegetableIds.isEmpty())
        assertTrue(autonomy.lotsToResowSoon.isEmpty())
    }
}
