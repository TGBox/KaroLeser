package io.github.tgbox.karoleser.ui.scanner

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.tgbox.karoleser.scanner.parseScanResult
import io.github.tgbox.karoleser.ui.theme.KaroLeserTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Compose UI tests for the scanner screens. They run without a camera.
 */
class ScannerUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val clicks = mutableListOf<String>()

    @Test
    fun link_showsFullContentAndTarget_andOffersAllActions() {
        showResult("https://bank.de@evil.example/login")

        composeTestRule.onNodeWithText("https://bank.de@evil.example/login").assertIsDisplayed()
        composeTestRule.onNodeWithText("Führt zu evil.example").assertIsDisplayed()
        composeTestRule.onNodeWithText("Link öffnen").performClick()
        composeTestRule.onNodeWithText("Kopieren").performClick()
        composeTestRule.onNodeWithText("Teilen").performClick()

        assertEquals(listOf("open", "copy", "share"), clicks)
    }

    @Test
    fun plainText_cannotBeOpened() {
        showResult("Hallo Welt")

        composeTestRule.onNodeWithText("Hallo Welt").assertIsDisplayed()
        composeTestRule.onNodeWithText("Link öffnen").assertDoesNotExist()
    }

    @Test
    fun longText_keepsActionsVisible() {
        showResult("Sehr langer Text. ".repeat(200))

        composeTestRule.onNodeWithText("Kopieren").assertIsDisplayed()
    }

    @Test
    fun cameraScreen_reportsAllButtons() {
        composeTestRule.setContent {
            KaroLeserTheme {
                ScannerScreen(
                    uiState = ScannerUiState(),
                    hasTorch = true,
                    onTorchChange = { clicks += "torch $it" },
                    onPickImage = { clicks += "pick image" },
                    onCreateCode = { clicks += "create" },
                ) {}
            }
        }

        composeTestRule.onNodeWithContentDescription("Taschenlampe").performClick()
        composeTestRule.onNodeWithContentDescription("QR-Code aus Bild lesen").performClick()
        composeTestRule.onNodeWithContentDescription("QR-Code erstellen").performClick()

        assertEquals(listOf("torch true", "pick image", "create"), clicks)
    }

    private fun showResult(text: String) {
        composeTestRule.setContent {
            KaroLeserTheme {
                ScanResultContent(
                    result = parseScanResult(text),
                    onOpen = { clicks += "open" },
                    onCopy = { clicks += "copy" },
                    onShare = { clicks += "share" },
                )
            }
        }
    }
}
