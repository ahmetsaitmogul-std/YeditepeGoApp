package com.yeditepe.go

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.yeditepe.go.ui.map.MapCamera
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MapCameraTest {
    private fun camera() = MapCamera().apply {
        areaSize = Size(400f, 600f)
        mapSize = Size(400f, 800f)
        userPoint = Offset(100f, 700f)
    }

    private fun MapCamera.pinOnScreen(): Offset {
        val mapCenter = Offset(200f, 400f)
        val fromCenter = (userPoint!! - mapCenter) * zoom
        return mapCenter + offset() + fromCenter
    }

    @Test
    fun mapCamera_Follow_UserInTheMiddleAndZoomed() {
        val camera = camera()

        camera.follow()

        assertTrue(camera.following)
        assertEquals(MapCamera.FOLLOW_ZOOM, camera.zoom)
        assertEquals(Offset(200f, 300f), camera.pinOnScreen())
    }

    @Test
    fun mapCamera_UserWalks_MapStaysOnUser() {
        val camera = camera()
        camera.follow()

        camera.userPoint = Offset(150f, 650f)

        assertEquals(Offset(200f, 300f), camera.pinOnScreen())
    }

    @Test
    fun mapCamera_FingerMovesMap_StopsFollowingWithoutJump() {
        val camera = camera()
        camera.follow()

        camera.onGesture(zoomChange = 1f, offsetChange = Offset(10f, 0f), rotationChange = 0f)

        assertFalse(camera.following)
        assertEquals(Offset(210f, 300f), camera.pinOnScreen())
    }

    @Test
    fun mapCamera_Reset_WholeMapNorthUp() {
        val camera = camera()
        camera.onGesture(zoomChange = 3f, offsetChange = Offset(50f, 50f), rotationChange = 90f)
        camera.follow()

        camera.reset()

        assertEquals(1f, camera.zoom)
        assertEquals(0f, camera.rotation)
        assertFalse(camera.following)
        assertEquals(Offset.Zero, camera.offset())
    }
}
