package com.yeditepe.go.test

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import com.yeditepe.go.R
import com.yeditepe.go.fake.FakeLocationRepository
import com.yeditepe.go.fake.FakePlantsRepository
import com.yeditepe.go.fake.FakeSettingsRepository
import com.yeditepe.go.ui.map.MapScreen
import com.yeditepe.go.ui.map.MapViewModel
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.math.cos
import kotlin.math.sin

class MapGestureTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val map get() = composeTestRule.onNodeWithContentDescription(
        composeTestRule.activity.getString(R.string.campus_map)
    )

    @Before
    fun setUp() {
        composeTestRule.setContent {
            MapScreen(
                navigateToProfile = {},
                navigateToAchievements = {},
                navigateToPlantIcons = {},
                bottomBar = {},
                viewModel = MapViewModel(FakePlantsRepository(), FakeSettingsRepository(), FakeLocationRepository()),
            )
        }
    }

    private fun corner(): Offset = map.fetchSemanticsNode().positionInRoot

    private fun mapWidth(): Int = map.fetchSemanticsNode().size.width

    @Test
    fun campusMap_pinchOut_mapGetsBigger() {
        val before = corner()

        map.performTouchInput {
            pinch(center - Offset(100f, 0f), center - Offset(200f, 0f), center + Offset(100f, 0f), center + Offset(200f, 0f))
        }

        assertTrue(corner().x < before.x - mapWidth() * 0.3f)
    }

    @Test
    fun campusMap_twoFingersTurn_mapTurns() {
        val before = corner()

        map.performTouchInput {
            val radius = 150f
            fun finger(angle: Double, side: Int) =
                center + Offset(side * radius * cos(angle).toFloat(), side * radius * sin(angle).toFloat())
            down(0, finger(0.0, 1))
            down(1, finger(0.0, -1))
            for (step in 1..20) {
                val angle = Math.PI / 2 * step / 20
                updatePointerTo(0, finger(angle, 1))
                updatePointerTo(1, finger(angle, -1))
                move()
            }
            up(0)
            up(1)
        }

        assertTrue(corner().x > before.x + mapWidth() * 0.5f)
    }
}
