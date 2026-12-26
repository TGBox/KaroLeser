package io.github.tgbox.karoleser.scanner

import android.graphics.BitmapFactory
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Verifies the native decoder with images of real QR codes.
 */
class QrCodeDecoderTest {

    @Test
    fun decodesLink() = assertEquals("https://example.com/karoleser", decode("qr_link.png"))

    @Test
    fun decodesUmlauts() = assertEquals("Grüße aus Köln", decode("qr_umlauts.png"))

    @Test
    fun decodesInvertedCode() = assertEquals("https://example.com/karoleser", decode("qr_inverted.png"))

    @Test
    fun imageWithoutCode_returnsNull() = assertNull(decode("blank.png"))

    private fun decode(asset: String): String? {
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val bitmap = assets.open(asset).use(BitmapFactory::decodeStream)
        return QrCodeDecoder().decode(bitmap)
    }
}
