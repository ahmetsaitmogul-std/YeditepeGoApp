package com.yeditepe.go.ui.profile

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yeditepe.go.R
import com.yeditepe.go.model.Language
import com.yeditepe.go.ui.AppViewModelProvider
import com.yeditepe.go.ui.components.ScreenHeader
import com.yeditepe.go.ui.navigation.NavigationDestination
import com.yeditepe.go.ui.theme.Blue
import com.yeditepe.go.ui.theme.Divider
import com.yeditepe.go.ui.theme.ExtraBold17
import com.yeditepe.go.ui.theme.LightBlue
import com.yeditepe.go.ui.theme.Pink
import com.yeditepe.go.ui.theme.White
import com.yeditepe.go.ui.theme.Bold17

object SettingsDestination : NavigationDestination {
    override val route = "settings"
}

@Composable
fun SettingsScreen(
    navigateBack: () -> Unit,
    navigateToLogin: () -> Unit,
    bottomBar: @Composable () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val settings by viewModel.settingsUiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            ScreenHeader(title = stringResource(R.string.settings), onBack = navigateBack)
            Spacer(Modifier.height(46.dp))
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                SettingRow(icon = R.drawable.settings_vibration, title = stringResource(R.string.vibration)) {
                    Toggle(on = settings.vibration, onChange = viewModel::updateVibration)
                }
                Box(
                    Modifier
                        .padding(vertical = 13.dp)
                        .fillMaxWidth()
                        .height(1.5.dp)
                        .background(Divider)
                )
                SettingRow(icon = R.drawable.settings_language, title = stringResource(R.string.language)) {
                    LanguageSwitch(selected = settings.language, onSelect = viewModel::updateLanguage)
                }
            }
            Spacer(Modifier.height(18.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable {
                        viewModel.signOut()
                        navigateToLogin()
                    }
                    .testTag("log_out"),
            ) {
                Text(text = stringResource(R.string.log_out), style = ExtraBold17, color = Pink)
            }
        }
        Box(Modifier.align(Alignment.BottomCenter)) { bottomBar() }
    }
}

@Composable
private fun SettingRow(@DrawableRes icon: Int, title: String, control: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(40.dp)) {
        Image(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(40.dp))
        Spacer(Modifier.width(14.dp))
        Text(text = title, style = ExtraBold17, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        control()
    }
}

@Composable
private fun Toggle(on: Boolean, onChange: (Boolean) -> Unit) {
    val description = stringResource(if (on) R.string.on else R.string.off)
    Box(
        contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart,
        modifier = Modifier
            .padding(end = 2.dp)
            .size(width = 52.dp, height = 30.dp)
            .clip(RoundedCornerShape(50))
            .background(if (on) Pink else LightBlue)
            .clickable { onChange(!on) }
            .semantics {
                role = Role.Switch
                stateDescription = description
            }
            .testTag("vibration_switch")
            .padding(3.dp),
    ) {
        Box(
            Modifier
                .size(24.dp)
                .background(White, CircleShape)
        )
    }
}

@Composable
private fun LanguageSwitch(selected: Language, onSelect: (Language) -> Unit) {
    Row(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background, RoundedCornerShape(50))
            .padding(2.dp),
    ) {
        Language.entries.forEach { language ->
            val isSelected = language == selected
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(width = 42.dp, height = 28.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isSelected) Blue else MaterialTheme.colorScheme.background)
                    .clickable { onSelect(language) }
                    .testTag("language_${language.name}"),
            ) {
                Text(text = language.name, style = Bold17, color = if (isSelected) White else MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
