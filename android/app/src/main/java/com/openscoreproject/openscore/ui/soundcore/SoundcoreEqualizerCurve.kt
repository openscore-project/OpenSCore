package com.openscoreproject.openscore.ui.soundcore

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.openscoreproject.openscore.lib.wrapper.Equalizer

@Composable
fun SoundcoreEqualizerCurve(
    equalizer: Equalizer,
    values: List<Short>,
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val guideColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    Canvas(
        modifier
            .fillMaxWidth()
            .height(110.dp),
    ) {
        if (values.isEmpty()) return@Canvas
        val min = equalizer.min.toFloat()
        val max = equalizer.max.toFloat()
        val range = (max - min).takeIf { it != 0f } ?: 1f
        val points = values.mapIndexed { index, value ->
            val x = if (values.size == 1) 0f else index.toFloat() / (values.size - 1).toFloat()
            val y = ((value - min) / range).coerceIn(0f, 1f)
            Offset(x * size.width, (1f - y) * size.height)
        }

        val zeroY = (1f - ((0f - min) / range).coerceIn(0f, 1f)) * size.height
        drawLine(
            color = guideColor,
            start = Offset(0f, zeroY),
            end = Offset(size.width, zeroY),
            strokeWidth = 1.dp.toPx(),
        )

        val line = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (index in 1 until points.size) {
                val previous = points[index - 1]
                val current = points[index]
                val midX = (previous.x + current.x) / 2f
                cubicTo(midX, previous.y, midX, current.y, current.x, current.y)
            }
        }

        val fill = Path().apply {
            addPath(line)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(
            path = fill,
            brush = Brush.verticalGradient(
                colors = listOf(
                    lineColor.copy(alpha = 0.28f),
                    lineColor.copy(alpha = 0.02f),
                ),
                endY = size.height,
            ),
        )
        drawPath(
            path = line,
            brush = Brush.horizontalGradient(
                colors = listOf(lineColor.copy(alpha = 0.55f), lineColor),
            ),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}
