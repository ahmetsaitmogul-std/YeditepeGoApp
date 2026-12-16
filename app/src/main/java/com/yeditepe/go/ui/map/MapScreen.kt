package com.yeditepe.go.ui.map

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Modifier
import com.yeditepe.go.model.CampusMap
import com.yeditepe.go.model.Building
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.foundation.Canvas
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yeditepe.go.R
import com.yeditepe.go.model.Avatar
import com.yeditepe.go.model.CampusPlant
import com.yeditepe.go.model.Level
import com.yeditepe.go.ui.AppViewModelProvider
import com.yeditepe.go.ui.components.InfoCard
import com.yeditepe.go.ui.components.InfoCardIcon
import com.yeditepe.go.ui.components.PlantCardPopup
import com.yeditepe.go.ui.components.ScrimOverlay
import com.yeditepe.go.ui.components.TOP_PADDING
import com.yeditepe.go.ui.navigation.NavigationDestination
import com.yeditepe.go.ui.theme.ButtonBorder
import com.yeditepe.go.ui.theme.ExtraBold17
import com.yeditepe.go.ui.theme.ExtraBold20
import com.yeditepe.go.ui.theme.White
import com.yeditepe.go.ui.theme.SemiBold17

object MapDestination : NavigationDestination {
    override val route = "map"
}

