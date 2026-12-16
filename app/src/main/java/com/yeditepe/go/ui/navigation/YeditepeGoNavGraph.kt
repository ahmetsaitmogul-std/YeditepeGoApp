package com.yeditepe.go.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.yeditepe.go.ui.camera.CameraDestination
import com.yeditepe.go.ui.camera.CameraScreen
import com.yeditepe.go.ui.collection.CollectionDestination
import com.yeditepe.go.ui.collection.CollectionScreen
import com.yeditepe.go.ui.components.BottomBar
import com.yeditepe.go.ui.components.Tab
import com.yeditepe.go.ui.info.PlantIconsDestination
import com.yeditepe.go.ui.info.PlantIconsScreen
import com.yeditepe.go.ui.login.ForgotPasswordDestination
import com.yeditepe.go.ui.login.ForgotPasswordScreen
import com.yeditepe.go.ui.login.LoginDestination
import com.yeditepe.go.ui.login.LoginScreen
import com.yeditepe.go.ui.login.SignUpDestination
import com.yeditepe.go.ui.login.SignUpScreen
import com.yeditepe.go.ui.map.MapDestination
import com.yeditepe.go.ui.map.MapScreen
import com.yeditepe.go.ui.onboarding.OnboardingDestination
import com.yeditepe.go.ui.onboarding.OnboardingScreen
import com.yeditepe.go.ui.profile.AchievementsDestination
import com.yeditepe.go.ui.profile.AchievementsScreen
import com.yeditepe.go.ui.profile.EditProfileDestination
import com.yeditepe.go.ui.profile.EditProfileScreen
import com.yeditepe.go.ui.profile.ProfileDestination
import com.yeditepe.go.ui.profile.ProfileScreen
import com.yeditepe.go.ui.profile.SettingsDestination
import com.yeditepe.go.ui.profile.SettingsScreen

@Composable
fun YeditepeGoNavHost(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier,
) {
    val bottomBar: @Composable (Tab?) -> Unit = { selected ->
        BottomBar(
            selected = selected,
            onTabClick = { tab ->
                navController.openTab(
                    when (tab) {
                        Tab.MAP -> MapDestination.route
                        Tab.CAMERA -> CameraDestination.route
                        Tab.COLLECTION -> CollectionDestination.route
                    }
                )
            },
        )
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(route = OnboardingDestination.route) {
            OnboardingScreen(
                navigateToLogin = {
                    navController.navigate(LoginDestination.route) {
                        popUpTo(OnboardingDestination.route) { inclusive = true }
                    }
                }
            )
        }
        composable(route = LoginDestination.route) {
            LoginScreen(
                navigateToMap = {
                    navController.navigate(MapDestination.route) {
                        popUpTo(LoginDestination.route) { inclusive = true }
                    }
                },
                navigateToSignUp = { navController.navigate(SignUpDestination.route) },
                navigateToForgotPassword = { navController.navigate(ForgotPasswordDestination.route) },
            )
        }
        composable(route = SignUpDestination.route) {
            SignUpScreen(navigateBack = { navController.popBackStack() })
        }
        composable(route = ForgotPasswordDestination.route) {
            ForgotPasswordScreen(navigateBack = { navController.popBackStack() })
        }
        composable(route = MapDestination.route) {
            MapScreen(
                navigateToProfile = { navController.navigate(ProfileDestination.route) },
                navigateToAchievements = { navController.navigate(AchievementsDestination.route) },
                navigateToPlantIcons = { navController.navigate(PlantIconsDestination.route) },
                bottomBar = { bottomBar(Tab.MAP) },
            )
        }
        composable(route = CameraDestination.route) {
            CameraScreen(
                navigateToMap = { navController.openTab(MapDestination.route) },
                navigateToCollection = { navController.openTab(CollectionDestination.route) },
                bottomBar = { bottomBar(Tab.CAMERA) },
            )
        }
        composable(route = CollectionDestination.route) {
            CollectionScreen(bottomBar = { bottomBar(Tab.COLLECTION) })
        }
        composable(route = ProfileDestination.route) {
            ProfileScreen(
                navigateBack = { navController.popBackStack() },
                navigateToEditProfile = { navController.navigate(EditProfileDestination.route) },
                navigateToAchievements = { navController.navigate(AchievementsDestination.route) },
                navigateToSettings = { navController.navigate(SettingsDestination.route) },
                bottomBar = { bottomBar(null) },
            )
        }
        composable(route = EditProfileDestination.route) {
            EditProfileScreen(navigateBack = { navController.popBackStack() })
        }
        composable(route = AchievementsDestination.route) {
            AchievementsScreen(
                navigateBack = { navController.popBackStack() },
                bottomBar = { bottomBar(null) },
            )
        }
        composable(route = SettingsDestination.route) {
            SettingsScreen(
                navigateBack = { navController.popBackStack() },
                navigateToLogin = {
                    navController.navigate(LoginDestination.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                bottomBar = { bottomBar(null) },
            )
        }
        composable(route = PlantIconsDestination.route) {
            PlantIconsScreen(
                navigateBack = { navController.popBackStack() },
                bottomBar = { bottomBar(null) },
            )
        }
    }
}

fun NavHostController.openTab(route: String) {
    navigate(route) {
        popUpTo(MapDestination.route)
        launchSingleTop = true
    }
}
