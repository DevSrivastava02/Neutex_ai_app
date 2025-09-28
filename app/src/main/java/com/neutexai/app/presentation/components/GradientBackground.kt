package com.neutexai.app.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GradientBackground(
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "gradient_animation")

    val animatedOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 10000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "gradient_offset"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val backgroundColor = MaterialTheme.colorScheme.background

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .drawBehind {
                drawAnimatedGradient(
                    animatedOffset,
                    primaryColor,
                    secondaryColor,
                    backgroundColor
                )
            }
    ) {
        content()
    }
}

private fun DrawScope.drawAnimatedGradient(
    offset: Float,
    primaryColor: Color,
    secondaryColor: Color,
    backgroundColor: Color
) {
    val centerX = size.width / 2
    val centerY = size.height / 2
    val radius = size.width.coerceAtLeast(size.height) * 0.8f

    // Create animated gradient circles
    repeat(3) { index ->
        val angleOffset = offset + (index * 120f)
        val x = centerX + cos(Math.toRadians(angleOffset.toDouble())).toFloat() * (radius * 0.3f)
        val y = centerY + sin(Math.toRadians(angleOffset.toDouble())).toFloat() * (radius * 0.3f)

        val gradientRadius = radius * (0.4f + index * 0.1f)
        val alpha = 0.1f - (index * 0.02f)

        val gradient = Brush.radialGradient(
            colors = listOf(
                when (index % 2) {
                    0 -> primaryColor.copy(alpha = alpha)
                    else -> secondaryColor.copy(alpha = alpha)
                },
                Color.Transparent
            ),
            center = Offset(x, y),
            radius = gradientRadius
        )

        drawCircle(
            brush = gradient,
            radius = gradientRadius,
            center = Offset(x, y)
        )
    }
}
