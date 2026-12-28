package fr.pilmil.sillon.model

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class FrostDate(
    val month: Int,
    val day: Int,
) {
    init {
        require(month in 1..12) { "Le mois doit être compris entre 1 et 12 (reçu: $month)" }
        require(day in 1..31) { "Le jour doit être compris entre 1 et 31 (reçu: $day)" }
    }

    fun toLocalDate(year: Int): LocalDate = LocalDate(year, month, day)

    companion object {
        fun of(month: Int, day: Int): FrostDate = FrostDate(month, day)
        fun from(localDate: LocalDate): FrostDate = FrostDate(localDate.monthNumber, localDate.dayOfMonth)

        /** Nombre de jours maximal d'un mois d'une date saisie ; février compte 29 jours (année bissextile). */
        fun maxDayOfMonth(month: Int): Int = when (month) {
            2 -> 29
            4, 6, 9, 11 -> 30
            else -> 31
        }

        /** Vrai si [month] et [day] forment une date du calendrier (29 février accepté, 31 avril refusé). */
        fun isValid(month: Int, day: Int): Boolean = month in 1..12 && day in 1..maxDayOfMonth(month)
    }
}

@Serializable
enum class GrowingEnvironment(val frenchLabel: String) {
    OUTDOOR("Pleine terre"),
    BALCONY("Balcon / terrasse"),
    INDOOR("Intérieur"),
}

@Serializable
enum class Orientation(val frenchLabel: String) {
    N("Nord"),
    NE("Nord-Est"),
    E("Est"),
    SE("Sud-Est"),
    S("Sud"),
    SW("Sud-Ouest"),
    W("Ouest"),
    NW("Nord-Ouest"),
}

@Serializable
enum class WindExposure(val frenchLabel: String) {
    LOW("Faible"),
    MEDIUM("Modérée"),
    HIGH("Forte"),
}

@Serializable
enum class LightSource(val frenchLabel: String) {
    WINDOW("Fenêtre"),
    GROW_LIGHT("Lampe horticole"),
}

@Serializable
enum class ParcelType(val frenchLabel: String) {
    RAISED_BED_SQUARES("Carré potager surélevé"),
    ROW_BED("Planche en lignes"),
    CONTAINER("Pot / jardinière"),
    WINDOWSILL("Rebord de fenêtre"),
    GROW_LIGHT_SHELF("Étagère sous lampe"),
    ;

    val isContainerBased: Boolean
        get() = this == CONTAINER || this == WINDOWSILL || this == GROW_LIGHT_SHELF
}

@Serializable
data class ParcelSlot(
    val row: Int,
    val col: Int,
    val vegetableId: String? = null,
    val plantedDate: Long? = null,
    val notes: String? = null,
)

@Serializable
data class Parcel(
    val id: String,
    val name: String,
    val type: ParcelType,
    val rows: Int,
    val cols: Int,
    val slots: List<ParcelSlot> = emptyList(),
    val containerVolumeLiters: Int? = null,
    val isPerennial: Boolean = false,
    val note: String? = null,
) {
    fun getSlot(row: Int, col: Int): ParcelSlot? =
        slots.find { it.row == row && it.col == col }
}

@Serializable
enum class LocalWeather(val frenchLabel: String) {
    NORMAL("Temps normal"),
    DRY_HOT("Sec et chaud"),
    RAINY("Pluvieux / humide"),
    HEATWAVE("Canicule / restriction d'eau"),
}

@Serializable
enum class SoilType(val frenchLabel: String) {
    SANDY("Sableux (drainant, se réchauffe vite)"),
    LOAMY("Limoneux / équilibré"),
    CLAY("Argileux (retient l'eau, lent à réchauffer)"),
}

@Serializable
enum class WateringSystem(val frenchLabel: String) {
    MANUAL("Arrosoir / jet manuel"),
    DRIP("Goutte-à-goutte"),
    OLLA("Oyas / poterie enterrée"),
}

@Serializable
data class SeedPacket(
    val id: String,
    val vegetableId: String,
    val varietyName: String? = null,
    val harvestOrPurchaseYear: Int,
    val expiryYear: Int? = null,
    val quantityNote: String? = null,
    val selfSaved: Boolean = false,
)

@Serializable
enum class SeedlingStage(val frenchLabel: String) {
    SOWN("Semé"),
    EMERGED("Levé"),
    READY_TO_TRANSPLANT("Prêt à repiquer"),
    PLANTED_OUT("Planté au potager"),
}

@Serializable
data class SeedlingTray(
    val id: String,
    val vegetableId: String,
    val varietyName: String? = null,
    val sownDateEpochDay: Long,
    val stage: SeedlingStage = SeedlingStage.SOWN,
    val expectedTransplantEpochDay: Long? = null,
)

@Serializable
enum class HarvestRating(val frenchLabel: String) {
    ABUNDANT("Abondante"),
    OK("Correcte"),
    POOR("Décevante"),
}

@Serializable
data class HarvestLogEntry(
    val id: String,
    val parcelId: String,
    val row: Int,
    val col: Int,
    val vegetableId: String,
    val year: Int,
    val dateEpochDay: Long,
    val rating: HarvestRating,
    val quantityNote: String? = null,
)

@Serializable
data class Garden(
    val id: String,
    val name: String,
    val frostDate: FrostDate,
    /** Date de dernière gelée saisie par la personne (hors France). Conservée quand on revient au département. */
    val customFrostDate: FrostDate? = null,
    /** Vrai : [customFrostDate] remplace la date du département dans le calendrier. */
    val useCustomFrost: Boolean = false,
    val parcels: List<Parcel> = emptyList(),
    val environment: GrowingEnvironment = GrowingEnvironment.OUTDOOR,
    val orientation: Orientation? = null,
    val windExposure: WindExposure? = null,
    val covered: Boolean = false,
    val lightSource: LightSource? = null,
    val growLightHoursPerDay: Int? = null,
    val altitudeMeters: Int = 0,
    val history: List<CropHistoryEntry> = emptyList(),
    /** Problèmes notés sur les plantes (schéma 3). Les potagers plus anciens n'en ont aucun. */
    val diagnosticJournal: List<DiagnosticJournalEntry> = emptyList(),
    val mulched: Boolean = false,
    val localWeather: LocalWeather = LocalWeather.NORMAL,
    val soilType: SoilType? = null,
    val wateringSystem: WateringSystem = WateringSystem.MANUAL,
    val hasShelterWeeksGain: Int = 0,
    val rotationYears: Int = 4,
    val seedBox: List<SeedPacket> = emptyList(),
    val seedlingTrays: List<SeedlingTray> = emptyList(),
    val harvestLog: List<HarvestLogEntry> = emptyList(),
) {
    /** La date qui ancre le calendrier : celle saisie si le mode « mes dates » est actif, sinon [frostDate]. */
    val activeFrostDate: FrostDate
        get() = if (useCustomFrost) customFrostDate ?: frostDate else frostDate

    /** Avec des dates saisies, le calendrier est tempéré : le climat du département ne s'applique plus. */
    fun climateFor(departmentClimate: Climate): Climate =
        if (useCustomFrost && customFrostDate != null) Climate.TEMPERATE else departmentClimate
}

@Serializable
data class CropHistoryEntry(
    val parcelId: String,
    val row: Int,
    val col: Int,
    val year: Int,
    val family: BotanicalFamily,
    val vegetableId: String,
)
