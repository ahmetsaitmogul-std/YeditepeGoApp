package com.yeditepe.go.ui.camera

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yeditepe.go.R
import com.yeditepe.go.data.DataSource
import com.yeditepe.go.model.Level
import com.yeditepe.go.ui.components.RoundActionButton
import com.yeditepe.go.ui.theme.Black24
import com.yeditepe.go.ui.theme.Blue
import com.yeditepe.go.ui.theme.CelebrationBackground
import com.yeditepe.go.ui.theme.ExtraBold28
import com.yeditepe.go.ui.theme.Background
import com.yeditepe.go.ui.theme.Pink
import com.yeditepe.go.ui.theme.SemiBold17
import kotlin.math.cos

@Composable
fun FoundScreen(
    state: ScanUiState.Found,
    onAddClick: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    CelebrationScreen(
        confetti = R.drawable.confetti_new_plant,
        archText = stringResource(if (state.isNew) R.string.new_plant else R.string.already_found),
        archColor = Pink,
        picture = {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(width = 340.dp, height = 314.dp)) {
                Image(
                    painter = painterResource(R.drawable.found_blob),
                    contentDescription = null,
                    modifier = Modifier.size(width = 330.dp, height = 310.dp),
                )
                Image(
                    painter = painterResource(state.plant.drawing),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        },
        title = state.plant.latinName,
        text = stringResource(R.string.plants_found_of, state.foundCount, DataSource.plants.size),
        buttonImage = R.drawable.round_plus,
        buttonText = stringResource(if (state.isNew) R.string.add_to_collection else R.string.see_collection),
        onButtonClick = onAddClick,
        modifier = Modifier.testTag("found_screen"),
    )
}

@Composable
fun LevelUpScreen(level: Level, onContinue: () -> Unit) {
    BackHandler(onBack = onContinue)
    CelebrationScreen(
        confetti = R.drawable.confetti_level_up,
        archText = stringResource(R.string.level_chip, level.number),
        archColor = Blue,
        picture = {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(width = 340.dp, height = 314.dp)) {
                Image(
                    painter = painterResource(R.drawable.level_up_badge),
                    contentDescription = null,
                    modifier = Modifier.size(width = 273.dp, height = 266.dp),
                )
            }
        },
        title = stringResource(level.title),
        text = stringResource(level.description),
        buttonImage = R.drawable.round_next,
        buttonText = stringResource(R.string.continue_text),
        onButtonClick = onContinue,
        modifier = Modifier.testTag("level_up_screen"),
    )
}

@Composable
private fun CelebrationScreen(
    confetti: Int,
    archText: String,
    archColor: Color,
    picture: @Composable () -> Unit,
    title: String,
    text: String,
    buttonImage: Int,
    buttonText: String,
    onButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CelebrationBackground)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
    ) {
        Image(
            painter = painterResource(confetti),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
        ) {
            Spacer(Modifier.height(106.dp))
            ArchedText(text = archText, color = archColor)
            Spacer(Modifier.weight(0.3f))
            picture()
            Spacer(Modifier.weight(0.3f))
            Text(
                text = title,
                style = ExtraBold28,
                color = Pink,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = text,
                style = SemiBold17,
                color = Background,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 60.dp),
            )
            Spacer(Modifier.weight(1f))
            RoundActionButton(image = buttonImage, label = buttonText, onClick = onButtonClick)
            Spacer(Modifier.height(56.dp))
        }
    }
}

@Composable
private fun ArchedText(text: String, color: Color) {
    val radius = 336.dp
    Layout(
        content = {
            text.forEach { letter ->
                Text(text = letter.toString(), style = Black24.copy(fontSize = 30.sp, letterSpacing = 0.sp), color = color)
            }
        },
        modifier = Modifier
            .testTag("arched_text")
            .clearAndSetSemantics { this.text = AnnotatedString(text) },
    ) { measurables, constraints ->
        val letters = measurables.map { it.measure(constraints.copy(minWidth = 0)) }
        val gap = 3.dp.roundToPx()
        val width = letters.sumOf { it.width } + gap * (letters.size - 1)
        val radiusPx = radius.toPx()
        val drop = (radiusPx * (1 - cos(width / 2f / radiusPx))).toInt()
        val height = (letters.maxOfOrNull { it.height } ?: 0) + drop
        layout(width, height) {
            var x = 0
            letters.forEach { letter ->
                val fromCentre = x + letter.width / 2f - width / 2f
                val angle = fromCentre / radiusPx
                val y = radiusPx * (1 - cos(angle))
                letter.placeWithLayer(x, y.toInt()) { rotationZ = Math.toDegrees(angle.toDouble()).toFloat() }
                x += letter.width + gap
            }
        }
    }
}
