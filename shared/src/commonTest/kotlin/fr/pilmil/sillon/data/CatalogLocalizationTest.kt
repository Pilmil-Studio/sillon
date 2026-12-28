package fr.pilmil.sillon.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CatalogLocalizationTest {

    @Test
    fun allVegetablesHaveEnglishNameAndAdvice() {
        val missing = mutableListOf<String>()
        for (veg in VegetableCatalog.ALL_VEGETABLES) {
            val enName = veg.localizedName("en")
            val enAdvice = veg.localizedAdvice("en")
            if (enName.isBlank() || enAdvice.isBlank()) {
                missing += veg.id
            }
            assertTrue(
                VEGETABLE_EN.containsKey(veg.id),
                "Missing English translation for vegetable ${veg.id}",
            )
            assertEquals(veg.name, veg.localizedName("fr"))
            assertEquals(veg.advice, veg.localizedAdvice("fr"))
        }
        assertTrue(missing.isEmpty(), "Blank English vegetable entries: $missing")
    }

    @Test
    fun allCompanionRelationsHaveEnglishRationale() {
        val missing = mutableListOf<String>()
        for (veg in VegetableCatalog.ALL_VEGETABLES) {
            for (rel in veg.goodCompanions + veg.badCompanions) {
                val key = veg.id to rel.targetPlantId
                if (COMPANION_RATIONALE_EN[key].isNullOrBlank()) {
                    missing += "${veg.id}->${rel.targetPlantId}"
                }
            }
        }
        assertTrue(missing.isEmpty(), "Missing English companion rationales: $missing")
    }

    @Test
    fun allDiseasesHaveCompleteEnglishFields() {
        for (disease in DiseaseCatalog.ALL_DISEASES) {
            assertTrue(DISEASE_EN.containsKey(disease.id), "Missing English translation for disease ${disease.id}")
            assertTrue(disease.localizedName("en").isNotBlank(), "Blank English name for ${disease.id}")
            assertEquals(disease.symptoms.size, disease.localizedSymptoms("en").size, "Symptoms mismatch for ${disease.id}")
            assertEquals(disease.causes.size, disease.localizedCauses("en").size, "Causes mismatch for ${disease.id}")
            assertEquals(disease.organicRemedies.size, disease.localizedOrganicRemedies("en").size, "Remedies mismatch for ${disease.id}")
            assertEquals(disease.preventiveMeasures.size, disease.localizedPreventiveMeasures("en").size, "Prevention mismatch for ${disease.id}")
            assertEquals(disease.name, disease.localizedName("fr"))
        }
    }

    @Test
    fun allVegetablesHaveEnglishSeedSavingAdvice() {
        for (veg in VegetableCatalog.ALL_VEGETABLES) {
            val profile = SeedSavingCatalog.forVegetable(veg)
            val enStage = profile.localizedHarvestStage("en")
            val enMethod = profile.localizedExtractionMethod("en")
            val enTip = profile.localizedStorageTip("en")
            assertTrue(enStage.isNotBlank() && enStage != profile.harvestStage, "${veg.id} harvestStage not localized")
            assertTrue(enMethod.isNotBlank() && enMethod != profile.extractionMethod, "${veg.id} extractionMethod not localized")
            assertTrue(enTip.isNotBlank() && enTip != profile.storageTip, "${veg.id} storageTip not localized")
            assertEquals(profile.harvestStage, profile.localizedHarvestStage("fr"))
        }
        val zucchini = SeedSavingCatalog.getById("courgette")!!
        assertTrue(zucchini.localizedHarvestStage("en").contains("toxic", ignoreCase = true))
    }

    @Test
    fun nonFrenchLocalesFallBackToEnglishCatalog() {
        val tomato = VegetableCatalog.TOMATE
        assertEquals("Tomato", tomato.localizedName("en"))
        assertEquals("Tomato", tomato.localizedName("de"))
        assertEquals("Tomate", tomato.localizedName("fr"))
        assertEquals("Tomate", tomato.localizedName("fr-FR"))
    }
}
