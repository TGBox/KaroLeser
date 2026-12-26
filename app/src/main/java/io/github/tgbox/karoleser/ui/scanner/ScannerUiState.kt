package io.github.tgbox.karoleser.ui.scanner

import io.github.tgbox.karoleser.scanner.ScanResult

/**
 * Immutable UI state exposed by [ScannerViewModel].
 *
 * @property result the code currently shown to the user; scanning pauses while it is set.
 */
data class ScannerUiState(
    val result: ScanResult? = null,
    val isTorchOn: Boolean = false,
    val hasCameraError: Boolean = false,
)
