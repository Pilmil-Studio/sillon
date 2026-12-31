package fr.pilmil.sillon.ui.doctor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import fr.pilmil.sillon.model.CotyledonShape
import fr.pilmil.sillon.shared.resources.*
import org.jetbrains.compose.resources.stringResource

/**
 * Schéma botanique filaire dessiné sur Canvas pour chaque forme de cotylédons.
 * Encre à fort contraste en mode clair et sombre, sans couleur seule.
 */
@Composable
fun CotyledonDiagramCanvas(
    shape: CotyledonShape,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(shape.labelRes())
    val cd = stringResource(Res.string.seedling_cot_diagram_cd, label)
    val ink = MaterialTheme.colorScheme.onSurface
    val fill = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)

    Canvas(
        modifier = modifier
            .size(34.dp)
            .semantics { contentDescription = cd },
    ) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Tige courte
        if (shape != CotyledonShape.SINGLE_BLADE) {
            drawLine(ink, Offset(cx, h * 0.88f), Offset(cx, h * 0.50f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        }

        when (shape) {
            CotyledonShape.ROUNDED -> {
                drawCircle(fill, radius = w * 0.16f, center = Offset(cx - w * 0.18f, h * 0.42f))
                drawCircle(ink, radius = w * 0.16f, center = Offset(cx - w * 0.18f, h * 0.42f), style = stroke)
                drawCircle(fill, radius = w * 0.16f, center = Offset(cx + w * 0.18f, h * 0.42f))
                drawCircle(ink, radius = w * 0.16f, center = Offset(cx + w * 0.18f, h * 0.42f), style = stroke)
            }
            CotyledonShape.LANCEOLATE -> {
                drawOval(fill, topLeft = Offset(cx - w * 0.40f, h * 0.34f), size = Size(w * 0.36f, h * 0.17f))
                drawOval(ink, topLeft = Offset(cx - w * 0.40f, h * 0.34f), size = Size(w * 0.36f, h * 0.17f), style = stroke)
                drawOval(fill, topLeft = Offset(cx + w * 0.04f, h * 0.34f), size = Size(w * 0.36f, h * 0.17f))
                drawOval(ink, topLeft = Offset(cx + w * 0.04f, h * 0.34f), size = Size(w * 0.36f, h * 0.17f), style = stroke)
            }
            CotyledonShape.KIDNEY_NOTCHED -> {
                val left = Path().apply {
                    moveTo(cx, h * 0.50f)
                    cubicTo(cx - w * 0.14f, h * 0.24f, cx - w * 0.42f, h * 0.24f, cx - w * 0.38f, h * 0.46f)
                    cubicTo(cx - w * 0.36f, h * 0.58f, cx - w * 0.14f, h * 0.58f, cx, h * 0.50f)
                }
                val right = Path().apply {
                    moveTo(cx, h * 0.50f)
                    cubicTo(cx + w * 0.14f, h * 0.24f, cx + w * 0.42f, h * 0.24f, cx + w * 0.38f, h * 0.46f)
                    cubicTo(cx + w * 0.36f, h * 0.58f, cx + w * 0.14f, h * 0.58f, cx, h * 0.50f)
                }
                drawPath(left, fill)
                drawPath(left, ink, style = stroke)
                drawPath(right, fill)
                drawPath(right, ink, style = stroke)
            }
            CotyledonShape.HEART -> {
                val leaf = Path().apply {
                    moveTo(cx, h * 0.52f)
                    cubicTo(cx - w * 0.34f, h * 0.24f, cx - w * 0.42f, h * 0.52f, cx - w * 0.14f, h * 0.58f)
                    lineTo(cx, h * 0.52f)
                    cubicTo(cx + w * 0.34f, h * 0.24f, cx + w * 0.42f, h * 0.52f, cx + w * 0.14f, h * 0.58f)
                    close()
                }
                drawPath(leaf, fill)
                drawPath(leaf, ink, style = stroke)
            }
            CotyledonShape.LINEAR -> {
                val left = Path().apply {
                    moveTo(cx, h * 0.52f)
                    quadraticTo(cx - w * 0.22f, h * 0.30f, cx - w * 0.38f, h * 0.24f)
                }
                val right = Path().apply {
                    moveTo(cx, h * 0.52f)
                    quadraticTo(cx + w * 0.22f, h * 0.30f, cx + w * 0.38f, h * 0.24f)
                }
                drawPath(left, ink, style = stroke)
                drawPath(right, ink, style = stroke)
            }
            CotyledonShape.SINGLE_BLADE -> {
                val blade = Path().apply {
                    moveTo(cx - w * 0.08f, h * 0.88f)
                    quadraticTo(cx - w * 0.10f, h * 0.22f, cx + w * 0.16f, h * 0.18f)
                    quadraticTo(cx + w * 0.26f, h * 0.22f, cx + w * 0.18f, h * 0.36f)
                }
                drawPath(blade, ink, style = stroke)
            }
        }
    }
}

internal fun CotyledonShape.labelRes() = when (this) {
    CotyledonShape.ROUNDED -> Res.string.seedling_cot_rounded
    CotyledonShape.LANCEOLATE -> Res.string.seedling_cot_lanceolate
    CotyledonShape.KIDNEY_NOTCHED -> Res.string.seedling_cot_kidney
    CotyledonShape.HEART -> Res.string.seedling_cot_heart
    CotyledonShape.LINEAR -> Res.string.seedling_cot_linear
    CotyledonShape.SINGLE_BLADE -> Res.string.seedling_cot_single_blade
}
