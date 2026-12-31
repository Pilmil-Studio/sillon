package fr.pilmil.sillon.data

import fr.pilmil.sillon.engine.GrowthStage
import fr.pilmil.sillon.engine.RotationSeverity
import fr.pilmil.sillon.model.BotanicalFamily
import fr.pilmil.sillon.model.Climate
import fr.pilmil.sillon.model.Disease
import fr.pilmil.sillon.model.GrowingEnvironment
import fr.pilmil.sillon.model.LightSource
import fr.pilmil.sillon.model.LocalWeather
import fr.pilmil.sillon.model.NutrientRequirement
import fr.pilmil.sillon.model.Orientation
import fr.pilmil.sillon.model.ParcelType
import fr.pilmil.sillon.model.PathogenType
import fr.pilmil.sillon.model.PlantOrgan
import fr.pilmil.sillon.model.SunExposure
import fr.pilmil.sillon.model.Vegetable
import fr.pilmil.sillon.model.WaterNeed
import fr.pilmil.sillon.model.WindExposure

/** Langues prises en charge pour la localisation complète des catalogues hors-ligne. */
enum class SupportedLocale(val code: String) {
    FR("fr"),
    EN("en"),
    DE("de"),
    ES("es"),
    IT("it"),
    NL("nl"),
}

/** Résout un code langue ISO-639 (ex. « de-AT », « es_ES ») vers l'une des 6 langues de Sillon. */
fun resolveSupportedLocale(languageCode: String = currentLanguageCode()): SupportedLocale {
    val normalized = languageCode.trim().lowercase().substringBefore('-').substringBefore('_')
    return SupportedLocale.entries.firstOrNull { it.code == normalized } ?: SupportedLocale.EN
}

fun Vegetable.localizedName6(languageCode: String = currentLanguageCode()): String = when (resolveSupportedLocale(languageCode)) {
    SupportedLocale.FR -> name
    SupportedLocale.EN -> VEGETABLE_EN[id]?.name ?: name
    SupportedLocale.DE -> VEGETABLE_DE[id]?.name ?: VEGETABLE_EN[id]?.name ?: name
    SupportedLocale.ES -> VEGETABLE_ES[id]?.name ?: VEGETABLE_EN[id]?.name ?: name
    SupportedLocale.IT -> VEGETABLE_IT[id]?.name ?: VEGETABLE_EN[id]?.name ?: name
    SupportedLocale.NL -> VEGETABLE_NL[id]?.name ?: VEGETABLE_EN[id]?.name ?: name
}

fun Vegetable.localizedAdvice6(languageCode: String = currentLanguageCode()): String = when (resolveSupportedLocale(languageCode)) {
    SupportedLocale.FR -> advice
    SupportedLocale.EN -> VEGETABLE_EN[id]?.advice ?: advice
    SupportedLocale.DE -> VEGETABLE_DE[id]?.advice ?: VEGETABLE_EN[id]?.advice ?: advice
    SupportedLocale.ES -> VEGETABLE_ES[id]?.advice ?: VEGETABLE_EN[id]?.advice ?: advice
    SupportedLocale.IT -> VEGETABLE_IT[id]?.advice ?: VEGETABLE_EN[id]?.advice ?: advice
    SupportedLocale.NL -> VEGETABLE_NL[id]?.advice ?: VEGETABLE_EN[id]?.advice ?: advice
}

fun Disease.localizedName6(languageCode: String = currentLanguageCode()): String = when (resolveSupportedLocale(languageCode)) {
    SupportedLocale.FR -> name
    SupportedLocale.EN -> DISEASE_EN[id]?.name ?: name
    SupportedLocale.DE -> DISEASE_DE[id]?.name ?: DISEASE_EN[id]?.name ?: name
    SupportedLocale.ES -> DISEASE_ES[id]?.name ?: DISEASE_EN[id]?.name ?: name
    SupportedLocale.IT -> DISEASE_IT[id]?.name ?: DISEASE_EN[id]?.name ?: name
    SupportedLocale.NL -> DISEASE_NL[id]?.name ?: DISEASE_EN[id]?.name ?: name
}

