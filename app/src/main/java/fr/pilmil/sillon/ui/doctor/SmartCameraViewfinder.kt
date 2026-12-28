package fr.pilmil.sillon.ui.doctor

import android.content.Context
import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import fr.pilmil.sillon.R
import fr.pilmil.sillon.shared.resources.*
import fr.pilmil.sillon.ui.theme.SillonTheme
import fr.pilmil.sillon.vision.CameraBoxMapper
import fr.pilmil.sillon.vision.DetectedBox
import fr.pilmil.sillon.vision.FrameQuality
import fr.pilmil.sillon.vision.FrameQualityAnalyzer
import fr.pilmil.sillon.vision.FrameQualityStatus
import fr.pilmil.sillon.vision.FrameTip
import fr.pilmil.sillon.vision.LeafDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.Executors
import org.jetbrains.compose.resources.stringResource

/**
 * Viseur caméra interactif plein-écran avec assistant de cadrage intelligent :
 * - Cadre dynamique coloré (Vert optimal / Jaune moyen / Rouge inexploitable)
 * - Déclenchement manuel uniquement : un déclenchement automatique partait trop tôt
 *   (une image verte et nette passe en « optimal » pendant qu'on s'approche de la plante).
 */
@Composable
fun SmartCameraViewfinder(
    outputFile: File,
    onPhotoCaptured: (File) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current
    val executor = remember { Executors.newSingleThreadExecutor() }

    var quality by remember {
        mutableStateOf(FrameQuality(FrameQualityStatus.WARNING, 0f, 0f, 0f, "Cadrez la feuille au centre"))
    }
    var liveDetection by remember { mutableStateOf<Triple<DetectedBox, Int, Int>?>(null) }
    var leafDetector by remember { mutableStateOf<LeafDetector?>(null) }
    LaunchedEffect(Unit) {
        leafDetector = withContext(Dispatchers.IO) { LeafDetector.load(context) }
    }
    DisposableEffect(leafDetector) {
        onDispose { leafDetector?.close() }
    }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var isDisposed by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }

    val frameColor by animateColorAsState(
        targetValue = when (quality.status) {
            FrameQualityStatus.OPTIMAL -> Color(0xFF2E7D32) // Vert vif
            FrameQualityStatus.WARNING -> Color(0xFFF9A825) // Jaune ambré
            FrameQualityStatus.UNUSABLE -> Color(0xFFD32F2F) // Rouge alerte
        },
        animationSpec = tween(300),
        label = "frameColor",
    )

    fun takePhoto() {
        if (isCapturing) return
        val capture = imageCapture ?: return
        isCapturing = true
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)

        val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()
        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    onPhotoCaptured(outputFile)
                }

                override fun onError(exception: ImageCaptureException) {
                    isCapturing = false
                }
            },
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            isDisposed = true
            cameraProvider?.unbindAll()
            executor.shutdown()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // Flux caméra
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                }

                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener({
                    val provider = runCatching { cameraProviderFuture.get() }.getOrNull() ?: return@addListener
                    if (isDisposed) {
                        provider.unbindAll()
                        return@addListener
                    }
                    cameraProvider = provider

                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    val capture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()
                    imageCapture = capture

                    val analysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()

                    val qualityAnalyzer = FrameQualityAnalyzer(
                        tipText = { tip -> ctx.getString(frameTipRes(tip)) },
                    ) { evaluated ->
                        ContextCompat.getMainExecutor(ctx).execute {
                            quality = evaluated
                        }
                    }
                    var lastDetectMs = 0L
                    analysis.setAnalyzer(executor) { image ->
                        val now = System.currentTimeMillis()
                        val detector = leafDetector
                        if (detector != null && now - lastDetectMs >= 500L) {
                            lastDetectMs = now
                            val detected = runCatching {
                                val raw = image.toBitmap()
                                val rotated = CameraBoxMapper.rotateBitmap(raw, image.imageInfo.rotationDegrees)
                                if (rotated !== raw) raw.recycle()
                                val box = detector.detectBestBox(rotated, minScore = 0.30f)
                                val w = rotated.width
                                val h = rotated.height
                                rotated.recycle()
                                box?.let { Triple(it, w, h) }
                            }.getOrNull()
                            ContextCompat.getMainExecutor(ctx).execute {
                                liveDetection = detected
                            }
                        }
                        qualityAnalyzer.analyze(image)
                    }

                    try {
                        provider.unbindAll()
                        provider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            capture,
                            analysis,
                        )
                    } catch (_: Exception) {
                    }
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            },
            modifier = Modifier.fillMaxSize(),
        )

        // Cadre de visée central dynamique + boîte YOLO en direct projetée après rotation et recadrage FILL_CENTER
        val boxStrokeColor = SillonTheme.colors.synergy
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.78f)
                .aspectRatio(1f)
                .border(width = 4.dp, color = frameColor, shape = RoundedCornerShape(4.dp)),
        )

        liveDetection?.let { (box, imgW, imgH) ->
            Canvas(modifier = Modifier.fillMaxSize()) {
                val mapped = CameraBoxMapper.mapFillCenter(box, imgW, imgH, size.width, size.height)
                if (mapped != null && mapped.width > 12f && mapped.height > 12f) {
                    drawRoundRect(
                        color = boxStrokeColor,
                        topLeft = Offset(mapped.left, mapped.top),
                        size = Size(mapped.width, mapped.height),
                        cornerRadius = CornerRadius(4f, 4f),
                        style = Stroke(width = 5f),
                    )
                }
            }
        }

        // Barre supérieure : bouton fermer + statut + 3 indicateurs (Netteté / Lumière / Végétal)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(Res.string.camera_close),
                        tint = Color.White,
                    )
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.border(1.dp, frameColor.copy(alpha = 0.8f), RoundedCornerShape(4.dp)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(frameColor, CircleShape),
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = when (quality.status) {
                                FrameQualityStatus.OPTIMAL -> stringResource(Res.string.camera_optimal)
                                FrameQualityStatus.WARNING -> stringResource(Res.string.camera_acceptable)
                                FrameQualityStatus.UNUSABLE -> stringResource(Res.string.camera_unusable)
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            ) {
                QualityMetricPill(
                    label = stringResource(Res.string.camera_metric_sharpness),
                    ok = quality.sharpness >= 13.0f,
                )
                QualityMetricPill(
                    label = stringResource(Res.string.camera_metric_exposure),
                    ok = quality.brightness in 45.0f..225.0f,
                )
                QualityMetricPill(
                    label = stringResource(Res.string.camera_metric_plant),
                    ok = quality.plantCoverage >= 0.25f,
                )
                if (liveDetection != null) {
                    QualityMetricPill(
                        label = stringResource(Res.string.camera_metric_leaf_locked),
                        ok = true,
                    )
                }
            }
        }

        // Zone inférieure : conseil textuel + bouton de déclenchement manuel permanent
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 40.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Conseil contextuel
            Surface(
                color = Color.Black.copy(alpha = 0.7f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.padding(bottom = 20.dp),
            ) {
                Text(
                    text = quality.tip,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }

            // Bouton de capture manuel
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(80.dp)
                    .border(width = 4.dp, color = Color.White, shape = CircleShape)
                    .padding(6.dp),
            ) {
                IconButton(
                    onClick = { takePhoto() },
                    enabled = !isCapturing,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (quality.status == FrameQualityStatus.OPTIMAL) frameColor else Color.White,
                            CircleShape,
                        ),
                ) {
                    if (isCapturing) {
                        CircularProgressIndicator(
                            color = Color.Black,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(32.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = stringResource(Res.string.camera_capture),
                            tint = if (quality.status == FrameQualityStatus.OPTIMAL) Color.White else Color.Black,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.camera_press_when_green),
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 12.sp,
            )
        }
    }
}

private fun frameTipRes(tip: FrameTip): Int = when (tip) {
    FrameTip.POSITION -> R.string.frame_tip_position
    FrameTip.BLURRY -> R.string.frame_tip_blurry
    FrameTip.DARK -> R.string.frame_tip_dark
    FrameTip.GLARE -> R.string.frame_tip_glare
    FrameTip.CLOSER -> R.string.frame_tip_closer
    FrameTip.CENTER -> R.string.frame_tip_center
    FrameTip.OPTIMAL -> R.string.frame_tip_optimal
}

@Composable
private fun QualityMetricPill(label: String, ok: Boolean) {
    val okState = stringResource(Res.string.camera_metric_state_ok)
    val warnState = stringResource(Res.string.camera_metric_state_warn)
    val indicatorColor = if (ok) SillonTheme.colors.synergy else SillonTheme.colors.alert
    Surface(
        color = Color.Black.copy(alpha = 0.72f),
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier
            .border(1.dp, indicatorColor, RoundedCornerShape(4.dp))
            .semantics(mergeDescendants = true) {
                stateDescription = if (ok) okState else warnState
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = if (ok) Icons.Filled.Check else Icons.Filled.Warning,
                contentDescription = null,
                tint = indicatorColor,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
