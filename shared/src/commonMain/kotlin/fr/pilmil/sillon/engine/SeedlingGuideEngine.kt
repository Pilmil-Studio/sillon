package fr.pilmil.sillon.engine

import fr.pilmil.sillon.data.SeedlingGuideCatalog
import fr.pilmil.sillon.model.CotyledonShape
import fr.pilmil.sillon.model.SeedlingKind
import fr.pilmil.sillon.model.SeedlingProfile
import fr.pilmil.sillon.model.StemOrScentTrait
import fr.pilmil.sillon.model.TrueLeafTrait

data class SeedlingFilter(
    val kind: SeedlingKind? = null,
    val cotyledon: CotyledonShape? = null,
    val trueLeaf: TrueLeafTrait? = null,
    val stemTrait: StemOrScentTrait? = null,
    val query: String = "",
)

/** Moteur hors-ligne de filtrage, classement et détection de confusion pour la clé visuelle des plantules. */
class SeedlingGuideEngine(
    private val catalog: List<SeedlingProfile> = SeedlingGuideCatalog.ALL,
) {
    private val byId = catalog.associateBy { it.id }

    fun filter(filter: SeedlingFilter, languageCode: String = "fr"): List<SeedlingProfile> {
        val q = filter.query.trim().lowercase()
        return catalog.filter { profile ->
            if (filter.kind != null && profile.kind != filter.kind) return@filter false
            if (filter.cotyledon != null && profile.cotyledonShape != filter.cotyledon) return@filter false
            if (filter.trueLeaf != null && filter.trueLeaf !in profile.trueLeafTraits) return@filter false
            if (filter.stemTrait != null && profile.stemTrait != filter.stemTrait) return@filter false
            if (q.isNotEmpty()) {
                val matchesText = profile.localizedName(languageCode).lowercase().contains(q) ||
                    profile.latinName.lowercase().contains(q) ||
                    profile.localizedTip(languageCode).lowercase().contains(q)
                if (!matchesText) return@filter false
            }
            true
        }.sortedWith(
            compareBy<SeedlingProfile> { it.kind != SeedlingKind.CROP }
                .thenBy { it.localizedName(languageCode) },
        )
    }

    /** Retourne les espèces souvent confondues avec [profileId] (liaison réciproque comprise). */
    fun confusableCounterparts(profileId: String): List<SeedlingProfile> {
        val target = byId[profileId] ?: return emptyList()
        val direct = target.confusedWithIds.mapNotNull { byId[it] }
        val inverse = catalog.filter { profileId in it.confusedWithIds }
        return (direct + inverse).distinctBy { it.id }.filterNot { it.id == profileId }
    }

    /**
     * Signale une incertitude dès qu'au moins un critère visuel ou de recherche est renseigné
     * et que cultures et adventices restent plausibles (évalué avant le filtre de type [SeedlingFilter.kind]
     * afin que sélectionner « Culture » ne masque pas les adventices sosies).
     */
    fun isUncertain(
        filter: SeedlingFilter,
        matches: List<SeedlingProfile>,
        languageCode: String = "fr",
    ): Boolean {
        val hasCriterion = filter.cotyledon != null ||
            filter.trueLeaf != null ||
            filter.stemTrait != null ||
            filter.query.isNotBlank()
        if (!hasCriterion || matches.isEmpty()) return false
        val unfilteredByKind = if (filter.kind != null) {
            filter(filter.copy(kind = null), languageCode)
        } else {
            matches
        }
        val hasMixedKinds = unfilteredByKind.any { it.kind == SeedlingKind.CROP } &&
            unfilteredByKind.any { it.kind == SeedlingKind.WEED }
        val onlyCotyledon = filter.cotyledon != null && filter.trueLeaf == null && filter.stemTrait == null
        return hasMixedKinds && (onlyCotyledon || unfilteredByKind.size >= 3)
    }
}
