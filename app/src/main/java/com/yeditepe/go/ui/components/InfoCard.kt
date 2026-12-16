package com.yeditepe.go.ui.components

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.yeditepe.go.ui.theme.ExtraBold20
import com.yeditepe.go.ui.theme.LightPink
import com.yeditepe.go.ui.theme.Pink
import com.yeditepe.go.ui.theme.Scrim
import com.yeditepe.go.ui.theme.White
import com.yeditepe.go.ui.theme.SemiBold17

@Composable
fun ScrimOverlay(
    onBack: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    BackHandler(onBack = onBack)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Scrim)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        content = content,
    )
}

@Composable
fun InfoCard(
    icon: @Composable () -> Unit,
    title: String,
    text: String,
    buttonText: String,
    onButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
    dismissText: String? = null,
    onDismiss: () -> Unit = {},
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(28.dp))
            .padding(horizontal = 14.dp)
            .padding(top = 24.dp, bottom = if (dismissText != null) 26.dp else 32.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(52.dp)
                .background(LightPink, CircleShape),
        ) {
            icon()
        }
        Spacer(Modifier.height(24.dp))
        Text(text = title, style = ExtraBold20, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
        Spacer(Modifier.height(11.dp))
        Text(text = text, style = SemiBold17, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        PillButton(text = buttonText, onClick = onButtonClick, modifier = Modifier.fillMaxWidth())
        if (dismissText != null) {
            Text(
                text = dismissText,
                style = SemiBold17.copy(textDecoration = TextDecoration.Underline),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(top = 14.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
fun InfoCardIcon(@DrawableRes image: Int, width: Int, height: Int) {
    Image(
        painter = painterResource(image),
        contentDescription = null,
        modifier = Modifier.size(width = width.dp, height = height.dp),
    )
}

@Composable
fun QuestionMarkIcon() {
    Text(text = "?", style = ExtraBold20.copy(fontSize = ExtraBold20.fontSize * 1.2f), color = Pink)
}
