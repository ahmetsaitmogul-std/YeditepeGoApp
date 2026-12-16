package com.yeditepe.go.ui.camera

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.view.PreviewView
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yeditepe.go.R
import com.yeditepe.go.ui.AppViewModelProvider
import com.yeditepe.go.ui.components.InfoCard
import com.yeditepe.go.ui.components.InfoCardIcon
import com.yeditepe.go.ui.components.QuestionMarkIcon
import com.yeditepe.go.ui.components.ScrimOverlay
import com.yeditepe.go.ui.navigation.NavigationDestination
import com.yeditepe.go.ui.theme.CameraBackground
import com.yeditepe.go.ui.theme.ExtraBold17
import com.yeditepe.go.ui.theme.Pink
import com.yeditepe.go.ui.theme.Scrim
import com.yeditepe.go.ui.theme.White
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object CameraDestination : NavigationDestination {
    override val route = "camera"
}

@Composable
fun CameraScreen(
    navigateToMap: () -> Unit,
    navigateToCollection: () -> Unit,
    bottomBar: @Composable () -> Unit,
    viewModel: CameraViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val context = LocalContext.current
    val cameraUiState by viewModel.cameraUiState.collectAsState()
    val scanUiState by viewModel.scanUiState.collectAsState()

    var hasPermission by remember { mutableStateOf(context.hasCameraPermission()) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasPermission = it
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasPermission = context.hasCameraPermission()
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.onImageReady(uri, fromGallery = true)
    }
    val mediaLocationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        galleryLauncher.launch(arrayOf("image/*"))
    }
    val openPicker = {
        if (context.hasPermission(Manifest.permission.ACCESS_MEDIA_LOCATION)) {
            galleryLauncher.launch(arrayOf("image/*"))
        } else {
            mediaLocationLauncher.launch(Manifest.permission.ACCESS_MEDIA_LOCATION)
        }
    }

    val imageCapture = remember { ImageCapture.Builder().build() }

    LaunchedEffect(scanUiState) {
        if (scanUiState is ScanUiState.Saved) {
            viewModel.onResultDismiss()
            navigateToCollection()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CameraBackground),
    ) {
        if (hasPermission) {
            CameraPreview(imageCapture = imageCapture, modifier = Modifier.fillMaxSize())
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Spacer(Modifier.height(40.dp))
            ModeSwitch(mode = cameraUiState.mode, onModeChange = viewModel::onModeChange)
            Spacer(Modifier.height(53.dp))
            Image(
                painter = painterResource(R.drawable.viewfinder),
                contentDescription = null,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .size(width = 286.dp, height = 474.dp),
            )
            Spacer(Modifier.weight(0.001f))
            ShutterRow(
                onGalleryClick = { viewModel.onGalleryClick(openPicker) },
                onShutterClick = {
                    if (hasPermission) {
                        takePhoto(context, imageCapture, viewModel::onImageReady, viewModel::onCaptureError)
                    } else {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
            )
            Spacer(Modifier.height(126.dp))
        }
        Box(Modifier.align(Alignment.BottomCenter)) { bottomBar() }

        when (val state = scanUiState) {
            is ScanUiState.Working -> WorkingOverlay()
            is ScanUiState.NotFound -> NotFoundCard(
                state = state,
                onTryAgain = viewModel::onResultDismiss,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
            is ScanUiState.Found -> FoundScreen(
                state = state,
                onAddClick = viewModel::onAddToCollection,
                onBack = viewModel::onResultDismiss,
            )
            is ScanUiState.AskToAdd -> {
                FoundScreen(state = state.found, onAddClick = {}, onBack = viewModel::onAskToAddCancel)
                ScrimOverlay(onBack = viewModel::onAskToAddCancel) {
                    PhotoPlaceCard(
                        place = state.found.photoPlace ?: PhotoPlace.Unknown,
                        onAddAnyway = viewModel::onAddAnyway,
                        onCancel = viewModel::onAskToAddCancel,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            }
            is ScanUiState.LevelUp -> LevelUpScreen(level = state.level, onContinue = viewModel::onLevelUpContinue)
            ScanUiState.Idle, ScanUiState.Saved -> {}
        }

        if (!hasPermission) {
            ScrimOverlay(onBack = navigateToMap) {
                InfoCard(
                    icon = { InfoCardIcon(R.drawable.perm_camera, 30, 27) },
                    title = stringResource(R.string.allow_camera_title),
                    text = stringResource(R.string.allow_camera_text),
                    buttonText = stringResource(R.string.allow),
                    onButtonClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    dismissText = stringResource(R.string.not_now),
                    onDismiss = navigateToMap,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        } else if (cameraUiState.showGalleryCard) {
            ScrimOverlay(onBack = viewModel::onGalleryCardDismiss) {
                InfoCard(
                    icon = { InfoCardIcon(R.drawable.perm_gallery, 30, 25) },
                    title = stringResource(R.string.allow_photos_title),
                    text = stringResource(R.string.allow_photos_text),
                    buttonText = stringResource(R.string.allow),
                    onButtonClick = { viewModel.onGalleryCardAllow(openPicker) },
                    dismissText = stringResource(R.string.not_now),
                    onDismiss = viewModel::onGalleryCardDismiss,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
    }
}

@Composable
private fun PhotoPlaceCard(
    place: PhotoPlace,
    onAddAnyway: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title: String
    val text: String
    when (place) {
        PhotoPlace.Unknown -> {
            title = stringResource(R.string.photo_no_location_title)
            text = stringResource(R.string.photo_no_location_text)
        }
        is PhotoPlace.Distance -> {
            val distance = if (place.metres < 1000) {
                stringResource(R.string.distance_metres, place.metres)
            } else {
                stringResource(R.string.distance_km, "%.1f".format(place.metres / 1000f))
            }
            title = stringResource(R.string.photo_distance_title, distance)
            text = stringResource(R.string.photo_distance_text, distance)
        }
    }
    InfoCard(
        icon = { InfoCardIcon(R.drawable.perm_location, 21, 29) },
        title = title,
        text = text,
        buttonText = stringResource(R.string.add_anyway),
        onButtonClick = onAddAnyway,
        dismissText = stringResource(R.string.cancel),
        onDismiss = onCancel,
        modifier = modifier.testTag("photo_place_card"),
    )
}

@Composable
private fun ModeSwitch(mode: ScanMode, onModeChange: (ScanMode) -> Unit) {
    Row(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(50))
            .padding(5.dp),
    ) {
        ModeButton(stringResource(R.string.mode_plant), mode == ScanMode.PLANT) { onModeChange(ScanMode.PLANT) }
        ModeButton(stringResource(R.string.mode_tag), mode == ScanMode.TAG) { onModeChange(ScanMode.TAG) }
    }
}

@Composable
private fun ModeButton(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(width = 104.dp, height = 40.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) Pink else MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .testTag("mode_$text"),
    ) {
        Text(text = text, style = ExtraBold17, color = if (selected) White else MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun ShutterRow(onGalleryClick: () -> Unit, onShutterClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Spacer(Modifier.width(60.dp))
        Image(
            painter = painterResource(R.drawable.gallery_button),
            contentDescription = stringResource(R.string.gallery),
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .clickable(onClick = onGalleryClick),
        )
        Spacer(Modifier.weight(1f))
        Image(
            painter = painterResource(R.drawable.shutter_button),
            contentDescription = stringResource(R.string.take_photo),
            modifier = Modifier
                .size(93.dp)
                .clip(CircleShape)
                .clickable(onClick = onShutterClick),
        )
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.width(112.dp))
    }
}

@Composable
private fun WorkingOverlay() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Scrim),
    ) {
        CircularProgressIndicator(color = Pink, trackColor = White)
    }
}

@Composable
private fun NotFoundCard(state: ScanUiState.NotFound, onTryAgain: () -> Unit, modifier: Modifier = Modifier) {
    BackHandler(onBack = onTryAgain)
    InfoCard(
        icon = { QuestionMarkIcon() },
        title = stringResource(state.title),
        text = stringResource(state.detail, state.detailArg),
        buttonText = stringResource(state.button),
        onButtonClick = onTryAgain,
        modifier = modifier
            .navigationBarsPadding()
            .padding(bottom = 105.dp)
            .testTag("not_found_card"),
    )
}

@Composable
private fun CameraPreview(imageCapture: ImageCapture, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
    }
    LaunchedEffect(Unit) {
        val cameraProvider = ProcessCameraProvider.awaitInstance(context)
        withContext(Dispatchers.Main) {
            val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture)
            } catch (e: Exception) {
            }
        }
    }
    AndroidView(factory = { previewView }, modifier = modifier)
}

private fun takePhoto(
    context: Context,
    imageCapture: ImageCapture,
    onSaved: (Uri) -> Unit,
    onError: () -> Unit,
) {
    val file = File(context.cacheDir, "scan_${System.currentTimeMillis()}.jpg")
    val options = ImageCapture.OutputFileOptions.Builder(file).build()
    imageCapture.takePicture(
        options,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(result: ImageCapture.OutputFileResults) = onSaved(Uri.fromFile(file))
            override fun onError(exception: ImageCaptureException) = onError()
        },
    )
}

private fun Context.hasCameraPermission() = hasPermission(Manifest.permission.CAMERA)

private fun Context.hasPermission(permission: String) =
    ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
