package com.yeditepe.go.model

import kotlin.math.cos
import kotlin.math.sqrt

object CampusMap {
    const val WIDTH = 412f
    const val HEIGHT = 717f

    private const val ORIGIN_LAT = 40.97
    private const val ORIGIN_LON = 29.15
    private const val METRES_PER_DEGREE = 111_320.0
    private val lonScale = cos(Math.toRadians(40.9716))

    private const val A = 0.6181953299882235
    private const val B = 0.5698216620452691
    private const val C = -100.87492782173958
    private const val D = 0.5966163779568272
    private const val E = -0.6266320755447607
    private const val F = 255.06892169957624

    private fun east(longitude: Double) = (longitude - ORIGIN_LON) * lonScale * METRES_PER_DEGREE

    private fun north(latitude: Double) = (latitude - ORIGIN_LAT) * METRES_PER_DEGREE

    fun x(latitude: Double, longitude: Double): Float =
        (A * east(longitude) + B * north(latitude) + C).toFloat()

    fun y(latitude: Double, longitude: Double): Float =
        (D * east(longitude) + E * north(latitude) + F).toFloat()

    fun isOnMap(latitude: Double, longitude: Double): Boolean =
        x(latitude, longitude) in 0f..WIDTH && y(latitude, longitude) in 0f..HEIGHT

    fun distance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dx = east(lon1) - east(lon2)
        val dy = north(lat1) - north(lat2)
        return sqrt(dx * dx + dy * dy)
    }
}
