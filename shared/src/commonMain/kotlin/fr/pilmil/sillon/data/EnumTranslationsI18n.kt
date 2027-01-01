package fr.pilmil.sillon.data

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

internal val FAMILY_DE: Map<BotanicalFamily, String> = mapOf(
    BotanicalFamily.SOLANACEAE to "Nachtschattengewächse",
    BotanicalFamily.FABACEAE to "Hülsenfrüchtler",
    BotanicalFamily.BRASSICACEAE to "Kreuzblütler",
    BotanicalFamily.APIACEAE to "Doldenblütler",
    BotanicalFamily.CUCURBITACEAE to "Kürbisgewächse",
    BotanicalFamily.ALLIACEAE to "Lauchgewächse",
    BotanicalFamily.ASTERACEAE to "Korbblütler",
    BotanicalFamily.CHENOPODIACEAE to "Fuchsschwanzgewächse",
    BotanicalFamily.LAMIACEAE to "Lippenblütler",
    BotanicalFamily.POACEAE to "Süßgräser",
    BotanicalFamily.BORAGINACEAE to "Raublattgewächse",
    BotanicalFamily.TROPAEOLACEAE to "Kapuzinerkressengewächse",
    BotanicalFamily.VALERIANACEAE to "Baldriangewächse",
    BotanicalFamily.MALVACEAE to "Malvengewächse",
    BotanicalFamily.POLYGONACEAE to "Knöterichgewächse",
    BotanicalFamily.ROSACEAE to "Rosengewächse",
    BotanicalFamily.ASPARAGACEAE to "Spargelgewächse",
    BotanicalFamily.CONVOLVULACEAE to "Windengewächse",
    BotanicalFamily.DIOSCOREACEAE to "Yamswurzelgewächse",
    BotanicalFamily.ARACEAE to "Aronstabgewächse",
    BotanicalFamily.CARICACEAE to "Melonenbaumgewächse",
    BotanicalFamily.EUPHORBIACEAE to "Wolfsmilchgewächse",
    BotanicalFamily.MUSACEAE to "Bananengewächse",
    BotanicalFamily.ZINGIBERACEAE to "Ingwergewächse",
)

internal val FAMILY_ES: Map<BotanicalFamily, String> = mapOf(
    BotanicalFamily.SOLANACEAE to "Solanáceas",
    BotanicalFamily.FABACEAE to "Fabáceas (leguminosas)",
    BotanicalFamily.BRASSICACEAE to "Brasicáceas (crucíferas)",
    BotanicalFamily.APIACEAE to "Apiáceas (umbelíferas)",
    BotanicalFamily.CUCURBITACEAE to "Cucurbitáceas",
    BotanicalFamily.ALLIACEAE to "Aliáceas",
    BotanicalFamily.ASTERACEAE to "Asteráceas",
    BotanicalFamily.CHENOPODIACEAE to "Quenopodiáceas",
    BotanicalFamily.LAMIACEAE to "Lamiáceas",
    BotanicalFamily.POACEAE to "Poáceas",
    BotanicalFamily.BORAGINACEAE to "Boragináceas",
    BotanicalFamily.TROPAEOLACEAE to "Tropeoláceas",
    BotanicalFamily.VALERIANACEAE to "Valerianáceas",
    BotanicalFamily.MALVACEAE to "Malváceas",
    BotanicalFamily.POLYGONACEAE to "Poligonáceas",
    BotanicalFamily.ROSACEAE to "Rosáceas",
    BotanicalFamily.ASPARAGACEAE to "Asparagáceas",
    BotanicalFamily.CONVOLVULACEAE to "Convolvuláceas",
    BotanicalFamily.DIOSCOREACEAE to "Dioscoreáceas",
    BotanicalFamily.ARACEAE to "Aráceas",
    BotanicalFamily.CARICACEAE to "Caricáceas",
    BotanicalFamily.EUPHORBIACEAE to "Euforbiáceas",
    BotanicalFamily.MUSACEAE to "Musáceas",
    BotanicalFamily.ZINGIBERACEAE to "Zingiberáceas",
)