@Composable
fun MapScreen(
    navigateToProfile: () -> Unit,
    navigateToAchievements: () -> Unit,
    navigateToPlantIcons: () -> Unit,
    bottomBar: @Composable () -> Unit,
    viewModel: MapViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.mapUiState.collectAsState()
    val openedPlant by viewModel.openedPlant.collectAsState()
    val selectedBuilding by viewModel.selectedBuilding.collectAsState()
    val selectedPlant by viewModel.selectedPlant.collectAsState()
    val camera = remember { MapCamera() }

    LifecycleResumeEffect(Unit) {
        viewModel.startLocationUpdates()
        onPauseOrDispose { viewModel.stopLocationUpdates() }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.onLocationCardAnswered()
        viewModel.startLocationUpdates()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            MapHeader(
                avatar = uiState.avatar,
                level = uiState.level,
                onAvatarClick = navigateToProfile,
                onLevelClick = navigateToAchievements,
                onInfoClick = navigateToPlantIcons,
            )
            Spacer(Modifier.height(34.dp))
            CampusMapView(
                uiState = uiState,
                plants = viewModel.plants,
                selectedBuilding = selectedBuilding,
                selectedPlant = selectedPlant,
                onPlantClick = viewModel::onPlantClick,
                onMapTap = viewModel::onMapTap,
                camera = camera,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp),
            )
        }
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 84.dp, bottom = 96.dp),
        ) {
            selectedBuilding?.let { BuildingLabel(name = stringResource(it.name)) }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 24.dp, bottom = 96.dp),
        ) {
            CompassButton(
                rotation = camera.rotation,
                description = stringResource(R.string.map_north_up),
                onClick = camera::reset,
                modifier = Modifier.testTag("compass_button"),
            )
            LocationButton(
                following = camera.following,
                hasLocation = uiState.userPosition != null,
                description = stringResource(R.string.map_my_location),
                onClick = {
                    when {
                        uiState.userPosition != null -> camera.follow()
                        !viewModel.hasLocationPermission() -> permissionLauncher.launch(
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                        )
                    }
                },
                modifier = Modifier.testTag("location_button"),
            )
        }
        Box(Modifier.align(Alignment.BottomCenter)) { bottomBar() }

        if (uiState.showLocationCard) {
            ScrimOverlay(onBack = viewModel::onLocationCardAnswered) {
                InfoCard(
                    icon = { InfoCardIcon(R.drawable.perm_location, 21, 29) },
                    title = stringResource(R.string.allow_location_title),
                    text = stringResource(R.string.allow_location_text),
                    buttonText = stringResource(R.string.allow),
                    onButtonClick = {
                        permissionLauncher.launch(
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                        )
                    },
                    dismissText = stringResource(R.string.not_now),
                    onDismiss = viewModel::onLocationCardAnswered,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
        openedPlant?.let { PlantCardPopup(plant = it, onClose = viewModel::onPlantCardClose) }
    }
}

@Composable
private fun MapHeader(
    avatar: Avatar,
    level: Level,
    onAvatarClick: () -> Unit,
    onLevelClick: () -> Unit,
    onInfoClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = TOP_PADDING, start = 24.dp, end = 24.dp)
            .height(48.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .whiteCircle()
                .clickable(onClick = onAvatarClick)
                .testTag("profile_button"),
        ) {
            Image(
                painter = painterResource(avatar.image),
                contentDescription = stringResource(R.string.profile),
                modifier = Modifier.size(37.dp),
            )
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .widthIn(max = 200.dp)
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.5.dp, ButtonBorder, RoundedCornerShape(50))
                    .clickable(onClick = onLevelClick)
                    .testTag("level_button")
                    .padding(start = 11.dp, end = 12.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.level_star),
                    contentDescription = null,
                    modifier = Modifier.size(38.dp),
                )
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        text = stringResource(R.string.level_number, level.number),
                        style = ExtraBold17,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(level.title),
                        style = SemiBold17,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .whiteCircle()
                .clickable(onClick = onInfoClick)
                .testTag("info_button"),
        ) {
            Text(text = "i", style = ExtraBold20, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun Modifier.whiteCircle() = this
    .clip(CircleShape)
    .background(MaterialTheme.colorScheme.surface)
    .border(1.5.dp, ButtonBorder, CircleShape)

@Composable
private fun CampusMapView(
    uiState: MapUiState,
    plants: List<CampusPlant>,
    selectedBuilding: Building?,
    selectedPlant: CampusPlant?,
    onPlantClick: (CampusPlant) -> Unit,
    onMapTap: (x: Float, y: Float) -> Unit,
    camera: MapCamera,
    modifier: Modifier = Modifier,
) {
    val radarDescription = stringResource(R.string.plant_radar)
    val density = LocalDensity.current

    BoxWithConstraints(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .transformable(
                state = rememberTransformableState { zoomChange, offsetChange, rotationChange ->
                    camera.onGesture(zoomChange, offsetChange, rotationChange)
                },
            ),
    ) {
        val scale = minOf(maxWidth / CampusMap.WIDTH.dp, maxHeight / CampusMap.HEIGHT.dp)
        val mapWidth = CampusMap.WIDTH.dp * scale
        val mapHeight = CampusMap.HEIGHT.dp * scale
        with(density) {
            camera.areaSize = Size(maxWidth.toPx(), maxHeight.toPx())
            camera.mapSize = Size(mapWidth.toPx(), mapHeight.toPx())
        }
        camera.userPoint = uiState.userPosition?.let {
            with(density) { Offset((it.x * scale).dp.toPx(), (it.y * scale).dp.toPx()) }
        }
        val offset = camera.offset()
        val marker = MarkerTransform(scale, camera.zoom, camera.rotation)
        Box(
            modifier = Modifier
                .size(mapWidth, mapHeight)
                .graphicsLayer {
                    scaleX = camera.zoom
                    scaleY = camera.zoom
                    rotationZ = camera.rotation
                    translationX = offset.x
                    translationY = offset.y
                }
                .pointerInput(scale) {
                    detectTapGestures(
                        onTap = { point -> onMapTap(point.x.toDp().value / scale, point.y.toDp().value / scale) },
                        onDoubleTap = { point -> camera.onDoubleTap(point) },
                    )
                },
        ) {
            Image(
                painter = painterResource(R.drawable.campus_map),
                contentDescription = stringResource(R.string.campus_map),
                modifier = Modifier.fillMaxSize(),
            )
            selectedBuilding?.let { building ->
                Canvas(modifier = Modifier.fillMaxSize().testTag("selected_building")) {
                    val unit = size.width / CampusMap.WIDTH
                    val border = Path()
                    building.outline.chunked(2).forEachIndexed { i, (x, y) ->
                        if (i == 0) border.moveTo(x * unit, y * unit) else border.lineTo(x * unit, y * unit)
                    }
                    border.close()
                    drawPath(
                        path = border,
                        color = White,
                        style = Stroke(width = 3.dp.toPx() / camera.zoom, join = StrokeJoin.Round),
                    )
                }
            }
            uiState.radar?.let { radar ->
                RadarSignal(
                    strength = radar.strength,
                    modifier = Modifier
                        .placeOnMap(radar.x, radar.y, 70f, 70f, 35f, 35f, marker)
                        .semantics { contentDescription = radarDescription }
                        .testTag("radar"),
                )
            }
            plants.filter { it.id in uiState.discoveredIds }.forEach { plant ->
                MapTree(
                    name = plant.latinName,
                    selected = plant == selectedPlant,
                    modifier = Modifier
                        .placeOnMap(plant.spot.x, plant.spot.y, 21.5f, 37.8f, 10.75f, 37.8f, marker)
                        .clickable { onPlantClick(plant) },
                )
            }
            uiState.userPosition?.let { position ->
                UserPin(
                    avatar = uiState.avatar,
                    modifier = Modifier
                        .placeOnMap(position.x, position.y, 27.4f, 38.3f, 13.7f, 34.5f, marker)
                        .testTag("user_pin"),
                )
            }
        }
    }
}

@Composable
private fun MapTree(name: String, selected: Boolean, modifier: Modifier = Modifier) {
    val tree = painterResource(R.drawable.map_tree)
    Box(modifier = modifier) {
        if (selected) {
            val border = 2.dp
            listOf(-1 to -1, 0 to -1, 1 to -1, -1 to 0, 1 to 0, -1 to 1, 0 to 1, 1 to 1).forEach { (dx, dy) ->
                Image(
                    painter = tree,
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(White),
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = border * dx, y = border * dy),
                )
            }
        }
        Image(
            painter = tree,
            contentDescription = name,
            modifier = Modifier
                .fillMaxSize()
                .then(if (selected) Modifier.testTag("selected_tree") else Modifier),
        )
    }
}

@Composable
private fun BuildingLabel(name: String, modifier: Modifier = Modifier) {
    Text(
        text = name,
        style = ExtraBold17,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.5.dp, ButtonBorder, RoundedCornerShape(50))
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag("building_label"),
    )
}

private data class MarkerTransform(val scale: Float, val zoom: Float, val rotation: Float)

@Composable
private fun UserPin(avatar: Avatar, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier) {
        Image(
            painter = painterResource(R.drawable.map_pin),
            contentDescription = stringResource(R.string.you_are_here),
            modifier = Modifier.fillMaxSize(),
        )
        Image(
            painter = painterResource(avatar.image),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = maxHeight * (3f / 38.3f))
                .size(maxWidth * (21f / 27.4f))
                .clip(CircleShape),
        )
    }
}

private fun Modifier.placeOnMap(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    anchorX: Float,
    anchorY: Float,
    transform: MarkerTransform,
): Modifier = this
    .offset(x = ((x - anchorX) * transform.scale).dp, y = ((y - anchorY) * transform.scale).dp)
    .size((width * transform.scale).dp, (height * transform.scale).dp)
    .graphicsLayer {
        scaleX = 1f / transform.zoom
        scaleY = 1f / transform.zoom
        rotationZ = -transform.rotation
        transformOrigin = TransformOrigin(anchorX / width, anchorY / height)
    }
