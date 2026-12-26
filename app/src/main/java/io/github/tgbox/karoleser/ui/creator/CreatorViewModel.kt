package io.github.tgbox.karoleser.ui.creator

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tgbox.karoleser.creator.QrCode
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel turning the entered text into a QR code while the user types.
 */
@HiltViewModel
class CreatorViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(CreatorUiState())
    val uiState: StateFlow<CreatorUiState> = _uiState.asStateFlow()

    fun onTextChange(text: String) {
        // Takes a few milliseconds at most, so text and code can change together.
        _uiState.value = CreatorUiState(
            text = text,
            code = if (text.isBlank()) null else QrCode.create(text),
        )
    }
}