fun Disease.localizedSummary6(languageCode: String = currentLanguageCode()): String = when (resolveSupportedLocale(languageCode)) {
    SupportedLocale.FR -> symptoms.firstOrNull().orEmpty()
    SupportedLocale.EN -> DISEASE_EN[id]?.symptoms?.firstOrNull().orEmpty()
    SupportedLocale.DE -> DISEASE_DE[id]?.summary ?: DISEASE_EN[id]?.symptoms?.firstOrNull().orEmpty()
    SupportedLocale.ES -> DISEASE_ES[id]?.summary ?: DISEASE_EN[id]?.symptoms?.firstOrNull().orEmpty()
    SupportedLocale.IT -> DISEASE_IT[id]?.summary ?: DISEASE_EN[id]?.symptoms?.firstOrNull().orEmpty()
    SupportedLocale.NL -> DISEASE_NL[id]?.summary ?: DISEASE_EN[id]?.symptoms?.firstOrNull().orEmpty()
}

fun BotanicalFamily.localizedLabel6(languageCode: String = currentLanguageCode()): String = when (resolveSupportedLocale(languageCode)) {
    SupportedLocale.FR -> frenchName
    SupportedLocale.EN -> localizedLabel("en")
    SupportedLocale.DE -> FAMILY_DE[this] ?: localizedLabel("en")
    SupportedLocale.ES -> FAMILY_ES[this] ?: localizedLabel("en")
    SupportedLocale.IT -> FAMILY_IT[this] ?: localizedLabel("en")
    SupportedLocale.NL -> FAMILY_NL[this] ?: localizedLabel("en")
}

fun WaterNeed.localizedLabel6(languageCode: String = currentLanguageCode()): String =
    waterNeedLabelI18n(this, resolveSupportedLocale(languageCode))

fun SunExposure.localizedLabel6(languageCode: String = currentLanguageCode()): String =
    sunExposureLabelI18n(this, resolveSupportedLocale(languageCode))

fun PlantOrgan.localizedLabel6(languageCode: String = currentLanguageCode()): String =
    plantOrganLabelI18n(this, resolveSupportedLocale(languageCode))

fun PathogenType.localizedLabel6(languageCode: String = currentLanguageCode()): String =
    pathogenTypeLabelI18n(this, resolveSupportedLocale(languageCode))

fun GrowthStage.localizedLabel6(languageCode: String = currentLanguageCode()): String =
    growthStageLabelI18n(this, resolveSupportedLocale(languageCode))

fun ParcelType.localizedLabel6(languageCode: String = currentLanguageCode()): String =
    parcelTypeLabelI18n(this, resolveSupportedLocale(languageCode))

fun Orientation.localizedLabel6(languageCode: String = currentLanguageCode()): String =
    orientationLabelI18n(this, resolveSupportedLocale(languageCode))

fun WindExposure.localizedLabel6(languageCode: String = currentLanguageCode()): String =
    windExposureLabelI18n(this, resolveSupportedLocale(languageCode))

fun LightSource.localizedLabel6(languageCode: String = currentLanguageCode()): String =
    lightSourceLabelI18n(this, resolveSupportedLocale(languageCode))

fun GrowingEnvironment.localizedLabel6(languageCode: String = currentLanguageCode()): String =
    growingEnvironmentLabelI18n(this, resolveSupportedLocale(languageCode))

fun LocalWeather.localizedLabel6(languageCode: String = currentLanguageCode()): String =
    localWeatherLabelI18n(this, resolveSupportedLocale(languageCode))

fun RotationSeverity.localizedLabel6(languageCode: String = currentLanguageCode()): String =
    rotationSeverityLabelI18n(this, resolveSupportedLocale(languageCode))

fun Climate.localizedLabel6(languageCode: String = currentLanguageCode()): String =
    climateLabelI18n(this, resolveSupportedLocale(languageCode))

fun NutrientRequirement.localizedLabel6(languageCode: String = currentLanguageCode()): String =
    nutrientRequirementLabelI18n(this, resolveSupportedLocale(languageCode))
