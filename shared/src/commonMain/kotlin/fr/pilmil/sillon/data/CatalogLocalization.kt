package fr.pilmil.sillon.data

import fr.pilmil.sillon.engine.Growth
import fr.pilmil.sillon.engine.GrowthStage
import fr.pilmil.sillon.engine.RotationSeverity
import fr.pilmil.sillon.model.BotanicalFamily
import fr.pilmil.sillon.model.Climate
import fr.pilmil.sillon.model.CompanionRelation
import fr.pilmil.sillon.model.Disease
import fr.pilmil.sillon.model.GrowingEnvironment
import fr.pilmil.sillon.model.LightSource
import fr.pilmil.sillon.model.LocalWeather
import fr.pilmil.sillon.model.NutrientRequirement
import fr.pilmil.sillon.model.Orientation
import fr.pilmil.sillon.model.ParcelType
import fr.pilmil.sillon.model.PathogenType
import fr.pilmil.sillon.model.PlantOrgan
import fr.pilmil.sillon.model.SeedSavingProfile
import fr.pilmil.sillon.model.SunExposure
import fr.pilmil.sillon.model.Vegetable
import fr.pilmil.sillon.model.WaterNeed
import fr.pilmil.sillon.model.WindExposure

/** Code de langue ISO-639 courant de l'appareil (« fr », « en », « de »...). */
expect fun currentLanguageCode(): String

internal fun usesEnglishCatalog(languageCode: String = currentLanguageCode()): Boolean =
    !languageCode.lowercase().startsWith("fr")

fun Vegetable.localizedName(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) name else VEGETABLE_EN[id]?.name ?: name

fun Vegetable.localizedAdvice(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) advice else VEGETABLE_EN[id]?.advice ?: advice

fun CompanionRelation.localizedRationale(
    ownerVegetableId: String,
    languageCode: String = currentLanguageCode(),
): String =
    if (!usesEnglishCatalog(languageCode)) {
        rationale
    } else {
        COMPANION_RATIONALE_EN[ownerVegetableId to targetPlantId] ?: rationale
    }

fun Disease.localizedName(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) name else DISEASE_EN[id]?.name ?: name

fun Disease.localizedSymptoms(languageCode: String = currentLanguageCode()): List<String> =
    if (!usesEnglishCatalog(languageCode)) symptoms else DISEASE_EN[id]?.symptoms ?: symptoms

fun Disease.localizedCauses(languageCode: String = currentLanguageCode()): List<String> =
    if (!usesEnglishCatalog(languageCode)) causes else DISEASE_EN[id]?.causes ?: causes

fun Disease.localizedOrganicRemedies(languageCode: String = currentLanguageCode()): List<String> =
    if (!usesEnglishCatalog(languageCode)) organicRemedies else DISEASE_EN[id]?.organicRemedies ?: organicRemedies

fun Disease.localizedPreventiveMeasures(languageCode: String = currentLanguageCode()): List<String> =
    if (!usesEnglishCatalog(languageCode)) preventiveMeasures else DISEASE_EN[id]?.preventiveMeasures ?: preventiveMeasures

fun WaterNeed.localizedLabel(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) {
        frenchLabel
    } else {
        when (this) {
            WaterNeed.LOW -> "Low"
            WaterNeed.MEDIUM -> "Moderate"
            WaterNeed.HIGH -> "High"
        }
    }

fun SunExposure.localizedLabel(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) {
        frenchLabel
    } else {
        when (this) {
            SunExposure.FULL_SUN -> "Full sun"
            SunExposure.PARTIAL_SHADE -> "Partial shade"
            SunExposure.SHADE -> "Shade"
        }
    }

fun PlantOrgan.localizedLabel(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) {
        frenchLabel
    } else {
        when (this) {
            PlantOrgan.LEAF -> "Leaf"
            PlantOrgan.STEM -> "Stem"
            PlantOrgan.FRUIT -> "Fruit"
            PlantOrgan.ROOT -> "Root"
            PlantOrgan.FLOWER -> "Flower"
            PlantOrgan.SEEDLING -> "Young shoot / Seedling"
        }
    }

