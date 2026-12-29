package fr.pilmil.sillon.model

/** Type de jeune pousse dans la clé visuelle Extension B. */
enum class SeedlingKind {
    CROP,
    WEED,
}

/** Forme botanique des cotylédons (premières feuilles séminales). */
enum class CotyledonShape {
    ROUNDED,
    LANCEOLATE,
    KIDNEY_NOTCHED,
    HEART,
    LINEAR,
    SINGLE_BLADE,
}

/** Aspect des deux premières vraies feuilles. */
enum class TrueLeafTrait {
    ENTIRE,
    SERRATED,
    LOBED,
    FEATHERY,
    LINEAR,
    HAIRY,
}

/** Indice complémentaire sur la tige, la sève ou l'odeur au froissement. */
enum class StemOrScentTrait {
    NEUTRAL,
    REDDISH,
    AROMATIC,
    MILKY_SAP,
    HAIRY,
}

data class SeedlingLocalizedText(
    val commonName: String,
    val identificationTip: String,
)

/** Profil structuré hors-ligne d'un semis potager ou d'une adventice fréquente. */
data class SeedlingProfile(
    val id: String,
    val kind: SeedlingKind,
    val latinName: String,
    val vegetableId: String? = null,
    val cotyledonShape: CotyledonShape,
    val trueLeafTraits: Set<TrueLeafTrait>,
    val stemTrait: StemOrScentTrait = StemOrScentTrait.NEUTRAL,
    val confusedWithIds: List<String> = emptyList(),
    val texts: Map<String, SeedlingLocalizedText>,
) {
    fun localizedName(languageCode: String): String {
        val code = languageCode.lowercase().substringBefore('-').substringBefore('_')
        return texts[code]?.commonName ?: texts["en"]?.commonName ?: texts["fr"]?.commonName ?: id
    }

    fun localizedTip(languageCode: String): String {
        val code = languageCode.lowercase().substringBefore('-').substringBefore('_')
        return texts[code]?.identificationTip ?: texts["en"]?.identificationTip ?: texts["fr"]?.identificationTip.orEmpty()
    }
}

/** Résultat normalisé prêt pour un futur classifieur photo TFLite Extension B (100 % hors-ligne). */
data class SeedlingPhotoResult(
    val profileId: String,
    val confidence: Float,
    val isRejected: Boolean = profileId == SeedlingClassifierContract.REJECT_CLASS_ID,
)

/** Contrat prêt à accueillir un futur modèle TFLite « Semis ou adventice ? » sans changer l'UI. */
interface SeedlingClassifierContract {
    val isModelBundled: Boolean
    val supportedProfileIds: Set<String>

    fun classify(imageBytes: ByteArray): List<SeedlingPhotoResult>

    companion object {
        const val REJECT_CLASS_ID = "incertain_autre_plante"
        const val RECOMMENDED_CONFIDENCE_THRESHOLD = 0.70f
    }
}
