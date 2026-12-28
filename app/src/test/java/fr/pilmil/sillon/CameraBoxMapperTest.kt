package fr.pilmil.sillon

import fr.pilmil.sillon.vision.CameraBoxMapper
import fr.pilmil.sillon.vision.DetectedBox
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class CameraBoxMapperTest {

    @Test
    fun fillCenterPreservesCenterWhenAspectRatiosDiffer() {
        // Image portrait 480x640 (ratio 3:4) affichée dans un viewport 1080x1920 (ratio 9:16).
        // scale = max(1080/480=2.25, 1920/640=3.0) = 3.0 -> scaledW = 1440, scaledH = 1920, offsetX = -180
        val centerBox = DetectedBox(0.25f, 0.25f, 0.75f, 0.75f, score = 0.9f, classIndex = 0)
        val mapped = CameraBoxMapper.mapFillCenter(
            box = centerBox,
            imageWidth = 480,
            imageHeight = 640,
            viewportWidth = 1080f,
            viewportHeight = 1920f,
        )
        assertNotNull(mapped)
        mapped!!
        assertEquals(180f, mapped.left, 0.5f)
        assertEquals(480f, mapped.top, 0.5f)
        assertEquals(900f, mapped.right, 0.5f)
        assertEquals(1440f, mapped.bottom, 0.5f)
    }

    @Test
    fun fillCenterClampsBoxesCroppedOutsideViewport() {
        // Boîte complètement dans la marge horizontale rognée à gauche (< offsetX)
        val edgeBox = DetectedBox(0.0f, 0.1f, 0.1f, 0.5f, score = 0.8f, classIndex = 0)
        val mapped = CameraBoxMapper.mapFillCenter(
            box = edgeBox,
            imageWidth = 480,
            imageHeight = 640,
            viewportWidth = 1080f,
            viewportHeight = 1920f,
        )
        // 0.1 * 1440 - 180 = -36 -> rogné hors écran -> null
        assertNull(mapped)
    }

    @Test
    fun normalizeRotationDegreesHandlesMultiplesAndNegatives() {
        assertEquals(0, CameraBoxMapper.normalizeRotationDegrees(0))
        assertEquals(90, CameraBoxMapper.normalizeRotationDegrees(90))
        assertEquals(180, CameraBoxMapper.normalizeRotationDegrees(180))
        assertEquals(270, CameraBoxMapper.normalizeRotationDegrees(270))
        assertEquals(0, CameraBoxMapper.normalizeRotationDegrees(360))
        assertEquals(270, CameraBoxMapper.normalizeRotationDegrees(-90))
        assertEquals(90, CameraBoxMapper.normalizeRotationDegrees(450))
    }

    @Test
    fun invalidDimensionsReturnNull() {
        val box = DetectedBox(0.1f, 0.1f, 0.9f, 0.9f, score = 0.8f, classIndex = 0)
        assertNull(CameraBoxMapper.mapFillCenter(box, 0, 640, 1080f, 1920f))
        assertNull(CameraBoxMapper.mapFillCenter(box, 480, 640, 0f, 1920f))
    }
}
