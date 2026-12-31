package fr.pilmil.sillon.engine

import fr.pilmil.sillon.data.VegetableCatalog
import fr.pilmil.sillon.model.BotanicalFamily
import fr.pilmil.sillon.model.Climate
import fr.pilmil.sillon.model.CropHistoryEntry
import fr.pilmil.sillon.model.DiagnosticJournalEntry
import fr.pilmil.sillon.model.EvidenceLevel
import fr.pilmil.sillon.model.NutrientRequirement
import fr.pilmil.sillon.model.Parcel
import fr.pilmil.sillon.model.Vegetable
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.sqrt

enum class PlacementCompanionVerdict {
    FAVORABLE,
    AVOID,
    NEUTRAL,
}

enum class PlacementAdjacency {
    ORTHOGONAL,
    DIAGONAL,
}

data class NeighborInteraction(
    val neighbor: Vegetable,
    val row: Int,
    val col: Int,
    val adjacency: PlacementAdjacency,
    val verdict: PlacementCompanionVerdict,
    val evidence: EvidenceLevel? = null,
)

data class SpacingGuide(
    val plantsPerSquare: Int,
    val gridRows: Int,
    val gridCols: Int,
    val spacingInRowCm: Int,
    val spacingBetweenRowsCm: Int,
    val cellSizeCm: Int = 30,
    val needsMultipleSquares: Boolean,
    val recommendedSquares: Int,
)

data class LivePlacementFeedback(
    val candidate: Vegetable,
    val verdict: PlacementCompanionVerdict,
    val neighborInteractions: List<NeighborInteraction>,
    val rotationIssues: List<RotationCheckResult>,
    val spacingGuide: SpacingGuide,
) {
    val hasSoilDiseaseWarning: Boolean
        get() = rotationIssues.any { it.severity == RotationSeverity.SOIL_DISEASE }
    val hasRotationConflict: Boolean
        get() = rotationIssues.any { it.severity == RotationSeverity.CONFLICT_ERROR }
    val hasExhaustionWarning: Boolean
        get() = rotationIssues.any { it.severity == RotationSeverity.EXHAUSTION_WARNING }
}

enum class SuccessionReason {
    AFTER_NITROGEN_FIXER,
    RECOMMENDED_FAMILY,
    GOOD_NEIGHBOR,
    CONTAINER_SUITABLE,
    ROTATION_CLEAR,
}

data class SuccessionRecommendation(
    val vegetable: Vegetable,
    val score: Int,
    val reasons: List<SuccessionReason>,
    val placementFeedback: LivePlacementFeedback,
)

data class SuccessionReport(
    val previousFamily: BotanicalFamily?,
    val recommendations: List<SuccessionRecommendation>,
    val excludedByRotationOrDisease: Int,
)

/**
 * Conseiller unifié de succession culturale (rotation 4 ans + maladies persistantes du sol),
 * de compagnonnage en direct (orthogonaux + diagonaux) et de guide d'espacement par case 30×30 cm.
 */
object SuccessionAndPlacementAdvisor {
    fun spacingGuideFor(vegetable: Vegetable): SpacingGuide {
        val density = vegetable.squareFootDensity.coerceAtLeast(1)
        val (rows, cols) = when {
            density == 1 -> 1 to 1
            density == 2 -> 1 to 2
            density <= 4 -> 2 to 2
            density <= 6 -> 2 to 3
            density <= 9 -> 3 to 3
            density <= 12 -> 3 to 4
            else -> {
                val side = ceil(sqrt(density.toDouble())).toInt().coerceIn(4, 5)
                side to side
            }
        }
        val maxSpacing = max(vegetable.spacingInRowCm, vegetable.spacingBetweenRowsCm)
        val recommendedSquares = when {
            maxSpacing >= 120 -> 4
            maxSpacing >= 90 -> 2
            else -> 1
        }
        return SpacingGuide(
            plantsPerSquare = density,
            gridRows = rows,
            gridCols = cols,
            spacingInRowCm = vegetable.spacingInRowCm,
            spacingBetweenRowsCm = vegetable.spacingBetweenRowsCm,
            needsMultipleSquares = recommendedSquares > 1,
            recommendedSquares = recommendedSquares,
        )
    }

