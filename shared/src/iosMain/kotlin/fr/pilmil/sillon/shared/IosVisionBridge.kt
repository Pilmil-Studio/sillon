package fr.pilmil.sillon.shared

import fr.pilmil.sillon.vision.PlatformVisionBridge
import fr.pilmil.sillon.vision.UnavailableVisionBridge
import fr.pilmil.sillon.vision.VisionInferenceResult
import fr.pilmil.sillon.vision.VisionModelStatus
import fr.pilmil.sillon.vision.VisionRuntimeBackend
import platform.Foundation.NSBundle

/**
 * Registre du pont vision local sur iOS (Core ML ou LiteRT).
 * En l'absence de modèle `.mlmodelc` dans le bundle iOS, l'état reste explicitement indisponible.
 */
object IosVisionBridgeRegistry {
    var current: PlatformVisionBridge = DefaultIosVisionBridge
        private set

    fun register(bridge: PlatformVisionBridge) {
        current = bridge
    }

    fun reset() {
        current = DefaultIosVisionBridge
    }
}

private object DefaultIosVisionBridge : PlatformVisionBridge {
    private const val MODEL_NAME = "sillon_disease"
    private const val MODEL_EXT = "mlmodelc"

    private fun hasBundledModel(): Boolean =
        NSBundle.mainBundle.URLForResource(MODEL_NAME, withExtension = MODEL_EXT) != null

    override fun status(): VisionModelStatus = if (hasBundledModel()) {
        VisionModelStatus(
            available = false,
            backend = VisionRuntimeBackend.COREML_IOS,
            reason = "swift_bridge_not_registered",
        )
    } else {
        UnavailableVisionBridge.status()
    }

    override fun classifyImageBytes(jpegBytes: ByteArray): VisionInferenceResult =
        VisionInferenceResult.Unavailable(status().reason ?: "no_bundled_model")
}
