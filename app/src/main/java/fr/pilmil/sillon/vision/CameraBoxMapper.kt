package fr.pilmil.sillon.vision

import android.graphics.Bitmap
import android.graphics.Matrix
import kotlin.math.max

/** Rectangle en pixels dans le repère d'une vue à l'écran. */
data class MappedBox(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val width: Float get() = (right - left).coerceAtLeast(0f)
    val height: Float get() = (bottom - top).coerceAtLeast(0f)
}

/**
 * Conversion des coordonnées normalisées [0..1] d'un détecteur sur image tournée vers un aperçu
 * CameraX configuré en `FILL_CENTER` (recadrage centré conservant le ratio).
 */
object CameraBoxMapper {

    internal fun normalizeRotationDegrees(rotationDegrees: Int): Int = ((rotationDegrees % 360) + 360) % 360

    /**
     * Fait pivoter [bitmap] selon [rotationDegrees] (0, 90, 180, 270) pour l'aligner avec
     * l'orientation affichée avant de le passer au détecteur.
     */
    fun rotateBitmap(bitmap: Bitmap, rotationDegrees: Int): Bitmap {
        val normalized = normalizeRotationDegrees(rotationDegrees)
        if (normalized == 0) return bitmap
        val matrix = Matrix().apply { postRotate(normalized.toFloat()) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    /**
     * Projette une boîte normalisée [box] d'une image de taille [imageWidth]×[imageHeight] vers
     * un conteneur de taille [viewportWidth]×[viewportHeight] en mode `FILL_CENTER`.
     */
    fun mapFillCenter(
        box: DetectedBox,
        imageWidth: Int,
        imageHeight: Int,
        viewportWidth: Float,
        viewportHeight: Float,
    ): MappedBox? {
        if (imageWidth <= 0 || imageHeight <= 0 || viewportWidth <= 0f || viewportHeight <= 0f) return null
        val scale = max(viewportWidth / imageWidth.toFloat(), viewportHeight / imageHeight.toFloat())
        val scaledW = imageWidth * scale
        val scaledH = imageHeight * scale
        val offsetX = (viewportWidth - scaledW) / 2f
        val offsetY = (viewportHeight - scaledH) / 2f

        val left = (box.left.coerceIn(0f, 1f) * scaledW + offsetX).coerceIn(0f, viewportWidth)
        val top = (box.top.coerceIn(0f, 1f) * scaledH + offsetY).coerceIn(0f, viewportHeight)
        val right = (box.right.coerceIn(0f, 1f) * scaledW + offsetX).coerceIn(0f, viewportWidth)
        val bottom = (box.bottom.coerceIn(0f, 1f) * scaledH + offsetY).coerceIn(0f, viewportHeight)
        if (right <= left || bottom <= top) return null
        return MappedBox(left = left, top = top, right = right, bottom = bottom)
    }
}
