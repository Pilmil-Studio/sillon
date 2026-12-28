package fr.pilmil.sillon

import fr.pilmil.sillon.data.GardenCodec
import fr.pilmil.sillon.data.GardenValidationException
import fr.pilmil.sillon.model.FrostDate
import fr.pilmil.sillon.model.Garden
import fr.pilmil.sillon.model.Parcel
import fr.pilmil.sillon.model.ParcelSlot
import fr.pilmil.sillon.model.ParcelType
import fr.pilmil.sillon.model.SeedLot
import fr.pilmil.sillon.model.SeedLotOrigin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GardenCodecV4Test {

    @Test
    fun roundTripPreservesSeedLotsAndSeedBearingSlots() {
        val garden = Garden(
            id = "g1",
            name = "Autonomie",
            frostDate = FrostDate(5, 10),
            parcels = listOf(
                Parcel(
                    id = "p1",
                    name = "Carré",
                    type = ParcelType.RAISED_BED_SQUARES,
                    rows = 2,
                    cols = 2,
                    slots = listOf(ParcelSlot(0, 0, "tomate", seedBearing = true)),
                ),
            ),
            seedLots = listOf(
                SeedLot(
                    id = "seed-1",
                    vegetableId = "tomate",
                    varietyName = "Saint-Pierre",
                    harvestYear = 2026,
                    quantityNote = "1 bocal",
                    origin = SeedLotOrigin.HARVESTED,
                    parcelId = "p1",
                    germinationRatePercent = 92,
                ),
            ),
        )

        val encoded = GardenCodec.encode(garden)
        val decoded = GardenCodec.decodeAndValidate(encoded)
        assertEquals(garden.seedLots, decoded.seedLots)
        assertTrue(decoded.parcels.single().slots.single().seedBearing)
    }

    @Test
    fun v3DocumentWithoutSeedLotsDecodesWithDefaultsAndStripsForgedV4Fields() {
        val v3Json = """
            {
              "schemaVersion": 3,
              "id": "g3",
              "name": "Ancien v3",
              "frostDate": {"month": 5, "day": 15},
              "parcels": [
                {
                  "id": "p1",
                  "name": "Carré",
                  "type": "RAISED_BED_SQUARES",
                  "rows": 2,
                  "cols": 2,
                  "slots": [{"row": 0, "col": 0, "vegetableId": "oeillet_d_inde", "seedBearing": true}]
                }
              ],
              "seedLots": [
                {"id": "forged", "vegetableId": "tomate", "harvestYear": 2025}
              ]
            }
        """.trimIndent()

        val decoded = GardenCodec.decodeAndValidate(v3Json)
        assertTrue(decoded.seedLots.isEmpty())
        assertEquals("tagete", decoded.parcels.single().slots.single().vegetableId)
        assertFalse(decoded.parcels.single().slots.single().seedBearing)
    }

    @Test
    fun validationRejectsInvalidSeedLots() {
        val base = Garden("g1", "Test", FrostDate(5, 1))

        val duplicateIds = base.copy(
            seedLots = listOf(
                SeedLot("dup", "tomate", harvestYear = 2025),
                SeedLot("dup", "laitue", harvestYear = 2025),
            ),
        )
        assertFailsWith<GardenValidationException> { GardenCodec.validate(duplicateIds) }

        val badYear = base.copy(seedLots = listOf(SeedLot("s1", "tomate", harvestYear = 1980)))
        assertFailsWith<GardenValidationException> { GardenCodec.validate(badYear) }

        val badVeg = base.copy(seedLots = listOf(SeedLot("s1", "plante_inexistante", harvestYear = 2025)))
        assertFailsWith<GardenValidationException> { GardenCodec.validate(badVeg) }

        val badGermination = base.copy(
            seedLots = listOf(SeedLot("s1", "tomate", harvestYear = 2025, germinationRatePercent = 120)),
        )
        assertFailsWith<GardenValidationException> { GardenCodec.validate(badGermination) }

        val tooLongVariety = base.copy(
            seedLots = listOf(SeedLot("s1", "tomate", varietyName = "a".repeat(121), harvestYear = 2025)),
        )
        assertFailsWith<GardenValidationException> { GardenCodec.validate(tooLongVariety) }

        val tooLongQuantity = base.copy(
            seedLots = listOf(SeedLot("s1", "tomate", quantityNote = "b".repeat(81), harvestYear = 2025)),
        )
        assertFailsWith<GardenValidationException> { GardenCodec.validate(tooLongQuantity) }

        val tooLongNotes = base.copy(
            seedLots = listOf(SeedLot("s1", "tomate", notes = "c".repeat(501), harvestYear = 2025)),
        )
        assertFailsWith<GardenValidationException> { GardenCodec.validate(tooLongNotes) }
    }
}
