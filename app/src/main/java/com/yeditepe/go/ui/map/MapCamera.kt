package com.yeditepe.go.ui.map

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.math.cos
import kotlin.math.sin

class MapCamera {
    var zoom by mutableFloatStateOf(1f)
        private set
    var rotation by mutableFloatStateOf(0f)
        private set
    var following by mutableStateOf(false)
        private set

    private var offset by mutableStateOf(Offset.Zero)

    var areaSize = Size.Zero
    var mapSize = Size.Zero

    var userPoint: Offset? = null

    fun offset(): Offset {
        val userPoint = userPoint
        if (!following || userPoint == null) return offset
        val mapCenter = Offset(mapSize.width / 2, mapSize.height / 2)
        val mapTopLeft = Offset((areaSize.width - mapSize.width) / 2, 0f)
        val areaCenter = Offset(areaSize.width / 2, areaSize.height / 2)
        return areaCenter - mapTopLeft - mapCenter - turn(userPoint - mapCenter, rotation) * zoom
    }

    fun onGesture(zoomChange: Float, offsetChange: Offset, rotationChange: Float) {
        stopFollowing()
        zoom = (zoom * zoomChange).coerceIn(MIN_ZOOM, MAX_ZOOM)
        rotation += rotationChange
        offset = keepOnScreen(offset + offsetChange, zoom)
    }

    fun onDoubleTap(point: Offset) {
        stopFollowing()
        if (zoom >= MAX_ZOOM) {
            reset()
            return
        }
        val newZoom = (zoom * 2).coerceAtMost(MAX_ZOOM)
        val fromCenter = turn(point - Offset(mapSize.width / 2, mapSize.height / 2), rotation)
        offset = keepOnScreen(offset + fromCenter * (zoom - newZoom), newZoom)
        zoom = newZoom
    }

    fun reset() {
        zoom = MIN_ZOOM
        rotation = 0f
        offset = Offset.Zero
        following = false
    }

    fun follow() {
        following = true
        if (zoom < FOLLOW_ZOOM) zoom = FOLLOW_ZOOM
    }

    private fun stopFollowing() {
        if (!following) return
        offset = offset()
        following = false
    }

    private fun keepOnScreen(offset: Offset, zoom: Float): Offset {
        val maxX = (mapSize.width * zoom + areaSize.width) / 2
        val maxY = (mapSize.height * zoom + areaSize.height) / 2
        return Offset(offset.x.coerceIn(-maxX, maxX), offset.y.coerceIn(-maxY, maxY))
    }

    companion object {
        const val MIN_ZOOM = 1f
        const val MAX_ZOOM = 4f
        const val FOLLOW_ZOOM = 2f
    }
}

fun turn(point: Offset, degrees: Float): Offset {
    val angle = Math.toRadians(degrees.toDouble())
    val cos = cos(angle).toFloat()
    val sin = sin(angle).toFloat()
    return Offset(point.x * cos - point.y * sin, point.x * sin + point.y * cos)
}
