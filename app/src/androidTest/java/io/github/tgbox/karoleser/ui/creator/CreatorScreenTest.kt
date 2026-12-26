package io.github.tgbox.karoleser.ui.creator

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import io.github.tgbox.karoleser.creator.QrCode
import io.github.tgbox.karoleser.creator.toBitmap
import io.github.tgbox.karoleser.scanner.QrCodeDecoder
import io.github.tgbox.karoleser.ui.theme.KaroLeserTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Verifies that entered text becomes a code that the app's own scanner can read.
 */
class CreatorScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun enteredText_becomesReadableCode() {
        val viewModel = CreatorViewModel()
        var shared: QrCode? = null
        composeTestRule.setContent {
            val uiState by viewModel.uiState.collectAsState()
            KaroLeserTheme {
                CreatorScreen(uiState, viewModel::onTextChange, onShare = { shared = it }, onBack = {})
            }
        }
        composeTestRule.onNodeWithText("Als Bild teilen").assertDoesNotExist()

        composeTestRule.onNode(hasSetTextAction()).performTextInput("Grüße aus Köln")

        composeTestRule.onNodeWithContentDescription("Erstellter QR-Code").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Als Bild teilen").performScrollTo().performClick()
        assertEquals("Grüße aus Köln", QrCodeDecoder().decode(shared!!.toBitmap()))
    }
}