internal val FAMILY_IT: Map<BotanicalFamily, String> = mapOf(
    BotanicalFamily.SOLANACEAE to "Solanacee",
    BotanicalFamily.FABACEAE to "Fabacee (leguminose)",
    BotanicalFamily.BRASSICACEAE to "Brassicacee (crucifere)",
    BotanicalFamily.APIACEAE to "Apiacee (ombrellifere)",
    BotanicalFamily.CUCURBITACEAE to "Cucurbitacee",
    BotanicalFamily.ALLIACEAE to "Alliacee",
    BotanicalFamily.ASTERACEAE to "Asteracee",
    BotanicalFamily.CHENOPODIACEAE to "Chenopodiacee",
    BotanicalFamily.LAMIACEAE to "Lamiacee",
    BotanicalFamily.POACEAE to "Poacee",
    BotanicalFamily.BORAGINACEAE to "Boraginacee",
    BotanicalFamily.TROPAEOLACEAE to "Tropeolacee",
    BotanicalFamily.VALERIANACEAE to "Valerianacee",
    BotanicalFamily.MALVACEAE to "Malvacee",
    BotanicalFamily.POLYGONACEAE to "Poligonacee",
    BotanicalFamily.ROSACEAE to "Rosacee",
    BotanicalFamily.ASPARAGACEAE to "Asparagacee",
    BotanicalFamily.CONVOLVULACEAE to "Convolvulacee",
    BotanicalFamily.DIOSCOREACEAE to "Dioscoreacee",
    BotanicalFamily.ARACEAE to "Aracee",
    BotanicalFamily.CARICACEAE to "Caricacee",
    BotanicalFamily.EUPHORBIACEAE to "Euforbiacee",
    BotanicalFamily.MUSACEAE to "Musacee",
    BotanicalFamily.ZINGIBERACEAE to "Zingiberacee",
)

internal val FAMILY_NL: Map<BotanicalFamily, String> = mapOf(
    BotanicalFamily.SOLANACEAE to "Nachtschadefamilie",
    BotanicalFamily.FABACEAE to "Vlinderbloemen (peulvruchten)",
    BotanicalFamily.BRASSICACEAE to "Kruisbloemen (koolachtigen)",
    BotanicalFamily.APIACEAE to "Schermbloemen",
    BotanicalFamily.CUCURBITACEAE to "Komkommerfamilie",
    BotanicalFamily.ALLIACEAE to "Lookfamilie",
    BotanicalFamily.ASTERACEAE to "Composieten",
    BotanicalFamily.CHENOPODIACEAE to "Amarantenfamilie",
    BotanicalFamily.LAMIACEAE to "Lipbloemen",
    BotanicalFamily.POACEAE to "Grassenfamilie",
    BotanicalFamily.BORAGINACEAE to "Ruwbladigen",
    BotanicalFamily.TROPAEOLACEAE to "Oost-Indische kersfamilie",
    BotanicalFamily.VALERIANACEAE to "Valeriaanfamilie",
    BotanicalFamily.MALVACEAE to "Kaasjeskruidfamilie",
    BotanicalFamily.POLYGONACEAE to "Duizendknoopfamilie",
    BotanicalFamily.ROSACEAE to "Rozenfamilie",
    BotanicalFamily.ASPARAGACEAE to "Aspergefamilie",
    BotanicalFamily.CONVOLVULACEAE to "Windefamilie",
    BotanicalFamily.DIOSCOREACEAE to "Yamfamilie",
    BotanicalFamily.ARACEAE to "Aronskelkfamilie",
    BotanicalFamily.CARICACEAE to "Papajafamilie",
    BotanicalFamily.EUPHORBIACEAE to "Wolfsmelkfamilie",
    BotanicalFamily.MUSACEAE to "Bananenfamilie",
    BotanicalFamily.ZINGIBERACEAE to "Gemberfamilie",
)

