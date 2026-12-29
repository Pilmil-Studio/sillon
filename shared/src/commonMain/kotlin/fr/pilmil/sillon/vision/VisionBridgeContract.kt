package fr.pilmil.sillon.vision

/** Moteur d'inférence photo hors-ligne utilisé sur la plateforme courante. */
enum class VisionRuntimeBackend {
    LITERT_ANDROID,
    COREML_IOS,
    LITERT_IOS,
    UNAVAILABLE,
}

data class VisionModelStatus(
    val available: Boolean,
    val backend: VisionRuntimeBackend,
    val modelVersion: String? = null,
    val reason: String? = null,
)

sealed interface VisionInferenceResult {
    data class Predictions(
        val scoresByClass: Map<String, Float>,
        val modelVersion: String,
    ) : VisionInferenceResult

    data class Unavailable(val reason: String) : VisionInferenceResult

    data class Error(val message: String) : VisionInferenceResult
}

/**
 * Contrat multiplateforme synchrone (simple pour l'interop Kotlin/Native <-> Swift)
 * destiné au pont Core ML / LiteRT sur iOS et à l'abstraction Android.
 * Aucune donnée image ne quitte jamais l'appareil.
 */
interface PlatformVisionBridge {
    fun status(): VisionModelStatus

    fun classifyImageBytes(jpegBytes: ByteArray): VisionInferenceResult
}

/** Implémentation explicite et honnête tant qu'aucun modèle Core ML / LiteRT n'est embarqué. */
object UnavailableVisionBridge : PlatformVisionBridge {
    override fun status(): VisionModelStatus = VisionModelStatus(
        available = false,
        backend = VisionRuntimeBackend.UNAVAILABLE,
        reason = "no_bundled_model",
    )

    override fun classifyImageBytes(jpegBytes: ByteArray): VisionInferenceResult =
        VisionInferenceResult.Unavailable("no_bundled_model")
}
