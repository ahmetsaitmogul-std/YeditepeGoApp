package com.yeditepe.go.ui.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.yeditepe.go.ui.theme.ButtonBorder
import com.yeditepe.go.ui.theme.LightBlue
import com.yeditepe.go.ui.theme.Pink
import com.yeditepe.go.ui.theme.White

@Composable
private fun MapButton(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.5.dp, ButtonBorder, CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description },
    ) {
        content()
    }
}

@Composable
fun CompassButton(rotation: Float, description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    MapButton(description = description, onClick = onClick, modifier = modifier) {
        Canvas(
            modifier = Modifier
                .size(26.dp)
                .rotate(rotation),
        ) {
            val middle = Offset(size.width / 2, size.height / 2)
            val half = size.width * 0.22f
            drawPath(Path().apply {
                moveTo(middle.x, 0f)
                lineTo(middle.x + half, middle.y)
                lineTo(middle.x - half, middle.y)
                close()
            }, color = Pink)
            drawPath(Path().apply {
                moveTo(middle.x, size.height)
                lineTo(middle.x + half, middle.y)
                lineTo(middle.x - half, middle.y)
                close()
            }, color = LightBlue)
            drawCircle(color = White, radius = 2.5.dp.toPx(), center = middle)
        }
    }
}

@Composable
fun LocationButton(
    following: Boolean,
    hasLocation: Boolean,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = when {
        following -> Pink
        hasLocation -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    MapButton(description = description, onClick = onClick, modifier = modifier) {
        Canvas(modifier = Modifier.size(24.dp)) {
            val middle = Offset(size.width / 2, size.height / 2)
            val line = 2.dp.toPx()
            val ring = size.width * 0.32f
            drawCircle(color = color, radius = ring, style = Stroke(line))
            if (following) drawCircle(color = color, radius = ring * 0.5f)
            drawLine(color, Offset(middle.x, 0f), Offset(middle.x, middle.y - ring), line)
            drawLine(color, Offset(middle.x, size.height), Offset(middle.x, middle.y + ring), line)
            drawLine(color, Offset(0f, middle.y), Offset(middle.x - ring, middle.y), line)
            drawLine(color, Offset(size.width, middle.y), Offset(middle.x + ring, middle.y), line)
        }
    }
}
