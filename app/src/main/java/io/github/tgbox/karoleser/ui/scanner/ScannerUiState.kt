package io.github.tgbox.karoleser.ui.scanner

import io.github.tgbox.karoleser.scanner.ScanResult

enum class ImageError { NO_CODE_FOUND, NOT_READABLE }

/**
 * Immutable UI state exposed by [ScannerViewModel].
 *
 * @property result the code currently shown to the user; scanning pauses while it is set.
 * @property imageError why the last picked image gave no result, until it was shown to the user.
 */
data class ScannerUiState(
    val result: ScanResult? = null,
    val isTorchOn: Boolean = false,
    val hasCameraError: Boolean = false,
    val isReadingImage: Boolean = false,
    val imageError: ImageError? = null,
) {
    val isScanning: Boolean get() = result == null && !isReadingImage
}
