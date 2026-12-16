package com.yeditepe.go.model

import androidx.annotation.StringRes
import com.yeditepe.go.R

enum class Level(
    val number: Int,
    @StringRes val title: Int,
    @StringRes val description: Int,
    val plantsNeeded: Int,
) {
    LEAF_SPOTTER(1, R.string.level_1, R.string.level_1_desc, 0),
    PLANT_SEEKER(2, R.string.level_2, R.string.level_2_desc, 3),
    GREEN_THUMB(3, R.string.level_3, R.string.level_3_desc, 10),
    BOTANIST(4, R.string.level_4, R.string.level_4_desc, 25),
    HEAD_GARDENER(5, R.string.level_5, R.string.level_5_desc, 40);

    companion object {
        fun forPlants(found: Int): Level = entries.last { found >= it.plantsNeeded }
    }
}
