package io.github.tgbox.karoleser.ui.creator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CreatorViewModelTest {

    private val viewModel = CreatorViewModel()
    private val state get() = viewModel.uiState.value

    @Test
    fun text_isTurnedIntoCode() {
        viewModel.onTextChange("Hallo")

        assertEquals("Hallo", state.text)
        assertNotNull(state.code)
        assertFalse(state.isTooLong)
    }

    @Test
    fun blankText_hasNoCodeAndNoError() {
        viewModel.onTextChange("Hallo")
        viewModel.onTextChange("  ")

        assertNull(state.code)
        assertFalse(state.isTooLong)
    }

    @Test
    fun tooLongText_isReportedAndKept() {
        val text = "x".repeat(3_000)
        viewModel.onTextChange(text)

        assertEquals(text, state.text)
        assertNull(state.code)
        assertTrue(state.isTooLong)
    }
}
