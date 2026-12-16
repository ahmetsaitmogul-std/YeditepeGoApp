package com.yeditepe.go.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.yeditepe.go.R
import com.yeditepe.go.data.DataSource
import com.yeditepe.go.model.CampusPlant
import com.yeditepe.go.model.CardColor
import com.yeditepe.go.ui.theme.BlueDark
import com.yeditepe.go.ui.theme.BlueDeep
import com.yeditepe.go.ui.theme.Background
import com.yeditepe.go.ui.theme.LightPink
import com.yeditepe.go.ui.theme.CardText
import com.yeditepe.go.ui.theme.CardTitle
import com.yeditepe.go.ui.theme.DarkPink
import com.yeditepe.go.ui.theme.Blue
import com.yeditepe.go.ui.theme.Matcha
import com.yeditepe.go.ui.theme.MatchaDark
import com.yeditepe.go.ui.theme.MatchaDeep
import com.yeditepe.go.ui.theme.MatchaLight
import com.yeditepe.go.ui.theme.Pink
import com.yeditepe.go.ui.theme.White

private val CardWidth = 353.dp
private val CardHeight = 505.dp

private class CardColors(val frame: Color, val inside: Color, val strip: Color, val text: Color, val stripText: Color)

private fun CardColor.colors() = when (this) {
    CardColor.PINK -> CardColors(frame = Pink, inside = LightPink, strip = DarkPink, text = DarkPink, stripText = White)
    CardColor.GREEN -> CardColors(frame = MatchaDark, inside = MatchaLight, strip = Matcha, text = MatchaDeep, stripText = MatchaDeep)
    CardColor.BLUE -> CardColors(frame = Blue, inside = Background, strip = BlueDark, text = BlueDeep, stripText = White)
}

@Composable
fun PlantCardPopup(
    plant: CampusPlant,
    onClose: () -> Unit,
) {
    ScrimOverlay(onBack = onClose) {
        BoxWithConstraints(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            val fit = minOf(1f, (maxWidth - 32.dp) / CardWidth, (maxHeight - 96.dp) / (CardHeight + 56.dp))
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.scale(fit)) {
                ImageButton(
                    image = R.drawable.ic_close_button,
                    contentDescription = stringResource(R.string.close),
                    onClick = onClose,
                )
                Spacer(Modifier.height(8.dp))
                PlantCard(plant = plant)
            }
        }
    }
}

@Composable
fun PlantCard(plant: CampusPlant, modifier: Modifier = Modifier) {
    val colors = plant.cardColor.colors()
    val number = DataSource.plants.indexOf(plant) + 1
    Box(modifier = modifier.size(CardWidth, CardHeight).testTag("plant_card")) {
        Image(
            painter = painterResource(R.drawable.card_frame),
            contentDescription = null,
            colorFilter = ColorFilter.tint(colors.frame),
            modifier = Modifier.fillMaxSize(),
        )
        Image(
            painter = painterResource(R.drawable.card_inner),
            contentDescription = null,
            colorFilter = ColorFilter.tint(colors.inside),
            modifier = Modifier
                .offset(x = 9.dp, y = 9.dp)
                .size(334.dp, 486.dp),
        )
        Column(modifier = Modifier.padding(start = 28.dp, top = 23.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.width(297.dp).height(34.dp),
            ) {
                val titleStyle = if (plant.latinName.length > 18) CardTitle.copy(fontSize = 18.sp) else CardTitle
                Text(
                    text = plant.latinName,
                    style = titleStyle,
                    color = colors.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(start = 2.dp),
                )
                Text(text = "#%03d".format(number), style = titleStyle, color = colors.text)
            }
            Spacer(Modifier.height(13.dp))
            PlantPicture(plant)
            Spacer(Modifier.height(9.dp))
            NameStrip(plant, colors)
            Spacer(Modifier.height(9.dp))
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(297.dp, 113.dp)) {
                Image(
                    painter = painterResource(R.drawable.card_text_bg),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                )
                Text(
                    text = stringResource(plant.description),
                    style = CardText,
                    color = colors.text,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(264.dp),
                )
            }
        }
    }
}

@Composable
private fun PlantPicture(plant: CampusPlant) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(297.dp, 231.dp)) {
        Image(
            painter = painterResource(R.drawable.card_picture_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
        )
        Image(
            painter = painterResource(plant.drawing),
            contentDescription = null,
            modifier = Modifier.size(264.dp, 214.dp),
        )
    }
}

@Composable
private fun NameStrip(plant: CampusPlant, colors: CardColors) {
    val iconSize = if (plant.traits.size > 4) 32.dp else 34.dp
    Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.size(297.dp, 45.dp)) {
        Image(
            painter = painterResource(R.drawable.card_strip),
            contentDescription = null,
            colorFilter = ColorFilter.tint(colors.strip),
            modifier = Modifier.fillMaxSize(),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 16.dp, end = 10.dp),
        ) {
            Text(
                text = stringResource(plant.name),
                style = CardText.copy(lineHeight = 1.1.em),
                color = colors.stripText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 150.dp),
            )
            Spacer(Modifier.width(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState())
                    .testTag("trait_row"),
            ) {
                plant.traits.forEach { trait ->
                    Image(
                        painter = painterResource(trait.icon),
                        contentDescription = stringResource(trait.title),
                        modifier = Modifier.size(iconSize),
                    )
                }
            }
        }
    }
}
