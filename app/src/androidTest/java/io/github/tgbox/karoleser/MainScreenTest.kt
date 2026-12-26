package io.github.tgbox.karoleser

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.tgbox.karoleser.ui.MainUiState
import io.github.tgbox.karoleser.ui.screens.HomeScreen
import io.github.tgbox.karoleser.ui.theme.KaroLeserTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented Compose UI test verifying HomeScreen rendering and interactions.
 */
class MainScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun homeScreen_displaysCounterAndTriggersIncrement() {
        var incremented = false

        composeTestRule.setContent {
            KaroLeserTheme {
                HomeScreen(
                    uiState = MainUiState(title = "KaroLeser", counter = 2),
                    onIncrementClick = { incremented = true },
                    onAddItemClick = {},
                    onRefreshClick = {},
                )
            }
        }

        composeTestRule.onNodeWithText("2").assertIsDisplayed()
        composeTestRule.onNodeWithText("Zähler erhöhen").performClick()
        assertTrue(incremented)
    }
}