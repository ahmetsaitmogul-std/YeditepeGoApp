package com.yeditepe.go.test

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.yeditepe.go.R
import com.yeditepe.go.data.DataSource
import com.yeditepe.go.fake.FakeDataSource
import com.yeditepe.go.fake.FakePlantsRepository
import com.yeditepe.go.model.Level
import com.yeditepe.go.model.PlantTrait
import com.yeditepe.go.ui.camera.FoundScreen
import com.yeditepe.go.ui.camera.LevelUpScreen
import com.yeditepe.go.ui.camera.ScanUiState
import com.yeditepe.go.ui.collection.CollectionScreen
import com.yeditepe.go.ui.collection.CollectionViewModel
import com.yeditepe.go.ui.components.PlantCardPopup
import com.yeditepe.go.ui.info.PlantIconsScreen
import com.yeditepe.go.ui.profile.AchievementsScreen
import com.yeditepe.go.ui.profile.AchievementsViewModel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class YeditepeGoScreenTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val bay = DataSource.plants.first { it.id == FakeDataSource.bayId }

    @Test
    fun plantIconsScreen_verifyContent() {
        composeTestRule.setContent {
            PlantIconsScreen(navigateBack = {}, bottomBar = {})
        }

        PlantTrait.entries.forEach {
            composeTestRule.onNodeWithStringId(it.title).performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun achievementsScreen_verifyContent() {
        composeTestRule.setContent {
            AchievementsScreen(
                navigateBack = {},
                bottomBar = {},
                viewModel = AchievementsViewModel(FakePlantsRepository(FakeDataSource.discoveredIds)),
            )
        }

        composeTestRule.onNodeWithStringId(Level.LEAF_SPOTTER.title).assertIsDisplayed()
        composeTestRule.onNodeWithText(
            composeTestRule.activity.getString(R.string.find_n_plants, Level.PLANT_SEEKER.plantsNeeded)
        ).assertIsDisplayed()
    }

    @Test
    fun collectionScreen_foundCardOpensSheet() {
        composeTestRule.setContent {
            CollectionScreen(
                bottomBar = {},
                viewModel = CollectionViewModel(FakePlantsRepository(FakeDataSource.discoveredIds)),
            )
        }

        composeTestRule.onNodeWithText(bay.latinName).assertIsDisplayed()
        composeTestRule.onNodeWithTag("plant_card_${bay.id}").performClick()
        composeTestRule.onNodeWithStringId(bay.description).assertIsDisplayed()
    }

    @Test
    fun plantCard_verifyContent() {
        var closed = false
        composeTestRule.setContent {
            PlantCardPopup(plant = bay, onClose = { closed = true })
        }

        composeTestRule.onNodeWithText(bay.latinName).assertIsDisplayed()
        composeTestRule.onNodeWithStringId(bay.name).assertIsDisplayed()
        composeTestRule.onNodeWithStringId(bay.description).assertIsDisplayed()
        composeTestRule.onNodeWithText("#%03d".format(DataSource.plants.indexOf(bay) + 1)).assertIsDisplayed()
        bay.traits.forEach { composeTestRule.onNodeWithContentDescriptionId(it.title).assertExists() }
        composeTestRule.onNodeWithContentDescriptionId(R.string.close).performClick()
        assertTrue(closed)
    }

    @Test
    fun foundScreen_newPlant_verifyContent() {
        var added = false
        composeTestRule.setContent {
            FoundScreen(
                state = ScanUiState.Found(bay, isNew = true, foundCount = 1),
                onAddClick = { added = true },
                onBack = {},
            )
        }

        composeTestRule.onNodeWithStringId(R.string.new_plant).assertIsDisplayed()
        composeTestRule.onNodeWithText(bay.latinName).assertIsDisplayed()
        composeTestRule.onNodeWithText(
            composeTestRule.activity.getString(R.string.plants_found_of, 1, DataSource.plants.size)
        ).assertIsDisplayed()
        composeTestRule.onNodeWithStringId(R.string.add_to_collection).performClick()
        assertTrue(added)
    }

    @Test
    fun levelUpScreen_verifyContent() {
        var continued = false
        composeTestRule.setContent {
            LevelUpScreen(level = Level.PLANT_SEEKER, onContinue = { continued = true })
        }

        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.level_chip, 2)).assertIsDisplayed()
        composeTestRule.onNodeWithStringId(Level.PLANT_SEEKER.title).assertIsDisplayed()
        composeTestRule.onNodeWithStringId(R.string.continue_text).performClick()
        assertTrue(continued)
    }

    @Test
    fun collectionScreen_nothingFound_lockedCards() {
        composeTestRule.setContent {
            CollectionScreen(bottomBar = {}, viewModel = CollectionViewModel(FakePlantsRepository()))
        }

        composeTestRule.onAllNodesWithTag("plant_card_${bay.id}").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("locked_card")[0].assertIsDisplayed()
    }
}
