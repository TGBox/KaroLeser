package io.github.tgbox.karoleser.ui.scanner

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tgbox.karoleser.scanner.parseScanResult
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** How long a dismissed code must be out of view before it is reported again. */
internal const val RESCAN_DELAY_MILLIS = 1_500L

/**
 * ViewModel holding the scan result and torch state. All functions must be called on the main thread.
 */
@HiltViewModel
class ScannerViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    private var dismissedText: String? = null
    private var dismissedLastSeenMillis = 0L

    /**
     * Shows a decoded code, unless one is already shown or the user has just dismissed the same
     * one and the camera is still pointing at it.
     */
    fun onCodeScanned(text: String, nowMillis: Long) {
        if (_uiState.value.result != null) return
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

    fun onTorchChange(isOn: Boolean) {
        _uiState.update { it.copy(isTorchOn = isOn) }
    }

    fun onCameraError() {
        _uiState.update { it.copy(hasCameraError = true) }
    }
}
