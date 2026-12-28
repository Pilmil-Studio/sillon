package fr.pilmil.sillon

import fr.pilmil.sillon.data.CompanionEvidenceFilter
import fr.pilmil.sillon.data.DiseaseCatalog
import fr.pilmil.sillon.data.GardenCodec
import fr.pilmil.sillon.data.InternationalFrostCatalog
import fr.pilmil.sillon.data.ParcelTemplates
import fr.pilmil.sillon.data.VegetableCatalog
import fr.pilmil.sillon.engine.CompanionEngine
import fr.pilmil.sillon.engine.DashboardPlanner
import fr.pilmil.sillon.engine.DiagnosticContext
import fr.pilmil.sillon.engine.DiagnosticEngine
import fr.pilmil.sillon.engine.LocalWeatherCsvImporter
import fr.pilmil.sillon.engine.RotationEngine
import fr.pilmil.sillon.model.BotanicalFamily
import fr.pilmil.sillon.model.CropHistoryEntry
import fr.pilmil.sillon.model.FrostDate
import fr.pilmil.sillon.model.Garden
import fr.pilmil.sillon.model.HarvestLogEntry
import fr.pilmil.sillon.model.HarvestRating
import fr.pilmil.sillon.model.LocalWeather
import fr.pilmil.sillon.model.Parcel
import fr.pilmil.sillon.model.ParcelSlot
import fr.pilmil.sillon.model.ParcelType
import fr.pilmil.sillon.model.SeedLot
import fr.pilmil.sillon.model.SeedlingStage
import fr.pilmil.sillon.model.SeedlingTray
import fr.pilmil.sillon.model.SoilType
import fr.pilmil.sillon.model.WateringSystem
import kotlinx.datetime.LocalDate
import kotlin.test.assertNull
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class PersonalizationAndRetentionTest {

    @Test
    fun parcelTemplatesHaveValidVegetableIdsAndNoAntagonisms() {
        val companion = CompanionEngine()
        ParcelTemplates.ALL.forEach { template ->
            val parcel = template.instantiate("test_${template.id}")
            assertTrue(parcel.slots.isNotEmpty())
            parcel.slots.forEach { slot ->
                assertNotNull(VegetableCatalog.getById(slot.vegetableId!!), "Missing veg ${slot.vegetableId}")
            }
            val eval = companion.evaluateParcel(parcel)
            assertFalse(eval.hasAntagonisms, "Template ${template.id} should not have antagonisms: ${eval.antagonisms}")
        }
    }

    @Test
    fun gardenCodecMigratesV3AndRoundTripsV4AndParcel() {
        val v3Json = """
            {
              "schemaVersion": 3,
              "id": "g1",
              "name": "Jardin v3",
              "frostDate": { "month": 5, "day": 10 },
              "parcels": []
            }
        """.trimIndent()
        val migrated = GardenCodec.decodeAndValidate(v3Json)
        assertEquals(WateringSystem.MANUAL, migrated.wateringSystem)
        assertNull(migrated.rotationYears)
        assertTrue(migrated.seedlingTrays.isEmpty())
        assertTrue(migrated.harvestLog.isEmpty())

        val v5Garden = migrated.copy(
            soilType = SoilType.SANDY,
            wateringSystem = WateringSystem.OLLA,
            hasShelterWeeksGain = 2,
            rotationYears = 5,
            seedLots = listOf(SeedLot("sl1", "radis", harvestYear = 2025)),
            seedlingTrays = listOf(SeedlingTray("st1", "tomate", sownDateEpochDay = 20000L, stage = SeedlingStage.READY_TO_TRANSPLANT)),
            harvestLog = listOf(HarvestLogEntry("h1", "p1", 0, 0, "radis", 2026, 20100L, HarvestRating.ABUNDANT)),
        )
        val encoded = GardenCodec.encode(v5Garden)
        val decoded = GardenCodec.decodeAndValidate(encoded)
        assertEquals(SoilType.SANDY, decoded.soilType)
        assertEquals(WateringSystem.OLLA, decoded.wateringSystem)
        assertEquals(2, decoded.hasShelterWeeksGain)
        assertEquals(5, decoded.rotationYears)
        assertEquals(1, decoded.seedLots.size)
        assertEquals(1, decoded.seedlingTrays.size)
        assertEquals(1, decoded.harvestLog.size)

        val parcel = ParcelTemplates.BEGINNER_SQUARE.instantiate("p_share")
        val parcelEncoded = GardenCodec.encodeParcel(parcel)
        val parcelDecoded = GardenCodec.decodeAndValidateParcel(parcelEncoded)
        assertEquals(parcel.name, parcelDecoded.name)
        assertEquals(parcel.slots.size, parcelDecoded.slots.size)
    }

    @Test
    fun v4FileKeepsItsSeedBankAndDropsFieldsUnknownToV4() {
        val json = """
            {"schemaVersion":4,"id":"g","name":"v4","frostDate":{"month":5,"day":10},"parcels":[],
             "seedLots":[{"id":"sl1","vegetableId":"radis","harvestYear":2025}],
             "rotationYears":9,"seedlingTrays":"illisible"}
        """.trimIndent()
        val garden = GardenCodec.decodeAndValidate(json)
        assertEquals(1, garden.seedLots.size)
        assertNull(garden.rotationYears)
        assertTrue(garden.seedlingTrays.isEmpty())
    }

    @Test
    fun dashboardPlannerUsesShelterSoilWateringAndRetentionModules() {
        val garden = Garden(
            id = "g",
            name = "Test",
            frostDate = FrostDate(5, 15),
            soilType = SoilType.SANDY,
            wateringSystem = WateringSystem.OLLA,
            hasShelterWeeksGain = 2,
            localWeather = LocalWeather.HEATWAVE,
            seedlingTrays = listOf(SeedlingTray("t1", "tomate", sownDateEpochDay = 20000L, stage = SeedlingStage.READY_TO_TRANSPLANT)),
        )
        val plan = DashboardPlanner.plan(
            garden = garden,
            today = LocalDate(2026, 5, 1),
            enableStaggeredSowing = true,
        )
        assertTrue(plan.wateringReminderNote?.contains("Sol sableux") == true)
        assertTrue(plan.wateringReminderNote?.contains("Oyas") == true)
        assertTrue(plan.wateringReminderNote?.contains("Canicule") == true)
    }

    @Test
    fun rotationEngineRespectsPerennialParcelsAndCustomYears() {
        val engine = RotationEngine()
        val perennialParcel = Parcel(
            id = "p_per",
            name = "Vivaces",
            type = ParcelType.RAISED_BED_SQUARES,
            rows = 1,
            cols = 1,
            slots = listOf(ParcelSlot(0, 0, "tomate")),
            isPerennial = true,
        )
        val history = listOf(CropHistoryEntry("p_per", 0, 0, 2025, BotanicalFamily.SOLANACEAE, "tomate"))
        assertTrue(engine.evaluateParcel(perennialParcel, 2026, history).isEmpty())

        val annualParcel = perennialParcel.copy(isPerennial = false)
        val conflicts = engine.evaluateParcel(annualParcel, 2026, history, customRotationYears = 5)
        assertTrue(conflicts.isNotEmpty())
        assertEquals(5, conflicts.first().requiredPauseYears)
    }

    @Test
    fun companionEvidenceFilterAndDiseaseCarryoverAndWeatherCsvWork() {
        val companion = CompanionEngine()
        val tomate = VegetableCatalog.getById("tomate")!!
        val carotte = VegetableCatalog.getById("carotte")!!
        // Tomate + Carotte est de niveau TRADITION
        assertTrue(companion.evaluatePair(tomate, carotte, CompanionEvidenceFilter.ALL_WITH_BADGE).isBeneficial)
        assertFalse(companion.evaluatePair(tomate, carotte, CompanionEvidenceFilter.SCIENTIFIC_ONLY).isBeneficial)

        val hernie = DiseaseCatalog.getById("hernie_chou")
        assertNotNull(hernie)
        assertEquals(7, hernie.soilCarryover?.years)
        assertEquals(2, DiseaseCatalog.getById("anthracnose")?.soilCarryover?.years)
        assertEquals(3, DiseaseCatalog.getById("mouche_carotte")?.soilCarryover?.years)

        val csv = """
            date;tmin;tmax;humidity
            2026-07-10;18.5;33.0;40
            2026-07-11;19.0;34.5;38
        """.trimIndent()
        val summary = LocalWeatherCsvImporter.parse(csv)
        assertNotNull(summary)
        assertEquals(2, summary.rowCount)
        assertEquals(LocalWeather.HEATWAVE, summary.suggestedWeather)
        assertFalse(summary.frostDetected)

        assertTrue(InternationalFrostCatalog.search("Berlin").isNotEmpty())

        val diag = DiagnosticEngine().rankCauses(
            context = DiagnosticContext("p1", "Carré", 0, 0, tomate, null, LocalDate(2026, 7, 15), null, null),
            localWeather = LocalWeather.RAINY,
        )
        assertTrue(diag.likely.first().id in setOf("mildiou", "alternariose", "botrytis"))
    }
}
