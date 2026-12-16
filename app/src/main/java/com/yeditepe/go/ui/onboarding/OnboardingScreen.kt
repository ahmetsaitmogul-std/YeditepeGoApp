package com.yeditepe.go.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yeditepe.go.R
import com.yeditepe.go.ui.AppViewModelProvider
import com.yeditepe.go.ui.components.RoundActionButton
import com.yeditepe.go.ui.login.LinkText
import com.yeditepe.go.ui.navigation.NavigationDestination
import com.yeditepe.go.ui.theme.Black24
import com.yeditepe.go.ui.theme.LightBlue
import com.yeditepe.go.ui.theme.Pink
import com.yeditepe.go.ui.theme.SemiBold17

object OnboardingDestination : NavigationDestination {
    override val route = "onboarding"
}

private data class OnboardingPage(
    @DrawableRes val image: Int,
    val width: Int,
    val height: Int,
    @StringRes val title: Int,
    @StringRes val text: Int,
)

private val pages = listOf(
    OnboardingPage(R.drawable.onboarding_map, 335, 354, R.string.onboarding_1_title, R.string.onboarding_1_text),
    OnboardingPage(R.drawable.onboarding_scan, 336, 358, R.string.onboarding_2_title, R.string.onboarding_2_text),
    OnboardingPage(R.drawable.onboarding_level, 412, 380, R.string.onboarding_3_title, R.string.onboarding_3_text),
)

@Composable
fun OnboardingScreen(
    navigateToLogin: () -> Unit,
    viewModel: OnboardingViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val pageIndex by viewModel.page.collectAsState()
    val page = pages[pageIndex]
    val isLast = pageIndex == pages.lastIndex
    val finish = {
        viewModel.finish()
        navigateToLogin()
    }
    BackHandler(enabled = pageIndex > 0) { viewModel.previousPage() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Box(
            contentAlignment = Alignment.CenterEnd,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, end = 22.dp)
                .height(30.dp),
        ) {
            LinkText(text = stringResource(R.string.skip), onClick = finish)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp),
        ) {
            Image(
                painter = painterResource(page.image),
                contentDescription = null,
                modifier = Modifier.size(width = page.width.dp, height = page.height.dp),
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(text = stringResource(page.title), style = Black24, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))
        Text(
            text = stringResource(page.text),
            style = SemiBold17,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 50.dp),
        )
        Spacer(Modifier.weight(1f))
        PageDots(selected = pageIndex)
        Spacer(Modifier.height(29.dp))
        RoundActionButton(
            image = R.drawable.round_next,
            label = stringResource(if (isLast) R.string.lets_start else R.string.next),
            onClick = { if (!viewModel.nextPage()) finish() },
        )
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun PageDots(selected: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        pages.indices.forEach { index ->
            Box(
                Modifier
                    .size(width = if (index == selected) 24.dp else 8.dp, height = 8.dp)
                    .background(if (index == selected) Pink else LightBlue, RoundedCornerShape(50))
            )
        }
    }
}
