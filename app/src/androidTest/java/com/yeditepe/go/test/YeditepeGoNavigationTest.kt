package com.yeditepe.go.test

import android.Manifest
import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.platform.app.InstrumentationRegistry
import com.yeditepe.go.R
import com.yeditepe.go.ui.camera.CameraDestination
import com.yeditepe.go.ui.collection.CollectionDestination
import com.yeditepe.go.ui.info.PlantIconsDestination
import com.yeditepe.go.ui.map.MapDestination
import com.yeditepe.go.ui.navigation.YeditepeGoNavHost
import com.yeditepe.go.ui.profile.AchievementsDestination
import com.yeditepe.go.ui.profile.EditProfileDestination
import com.yeditepe.go.ui.profile.ProfileDestination
import com.yeditepe.go.ui.profile.SettingsDestination
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class YeditepeGoNavigationTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navController: TestNavHostController

    @Before
    fun setupYeditepeGoNavHost() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.CAMERA).forEach {
            instrumentation.uiAutomation.grantRuntimePermission(instrumentation.targetContext.packageName, it)
        }
        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }
            YeditepeGoNavHost(navController = navController, startDestination = MapDestination.route)
        }
    }

    @Test
    fun yeditepeGoNavHost_verifyStartDestination() {
        navController.assertCurrentRouteName(MapDestination.route)
    }

    @Test
    fun yeditepeGoNavHost_clickProfile_navigatesToProfileScreen() {
        navigateToProfileScreen()
        navController.assertCurrentRouteName(ProfileDestination.route)
    }

    @Test
    fun yeditepeGoNavHost_clickBackOnProfileScreen_navigatesToMapScreen() {
        navigateToProfileScreen()
        performNavigateUp()
        navController.assertCurrentRouteName(MapDestination.route)
    }

    @Test
    fun yeditepeGoNavHost_clickInfo_navigatesToPlantIconsScreen() {
        composeTestRule.onNodeWithTag("info_button").performClick()
        navController.assertCurrentRouteName(PlantIconsDestination.route)
        performNavigateUp()
        navController.assertCurrentRouteName(MapDestination.route)
    }

    @Test
    fun yeditepeGoNavHost_clickLevel_navigatesToAchievementsScreen() {
        composeTestRule.onNodeWithTag("level_button").performClick()
        navController.assertCurrentRouteName(AchievementsDestination.route)
    }

    @Test
    fun yeditepeGoNavHost_clickAchievements_navigatesToAchievementsScreen() {
        navigateToProfileScreen()
        composeTestRule.onNodeWithStringId(R.string.achievements).performClick()
        navController.assertCurrentRouteName(AchievementsDestination.route)
    }

    @Test
    fun yeditepeGoNavHost_clickSettings_navigatesToSettingsAndBack() {
        navigateToProfileScreen()
        composeTestRule.onNodeWithStringId(R.string.settings).performClick()
        navController.assertCurrentRouteName(SettingsDestination.route)
        performNavigateUp()
        navController.assertCurrentRouteName(ProfileDestination.route)
    }

    @Test
    fun yeditepeGoNavHost_clickAvatar_navigatesToEditProfileScreen() {
        navigateToProfileScreen()
        composeTestRule.onNodeWithTag("edit_profile_button").performClick()
        navController.assertCurrentRouteName(EditProfileDestination.route)
    }

    @Test
    fun yeditepeGoNavHost_bottomBarTabs_openTheirScreens() {
        composeTestRule.onNodeWithContentDescriptionId(R.string.tab_collection).performClick()
        navController.assertCurrentRouteName(CollectionDestination.route)
        composeTestRule.onNodeWithContentDescriptionId(R.string.tab_camera).performClick()
        navController.assertCurrentRouteName(CameraDestination.route)
        composeTestRule.onNodeWithContentDescriptionId(R.string.tab_map).performClick()
        navController.assertCurrentRouteName(MapDestination.route)
    }

    private fun navigateToProfileScreen() {
        composeTestRule.onNodeWithTag("profile_button").performClick()
    }

    private fun performNavigateUp() {
        composeTestRule.onNodeWithContentDescriptionId(R.string.back).performClick()
    }
}
