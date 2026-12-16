package com.yeditepe.go.ui.profile

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yeditepe.go.R
import com.yeditepe.go.data.DataSource
import com.yeditepe.go.ui.AppViewModelProvider
import com.yeditepe.go.ui.components.AvatarImage
import com.yeditepe.go.ui.components.ScreenHeader
import com.yeditepe.go.ui.navigation.NavigationDestination
import com.yeditepe.go.ui.theme.ButtonBorder
import com.yeditepe.go.ui.theme.ExtraBold28
import com.yeditepe.go.ui.theme.Pink
import com.yeditepe.go.ui.theme.White
import com.yeditepe.go.ui.theme.Bold28
import com.yeditepe.go.ui.theme.SemiBold17
import com.yeditepe.go.ui.theme.ExtraBold17

object ProfileDestination : NavigationDestination {
    override val route = "profile"
}

@Composable
fun ProfileScreen(
    navigateBack: () -> Unit,
    navigateToEditProfile: () -> Unit,
    navigateToAchievements: () -> Unit,
    navigateToSettings: () -> Unit,
    bottomBar: @Composable () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.profileUiState.collectAsState()
    val total = DataSource.plants.size

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 110.dp),
        ) {
            ScreenHeader(title = stringResource(R.string.profile), onBack = navigateBack)
            Spacer(Modifier.height(20.dp))
            Box(modifier = Modifier.size(113.dp)) {
                AvatarImage(
                    avatar = uiState.avatar,
                    size = 113.dp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = navigateToEditProfile)
                        .testTag("edit_profile_button"),
                )
                Image(
                    painter = painterResource(R.drawable.edit_badge),
                    contentDescription = stringResource(R.string.edit_profile),
                    modifier = Modifier
                        .offset(x = 84.dp, y = 84.dp)
                        .size(width = 45.dp, height = 50.dp)
                        .clip(CircleShape)
                        .clickable(onClick = navigateToEditProfile),
                )
            }
            Spacer(Modifier.height(28.dp))
            Text(
                text = uiState.name.ifBlank { stringResource(R.string.guest_explorer) },
                style = Bold28,
                color = MaterialTheme.colorScheme.onBackground,
            )
            uiState.email?.let { email ->
                Spacer(Modifier.height(10.dp))
                EmailChip(email)
            }
            Spacer(Modifier.height(26.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 24.dp),
            ) {
                StatCard("${uiState.discoveredCount}", stringResource(R.string.plants_found), Pink, Modifier.weight(1f))
                StatCard(
                    "${uiState.discoveredCount * 100 / total}%",
                    stringResource(R.string.of_plants, total),
                    MaterialTheme.colorScheme.onSurface,
                    Modifier.weight(1f),
                )
                StatCard("${uiState.level.number}", stringResource(R.string.level), MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
            }
            Spacer(Modifier.height(24.dp))
            MenuCard(R.drawable.menu_achievements, stringResource(R.string.achievements), navigateToAchievements)
            Spacer(Modifier.height(12.dp))
            MenuCard(R.drawable.menu_settings, stringResource(R.string.settings), navigateToSettings)
        }
        Box(Modifier.align(Alignment.BottomCenter)) { bottomBar() }
    }
}

@Composable
private fun EmailChip(email: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.5.dp, ButtonBorder, RoundedCornerShape(50))
            .padding(start = 4.dp, end = 16.dp, top = 4.dp, bottom = 4.dp)
            .testTag("profile_email"),
    ) {
        Image(
            painter = painterResource(R.drawable.mail_icon),
            contentDescription = null,
            modifier = Modifier.size(30.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = email,
            style = SemiBold17,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StatCard(number: String, label: String, numberColor: Color, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .height(100.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
            .padding(top = 17.dp),
    ) {
        Text(text = number, style = ExtraBold28, color = numberColor)
        Spacer(Modifier.height(12.dp))
        Text(text = label, style = SemiBold17, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}

@Composable
private fun MenuCard(@DrawableRes icon: Int, title: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(start = 12.dp, end = 21.dp),
    ) {
        Image(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(36.dp))
        Spacer(Modifier.width(14.dp))
        Text(text = title, style = ExtraBold17, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Image(
            painter = painterResource(R.drawable.ic_chevron),
            contentDescription = null,
            modifier = Modifier.size(width = 9.5.dp, height = 16.5.dp),
        )
    }
}
