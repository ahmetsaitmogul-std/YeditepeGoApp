package com.yeditepe.go.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yeditepe.go.R
import com.yeditepe.go.ui.AppViewModelProvider
import com.yeditepe.go.ui.components.AppTextField
import com.yeditepe.go.ui.components.PillButton
import com.yeditepe.go.ui.components.ScreenHeader
import com.yeditepe.go.ui.navigation.NavigationDestination
import com.yeditepe.go.ui.theme.SemiBold17

object SignUpDestination : NavigationDestination {
    override val route = "sign_up"
}

@Composable
fun SignUpScreen(
    navigateBack: () -> Unit,
    viewModel: LoginViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.loginUiState.collectAsState()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenHeader(title = stringResource(R.string.create_account), onBack = navigateBack)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
        ) {
            Spacer(Modifier.height(58.dp))
            AppTextField(
                value = uiState.name,
                onValueChange = viewModel::updateName,
                placeholder = stringResource(R.string.name),
            )
            Spacer(Modifier.height(10.dp))
            AppTextField(
                value = uiState.email,
                onValueChange = viewModel::updateEmail,
                placeholder = stringResource(R.string.email),
                keyboardType = KeyboardType.Email,
            )
            Spacer(Modifier.height(10.dp))
            AppTextField(
                value = uiState.password,
                onValueChange = viewModel::updatePassword,
                placeholder = stringResource(R.string.password),
                keyboardType = KeyboardType.Password,
                isPassword = true,
            )
            Spacer(Modifier.height(34.dp))
            PillButton(
                text = stringResource(R.string.sign_up),
                onClick = viewModel::signUp,
                modifier = Modifier.fillMaxWidth(),
            )
            LoginMessageText(uiState.message)
            Spacer(Modifier.height(25.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = stringResource(R.string.already_have_account), style = SemiBold17, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LinkText(text = stringResource(R.string.sign_in), onClick = navigateBack, underline = true)
            }
        }
    }
}