internal fun waterNeedLabelI18n(value: WaterNeed, locale: SupportedLocale): String = when (locale) {
    SupportedLocale.FR -> value.frenchLabel
    SupportedLocale.EN -> value.localizedLabel("en")
    SupportedLocale.DE -> when (value) {
        WaterNeed.LOW -> "Gering"
        WaterNeed.MEDIUM -> "Mittel"
        WaterNeed.HIGH -> "Hoch"
    }
    SupportedLocale.ES -> when (value) {
        WaterNeed.LOW -> "Bajo"
        WaterNeed.MEDIUM -> "Moderado"
        WaterNeed.HIGH -> "Alto"
    }
    SupportedLocale.IT -> when (value) {
        WaterNeed.LOW -> "Basso"
        WaterNeed.MEDIUM -> "Moderato"
        WaterNeed.HIGH -> "Elevato"
    }
    SupportedLocale.NL -> when (value) {
        WaterNeed.LOW -> "Laag"
        WaterNeed.MEDIUM -> "Matig"
        WaterNeed.HIGH -> "Hoog"
    }
}

internal fun sunExposureLabelI18n(value: SunExposure, locale: SupportedLocale): String = when (locale) {
    SupportedLocale.FR -> value.frenchLabel
    SupportedLocale.EN -> value.localizedLabel("en")
    SupportedLocale.DE -> when (value) {
        SunExposure.FULL_SUN -> "Volle Sonne"
        SunExposure.PARTIAL_SHADE -> "Halbschatten"
        SunExposure.SHADE -> "Schatten"
    }
    SupportedLocale.ES -> when (value) {
        SunExposure.FULL_SUN -> "Pleno sol"
        SunExposure.PARTIAL_SHADE -> "Semisombra"
        SunExposure.SHADE -> "Sombra"
    }
    SupportedLocale.IT -> when (value) {
        SunExposure.FULL_SUN -> "Pieno sole"
        SunExposure.PARTIAL_SHADE -> "Mezz’ombra"
        SunExposure.SHADE -> "Ombra"
    }
    SupportedLocale.NL -> when (value) {
        SunExposure.FULL_SUN -> "Volle zon"
        SunExposure.PARTIAL_SHADE -> "Halfschaduw"
        SunExposure.SHADE -> "Schaduw"
    }
}

internal fun plantOrganLabelI18n(value: PlantOrgan, locale: SupportedLocale): String = when (locale) {
    SupportedLocale.FR -> value.frenchLabel
    SupportedLocale.EN -> value.localizedLabel("en")
    SupportedLocale.DE -> when (value) {
        PlantOrgan.LEAF -> "Blatt"
        PlantOrgan.STEM -> "Stängel"
        PlantOrgan.FRUIT -> "Frucht"
        PlantOrgan.ROOT -> "Wurzel"
        PlantOrgan.FLOWER -> "Blüte"
        PlantOrgan.SEEDLING -> "Jungtrieb / Keimling"
    }
    SupportedLocale.ES -> when (value) {
        PlantOrgan.LEAF -> "Hoja"
        PlantOrgan.STEM -> "Tallo"
        PlantOrgan.FRUIT -> "Fruto"
        PlantOrgan.ROOT -> "Raíz"
        PlantOrgan.FLOWER -> "Flor"
        PlantOrgan.SEEDLING -> "Brote / Plántula"
    }
    SupportedLocale.IT -> when (value) {
        PlantOrgan.LEAF -> "Foglia"
        PlantOrgan.STEM -> "Fusto"
        PlantOrgan.FRUIT -> "Frutto"
        PlantOrgan.ROOT -> "Radice"
        PlantOrgan.FLOWER -> "Fiore"
        PlantOrgan.SEEDLING -> "Piantina"
    }
    SupportedLocale.NL -> when (value) {
        PlantOrgan.LEAF -> "Blad"
        PlantOrgan.STEM -> "Stengel"
        PlantOrgan.FRUIT -> "Vrucht"
        PlantOrgan.ROOT -> "Wortel"
        PlantOrgan.FLOWER -> "Bloem"
        PlantOrgan.SEEDLING -> "Kiemplant"
    }
}

