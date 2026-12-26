package io.github.tgbox.karoleser.creator

import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.decoder.Decoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QrCodeTest {

    @Test
    fun createdCodes_containTheOriginalText() {
        listOf(
            "https://example.com/speisekarte?tisch=12",
            "Grüße aus Köln 👋",
            "12345",
            "Zeile 1\nZeile 2",
            "x".repeat(2_000),
        ).forEach { text -> assertEquals(text, decode(QrCode.create(text)!!)) }
    }

    @Test
    fun tooLongText_returnsNull() = assertNull(QrCode.create("x".repeat(3_000)))

    private fun decode(code: QrCode): String {
        val matrix = BitMatrix(code.size)
        for (y in 0 until code.size) for (x in 0 until code.size) if (code.isDark(x, y)) matrix.set(x, y)
        return Decoder().decode(matrix).text
    }
}
