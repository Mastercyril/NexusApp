package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quantum.Complex
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.QuantumIndigo
import com.example.ui.theme.QuantumViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

/**
 * StateVectorBars displays the top quantum basis state amplitudes and probabilities.
 */
@Composable
fun StateVectorBars(
    stateVector: List<Complex>,
    numQubits: Int,
    modifier: Modifier = Modifier
) {
    // Filter to top non-zero or highest amplitude states
    val indexed = stateVector.mapIndexed { idx, c ->
        val bitstring = idx.toString(2).padStart(numQubits, '0')
        val prob = c.magnitudeSquared()
        Triple(bitstring, c, prob)
    }.sortedByDescending { it.third }.take(8)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for ((bits, amp, prob) in indexed) {
            val animatedProb by animateFloatAsState(targetValue = prob.toFloat(), label = "prob_bar")

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "|$bits⟩",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuantumCyan,
                    modifier = Modifier.widthIn(min = 52.dp, max = 86.dp)
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(PanelBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction = animatedProb.coerceIn(0.01f, 1f))
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(QuantumIndigo, QuantumCyan)
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = String.format("%.1f%%", prob * 100),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = TextPrimary,
                    modifier = Modifier.width(46.dp)
                )

                Text(
                    text = amp.toString(),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = TextMuted,
                    modifier = Modifier.width(90.dp)
                )
            }
        }
    }
}
