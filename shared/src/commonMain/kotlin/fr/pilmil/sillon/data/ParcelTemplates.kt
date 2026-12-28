package fr.pilmil.sillon.data

import fr.pilmil.sillon.model.GrowingEnvironment
import fr.pilmil.sillon.model.Parcel
import fr.pilmil.sillon.model.ParcelSlot
import fr.pilmil.sillon.model.ParcelType

data class ParcelTemplate(
    val id: String,
    val name: String,
    val description: String,
    val environment: GrowingEnvironment,
    val type: ParcelType,
    val rows: Int,
    val cols: Int,
    val placements: Map<Pair<Int, Int>, String>,
    val isPerennial: Boolean = false,
) {
    fun instantiate(parcelId: String, customName: String? = null): Parcel {
        val slots = placements.map { (pos, vegId) ->
            ParcelSlot(row = pos.first, col = pos.second, vegetableId = vegId)
        }
        return Parcel(
            id = parcelId,
            name = customName?.takeIf { it.isNotBlank() } ?: name,
            type = type,
            rows = rows,
            cols = cols,
            slots = slots,
            isPerennial = isPerennial,
        )
    }
}

/**
 * Modèles de parcelles pré-remplis pour démarrer sans partir d'une grille vide,
 * en respectant les associations de [fr.pilmil.sillon.engine.CompanionEngine].
 */
object ParcelTemplates {

    val BEGINNER_SQUARE = ParcelTemplate(
        id = "beginner_square_3x3",
        name = "Carré débutant 3×3",
        description = "Tomates, basilic, œillets d'Inde, carottes, radis et laitues sans incompatibilité.",
        environment = GrowingEnvironment.OUTDOOR,
        type = ParcelType.RAISED_BED_SQUARES,
        rows = 3,
        cols = 3,
        placements = mapOf(
            (0 to 0) to "tomate",
            (0 to 1) to "basilic",
            (0 to 2) to "tomate_cerise",
            (1 to 0) to "tagete",
            (1 to 1) to "carotte",
            (1 to 2) to "oignon",
            (2 to 0) to "radis",
            (2 to 1) to "laitue",
            (2 to 2) to "epinard",
        ),
    )

    val SALAD_AND_RADISH = ParcelTemplate(
        id = "salad_radish_2x3",
        name = "Carré salades & radis",
        description = "Cultures rapides à semis échelonnés pour récolter tout le printemps et l'automne.",
        environment = GrowingEnvironment.OUTDOOR,
        type = ParcelType.RAISED_BED_SQUARES,
        rows = 2,
        cols = 3,
        placements = mapOf(
            (0 to 0) to "radis",
            (0 to 1) to "laitue",
            (0 to 2) to "roquette",
            (1 to 0) to "epinard",
            (1 to 1) to "carotte",
            (1 to 2) to "ciboulette",
        ),
    )

    val BALCONY_HERBS = ParcelTemplate(
        id = "balcony_herbs_1x4",
        name = "Jardinière aromatique",
        description = "Aromatiques complémentaires pour balcon ou terrasse ensoleillée.",
        environment = GrowingEnvironment.BALCONY,
        type = ParcelType.CONTAINER,
        rows = 1,
        cols = 4,
        placements = mapOf(
            (0 to 0) to "basilic",
            (0 to 1) to "persil",
            (0 to 2) to "ciboulette",
            (0 to 3) to "thym",
        ),
    )

    val PERENNIAL_HERBS = ParcelTemplate(
        id = "perennial_herbs_2x2",
        name = "Carré vivace d'aromatiques",
        description = "Parcelle permanente (sans alerte de rotation annuelle).",
        environment = GrowingEnvironment.OUTDOOR,
        type = ParcelType.RAISED_BED_SQUARES,
        rows = 2,
        cols = 2,
        placements = mapOf(
            (0 to 0) to "romarin",
            (0 to 1) to "thym",
            (1 to 0) to "ciboulette",
            (1 to 1) to "menthe",
        ),
        isPerennial = true,
    )

    val ALL: List<ParcelTemplate> = listOf(
        BEGINNER_SQUARE,
        SALAD_AND_RADISH,
        BALCONY_HERBS,
        PERENNIAL_HERBS,
    )
}
