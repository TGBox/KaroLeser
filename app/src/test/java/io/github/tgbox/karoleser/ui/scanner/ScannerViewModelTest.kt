package io.github.tgbox.karoleser.ui.scanner

import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/** Runs coroutines of the ViewModel immediately. */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(UnconfinedTestDispatcher())

    override fun finished(description: Description) = Dispatchers.resetMain()
}

class ScannerViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private var readImage: suspend () -> String? = { null }
    private val viewModel = ScannerViewModel(imageReader = { readImage() })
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
    fun pickedImage_showsItsCode_evenIfJustDismissed() {
        viewModel.onCodeScanned("A", nowMillis = 0)
        viewModel.onResultDismissed(nowMillis = 100)
        readImage = { "A" }

        viewModel.onImagePicked("content://image")

        assertEquals("A", shownText)
        assertFalse(viewModel.uiState.value.isReadingImage)
    }

    @Test
    fun cameraIsIgnored_whileImageIsRead() {
        val pendingText = CompletableDeferred<String?>()
        readImage = { pendingText.await() }

        viewModel.onImagePicked("content://image")
        viewModel.onCodeScanned("camera", nowMillis = 0)
        assertNull(shownText)
        assertFalse(viewModel.uiState.value.isScanning)

        pendingText.complete("image")
        assertEquals("image", shownText)
    }

    @Test
    fun imageProblems_areReportedAndScanningContinues() {
        viewModel.onImagePicked("content://image")
        assertEquals(ImageError.NO_CODE_FOUND, viewModel.uiState.value.imageError)
        viewModel.onImageErrorShown()
        assertNull(viewModel.uiState.value.imageError)

        readImage = { throw IOException() }
        viewModel.onImagePicked("content://image")
        assertEquals(ImageError.NOT_READABLE, viewModel.uiState.value.imageError)
        assertTrue(viewModel.uiState.value.isScanning)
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