fun PathogenType.localizedLabel(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) {
        frenchLabel
    } else {
        when (this) {
            PathogenType.FUNGUS -> "Fungal disease"
            PathogenType.PEST -> "Pest (insect, slug, mite)"
            PathogenType.PHYSIOLOGICAL -> "Physiological / abiotic disorder"
            PathogenType.BACTERIA -> "Bacteria"
            PathogenType.VIRUS -> "Virus"
            PathogenType.PROTIST -> "Soil-borne protist (plasmodiophorid)"
        }
    }

fun GrowthStage.localizedLabel(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) {
        frenchLabel
    } else {
        when (this) {
            GrowthStage.SETTLING -> "Establishing"
            GrowthStage.YOUNG -> "Young plant"
            GrowthStage.GROWING -> "Growing"
            GrowthStage.ALMOST_READY -> "Almost ready"
            GrowthStage.READY -> "Ready to harvest"
            GrowthStage.FINISHED -> "Harvest finished"
        }
    }

fun Growth.localizedSummary(languageCode: String = currentLanguageCode()): String {
    if (!usesEnglishCatalog(languageCode)) return summary()
    val stageLabel = stage.localizedLabel(languageCode)
    return when {
        stage == GrowthStage.FINISHED -> "$stageLabel: space can be cleared"
        stage == GrowthStage.READY && harvestDaysLeft != null -> when {
            harvestDaysLeft <= 0 -> "$stageLabel, last harvest day"
            harvestDaysLeft == 1 -> "$stageLabel, 1 day left"
            else -> "$stageLabel, about $harvestDaysLeft days left"
        }
        daysUntilHarvest != null -> {
            val range = when {
                daysUntilHarvest.last <= 0 -> "a few days"
                daysUntilHarvest.first <= 0 -> if (daysUntilHarvest.last == 1) "up to 1 day" else "up to ${daysUntilHarvest.last} days"
                daysUntilHarvest.first == daysUntilHarvest.last -> if (daysUntilHarvest.first == 1) "1 day" else "${daysUntilHarvest.first} days"
                else -> "${daysUntilHarvest.first} to ${daysUntilHarvest.last} days"
            }
            "$stageLabel, harvest in $range"
        }
        else -> stageLabel
    }
}

fun BotanicalFamily.localizedLabel(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) {
        frenchName
    } else {
        when (this) {
            BotanicalFamily.SOLANACEAE -> "Nightshades (Solanaceae)"
            BotanicalFamily.FABACEAE -> "Legumes (Fabaceae)"
            BotanicalFamily.BRASSICACEAE -> "Brassicas (Brassicaceae)"
            BotanicalFamily.APIACEAE -> "Carrot family (Apiaceae)"
            BotanicalFamily.CUCURBITACEAE -> "Gourd family (Cucurbitaceae)"
            BotanicalFamily.ALLIACEAE -> "Onion family (Alliaceae)"
            BotanicalFamily.ASTERACEAE -> "Daisy family (Asteraceae)"
            BotanicalFamily.CHENOPODIACEAE -> "Amaranth family (Chenopodiaceae)"
            BotanicalFamily.LAMIACEAE -> "Mint family (Lamiaceae)"
            BotanicalFamily.POACEAE -> "Grass family (Poaceae)"
            BotanicalFamily.BORAGINACEAE -> "Borage family (Boraginaceae)"
            BotanicalFamily.TROPAEOLACEAE -> "Nasturtium family (Tropaeolaceae)"
            BotanicalFamily.VALERIANACEAE -> "Valerian family (Valerianaceae)"
            BotanicalFamily.MALVACEAE -> "Mallow family (Malvaceae)"
            BotanicalFamily.POLYGONACEAE -> "Buckwheat family (Polygonaceae)"
            BotanicalFamily.ROSACEAE -> "Rose family (Rosaceae)"
            BotanicalFamily.ASPARAGACEAE -> "Asparagus family (Asparagaceae)"
            BotanicalFamily.CONVOLVULACEAE -> "Morning glory family (Convolvulaceae)"
            BotanicalFamily.DIOSCOREACEAE -> "Yam family (Dioscoreaceae)"
            BotanicalFamily.ARACEAE -> "Arum family (Araceae)"
            BotanicalFamily.CARICACEAE -> "Papaya family (Caricaceae)"
            BotanicalFamily.EUPHORBIACEAE -> "Spurge family (Euphorbiaceae)"
            BotanicalFamily.MUSACEAE -> "Banana family (Musaceae)"
            BotanicalFamily.ZINGIBERACEAE -> "Ginger family (Zingiberaceae)"
        }
    }

