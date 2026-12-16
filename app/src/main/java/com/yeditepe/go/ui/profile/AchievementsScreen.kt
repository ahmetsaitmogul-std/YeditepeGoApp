package com.yeditepe.go.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yeditepe.go.R
import com.yeditepe.go.data.DataSource
import com.yeditepe.go.model.Level
import com.yeditepe.go.ui.AppViewModelProvider
import com.yeditepe.go.ui.components.ScreenHeader
import com.yeditepe.go.ui.navigation.NavigationDestination
import com.yeditepe.go.ui.theme.ExtraBold17
import com.yeditepe.go.ui.theme.ExtraBold28
import com.yeditepe.go.ui.theme.GreyTextLocked
import com.yeditepe.go.ui.theme.LightPink
import com.yeditepe.go.ui.theme.Matcha
import com.yeditepe.go.ui.theme.Pink
import com.yeditepe.go.ui.theme.White
import com.yeditepe.go.ui.theme.Black15
import com.yeditepe.go.ui.theme.Bold17
import com.yeditepe.go.ui.theme.SemiBold17

object AchievementsDestination : NavigationDestination {
    override val route = "achievements"
}

@Composable
fun AchievementsScreen(
    navigateBack: () -> Unit,
    bottomBar: @Composable () -> Unit,
    viewModel: AchievementsViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.achievementsUiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 110.dp),
        ) {
            ScreenHeader(title = stringResource(R.string.achievements), onBack = navigateBack)
            Spacer(Modifier.height(24.dp))
            CurrentLevelCard(uiState.level)
            Spacer(Modifier.height(20.dp))
            Level.entries.filter { it != uiState.level }.forEach { level ->
                LevelRow(level = level, reached = level.plantsNeeded <= uiState.discoveredCount)
                Spacer(Modifier.height(12.dp))
            }
        }
        Box(Modifier.align(Alignment.BottomCenter)) { bottomBar() }
    }
}

@Composable
private fun CurrentLevelCard(level: Level) {
    Column(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
            .background(Pink, RoundedCornerShape(24.dp))
            .padding(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 22.dp)
            .testTag("current_level"),
    ) {
        Row {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .size(76.dp)
                    .background(Matcha, CircleShape),
            ) {
                Image(
                    painter = painterResource(R.drawable.level_star_big),
                    contentDescription = null,
                    modifier = Modifier.size(width = 42.dp, height = 40.dp),
                )
            }
            Spacer(Modifier.width(17.dp))
            Column {
                Text(text = stringResource(R.string.level_chip, level.number), style = Black15, color = LightPink)
                Text(text = stringResource(level.title), style = ExtraBold28, color = White)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(text = stringResource(level.description), style = Bold17, color = White)
    }
}

@Composable
private fun LevelRow(level: Level, reached: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
            .height(74.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
            .padding(start = 17.dp),
    ) {
        Image(
            painter = painterResource(if (reached) R.drawable.level_star else R.drawable.lock_circle),
            contentDescription = null,
            modifier = Modifier.size(46.dp),
        )
        Spacer(Modifier.width(13.dp))
        Column {
            Text(
                text = stringResource(R.string.level_row_title, level.number, stringResource(level.title)),
                style = ExtraBold17,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = when {
                    level.plantsNeeded == 0 -> stringResource(R.string.start_level)
                    level.plantsNeeded >= DataSource.plants.size -> stringResource(R.string.find_every_plant_short)
                    else -> stringResource(R.string.find_n_plants, level.plantsNeeded)
                },
                style = SemiBold17,
                color = GreyTextLocked,
            )
        }
    }
}
