import Foundation
import Shared

/// Pont Core ML hors-ligne enregistré au démarrage de l'application iOS.
/// Aucune requête réseau ni envoi de photo : tant que `sillon_disease.mlmodelc` n'est pas
/// embarqué dans le bundle, `status()` renvoie explicitement `available = false`.
final class CoreMLVisionBridge: NSObject, PlatformVisionBridge {
    private static let modelResource = "sillon_disease"
    private static let modelExtension = "mlmodelc"

    func status() -> VisionModelStatus {
        let hasModel = Bundle.main.url(
            forResource: Self.modelResource,
            withExtension: Self.modelExtension
        ) != nil
        if hasModel {
            return VisionModelStatus(
                available: false,
                backend: .coremlIos,
                modelVersion: nil,
                reason: "coreml_pipeline_pending_device_validation"
            )
        }
        return VisionModelStatus(
            available: false,
            backend: .unavailable,
            modelVersion: nil,
            reason: "no_bundled_model"
        )
    }

    func classifyImageBytes(jpegBytes: KotlinByteArray) -> VisionInferenceResult {
        let reason = status().reason ?? "no_bundled_model"
        return VisionInferenceResultUnavailable(reason: reason)
    }
}
