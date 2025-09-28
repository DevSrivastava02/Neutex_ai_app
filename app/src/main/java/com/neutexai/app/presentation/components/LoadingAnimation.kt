// Fixed presentation/components/LoadingAnimation.kt
// Location: app/src/main/java/com/neutexai/app/presentation/components/LoadingAnimation.kt

package com.neutexai.app.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LoadingAnimation(
    modifier: Modifier = Modifier,
    message: String = "Creating your image with AI magic..."
) {
    val infiniteTransition = rememberInfiniteTransition(label = "loading_animation")

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1500,
                easing = EaseInOutCubic
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    // Get the color outside the Canvas scope
    val primaryColor = MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Canvas(
            modifier = Modifier.size(120.dp)
        ) {
            drawLoadingCircles(rotation, scale, primaryColor)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium
            ),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        LinearProgressIndicator(
            modifier = Modifier.width(200.dp),
            color = MaterialTheme.colorScheme.primary
        )
    }
}

private fun DrawScope.drawLoadingCircles(
    rotation: Float,
    scale: Float,
    color: Color
) {
    val centerX = size.width / 2
    val centerY = size.height / 2
    val radius = size.width / 4

    repeat(8) { index ->
        val angle = (rotation + index * 45f) * (Math.PI / 180f)
        val x = centerX + cos(angle).toFloat() * radius * scale
        val y = centerY + sin(angle).toFloat() * radius * scale

        val alpha = (1f - (index * 0.1f)).coerceAtLeast(0.2f)
        val circleRadius = (8f + index * 2f) * scale

        drawCircle(
            color = color.copy(alpha = alpha),
            radius = circleRadius,
            center = Offset(x, y)
        )
    }
}