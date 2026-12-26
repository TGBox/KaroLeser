package io.github.tgbox.karoleser.ui.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tgbox.karoleser.scanner.QrImageReader
import io.github.tgbox.karoleser.scanner.parseScanResult
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** How long a dismissed code must be out of view before it is reported again. */
internal const val RESCAN_DELAY_MILLIS = 1_500L

/**
 * ViewModel holding the scan result and torch state. All functions must be called on the main thread.
 */
@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val imageReader: QrImageReader,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    private var dismissedText: String? = null
    private var dismissedLastSeenMillis = 0L

    /**
     * Shows a decoded code, unless one is already shown or the user has just dismissed the same
     * one and the camera is still pointing at it.
     */
    fun onCodeScanned(text: String, nowMillis: Long) {
        if (!_uiState.value.isScanning) return
        if (text == dismissedText && nowMillis - dismissedLastSeenMillis < RESCAN_DELAY_MILLIS) {
            dismissedLastSeenMillis = nowMillis
            return
        }
        _uiState.update { it.copy(result = parseScanResult(text)) }
    }

    fun onResultDismissed(nowMillis: Long) {
        dismissedText = _uiState.value.result?.text
        dismissedLastSeenMillis = nowMillis
        _uiState.update { it.copy(result = null) }
    }

    /** Reads the QR code from an image the user has picked. The camera pauses meanwhile. */
    fun onImagePicked(imageUri: String) {
        if (!_uiState.value.isScanning) return
        _uiState.update { it.copy(isReadingImage = true, imageError = null) }
        viewModelScope.launch {
            val update: (ScannerUiState) -> ScannerUiState = try {
                val text = imageReader.read(imageUri)
                if (text == null) {
                    { it.copy(imageError = ImageError.NO_CODE_FOUND) }
                } else {
                    { it.copy(result = parseScanResult(text)) }
                }
            } catch (_: IOException) {
                { it.copy(imageError = ImageError.NOT_READABLE) }
            }
            _uiState.update { update(it).copy(isReadingImage = false) }
        }
    }

    fun onImageErrorShown() {
        _uiState.update { it.copy(imageError = null) }
    }

    fun onTorchChange(isOn: Boolean) {
        _uiState.update { it.copy(isTorchOn = isOn) }
    }

    fun onCameraError() {
        _uiState.update { it.copy(hasCameraError = true) }
    }
}
