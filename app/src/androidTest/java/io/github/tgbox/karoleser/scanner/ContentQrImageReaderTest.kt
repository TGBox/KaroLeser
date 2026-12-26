package io.github.tgbox.karoleser.scanner

import android.net.Uri
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * Verifies reading QR codes from real image files.
 */
class ContentQrImageReaderTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val reader = ContentQrImageReader(instrumentation.targetContext)

    @Test
    fun readsCodeFromImage() = assertEquals("https://example.com/karoleser", readAsset("qr_link.png"))

    @Test
    fun readsCodeOnTransparentBackground() =
        assertEquals("https://example.com/karoleser", readAsset("qr_transparent.png"))

    @Test
    fun imageWithoutCode_returnsNull() = assertNull(readAsset("blank.png"))

    @Test
    fun missingOrBrokenImage_throwsIOException() {
        val broken = tempFile("broken.png").apply { writeText("not an image") }

        assertThrows(IOException::class.java) { read(broken) }
        assertThrows(IOException::class.java) { read(File("/does/not/exist.png")) }
    }

    private fun readAsset(name: String): String? {
        val file = tempFile(name)
        instrumentation.context.assets.open(name).use { input ->
            file.outputStream().use(input::copyTo)
        }
        return read(file)
    }

    private fun read(file: File): String? = runBlocking { reader.read(Uri.fromFile(file).toString()) }

    private fun tempFile(name: String) = File(instrumentation.targetContext.cacheDir, name)
}
