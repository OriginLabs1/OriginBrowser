package cc.origin.browser.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.min

/** The Origin mark: an open orbit, a point of beginning, and one bright satellite. */
@Composable
fun OrbitMark(
    modifier: Modifier = Modifier,
    tint: Color = OriginColors.Ivory,
    accent: Color = OriginColors.Lime,
) {
    Canvas(modifier) {
        val s = min(size.width, size.height)
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = s * 0.32f

        drawCircle(
            color = tint.copy(alpha = 0.14f),
            radius = radius * 1.3f,
            center = center,
            style = Stroke(width = s * 0.012f),
        )
        drawArc(
            color = tint,
            startAngle = 330f,
            sweepAngle = 300f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = s * 0.075f, cap = StrokeCap.Round),
        )
        drawCircle(
            color = accent,
            radius = s * 0.105f,
            center = Offset(center.x + radius * 0.5f, center.y - radius * 0.866f),
        )
        drawCircle(color = tint, radius = s * 0.07f, center = center)
    }
}

/** A quiet shield, drawn rather than imported. */
@Composable
fun ShieldGlyph(
    modifier: Modifier = Modifier,
    tint: Color = OriginColors.Moss,
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.05f)
            lineTo(w * 0.92f, h * 0.2f)
            lineTo(w * 0.92f, h * 0.51f)
            cubicTo(w * 0.92f, h * 0.78f, w * 0.7f, h * 0.93f, w * 0.5f, h * 0.98f)
            cubicTo(w * 0.3f, h * 0.93f, w * 0.08f, h * 0.78f, w * 0.08f, h * 0.51f)
            lineTo(w * 0.08f, h * 0.2f)
            close()
        }
        drawPath(path, color = tint.copy(alpha = 0.12f))
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round),
        )
        // check mark
        val check = Path().apply {
            moveTo(w * 0.32f, h * 0.52f)
            lineTo(w * 0.45f, h * 0.64f)
            lineTo(w * 0.68f, h * 0.38f)
        }
        drawPath(check, tint, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** Extension mark: four cells, one of them switched on. */
@Composable
fun PuzzleGlyph(
    modifier: Modifier = Modifier,
    tint: Color = OriginColors.Moss,
    accent: Color = OriginColors.Lime,
) {
    Canvas(modifier) {
        val s = min(size.width, size.height)
        val gap = s * 0.09f
        val cell = (s - gap) / 2f
        val corner = CornerRadius(s * 0.12f)

        drawRoundRect(tint.copy(alpha = 0.22f), Offset(0f, 0f), Size(cell, cell), corner)
        drawRoundRect(tint.copy(alpha = 0.22f), Offset(cell + gap, 0f), Size(cell, cell), corner)
        drawRoundRect(tint.copy(alpha = 0.22f), Offset(0f, cell + gap), Size(cell, cell), corner)
        drawRoundRect(accent, Offset(cell + gap, cell + gap), Size(cell, cell), corner)
    }
}
