package com.yeditepe.go.ui.profile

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yeditepe.go.R
import com.yeditepe.go.model.Avatar
import com.yeditepe.go.ui.AppViewModelProvider
import com.yeditepe.go.ui.components.AppTextField
import com.yeditepe.go.ui.components.AvatarImage
import com.yeditepe.go.ui.components.PillButton
import com.yeditepe.go.ui.components.ScreenHeader
import com.yeditepe.go.ui.navigation.NavigationDestination
import com.yeditepe.go.ui.theme.Pink
import com.yeditepe.go.ui.theme.SemiBold17
import kotlinx.coroutines.launch

object EditProfileDestination : NavigationDestination {
    override val route = "edit_profile"
}

@Composable
fun EditProfileScreen(
    navigateBack: () -> Unit,
    viewModel: EditProfileViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.editProfileUiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        ScreenHeader(title = stringResource(R.string.edit_profile), onBack = navigateBack)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(16.dp))
            AvatarImage(avatar = uiState.selectedAvatar, size = 108.dp)
            Spacer(Modifier.height(28.dp))
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    text = stringResource(R.string.name),
                    style = SemiBold17,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 12.dp),
                )
                Spacer(Modifier.height(5.dp))
                AppTextField(
                    value = uiState.name,
                    onValueChange = viewModel::updateName,
                    placeholder = stringResource(R.string.your_name),
                )
            }
            Spacer(Modifier.height(25.dp))
            Text(text = stringResource(R.string.choose_avatar), style = SemiBold17, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            AvatarGrid(selected = uiState.selectedAvatar, onSelect = viewModel::updateAvatar)
            Spacer(Modifier.height(16.dp))
        }
        Spacer(Modifier.height(9.dp))
        PillButton(
            text = stringResource(R.string.save_changes),
            onClick = {
                coroutineScope.launch {
                    viewModel.saveProfile()
                    navigateBack()
                }
            },
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth(),
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun AvatarGrid(selected: Avatar, onSelect: (Avatar) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Avatar.entries.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(30.dp)) {
                row.forEach { avatar ->
                    AvatarOption(avatar, avatar == selected, onClick = { onSelect(avatar) })
                }
            }
        }
    }
}

@Composable
private fun AvatarOption(avatar: Avatar, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(90.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("avatar_${avatar.name}"),
    ) {
        if (isSelected) {
            Box(
                Modifier
                    .size(88.dp)
                    .border(3.dp, Pink, CircleShape)
            )
        }
        AvatarImage(avatar = avatar, size = 78.dp, ring = 0.dp)
        if (isSelected) {
            Image(
                painter = painterResource(R.drawable.avatar_check),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 4.dp, bottom = 4.dp)
                    .size(26.dp),
            )
        }
    }
}
