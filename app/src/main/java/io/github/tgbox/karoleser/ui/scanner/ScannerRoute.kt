package io.github.tgbox.karoleser.ui.scanner

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.SystemClock
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tgbox.karoleser.R

/**
 * Connects the scanner UI to its ViewModel, the camera and the camera permission.
 */
@Composable
fun ScannerRoute(
    onCreateCode: () -> Unit,
    viewModel: ScannerViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var hasPermission by remember { mutableStateOf(context.hasCameraPermission()) }
    var mustUseSettings by rememberSaveable { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        hasPermission = isGranted
        // After a final denial, Android answers without showing a dialog.
        mustUseSettings = !isGranted && activity != null &&
            !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
    }

    // The permission can change in the system settings while the app is in the background.
    LifecycleResumeEffect(Unit) {
        hasPermission = context.hasCameraPermission()
        onPauseOrDispose {}
    }

    if (hasPermission) {
        ScannerContent(viewModel, onCreateCode)
    } else {
        CameraPermissionScreen(
            mustUseSettings = mustUseSettings,
            onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            onOpenSettings = { context.openAppSettings() },
        )
    }
}

@Composable
private fun ScannerContent(viewModel: ScannerViewModel, onCreateCode: () -> Unit) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val hasTorch = remember {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)
    }

    // The system turns the torch off together with the camera.
    LifecycleStartEffect(Unit) {
        onStopOrDispose { viewModel.onTorchChange(false) }
    }

    // The system picker only hands over the chosen image, so no storage permission is needed.
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { viewModel.onImagePicked(it.toString()) }
    }

    uiState.imageError?.let { error ->
        LaunchedEffect(error) {
            val message = when (error) {
                ImageError.NO_CODE_FOUND -> R.string.image_without_code
                ImageError.NOT_READABLE -> R.string.image_not_readable
            }
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            viewModel.onImageErrorShown()
        }
    }

    ScannerScreen(
        uiState = uiState,
        hasTorch = hasTorch,
        onTorchChange = viewModel::onTorchChange,
        onPickImage = {
            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onCreateCode = onCreateCode,
    ) { cameraModifier ->
        CameraPreview(
            isScanning = uiState.isScanning,
            isTorchOn = uiState.isTorchOn,
            onCodeScanned = { viewModel.onCodeScanned(it, SystemClock.elapsedRealtime()) },
            onCameraError = viewModel::onCameraError,
            modifier = cameraModifier,
        )
    }

    uiState.result?.let { result ->
        val haptics = LocalHapticFeedback.current
        LaunchedEffect(result) { haptics.performHapticFeedback(HapticFeedbackType.LongPress) }
        ScanResultSheet(
            result = result,
            onOpen = { context.openScanResult(result) },
            onCopy = { context.copyToClipboard(result.text) },
            onShare = { context.shareText(result.text) },
            onDismiss = { viewModel.onResultDismissed(SystemClock.elapsedRealtime()) },
        )
    }
}

private fun Context.hasCameraPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED

private fun Context.openAppSettings() {
    val uri = Uri.fromParts("package", packageName, null)
    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri))
}