internal fun pathogenTypeLabelI18n(value: PathogenType, locale: SupportedLocale): String = when (locale) {
    SupportedLocale.FR -> value.frenchLabel
    SupportedLocale.EN -> value.localizedLabel("en")
    SupportedLocale.DE -> when (value) {
        PathogenType.FUNGUS -> "Pilzkrankheit"
        PathogenType.PEST -> "Schädling"
        PathogenType.PHYSIOLOGICAL -> "Abiotischer Stress"
        PathogenType.BACTERIA -> "Bakterium"
        PathogenType.VIRUS -> "Virus"
        PathogenType.PROTIST -> "Bodenprotist"
    }
    SupportedLocale.ES -> when (value) {
        PathogenType.FUNGUS -> "Enfermedad fúngica"
        PathogenType.PEST -> "Plaga"
        PathogenType.PHYSIOLOGICAL -> "Trastorno abiótico"
        PathogenType.BACTERIA -> "Bacteria"
        PathogenType.VIRUS -> "Virus"
        PathogenType.PROTIST -> "Protista del suelo"
    }
    SupportedLocale.IT -> when (value) {
        PathogenType.FUNGUS -> "Malattia fungina"
        PathogenType.PEST -> "Parassita"
        PathogenType.PHYSIOLOGICAL -> "Stress abiotico"
        PathogenType.BACTERIA -> "Batterio"
        PathogenType.VIRUS -> "Virus"
        PathogenType.PROTIST -> "Protista del suolo"
    }
    SupportedLocale.NL -> when (value) {
        PathogenType.FUNGUS -> "Schimmelziekte"
        PathogenType.PEST -> "Plaag"
        PathogenType.PHYSIOLOGICAL -> "Abiotische stress"
        PathogenType.BACTERIA -> "Bacterie"
        PathogenType.VIRUS -> "Virus"
        PathogenType.PROTIST -> "Bodemprotist"
    }
}

internal fun growthStageLabelI18n(value: GrowthStage, locale: SupportedLocale): String = when (locale) {
    SupportedLocale.FR -> value.frenchLabel
    SupportedLocale.EN -> value.localizedLabel("en")
    SupportedLocale.DE -> when (value) {
        GrowthStage.SETTLING -> "Anwachsen"
        GrowthStage.YOUNG -> "Jungpflanze"
        GrowthStage.GROWING -> "Wachstum"
        GrowthStage.ALMOST_READY -> "Fast reif"
        GrowthStage.READY -> "Erntereif"
        GrowthStage.FINISHED -> "Abgeerntet"
    }
    SupportedLocale.ES -> when (value) {
        GrowthStage.SETTLING -> "Arraigando"
        GrowthStage.YOUNG -> "Planta joven"
        GrowthStage.GROWING -> "Creciendo"
        GrowthStage.ALMOST_READY -> "Casi lista"
        GrowthStage.READY -> "Lista para cosechar"
        GrowthStage.FINISHED -> "Cosecha terminada"
    }
    SupportedLocale.IT -> when (value) {
        GrowthStage.SETTLING -> "Attecchimento"
        GrowthStage.YOUNG -> "Pianta giovane"
        GrowthStage.GROWING -> "In crescita"
        GrowthStage.ALMOST_READY -> "Quasi pronta"
        GrowthStage.READY -> "Pronta al raccolto"
        GrowthStage.FINISHED -> "Raccolta conclusa"
    }
    SupportedLocale.NL -> when (value) {
        GrowthStage.SETTLING -> "Aanslaan"
        GrowthStage.YOUNG -> "Jonge plant"
        GrowthStage.GROWING -> "Groeiend"
        GrowthStage.ALMOST_READY -> "Bijna rijp"
        GrowthStage.READY -> "Oogstklaar"
        GrowthStage.FINISHED -> "Oogst voorbij"
    }
}

