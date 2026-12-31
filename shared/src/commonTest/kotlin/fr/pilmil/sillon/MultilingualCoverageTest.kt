package fr.pilmil.sillon

import fr.pilmil.sillon.data.DiseaseCatalog
import fr.pilmil.sillon.data.HardinessZoneCatalog
import fr.pilmil.sillon.data.SeedlingGuideCatalog
import fr.pilmil.sillon.data.SupportedLocale
import fr.pilmil.sillon.data.VegetableCatalog
import fr.pilmil.sillon.data.localizedAdvice6
import fr.pilmil.sillon.data.localizedLabel6
import fr.pilmil.sillon.data.localizedName6
import fr.pilmil.sillon.data.localizedSummary6
import fr.pilmil.sillon.data.resolveSupportedLocale
import fr.pilmil.sillon.engine.GrowthStage
import fr.pilmil.sillon.engine.RotationSeverity
import fr.pilmil.sillon.model.BotanicalFamily
import fr.pilmil.sillon.model.Climate
import fr.pilmil.sillon.model.GrowingEnvironment
import fr.pilmil.sillon.model.LightSource
import fr.pilmil.sillon.model.LocalWeather
import fr.pilmil.sillon.model.NutrientRequirement
import fr.pilmil.sillon.model.Orientation
import fr.pilmil.sillon.model.ParcelType
import fr.pilmil.sillon.model.PathogenType
import fr.pilmil.sillon.model.PlantOrgan
import fr.pilmil.sillon.model.SunExposure
import fr.pilmil.sillon.model.WaterNeed
import fr.pilmil.sillon.model.WindExposure
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class MultilingualCoverageTest {
    private val locales = listOf("fr", "en", "de", "es", "it", "nl")

    @Test
    fun localeResolutionHandlesRegions() {
        assertEquals(SupportedLocale.FR, resolveSupportedLocale("fr-FR"))
        assertEquals(SupportedLocale.DE, resolveSupportedLocale("de-AT"))
        assertEquals(SupportedLocale.ES, resolveSupportedLocale("es_MX"))
        assertEquals(SupportedLocale.IT, resolveSupportedLocale("it-CH"))
        assertEquals(SupportedLocale.NL, resolveSupportedLocale("nl-BE"))
        assertEquals(SupportedLocale.EN, resolveSupportedLocale("pt-BR"))
    }

    @Test
    fun allVegetablesAreTranslatedInSixLanguages() {
        for (veg in VegetableCatalog.ALL_VEGETABLES) {
            val frAdvice = veg.localizedAdvice6("fr")
            for (lang in locales) {
                val name = veg.localizedName6(lang)
                val advice = veg.localizedAdvice6(lang)
                assertTrue(name.isNotBlank(), "Nom vide pour ${veg.id} ($lang)")
                assertTrue(advice.isNotBlank(), "Conseil vide pour ${veg.id} ($lang)")
                if (lang != "fr") {
                    assertNotEquals(frAdvice, advice, "Conseil resté en français pour ${veg.id} ($lang)")
                }
            }
        }
    }

    @Test
    fun allDiseasesFamiliesAndEnumsAreTranslatedInSixLanguages() {
        for (disease in DiseaseCatalog.ALL_DISEASES) {
            for (lang in locales) {
                assertTrue(disease.localizedName6(lang).isNotBlank(), "Maladie sans nom : ${disease.id} ($lang)")
                assertTrue(disease.localizedSummary6(lang).isNotBlank(), "Maladie sans résumé : ${disease.id} ($lang)")
            }
        }
        for (family in BotanicalFamily.entries) {
            for (lang in locales) {
                assertTrue(family.localizedLabel6(lang).isNotBlank(), "Famille sans libellé : $family ($lang)")
            }
        }
        for (lang in locales) {
            WaterNeed.entries.forEach { assertTrue(it.localizedLabel6(lang).isNotBlank()) }
            SunExposure.entries.forEach { assertTrue(it.localizedLabel6(lang).isNotBlank()) }
            PlantOrgan.entries.forEach { assertTrue(it.localizedLabel6(lang).isNotBlank()) }
            PathogenType.entries.forEach { assertTrue(it.localizedLabel6(lang).isNotBlank()) }
            GrowthStage.entries.forEach { assertTrue(it.localizedLabel6(lang).isNotBlank()) }
            ParcelType.entries.forEach { assertTrue(it.localizedLabel6(lang).isNotBlank()) }
            Orientation.entries.forEach { assertTrue(it.localizedLabel6(lang).isNotBlank()) }
            WindExposure.entries.forEach { assertTrue(it.localizedLabel6(lang).isNotBlank()) }
            LightSource.entries.forEach { assertTrue(it.localizedLabel6(lang).isNotBlank()) }
            GrowingEnvironment.entries.forEach { assertTrue(it.localizedLabel6(lang).isNotBlank()) }
            LocalWeather.entries.forEach { assertTrue(it.localizedLabel6(lang).isNotBlank()) }
            RotationSeverity.entries.forEach { assertTrue(it.localizedLabel6(lang).isNotBlank()) }
            Climate.entries.forEach { assertTrue(it.localizedLabel6(lang).isNotBlank()) }
            NutrientRequirement.entries.forEach { assertTrue(it.localizedLabel6(lang).isNotBlank()) }
        }
    }

    @Test
    fun hardinessZonesAndSeedlingProfilesCoverAllSixLanguages() {
        assertTrue(HardinessZoneCatalog.ALL.size >= 15)
        for (zone in HardinessZoneCatalog.ALL) {
            for (lang in locales) {
                assertTrue(zone.localizedRegions(lang).isNotBlank(), "Région vide pour ${zone.code} ($lang)")
            }
        }
        assertEquals("7a", HardinessZoneCatalog.byCode("7A")?.code)
        assertEquals("5b", HardinessZoneCatalog.byCode("5b")?.code)
        val frostDays = HardinessZoneCatalog.ALL.map { it.medianLastFrost.month * 31 + it.medianLastFrost.day }
        assertEquals(frostDays.sortedDescending(), frostDays, "Les dates indicatives doivent progresser des zones froides aux douces")

        for (profile in SeedlingGuideCatalog.ALL) {
            for (lang in locales) {
                assertTrue(profile.localizedName(lang).isNotBlank(), "Plantule sans nom : ${profile.id} ($lang)")
                assertTrue(profile.localizedTip(lang).isNotBlank(), "Plantule sans astuce : ${profile.id} ($lang)")
            }
        }
    }
}
