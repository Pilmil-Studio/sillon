package fr.pilmil.sillon.ui.garden

import fr.pilmil.sillon.engine.DiagnosticJournal
import fr.pilmil.sillon.engine.FollowUpSchedule
import fr.pilmil.sillon.engine.Growth
import fr.pilmil.sillon.engine.GrowthEngine
import fr.pilmil.sillon.model.DiagnosticJournalEntry
import fr.pilmil.sillon.model.Parcel
import fr.pilmil.sillon.model.ParcelSlot
import fr.pilmil.sillon.model.Vegetable
import fr.pilmil.sillon.model.badRelationsWith
import fr.pilmil.sillon.model.daysBetween
import fr.pilmil.sillon.model.epochMillisToLocalDate
import fr.pilmil.sillon.model.goodRelationsWith
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.StringResource

/** Mode d'affichage de la parcelle active : perspective 3D, grille à plat ou liste structurée accessible. */
enum class GardenViewMode {
    PERSPECTIVE,
    FLAT,
    LIST,
    ;

    companion object {
        fun fromNameOrDefault(name: String?, fallback: GardenViewMode = PERSPECTIVE): GardenViewMode =
            entries.firstOrNull { it.name == name } ?: fallback
    }
}

/** État de voisinage d'une case, avec priorité unique BAD > GOOD > NONE. */
enum class SlotNeighborhoodState {
    NONE,
    GOOD,
    BAD,
}

internal fun slotNeighborhoodState(hasGood: Boolean, hasBad: Boolean): SlotNeighborhoodState = when {
    hasBad -> SlotNeighborhoodState.BAD
    hasGood -> SlotNeighborhoodState.GOOD
    else -> SlotNeighborhoodState.NONE
}

/** Ligne structurée d'un emplacement de parcelle pour la vue liste accessible. */
internal data class GardenSlotListItem(
    val row: Int,
    val col: Int,
    val slot: ParcelSlot?,
    val vegetable: Vegetable?,
    val growth: Growth?,
    val neighborhood: SlotNeighborhoodState,
    val neighborNoteRes: StringResource?,
    val openProblem: DiagnosticJournalEntry?,
    val nextFollowUpOn: LocalDate?,
    val followUpDue: Boolean,
)

/** Construit la liste ordonnée (ligne par ligne) des emplacements d'une parcelle. */
internal fun buildParcelListItems(
    parcel: Parcel,
    vegetables: List<Vegetable>,
    journal: List<DiagnosticJournalEntry>,
    today: LocalDate,
    now: LocalDateTime? = null,
): List<GardenSlotListItem> {
    val result = ArrayList<GardenSlotListItem>(parcel.rows * parcel.cols)
    for (r in 0 until parcel.rows) {
        for (c in 0 until parcel.cols) {
            val slot = parcel.getSlot(r, c)
            val veg = vegetables.find { it.id == slot?.vegetableId }
            val growth = if (slot?.plantedDate != null && veg != null) {
                val plantedDate = epochMillisToLocalDate(slot.plantedDate)
                val days = daysBetween(plantedDate, today).toInt()
                GrowthEngine.growth(days, veg.daysToHarvest, veg.harvestDurationWeeks)
            } else {
                null
            }
            val neighborVegs = orthogonalNeighbors(parcel, vegetables, r, c)
            val hasGood = veg != null && neighborVegs.any { veg.goodRelationsWith(it).isNotEmpty() }
            val hasBad = veg != null && neighborVegs.any { veg.badRelationsWith(it).isNotEmpty() }
            val neighborhood = slotNeighborhoodState(hasGood, hasBad)
            val neighborNoteRes = if (veg != null) neighborSpokenNoteRes(veg, neighborVegs) else null

            val openProblems = DiagnosticJournal.forSlot(journal, parcel.id, r, c)
                .filter { it.isOpen && it.concerns(slot) }
            val openProblem = openProblems.firstOrNull()
            val nextFollowUpOn = openProblems.mapNotNull { it.followUpOn }.minOrNull()
            val followUpDue = openProblems.any { entry ->
                val due = entry.followUpOn ?: return@any false
                if (now != null) FollowUpSchedule.triggerAt(due, now) == null else due <= today
            }

            result += GardenSlotListItem(
                row = r,
                col = c,
                slot = slot,
                vegetable = veg,
                growth = growth,
                neighborhood = neighborhood,
                neighborNoteRes = neighborNoteRes,
                openProblem = openProblem,
                nextFollowUpOn = nextFollowUpOn,
                followUpDue = followUpDue,
            )
        }
    }
    return result
}

/** Retrouve l'indice de la parcelle active à partir de son identifiant, avec repli sûr. */
internal fun resolveParcelIndex(
    parcels: List<Parcel>,
    selectedParcelId: String?,
    fallbackIndex: Int = 0,
): Int {
    if (parcels.isEmpty()) return 0
    if (selectedParcelId != null) {
        val index = parcels.indexOfFirst { it.id == selectedParcelId }
        if (index >= 0) return index
    }
    return fallbackIndex.coerceIn(0, parcels.lastIndex)
}

/** Repère spatial unique partagé entre la fiche case, le diagnostic et la fenêtre de note. */
internal fun formatSpatialLandmark(parcelName: String, slotTitle: String): String {
    val trimmed = parcelName.trim()
    return if (trimmed.isNotEmpty()) "$trimmed · $slotTitle" else slotTitle
}