internal fun parcelTypeLabelI18n(value: ParcelType, locale: SupportedLocale): String = when (locale) {
    SupportedLocale.FR -> value.frenchLabel
    SupportedLocale.EN -> value.localizedLabel("en")
    SupportedLocale.DE -> when (value) {
        ParcelType.RAISED_BED_SQUARES -> "Hochbeet in Quadraten"
        ParcelType.ROW_BED -> "Reihenbeet"
        ParcelType.CONTAINER -> "Topf / Pflanzkasten"
        ParcelType.WINDOWSILL -> "Fensterbank"
        ParcelType.GROW_LIGHT_SHELF -> "Regal mit Pflanzenlampe"
    }
    SupportedLocale.ES -> when (value) {
        ParcelType.RAISED_BED_SQUARES -> "Bancal elevado en cuadros"
        ParcelType.ROW_BED -> "Bancal en hileras"
        ParcelType.CONTAINER -> "Maceta / jardinera"
        ParcelType.WINDOWSILL -> "Alféizar"
        ParcelType.GROW_LIGHT_SHELF -> "Estante con luz de cultivo"
    }
    SupportedLocale.IT -> when (value) {
        ParcelType.RAISED_BED_SQUARES -> "Cassone a quadrati"
        ParcelType.ROW_BED -> "Aiuola a file"
        ParcelType.CONTAINER -> "Vaso / fioriera"
        ParcelType.WINDOWSILL -> "Davanzale"
        ParcelType.GROW_LIGHT_SHELF -> "Scaffale con lampada"
    }
    SupportedLocale.NL -> when (value) {
        ParcelType.RAISED_BED_SQUARES -> "Verhoogde moestuinbak"
        ParcelType.ROW_BED -> "Rijenbed"
        ParcelType.CONTAINER -> "Pot / plantenbak"
        ParcelType.WINDOWSILL -> "Vensterbank"
        ParcelType.GROW_LIGHT_SHELF -> "Kweekrek met groeilamp"
    }
}

internal fun orientationLabelI18n(value: Orientation, locale: SupportedLocale): String = when (locale) {
    SupportedLocale.FR -> value.frenchLabel
    SupportedLocale.EN -> value.localizedLabel("en")
    SupportedLocale.DE -> when (value) {
        Orientation.N -> "Nord"
        Orientation.NE -> "Nordost"
        Orientation.E -> "Ost"
        Orientation.SE -> "Südost"
        Orientation.S -> "Süd"
        Orientation.SW -> "Südwest"
        Orientation.W -> "West"
        Orientation.NW -> "Nordwest"
    }
    SupportedLocale.ES -> when (value) {
        Orientation.N -> "Norte"
        Orientation.NE -> "Noreste"
        Orientation.E -> "Este"
        Orientation.SE -> "Sureste"
        Orientation.S -> "Sur"
        Orientation.SW -> "Suroeste"
        Orientation.W -> "Oeste"
        Orientation.NW -> "Noroeste"
    }
    SupportedLocale.IT -> when (value) {
        Orientation.N -> "Nord"
        Orientation.NE -> "Nord-Est"
        Orientation.E -> "Est"
        Orientation.SE -> "Sud-Est"
        Orientation.S -> "Sud"
        Orientation.SW -> "Sud-Ovest"
        Orientation.W -> "Ovest"
        Orientation.NW -> "Nord-Ovest"
    }
    SupportedLocale.NL -> when (value) {
        Orientation.N -> "Noord"
        Orientation.NE -> "Noordoost"
        Orientation.E -> "Oost"
        Orientation.SE -> "Zuidoost"
        Orientation.S -> "Zuid"
        Orientation.SW -> "Zuidwest"
        Orientation.W -> "West"
        Orientation.NW -> "Noordwest"
    }
}

internal fun windExposureLabelI18n(value: WindExposure, locale: SupportedLocale): String = when (locale) {
    SupportedLocale.FR -> value.frenchLabel
    SupportedLocale.EN -> value.localizedLabel("en")
    SupportedLocale.DE -> when (value) {
        WindExposure.LOW -> "Gering"
        WindExposure.MEDIUM -> "Mäßig"
        WindExposure.HIGH -> "Stark"
    }
    SupportedLocale.ES -> when (value) {
        WindExposure.LOW -> "Bajo"
        WindExposure.MEDIUM -> "Moderado"
        WindExposure.HIGH -> "Fuerte"
    }
    SupportedLocale.IT -> when (value) {
        WindExposure.LOW -> "Basso"
        WindExposure.MEDIUM -> "Moderato"
        WindExposure.HIGH -> "Forte"
    }
    SupportedLocale.NL -> when (value) {
        WindExposure.LOW -> "Laag"
        WindExposure.MEDIUM -> "Matig"
        WindExposure.HIGH -> "Sterk"
    }
}

