package com.yeditepe.go

import android.content.res.Configuration
import android.view.ContextThemeWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.yeditepe.go.model.Language
import com.yeditepe.go.ui.AppViewModel
import com.yeditepe.go.ui.AppViewModelProvider
import com.yeditepe.go.ui.navigation.YeditepeGoNavHost
import java.util.Locale

@Composable
fun YeditepeGoApp(
    navController: NavHostController = rememberNavController(),
    viewModel: AppViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val appUiState = viewModel.appUiState.collectAsState().value ?: return
    val startDestination = viewModel.startDestination.collectAsState().value ?: return

    LocalizedContent(appUiState.language) {
        YeditepeGoNavHost(
            navController = navController,
            startDestination = startDestination,
        )
    }
}

@Composable
private fun LocalizedContent(language: Language, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val localizedContext = remember(context, language) {
        val configuration = Configuration().apply { setLocale(Locale.forLanguageTag(language.tag)) }
        ContextThemeWrapper(context, context.theme).apply { applyOverrideConfiguration(configuration) }
    }
    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedContext.resources.configuration,
        content = content,
    )
}
