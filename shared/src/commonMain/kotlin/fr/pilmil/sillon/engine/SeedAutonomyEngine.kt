package fr.pilmil.sillon.engine

import fr.pilmil.sillon.data.SeedSavingCatalog
import fr.pilmil.sillon.data.VegetableCatalog
import fr.pilmil.sillon.model.Garden
import fr.pilmil.sillon.model.PollinationType
import fr.pilmil.sillon.model.SeedDifficulty
import fr.pilmil.sillon.model.SeedLot
import fr.pilmil.sillon.model.SeedSavingProfile

/** État estimé du pouvoir germinatif d'un lot de semences selon son année de récolte. */
enum class SeedViabilityStatus {
    /** Dans la fenêtre optimale : il reste au moins 2 ans de durée germinative attendue. */
    FRESH,

    /** Dernière année optimale : à ressemer de préférence cette saison. */
    USE_SOON,

    /** À la limite de la durée moyenne : faire un test de germination (10 graines sur papier humide). */
    TEST_GERMINATION,

    /** Durée moyenne dépassée : tester impérativement avant semis et semer plus dru. */
    EXPIRED,
}

data class SeedViabilityAssessment(
    val lot: SeedLot,
    val profile: SeedSavingProfile?,
    val ageYears: Int,
    val expectedYears: Int,
    val remainingYears: Int,
    val status: SeedViabilityStatus,
)

data class GardenSeedAutonomy(
    val plantedVegetableIds: Set<String>,
    val coveredBySavedSeeds: Set<String>,
    val easyToSavePlanted: Set<String>,
    val lotsToResowSoon: List<SeedViabilityAssessment>,
    val seedBearingSlots: Int,
    val autonomyPercent: Int,
)

object SeedAutonomyEngine {
    fun evaluateViability(lot: SeedLot, currentYear: Int): SeedViabilityAssessment {
        val veg = VegetableCatalog.getById(lot.vegetableId)
        val profile = veg?.let(SeedSavingCatalog::forVegetable)
        val expected = profile?.viabilityYears ?: 3
        val age = (currentYear - lot.harvestYear).coerceAtLeast(0)
        val remaining = expected - age
        val status = if (profile?.pollination == PollinationType.VEGETATIVE) {
            when {
                age == 0 -> SeedViabilityStatus.FRESH
                age == 1 -> SeedViabilityStatus.USE_SOON
                else -> SeedViabilityStatus.EXPIRED
            }
        } else {
            when {
                remaining >= 2 -> SeedViabilityStatus.FRESH
                remaining == 1 -> SeedViabilityStatus.USE_SOON
                remaining == 0 -> SeedViabilityStatus.TEST_GERMINATION
                else -> SeedViabilityStatus.EXPIRED
            }
        }
        return SeedViabilityAssessment(
            lot = lot,
            profile = profile,
            ageYears = age,
            expectedYears = expected,
            remainingYears = remaining,
            status = status,
        )
    }

    fun analyze(garden: Garden, currentYear: Int): GardenSeedAutonomy {
        val plantedIds = garden.parcels
            .flatMap { it.slots }
            .mapNotNull { it.vegetableId?.let(VegetableCatalog::canonicalId) }
            .toSet()

        val seedBearingSlots = garden.parcels
            .flatMap { it.slots }
            .count { it.vegetableId != null && it.seedBearing }

        val assessments = garden.seedLots.map { evaluateViability(it, currentYear) }
        val activeSeedIds = assessments
            .filter { it.status != SeedViabilityStatus.EXPIRED }
            .map { VegetableCatalog.canonicalId(it.lot.vegetableId) }
            .toSet()

        val covered = plantedIds.intersect(activeSeedIds)
        val easyToSave = plantedIds
            .filter { id ->
                val profile = VegetableCatalog.getById(id)?.let(SeedSavingCatalog::forVegetable)
                id !in activeSeedIds &&
                    profile != null &&
                    profile.pollination != PollinationType.VEGETATIVE &&
                    profile.difficulty == SeedDifficulty.FACILE
            }
            .toSet()

        val toResow = assessments.filter {
            it.profile?.pollination != PollinationType.VEGETATIVE &&
                (it.status == SeedViabilityStatus.USE_SOON || it.status == SeedViabilityStatus.TEST_GERMINATION || it.status == SeedViabilityStatus.EXPIRED)
        }.sortedBy { it.remainingYears }

        val percent = if (plantedIds.isEmpty()) 0 else ((covered.size * 100) / plantedIds.size).coerceIn(0, 100)

        return GardenSeedAutonomy(
            plantedVegetableIds = plantedIds,
            coveredBySavedSeeds = covered,
            easyToSavePlanted = easyToSave,
            lotsToResowSoon = toResow,
            seedBearingSlots = seedBearingSlots,
            autonomyPercent = percent,
        )
    }
}