internal fun lightSourceLabelI18n(value: LightSource, locale: SupportedLocale): String = when (locale) {
    SupportedLocale.FR -> value.frenchLabel
    SupportedLocale.EN -> value.localizedLabel("en")
    SupportedLocale.DE -> when (value) {
        LightSource.WINDOW -> "Fenster"
        LightSource.GROW_LIGHT -> "Pflanzenlampe"
    }
    SupportedLocale.ES -> when (value) {
        LightSource.WINDOW -> "Ventana"
        LightSource.GROW_LIGHT -> "Lámpara de cultivo"
    }
    SupportedLocale.IT -> when (value) {
        LightSource.WINDOW -> "Finestra"
        LightSource.GROW_LIGHT -> "Lampada fitostimolante"
    }
    SupportedLocale.NL -> when (value) {
        LightSource.WINDOW -> "Raam"
        LightSource.GROW_LIGHT -> "Groeilamp"
    }
}

internal fun growingEnvironmentLabelI18n(value: GrowingEnvironment, locale: SupportedLocale): String = when (locale) {
    SupportedLocale.FR -> value.frenchLabel
    SupportedLocale.EN -> value.localizedLabel("en")
    SupportedLocale.DE -> when (value) {
        GrowingEnvironment.OUTDOOR -> "Freiland"
        GrowingEnvironment.BALCONY -> "Balkon / Terrasse"
        GrowingEnvironment.INDOOR -> "Innenraum"
    }
    SupportedLocale.ES -> when (value) {
        GrowingEnvironment.OUTDOOR -> "Plena tierra"
        GrowingEnvironment.BALCONY -> "Balcón / terraza"
        GrowingEnvironment.INDOOR -> "Interior"
    }
    SupportedLocale.IT -> when (value) {
        GrowingEnvironment.OUTDOOR -> "Piena terra"
        GrowingEnvironment.BALCONY -> "Balcone / terrazzo"
        GrowingEnvironment.INDOOR -> "Interno"
    }
    SupportedLocale.NL -> when (value) {
        GrowingEnvironment.OUTDOOR -> "Volle grond"
        GrowingEnvironment.BALCONY -> "Balkon / terras"
        GrowingEnvironment.INDOOR -> "Binnen"
    }
}

internal fun localWeatherLabelI18n(value: LocalWeather, locale: SupportedLocale): String = when (locale) {
    SupportedLocale.FR -> value.frenchLabel
    SupportedLocale.EN -> value.localizedLabel("en")
    SupportedLocale.DE -> when (value) {
        LocalWeather.NORMAL -> "Normal"
        LocalWeather.DRY_HOT -> "Trocken und heiß"
        LocalWeather.HEATWAVE -> "Hitzewelle"
        LocalWeather.RAINY -> "Regnerisch / feucht"
    }
    SupportedLocale.ES -> when (value) {
        LocalWeather.NORMAL -> "Tiempo normal"
        LocalWeather.DRY_HOT -> "Seco y caluroso"
        LocalWeather.HEATWAVE -> "Ola de calor"
        LocalWeather.RAINY -> "Lluvioso / húmedo"
    }
    SupportedLocale.IT -> when (value) {
        LocalWeather.NORMAL -> "Tempo normale"
        LocalWeather.DRY_HOT -> "Secco e caldo"
        LocalWeather.HEATWAVE -> "Ondata di calore"
        LocalWeather.RAINY -> "Piovoso / umido"
    }
    SupportedLocale.NL -> when (value) {
        LocalWeather.NORMAL -> "Normaal weer"
        LocalWeather.DRY_HOT -> "Droog en warm"
        LocalWeather.HEATWAVE -> "Hittegolf"
        LocalWeather.RAINY -> "Regenachtig / vochtig"
    }
}

