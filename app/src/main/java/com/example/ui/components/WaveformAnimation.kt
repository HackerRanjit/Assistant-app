package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.PrimaryCyan
import com.example.ui.theme.SecondaryPurple
import kotlin.math.sin

@Composable
fun WaveformAnimation(
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        val width = size.width
        val height = size.height
        val centerY = height / 2

        if (!isActive) {
            // Static smooth line when idle
            drawLine(
                color = PrimaryCyan.copy(alpha = 0.3f),
                start = Offset(0f, centerY),
                end = Offset(width, centerY),
                strokeWidth = 2f
            )
            return@Canvas
        }

        // Animated sine wave path 1
        val path1 = Path()
        path1.moveTo(0f, centerY)

        val path2 = Path()
        path2.moveTo(0f, centerY)

        val wavelength = width / 2.5f
        val amplitude = height * 0.35f

        var x = 0f
        while (x <= width) {
            val y1 = centerY + amplitude * sin((x / wavelength) * (2 * Math.PI) + phase).toFloat()
            val y2 = centerY + (amplitude * 0.7f) * sin((x / (wavelength * 0.8f)) * (2 * Math.PI) - phase).toFloat()

            path1.lineTo(x, y1)
            path2.lineTo(x, y2)

            x += 4f
        }

        drawPath(
            path = path1,
            color = PrimaryCyan,
            style = Stroke(width = 4f)
        )

        drawPath(
            path = path2,
            color = SecondaryPurple,
            style = Stroke(width = 3f)
        )
    }
}
