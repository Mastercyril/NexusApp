package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.QuantumIndigo

/**
 * QuantumWaveform: Audio & decoherence telemetry visualizer.
 */
@Composable
fun QuantumWaveform(
    amplitudes: List<Float>,
    isActive: Boolean,
    modifier: Modifier = Modifier.height(28.dp)
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave_osc")
    val pulseFactor by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_factor"
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val bars = amplitudes.ifEmpty { List(16) { 0.2f } }
        for (i in bars.indices) {
            val base = bars[i]
            val heightFraction = if (isActive) {
                (base * pulseFactor * (0.8f + (i % 3) * 0.15f)).coerceIn(0.12f, 1f)
            } else {
                0.15f
            }
            val color = if (i % 2 == 0) QuantumCyan else QuantumIndigo

            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .fillMaxHeight(fraction = heightFraction)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (isActive) color else Color.Gray.copy(alpha = 0.4f))
            )
        }
    }
}