internal fun rotationSeverityLabelI18n(value: RotationSeverity, locale: SupportedLocale): String = when (locale) {
    SupportedLocale.FR -> value.frenchLabel
    SupportedLocale.EN -> value.localizedLabel("en")
    SupportedLocale.DE -> when (value) {
        RotationSeverity.CONFLICT_ERROR -> "Großer Fruchtfolgekonflikt (gleiche Familie)"
        RotationSeverity.EXHAUSTION_WARNING -> "Warnung: Starkzehrer hintereinander"
        RotationSeverity.BENEFICIAL -> "Günstige Fruchtfolge"
        RotationSeverity.SOIL_DISEASE -> "Bodenbürtige Krankheit notiert"
    }
    SupportedLocale.ES -> when (value) {
        RotationSeverity.CONFLICT_ERROR -> "Conflicto de rotación (misma familia)"
        RotationSeverity.EXHAUSTION_WARNING -> "Aviso: dos cultivos exigentes seguidos"
        RotationSeverity.BENEFICIAL -> "Sucesión beneficiosa"
        RotationSeverity.SOIL_DISEASE -> "Enfermedad persistente en el suelo"
    }
    SupportedLocale.IT -> when (value) {
        RotationSeverity.CONFLICT_ERROR -> "Conflitto di rotazione (stessa famiglia)"
        RotationSeverity.EXHAUSTION_WARNING -> "Avviso: colture esigenti consecutive"
        RotationSeverity.BENEFICIAL -> "Successione favorevole"
        RotationSeverity.SOIL_DISEASE -> "Malattia persistente nel suolo"
    }
    SupportedLocale.NL -> when (value) {
        RotationSeverity.CONFLICT_ERROR -> "Groot wisselbouwconflict (zelfde familie)"
        RotationSeverity.EXHAUSTION_WARNING -> "Let op: twee veeleisende teelten"
        RotationSeverity.BENEFICIAL -> "Gunstige opvolging"
        RotationSeverity.SOIL_DISEASE -> "Bodemziekte hier genoteerd"
    }
}

internal fun climateLabelI18n(value: Climate, locale: SupportedLocale): String = when (locale) {
    SupportedLocale.FR -> value.frenchLabel
    SupportedLocale.EN -> value.localizedLabel("en")
    SupportedLocale.DE -> when (value) {
        Climate.TEMPERATE -> "Gemäßigt"
        Climate.TROPICAL -> "Tropisch"
    }
    SupportedLocale.ES -> when (value) {
        Climate.TEMPERATE -> "Templado"
        Climate.TROPICAL -> "Tropical"
    }
    SupportedLocale.IT -> when (value) {
        Climate.TEMPERATE -> "Temperato"
        Climate.TROPICAL -> "Tropicale"
    }
    SupportedLocale.NL -> when (value) {
        Climate.TEMPERATE -> "Gematigd"
        Climate.TROPICAL -> "Tropisch"
    }
}

internal fun nutrientRequirementLabelI18n(value: NutrientRequirement, locale: SupportedLocale): String = when (locale) {
    SupportedLocale.FR -> value.frenchLabel
    SupportedLocale.EN -> value.localizedLabel("en")
    SupportedLocale.DE -> when (value) {
        NutrientRequirement.HEAVY -> "Starkzehrer"
        NutrientRequirement.MEDIUM -> "Mittelzehrer"
        NutrientRequirement.LIGHT -> "Schwachzehrer"
        NutrientRequirement.LIGHT_FIXER -> "Stickstoffsammler"
    }
    SupportedLocale.ES -> when (value) {
        NutrientRequirement.HEAVY -> "Exigente"
        NutrientRequirement.MEDIUM -> "Moderado"
        NutrientRequirement.LIGHT -> "Poco exigente"
        NutrientRequirement.LIGHT_FIXER -> "Fijador de nitrógeno"
    }
    SupportedLocale.IT -> when (value) {
        NutrientRequirement.HEAVY -> "Esigente"
        NutrientRequirement.MEDIUM -> "Medio"
        NutrientRequirement.LIGHT -> "Poco esigente"
        NutrientRequirement.LIGHT_FIXER -> "Azotofissatore"
    }
    SupportedLocale.NL -> when (value) {
        NutrientRequirement.HEAVY -> "Grootverbruiker"
        NutrientRequirement.MEDIUM -> "Middelverbruiker"
        NutrientRequirement.LIGHT -> "Zuinig gewas"
        NutrientRequirement.LIGHT_FIXER -> "Stikstofbinder"
    }
}
