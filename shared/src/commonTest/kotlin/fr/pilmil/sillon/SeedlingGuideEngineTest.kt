package fr.pilmil.sillon

import fr.pilmil.sillon.data.SeedlingGuideCatalog
import fr.pilmil.sillon.data.VegetableCatalog
import fr.pilmil.sillon.engine.SeedlingFilter
import fr.pilmil.sillon.engine.SeedlingGuideEngine
import fr.pilmil.sillon.model.CotyledonShape
import fr.pilmil.sillon.model.SeedlingClassifierContract
import fr.pilmil.sillon.model.SeedlingKind
import fr.pilmil.sillon.model.SeedlingPhotoResult
import fr.pilmil.sillon.model.StemOrScentTrait
import fr.pilmil.sillon.model.TrueLeafTrait
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SeedlingGuideEngineTest {
    private val engine = SeedlingGuideEngine()

    @Test
    fun catalogCoversMainCropsAndCommonWeeds() {
        val crops = SeedlingGuideCatalog.ALL.filter { it.kind == SeedlingKind.CROP }
        val weeds = SeedlingGuideCatalog.ALL.filter { it.kind == SeedlingKind.WEED }
        assertTrue(crops.size >= 18)
        assertTrue(weeds.size >= 12)
        for (crop in crops) {
            assertNotNull(crop.vegetableId?.let(VegetableCatalog::getById), "Culture introuvable pour ${crop.id}")
        }
    }

    @Test
    fun filtersDistinguishCarrotFromFumitoryAndOnionFromGrass() {
        val aromaticLinear = engine.filter(
            SeedlingFilter(
                cotyledon = CotyledonShape.LINEAR,
                trueLeaf = TrueLeafTrait.FEATHERY,
                stemTrait = StemOrScentTrait.AROMATIC,
            ),
        )
        assertEquals(listOf("carotte"), aromaticLinear.map { it.id })

        val carrotConfusions = engine.confusableCounterparts("carotte").map { it.id }
        assertTrue("fumeterre" in carrotConfusions)

        val grassVsAllium = engine.filter(
            SeedlingFilter(
                cotyledon = CotyledonShape.SINGLE_BLADE,
                stemTrait = StemOrScentTrait.NEUTRAL,
            ),
        )
        assertEquals(listOf("chiendent"), grassVsAllium.map { it.id })
    }

    @Test
    fun genericCotyledonsFlagUncertaintyOnlyWhenCriterionActiveAndBeforeKindFilter() {
        val emptyFilter = SeedlingFilter()
        assertFalse(engine.isUncertain(emptyFilter, engine.filter(emptyFilter)))

        val filter = SeedlingFilter(cotyledon = CotyledonShape.LANCEOLATE)
        val matches = engine.filter(filter)
        assertTrue(engine.isUncertain(filter, matches))

        val cropOnlyFilter = SeedlingFilter(kind = SeedlingKind.CROP, cotyledon = CotyledonShape.LANCEOLATE)
        assertTrue(
            engine.isUncertain(cropOnlyFilter, engine.filter(cropOnlyFilter)),
            "Le filtre Culture ne doit pas masquer l'alerte face aux adventices sosies",
        )

        val rejected = SeedlingPhotoResult(
            profileId = SeedlingClassifierContract.REJECT_CLASS_ID,
            confidence = 0.42f,
        )
        assertTrue(rejected.isRejected)
    }
}
