package fr.pilmil.sillon

import fr.pilmil.sillon.vision.UnavailableVisionBridge
import fr.pilmil.sillon.vision.VisionInferenceResult
import fr.pilmil.sillon.vision.VisionRuntimeBackend
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class VisionBridgeContractTest {
    @Test
    fun unavailableBridgeReportsHonestly() {
        val status = UnavailableVisionBridge.status()
        assertFalse(status.available)
        assertEquals(VisionRuntimeBackend.UNAVAILABLE, status.backend)
        assertEquals("no_bundled_model", status.reason)

        val result = UnavailableVisionBridge.classifyImageBytes(byteArrayOf(1, 2, 3))
        assertTrue(result is VisionInferenceResult.Unavailable)
    }
}