    internal fun effectiveHistoryForSlot(
        parcel: Parcel,
        row: Int,
        col: Int,
        targetYear: Int,
        history: List<CropHistoryEntry>,
        catalogMap: Map<String, Vegetable>,
    ): List<CropHistoryEntry> {
        val normalized = history.map { entry ->
            if (entry.parcelId == parcel.id && entry.row == row && entry.col == col && entry.year == targetYear) {
                entry.copy(year = targetYear - 1)
            } else {
                entry
            }
        }.toMutableList()

        val currentVeg = parcel.getSlot(row, col)?.vegetableId?.let { catalogMap[it] }
        if (currentVeg != null) {
            normalized += CropHistoryEntry(
                parcelId = parcel.id,
                row = row,
                col = col,
                year = targetYear - 1,
                family = currentVeg.family,
                vegetableId = currentVeg.id,
            )
        }
        return normalized
    }

    fun evaluatePlacement(
        candidate: Vegetable,
        parcel: Parcel,
        row: Int,
        col: Int,
        targetYear: Int,
        history: List<CropHistoryEntry>,
        journal: List<DiagnosticJournalEntry> = emptyList(),
        catalogMap: Map<String, Vegetable> = VegetableCatalog.BY_ID,
    ): LivePlacementFeedback {
        val companionEngine = CompanionEngine(catalogMap)
        val rotationEngine = RotationEngine(catalogMap)
        val interactions = mutableListOf<NeighborInteraction>()

        for (slot in parcel.slots) {
            if (slot.row == row && slot.col == col) continue
            val dRow = abs(slot.row - row)
            val dCol = abs(slot.col - col)
            if (max(dRow, dCol) != 1) continue

            val neighbor = slot.vegetableId?.let { catalogMap[it] } ?: continue
            val adjacency = if (dRow == 0 || dCol == 0) PlacementAdjacency.ORTHOGONAL else PlacementAdjacency.DIAGONAL
            val pair = companionEngine.evaluatePair(candidate, neighbor)
            when {
                pair.isAntagonistic -> interactions += NeighborInteraction(
                    neighbor = neighbor,
                    row = slot.row,
                    col = slot.col,
                    adjacency = adjacency,
                    verdict = PlacementCompanionVerdict.AVOID,
                    evidence = pair.antagonisticRelations.maxByOrNull { it.evidence.rank() }?.evidence,
                )
                pair.isBeneficial -> interactions += NeighborInteraction(
                    neighbor = neighbor,
                    row = slot.row,
                    col = slot.col,
                    adjacency = adjacency,
                    verdict = PlacementCompanionVerdict.FAVORABLE,
                    evidence = pair.beneficialRelations.maxByOrNull { it.evidence.rank() }?.evidence,
                )
            }
        }

        // Priorité stricte : AVOID > FAVORABLE > NEUTRAL.
        val verdict = when {
            interactions.any { it.verdict == PlacementCompanionVerdict.AVOID } -> PlacementCompanionVerdict.AVOID
            interactions.any { it.verdict == PlacementCompanionVerdict.FAVORABLE } -> PlacementCompanionVerdict.FAVORABLE
            else -> PlacementCompanionVerdict.NEUTRAL
        }

        val rotationIssues = if (parcel.type.isContainerBased) {
            emptyList()
        } else {
            val effectiveHistory = effectiveHistoryForSlot(parcel, row, col, targetYear, history, catalogMap)
            rotationEngine.checkRotation(candidate, parcel.id, row, col, targetYear, effectiveHistory, journal)
                .sortedBy {
                    when (it.severity) {
                        RotationSeverity.SOIL_DISEASE -> 0
                        RotationSeverity.CONFLICT_ERROR -> 1
                        RotationSeverity.EXHAUSTION_WARNING -> 2
                        RotationSeverity.BENEFICIAL -> 3
                    }
                }
        }

        return LivePlacementFeedback(
            candidate = candidate,
            verdict = verdict,
            neighborInteractions = interactions.sortedWith(
                compareBy<NeighborInteraction> { it.verdict != PlacementCompanionVerdict.AVOID }
                    .thenBy { it.adjacency != PlacementAdjacency.ORTHOGONAL },
            ),
            rotationIssues = rotationIssues,
            spacingGuide = spacingGuideFor(candidate),
        )
    }

