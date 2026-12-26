package io.github.tgbox.karoleser.ui.scanner

import android.util.Log
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.tgbox.karoleser.scanner.QrCodeAnalyzer
import java.util.concurrent.Executors

private const val TAG = "CameraPreview"

/** Large enough for small or distant codes, small enough to decode quickly. */
private val AnalysisResolution = Size(1280, 720)

/**
 * Live camera image that reports decoded QR codes on the main thread.
 * Tap-to-focus and pinch-to-zoom are handled by CameraX.
 */
@Composable
fun CameraPreview(
    isScanning: Boolean,
    isTorchOn: Boolean,
    onCodeScanned: (String) -> Unit,
    onCameraError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnCodeScanned by rememberUpdatedState(onCodeScanned)
    val currentOnCameraError by rememberUpdatedState(onCameraError)
    val controller = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
            imageAnalysisResolutionSelector = ResolutionSelector.Builder()
                .setResolutionStrategy(
                    ResolutionStrategy(
                        AnalysisResolution,
                        ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER,
                    ),
                )
                .build()
        }
    }

    AndroidView(
        factory = { PreviewView(it).apply { this.controller = controller } },
        modifier = modifier,
    )

    DisposableEffect(controller, lifecycleOwner) {
        var isDisposed = false
        val initialization = controller.initializationFuture
        initialization.addListener({
            if (!isDisposed) {
                try {
                    initialization.get()
                    controller.cameraSelector = controller.selectCamera()
                    controller.bindToLifecycle(lifecycleOwner)
                } catch (e: Exception) {
                    Log.e(TAG, "Could not start the camera", e)
                    currentOnCameraError()
                }
            }
        }, ContextCompat.getMainExecutor(context))
        onDispose {
            isDisposed = true
            controller.unbind()
        }
    }

    if (isScanning) {
        DisposableEffect(controller) {
            val mainExecutor = ContextCompat.getMainExecutor(context)
            val analysisExecutor = Executors.newSingleThreadExecutor()
            controller.setImageAnalysisAnalyzer(
                analysisExecutor,
                QrCodeAnalyzer { text -> mainExecutor.execute { currentOnCodeScanned(text) } },
            )
            onDispose {
                controller.clearImageAnalysisAnalyzer()
                analysisExecutor.shutdown()
            }
        }
    }

    LaunchedEffect(controller, isTorchOn) {
        controller.enableTorch(isTorchOn)
    }
}

/** Prefers the back camera; some tablets only have a front camera. */
private fun CameraController.selectCamera(): CameraSelector =
    listOf(CameraSelector.DEFAULT_BACK_CAMERA, CameraSelector.DEFAULT_FRONT_CAMERA)
        .firstOrNull(::hasCamera)
        ?: error("Device has no usable camera")
