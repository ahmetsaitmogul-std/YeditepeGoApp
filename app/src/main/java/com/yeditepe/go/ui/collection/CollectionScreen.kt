package com.yeditepe.go.ui.collection

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yeditepe.go.R
import com.yeditepe.go.model.CampusPlant
import com.yeditepe.go.ui.AppViewModelProvider
import com.yeditepe.go.ui.components.PlantCardPopup
import com.yeditepe.go.ui.components.ScreenHeader
import com.yeditepe.go.ui.navigation.NavigationDestination
import com.yeditepe.go.ui.theme.Blue
import com.yeditepe.go.ui.theme.DarkBlue
import com.yeditepe.go.ui.theme.ExtraBold17
import com.yeditepe.go.ui.theme.GreyTextLocked
import com.yeditepe.go.ui.theme.LockedCard
import com.yeditepe.go.ui.theme.PaleBlue
import com.yeditepe.go.ui.theme.Black15
import com.yeditepe.go.ui.theme.Bold17
import com.yeditepe.go.ui.theme.SemiBold17

object CollectionDestination : NavigationDestination {
    override val route = "collection"
}

@Composable
fun CollectionScreen(
    bottomBar: @Composable () -> Unit,
    viewModel: CollectionViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.collectionUiState.collectAsState()
    val openedPlant by viewModel.openedPlant.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            ScreenHeader(title = stringResource(R.string.collection))
            FoundCount(found = uiState.discoveredIds.size, total = viewModel.plants.size)
            if (uiState.isLoaded) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(
                        start = 24.dp,
                        end = 24.dp,
                        top = 24.dp,
                        bottom = 110.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                    ),
                    modifier = Modifier.testTag("collection_grid"),
                ) {
                    itemsIndexed(viewModel.plants, key = { _, plant -> plant.id }) { index, plant ->
                        if (plant.id in uiState.discoveredIds) {
                            PlantCard(
                                plant = plant,
                                number = index + 1,
                                onClick = { viewModel.onCardClick(plant) },
                            )
                        } else {
                            LockedCard()
                        }
                    }
                }
            }
        }
        Box(Modifier.align(Alignment.BottomCenter)) { bottomBar() }
        openedPlant?.let { PlantCardPopup(plant = it, onClose = viewModel::onPopupDismiss) }
    }
}

@Composable
private fun FoundCount(found: Int, total: Int) {
    Row(
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
    ) {
        Text(text = "$found", style = Bold17, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.width(4.dp))
        Text(text = stringResource(R.string.of_plants_found, total), style = SemiBold17, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private val CardShape = RoundedCornerShape(20.dp)

@Composable
private fun PlantCard(plant: CampusPlant, number: Int, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(255.dp)
            .clip(CardShape)
            .clickable(onClick = onClick)
            .testTag("plant_card_${plant.id}"),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(250.dp)
                .offset(y = 5.dp)
                .background(DarkBlue, CardShape)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .background(MaterialTheme.colorScheme.surface, CardShape)
                .border(1.5.dp, Blue, CardShape)
                .padding(10.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(PaleBlue, RoundedCornerShape(14.dp)),
            ) {
                Image(
                    painter = painterResource(R.drawable.leaf),
                    contentDescription = null,
                    modifier = Modifier.size(width = 38.dp, height = 52.dp),
                )
            }
            Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                Spacer(Modifier.height(9.dp))
                Text(text = "#%03d".format(number), style = Black15, color = Blue)
                Spacer(Modifier.height(3.dp))
                Text(
                    text = plant.latinName,
                    style = ExtraBold17,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = stringResource(plant.name),
                    style = SemiBold17,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun LockedCard() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .height(255.dp)
            .padding(bottom = 5.dp)
            .background(LockedCard, CardShape)
            .testTag("locked_card"),
    ) {
        Spacer(Modifier.height(53.dp))
        Image(
            painter = painterResource(R.drawable.lock_circle),
            contentDescription = null,
            modifier = Modifier.size(64.dp),
        )
        Spacer(Modifier.height(71.dp))
        Text(text = stringResource(R.string.mystery_plant), style = ExtraBold17, color = GreyTextLocked)
        Spacer(Modifier.height(3.dp))
        Text(text = stringResource(R.string.keep_exploring), style = SemiBold17, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