    /**
     * Propose les meilleures cultures suivantes pour la case ([row], [col]) :
     * exclut tout conflit de rotation (pause par famille jusqu'à 4 ans) et toute maladie persistante
     * du sol, puis classe par synergie nutritive, familles recommandées et compagnonnage favorable.
     */
    fun suggestSuccessors(
        parcel: Parcel,
        row: Int,
        col: Int,
        targetYear: Int,
        history: List<CropHistoryEntry>,
        journal: List<DiagnosticJournalEntry> = emptyList(),
        catalog: List<Vegetable> = VegetableCatalog.ALL_VEGETABLES,
        limit: Int = 5,
        climate: Climate = Climate.TEMPERATE,
    ): SuccessionReport {
        val catalogMap = catalog.associateBy { it.id }
        val rotationEngine = RotationEngine(catalogMap)
        val effectiveHistory = effectiveHistoryForSlot(parcel, row, col, targetYear, history, catalogMap)
        val slotHistory = effectiveHistory.filter {
            it.parcelId == parcel.id && it.row == row && it.col == col && it.year < targetYear
        }.sortedByDescending { it.year }

        val currentVegId = parcel.getSlot(row, col)?.vegetableId
        val previousFamily = currentVegId?.let { catalogMap[it]?.family }
            ?: slotHistory.firstOrNull()?.family
        val recommendedFamilies = previousFamily?.let { rotationEngine.getSuggestedSuccessorFamilies(it) }.orEmpty()

        var excluded = 0
        val recommendations = mutableListOf<SuccessionRecommendation>()

        for (candidate in catalog) {
            if (climate !in candidate.climates) continue
            if (candidate.id == currentVegId) continue
            val feedback = evaluatePlacement(candidate, parcel, row, col, targetYear, history, journal, catalogMap)
            if (feedback.hasRotationConflict || feedback.hasSoilDiseaseWarning) {
                excluded++
                continue
            }

            // En pot / jardinière, exclure les cultures manifestement trop volumineuses si le volume est connu.
            if (parcel.type.isContainerBased && parcel.containerVolumeLiters != null) {
                val minVol = candidate.minContainerLiters
                if (minVol != null && minVol > parcel.containerVolumeLiters) {
                    continue
                }
            }

            var score = 0
            val reasons = mutableListOf<SuccessionReason>()

            if (previousFamily != null &&
                previousFamily.nutrientRequirement == NutrientRequirement.LIGHT_FIXER &&
                candidate.family.nutrientRequirement == NutrientRequirement.HEAVY
            ) {
                score += 4
                reasons += SuccessionReason.AFTER_NITROGEN_FIXER
            }
            if (candidate.family in recommendedFamilies) {
                score += 3
                reasons += SuccessionReason.RECOMMENDED_FAMILY
            }
            if (feedback.verdict == PlacementCompanionVerdict.FAVORABLE) {
                val goodCount = feedback.neighborInteractions.count { it.verdict == PlacementCompanionVerdict.FAVORABLE }
                score += goodCount * 2
                reasons += SuccessionReason.GOOD_NEIGHBOR
            } else if (feedback.verdict == PlacementCompanionVerdict.AVOID) {
                score -= 5
            }
            if (feedback.hasExhaustionWarning) {
                score -= 3
            }
            if (parcel.type.isContainerBased && candidate.indoorSuitable) {
                score += 2
                reasons += SuccessionReason.CONTAINER_SUITABLE
            }
            if (reasons.isEmpty()) {
                reasons += SuccessionReason.ROTATION_CLEAR
            }

            recommendations += SuccessionRecommendation(
                vegetable = candidate,
                score = score,
                reasons = reasons,
                placementFeedback = feedback,
            )
        }

        val ranked = recommendations.sortedWith(
            compareByDescending<SuccessionRecommendation> { it.score }
                .thenBy { it.placementFeedback.verdict == PlacementCompanionVerdict.AVOID }
                .thenBy { it.vegetable.name },
        ).take(limit)

        return SuccessionReport(
            previousFamily = previousFamily,
            recommendations = ranked,
            excludedByRotationOrDisease = excluded,
        )
    }

    private fun EvidenceLevel.rank(): Int = when (this) {
        EvidenceLevel.ETAYE -> 3
        EvidenceLevel.PLAUSIBLE -> 2
        EvidenceLevel.TRADITION -> 1
    }
}
