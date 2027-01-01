package fr.pilmil.sillon.model

import kotlinx.serialization.Serializable

/** Mode de reproduction principal d'une culture au potager. */
@Serializable
enum class PollinationType(val frenchLabel: String) {
    /** Fécondation dans la fleur avant ouverture : variété fidèle presque sans isolement. */
    AUTOGAME("Autogame (pollinisation fermée)"),

    /** Pollinisation croisée par insectes ou vent : risque d'hybridation entre variétés. */
    ALLOGAME("Allogame (pollinisation croisée)"),

    /** Multiplication par tubercules, caïeux, éclats de touffe ou boutures. */
    VEGETATIVE("Multiplication végétative"),
}

/** Difficulté pratique de production de semences fidèles pour un jardinier amateur. */
@Serializable
enum class SeedDifficulty(val frenchLabel: String) {
    FACILE("Facile"),
    INTERMEDIAIRE("Intermédiaire"),
    EXIGEANT("Exigeant"),
}

/**
 * Fiche technique de production et conservation de semences pour une espèce du catalogue.
 * Valeurs de durée germinative sourcées : Iowa State / Colorado State / Virginia Tech Extension & Seed Savers Exchange.
 */
data class SeedSavingProfile(
    val vegetableId: String,
    val pollination: PollinationType,
    val difficulty: SeedDifficulty,
    val viabilityYears: Int,
    val isolationMeters: Int,
    val minSeedPlants: Int,
    val isBiennial: Boolean = false,
    val harvestStage: String,
    val extractionMethod: String,
    val storageTip: String,
    val source: String,
)

@Serializable
enum class SeedLotOrigin(val frenchLabel: String) {
    HARVESTED("Récoltée au jardin"),
    BOUGHT("Sachet du commerce"),
    EXCHANGED("Échange / troc"),
}

/** Lot de semences ou plants conservés dans la grainothèque du potager (schéma 4). */
@Serializable
data class SeedLot(
    val id: String,
    val vegetableId: String,
    val varietyName: String = "",
    val harvestYear: Int,
    val quantityNote: String = "",
    val origin: SeedLotOrigin = SeedLotOrigin.HARVESTED,
    val parcelId: String? = null,
    val germinationRatePercent: Int? = null,
    val notes: String = "",
)