fun ParcelType.localizedLabel(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) {
        frenchLabel
    } else {
        when (this) {
            ParcelType.RAISED_BED_SQUARES -> "Raised square-foot bed"
            ParcelType.ROW_BED -> "Row bed"
            ParcelType.CONTAINER -> "Pot / planter"
            ParcelType.WINDOWSILL -> "Windowsill"
            ParcelType.GROW_LIGHT_SHELF -> "Grow-light shelf"
        }
    }

fun Orientation.localizedLabel(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) {
        frenchLabel
    } else {
        when (this) {
            Orientation.N -> "North"
            Orientation.NE -> "North-East"
            Orientation.E -> "East"
            Orientation.SE -> "South-East"
            Orientation.S -> "South"
            Orientation.SW -> "South-West"
            Orientation.W -> "West"
            Orientation.NW -> "North-West"
        }
    }

fun WindExposure.localizedLabel(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) {
        frenchLabel
    } else {
        when (this) {
            WindExposure.LOW -> "Low"
            WindExposure.MEDIUM -> "Moderate"
            WindExposure.HIGH -> "High"
        }
    }

fun LightSource.localizedLabel(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) {
        frenchLabel
    } else {
        when (this) {
            LightSource.WINDOW -> "Window"
            LightSource.GROW_LIGHT -> "Grow light"
        }
    }

fun GrowingEnvironment.localizedLabel(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) {
        frenchLabel
    } else {
        when (this) {
            GrowingEnvironment.OUTDOOR -> "Open ground"
            GrowingEnvironment.BALCONY -> "Balcony / terrace"
            GrowingEnvironment.INDOOR -> "Indoors"
        }
    }

fun LocalWeather.localizedLabel(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) {
        frenchLabel
    } else {
        when (this) {
            LocalWeather.NORMAL -> "Normal weather"
            LocalWeather.DRY_HOT -> "Dry and hot"
            LocalWeather.RAINY -> "Rainy / humid"
            LocalWeather.HEATWAVE -> "Heatwave"
        }
    }

fun RotationSeverity.localizedLabel(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) {
        frenchLabel
    } else {
        when (this) {
            RotationSeverity.CONFLICT_ERROR -> "Major rotation conflict (same family)"
            RotationSeverity.EXHAUSTION_WARNING -> "Warning: consecutive heavy feeders"
            RotationSeverity.BENEFICIAL -> "Beneficial crop succession"
            RotationSeverity.SOIL_DISEASE -> "Persistent disease recorded here"
        }
    }

fun Climate.localizedLabel(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) {
        frenchLabel
    } else {
        when (this) {
            Climate.TEMPERATE -> "Temperate"
            Climate.TROPICAL -> "Tropical"
        }
    }

fun NutrientRequirement.localizedLabel(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) {
        frenchLabel
    } else {
        when (this) {
            NutrientRequirement.HEAVY -> "Heavy feeder"
            NutrientRequirement.MEDIUM -> "Moderate feeder"
            NutrientRequirement.LIGHT -> "Light feeder"
            NutrientRequirement.LIGHT_FIXER -> "Nitrogen fixer / soil builder"
        }
    }

fun SeedSavingProfile.localizedHarvestStage(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) harvestStage else englishText()?.harvestStage ?: harvestStage

fun SeedSavingProfile.localizedExtractionMethod(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) extractionMethod else englishText()?.extractionMethod ?: extractionMethod

fun SeedSavingProfile.localizedStorageTip(languageCode: String = currentLanguageCode()): String =
    if (!usesEnglishCatalog(languageCode)) storageTip else englishText()?.storageTip ?: storageTip

fun Disease.localizedPollinatorWarning(languageCode: String = currentLanguageCode()): String? =
    if (!usesEnglishCatalog(languageCode)) pollinatorWarning else POLLINATOR_WARNING_EN[id] ?: pollinatorWarning

private val POLLINATOR_WARNING_EN = mapOf(
    "mildiou" to "If you treat with copper, spray in the evening when bees are away and avoid open flowers.",
    "anthracnose" to "Do not spray copper while beans are in flower.",
)
