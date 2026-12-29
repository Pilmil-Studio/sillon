package fr.pilmil.sillon.ui.garden

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import fr.pilmil.sillon.engine.SpacingGuide
import fr.pilmil.sillon.shared.resources.*
import fr.pilmil.sillon.ui.theme.SillonTheme
import org.jetbrains.compose.resources.stringResource
import kotlin.math.min

/**
 * Instrument dessiné sur Canvas : plan d'espacement exact d'une case 30 × 30 cm
 * avec grille interne et repères numériques en monospace.
 */
@Composable
fun SpacingGuideCanvas(
    guide: SpacingGuide,
    modifier: Modifier = Modifier,
) {
    val gridColor = MaterialTheme.colorScheme.outline
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant
    val dotColor = MaterialTheme.colorScheme.primary
    val onDotBorder = MaterialTheme.colorScheme.onBackground
    val description = stringResource(
        Res.string.placement_spacing_cd,
        guide.plantsPerSquare,
        guide.spacingInRowCm,
        guide.spacingBetweenRowsCm,
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Canvas(
            modifier = Modifier
                .size(84.dp)
                .semantics { contentDescription = description },
        ) {
            val pad = 4.dp.toPx()
            val side = size.minDimension - pad * 2f
            drawRect(
                color = surfaceColor,
                topLeft = Offset(pad, pad),
                size = Size(side, side),
            )
            drawRect(
                color = onDotBorder,
                topLeft = Offset(pad, pad),
                size = Size(side, side),
                style = Stroke(width = 1.5.dp.toPx()),
            )

            val cellW = side / guide.gridCols
            val cellH = side / guide.gridRows

            for (c in 1 until guide.gridCols) {
                val x = pad + c * cellW
                drawLine(gridColor, Offset(x, pad), Offset(x, pad + side), strokeWidth = 1.dp.toPx())
            }
            for (r in 1 until guide.gridRows) {
                val y = pad + r * cellH
                drawLine(gridColor, Offset(pad, y), Offset(pad + side, y), strokeWidth = 1.dp.toPx())
            }

            val dotRadius = (min(cellW, cellH) * 0.24f).coerceIn(3.dp.toPx(), 10.dp.toPx())
            var placed = 0
            for (r in 0 until guide.gridRows) {
                for (c in 0 until guide.gridCols) {
                    if (placed >= guide.plantsPerSquare) break
                    val cx = pad + c * cellW + cellW / 2f
                    val cy = pad + r * cellH + cellH / 2f
                    drawCircle(color = dotColor, radius = dotRadius, center = Offset(cx, cy))
                    drawCircle(
                        color = onDotBorder,
                        radius = dotRadius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                    placed++
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = stringResource(Res.string.placement_spacing_label),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    letterSpacing = 0.08.em,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(Res.string.placement_spacing_density, guide.plantsPerSquare),
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = FontFamily.Monospace),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(Res.string.placement_spacing_row, guide.spacingInRowCm),
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(Res.string.placement_spacing_between, guide.spacingBetweenRowsCm),
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (guide.needsMultipleSquares) {
                Text(
                    text = stringResource(Res.string.placement_spacing_multi, guide.recommendedSquares),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    fontWeight = FontWeight.SemiBold,
                    color = SillonTheme.colors.alert,
                )
            }
        }
    }
}
