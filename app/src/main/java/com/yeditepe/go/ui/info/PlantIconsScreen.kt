package com.yeditepe.go.ui.info

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yeditepe.go.R
import com.yeditepe.go.model.PlantTrait
import com.yeditepe.go.ui.components.ScreenHeader
import com.yeditepe.go.ui.navigation.NavigationDestination
import com.yeditepe.go.ui.theme.ExtraBold17
import com.yeditepe.go.ui.theme.SemiBold17

object PlantIconsDestination : NavigationDestination {
    override val route = "plant_icons"
}

@Composable
fun PlantIconsScreen(
    navigateBack: () -> Unit,
    bottomBar: @Composable () -> Unit,
) {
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
            ScreenHeader(title = stringResource(R.string.plant_icons), onBack = navigateBack)
            Spacer(Modifier.height(24.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 24.dp),
            ) {
                PlantTrait.entries.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { TraitCard(it, Modifier.weight(1f)) }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        Box(Modifier.align(Alignment.BottomCenter)) { bottomBar() }
    }
}

@Composable
private fun TraitCard(trait: PlantTrait, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(80.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
            .padding(start = 9.dp),
    ) {
        Image(
            painter = painterResource(trait.icon),
            contentDescription = null,
            modifier = Modifier.size(52.dp),
        )
        Spacer(Modifier.width(6.dp))
        Column {
            Text(text = stringResource(trait.title), style = ExtraBold17, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            Spacer(Modifier.height(3.dp))
            Text(text = stringResource(trait.description), style = SemiBold17, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}
