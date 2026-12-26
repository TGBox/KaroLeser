package io.github.tgbox.karoleser.ui.creator

import io.github.tgbox.karoleser.creator.QrCode

/**
 * Immutable UI state exposed by [CreatorViewModel].
 *
 * @property code always belongs to [text]; null if the text is blank or too long.
 */
data class CreatorUiState(
    val text: String = "",
    val code: QrCode? = null,
) {
    val isTooLong: Boolean get() = text.isNotBlank() && code == null
}
