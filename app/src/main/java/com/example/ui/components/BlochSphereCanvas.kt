package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.quantum.BlochCoordinates
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.QuantumIndigo
import com.example.ui.theme.QuantumViolet
import com.example.ui.theme.TextMuted
import kotlin.math.cos
import kotlin.math.sin

/**
 * BlochSphereCanvas renders a 2D isometric projection of the quantum Bloch Sphere.
 * Shows |0> top, |1> bottom, equator ellipse, and state vector arrow (theta, phi).
 */
@Composable
fun BlochSphereCanvas(
    coords: BlochCoordinates,
    modifier: Modifier = Modifier.size(100.dp)
) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2.2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Outer sphere circle
        drawCircle(
            color = TextMuted.copy(alpha = 0.35f),
            radius = radius,
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
        )

        // Z-axis vertical line (|0> to |1>)
        drawLine(
            color = TextMuted.copy(alpha = 0.45f),
            start = Offset(center.x, center.y - radius),
            end = Offset(center.x, center.y + radius),
            strokeWidth = 1.dp.toPx()
        )

        // Equator dashed ellipse
        val equatorYRadius = radius * 0.32f
        drawOval(
            color = QuantumViolet.copy(alpha = 0.35f),
            topLeft = Offset(center.x - radius, center.y - equatorYRadius),
            size = androidx.compose.ui.geometry.Size(radius * 2f, equatorYRadius * 2f),
            style = Stroke(
                width = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            )
        )

        // State vector endpoint:
        // x = r * sin(theta) * cos(phi)
        // y = r * sin(theta) * sin(phi)
        // z = r * cos(theta)
        // Isometric projection:
        val rTheta = coords.theta
        val rPhi = coords.phi

        val sinT = sin(rTheta)
        val cosT = cos(rTheta)
        val cosP = cos(rPhi)
        val sinP = sin(rPhi)

        // 3D projection onto 2D canvas
        val px = center.x + (radius * sinT * cosP * 0.9f).toFloat()
        val py = center.y - (radius * cosT * 0.9f).toFloat() + (radius * sinT * sinP * 0.28f).toFloat()

        // Vector line from center
        drawLine(
            color = QuantumCyan,
            start = center,
            end = Offset(px, py),
            strokeWidth = 2.5.dp.toPx()
        )

        // Vector tip dot
        drawCircle(
            color = QuantumIndigo,
            radius = 4.dp.toPx(),
            center = Offset(px, py)
        )
    }
}
