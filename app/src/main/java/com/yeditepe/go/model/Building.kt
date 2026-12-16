package com.yeditepe.go.model

import androidx.annotation.StringRes

data class Building(
    @StringRes val name: Int,
    val outline: List<Float>,
) {
    fun contains(x: Float, y: Float): Boolean {
        var inside = false
        val count = outline.size / 2
        var j = count - 1
        for (i in 0 until count) {
            val xi = outline[2 * i]
            val yi = outline[2 * i + 1]
            val xj = outline[2 * j]
            val yj = outline[2 * j + 1]
            if ((yi > y) != (yj > y) && x < (xj - xi) * (y - yi) / (yj - yi) + xi) {
                inside = !inside
            }
            j = i
        }
        return inside
    }
}
