package com.yeditepe.go.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.yeditepe.go.R

enum class PlantTrait(
    @StringRes val title: Int,
    @StringRes val description: Int,
    @DrawableRes val icon: Int,
) {
    NATIVE(R.string.trait_native, R.string.trait_native_desc, R.drawable.trait_native),
    SHADE_TREE(R.string.trait_shade, R.string.trait_shade_desc, R.drawable.trait_shade),
    AUTUMN_COLOUR(R.string.trait_autumn, R.string.trait_autumn_desc, R.drawable.trait_autumn),
    BIRD_FRIENDLY(R.string.trait_bird, R.string.trait_bird_desc, R.drawable.trait_bird),
    BEE_FRIENDLY(R.string.trait_bee, R.string.trait_bee_desc, R.drawable.trait_bee),
    EVERGREEN(R.string.trait_evergreen, R.string.trait_evergreen_desc, R.drawable.trait_evergreen),
    FRAGRANT(R.string.trait_fragrant, R.string.trait_fragrant_desc, R.drawable.trait_fragrant),
    POISONOUS(R.string.trait_poisonous, R.string.trait_poisonous_desc, R.drawable.trait_poisonous),
    EDIBLE(R.string.trait_edible, R.string.trait_edible_desc, R.drawable.trait_edible),
}
