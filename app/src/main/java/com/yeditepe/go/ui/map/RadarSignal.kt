package com.yeditepe.go.ui.map

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.yeditepe.go.ui.theme.Blue
import com.yeditepe.go.ui.theme.Pink
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun RadarSignal(strength: Float, modifier: Modifier = Modifier) {
    val step = (strength * 2).roundToInt()
    val ringCount = step + 1
    val pulseMillis = when (step) {
        0 -> 4000
        1 -> 3400
        else -> 2800
    }
    val time by rememberInfiniteTransition(label = "radar").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(pulseMillis, easing = LinearEasing), RepeatMode.Restart),
        label = "radar pulse",
    )
    val color = lerp(Blue, Pink, strength)
    val alpha = 0.25f + 0.75f * strength

    Canvas(modifier = modifier) {
        val maxRadius = size.minDimension / 2
        repeat(ringCount) { ring ->
            val phase = (time + ring.toFloat() / ringCount) % 1f
            val radius = maxRadius * sin(PI * phase).toFloat()
            drawCircle(color = color.copy(alpha = alpha * 0.25f), radius = radius)
        }
        drawCircle(color = color.copy(alpha = alpha), radius = 4.dp.toPx())
    }
}
