package com.yeditepe.go.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yeditepe.go.R
import com.yeditepe.go.ui.AppViewModelProvider
import com.yeditepe.go.ui.components.AppTextField
import com.yeditepe.go.ui.components.PillButton
import com.yeditepe.go.ui.navigation.NavigationDestination
import com.yeditepe.go.ui.theme.Black40
import com.yeditepe.go.ui.theme.Blue
import com.yeditepe.go.ui.theme.Bold17
import com.yeditepe.go.ui.theme.DarkBlue
import com.yeditepe.go.ui.theme.Pink
import com.yeditepe.go.ui.theme.White
import com.yeditepe.go.ui.theme.Black15
import com.yeditepe.go.ui.theme.SemiBold17

object LoginDestination : NavigationDestination {
    override val route = "login"
}

@Composable
fun LoginScreen(
    navigateToMap: () -> Unit,
    navigateToSignUp: () -> Unit,
    navigateToForgotPassword: () -> Unit,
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
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(175.dp))
        AppTitle()
        Spacer(Modifier.height(163.dp))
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
        Spacer(Modifier.height(18.dp))
        Row {
            PillButton(
                text = stringResource(R.string.sign_in),
                onClick = { viewModel.signIn(onDone = navigateToMap) },
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.padding(start = 24.dp))
            PillButton(
                text = stringResource(R.string.guest),
                onClick = navigateToMap,
                color = Blue,
                shadowColor = DarkBlue,
                modifier = Modifier.weight(1f),
            )
        }
        LoginMessageText(uiState.message)
        Spacer(Modifier.height(if (uiState.message == null) 22.dp else 8.dp))
        LinkText(text = stringResource(R.string.forgot_my_password), onClick = navigateToForgotPassword, underline = true)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = stringResource(R.string.new_here), style = SemiBold17, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LinkText(
                text = stringResource(R.string.create_an_account),
                onClick = navigateToSignUp,
                underline = true,
            )
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun AppTitle() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.campus_plant_map),
            style = Black15,
            color = White,
            modifier = Modifier
                .background(Pink, RoundedCornerShape(50))
                .padding(horizontal = 16.dp, vertical = 7.dp),
        )
        Spacer(Modifier.height(10.dp))
        Box {
            Text(
                text = stringResource(R.string.app_title),
                style = Black40,
                color = Pink,
                modifier = Modifier.offset(y = 3.dp),
            )
            Text(text = stringResource(R.string.app_title), style = Black40, color = MaterialTheme.colorScheme.onBackground)
        }
        Spacer(Modifier.height(3.dp))
        Text(text = stringResource(R.string.find_every_plant), style = SemiBold17, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun LoginMessageText(message: LoginMessage?) {
    if (message != null) {
        Text(
            text = stringResource(message.text),
            style = SemiBold17,
            color = if (message.isError) Pink else MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
        )
    }
}

@Composable
fun LinkText(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    underline: Boolean = false,
) {
    Text(
        text = text,
        style = Bold17.copy(textDecoration = if (underline) TextDecoration.Underline else null),
        color = Pink,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 5.dp, vertical = 2.dp),
    )
}
