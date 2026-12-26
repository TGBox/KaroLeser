package io.github.tgbox.karoleser.ui.scanner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScannerViewModelTest {

    private val viewModel = ScannerViewModel()
    private val shownText get() = viewModel.uiState.value.result?.text

    @Test
    fun firstCode_staysVisibleUntilDismissed() {
        viewModel.onCodeScanned("A", nowMillis = 0)
        viewModel.onCodeScanned("B", nowMillis = 10)
        assertEquals("A", shownText)

        viewModel.onResultDismissed(nowMillis = 20)
        assertNull(shownText)
    }

    @Test
    fun dismissedCode_isIgnoredWhileStillInView() {
        viewModel.onCodeScanned("A", nowMillis = 0)
        viewModel.onResultDismissed(nowMillis = 5_000)

        // Seen continuously for longer than the delay.
        for (now in 5_100L..9_000L step 100) viewModel.onCodeScanned("A", now)
        assertNull(shownText)

        viewModel.onCodeScanned("A", nowMillis = 9_000 + RESCAN_DELAY_MILLIS)
        assertEquals("A", shownText)
    }

    @Test
    fun differentCode_isShownRightAfterDismissal() {
        viewModel.onCodeScanned("A", nowMillis = 0)
        viewModel.onResultDismissed(nowMillis = 100)
        viewModel.onCodeScanned("B", nowMillis = 110)

        assertEquals("B", shownText)
    }

    @Test
    fun torchAndCameraError_areReflectedInState() {
        viewModel.onTorchChange(true)
        assertTrue(viewModel.uiState.value.isTorchOn)
        viewModel.onTorchChange(false)
        assertFalse(viewModel.uiState.value.isTorchOn)

        viewModel.onCameraError()
        assertTrue(viewModel.uiState.value.hasCameraError)
    }
}
