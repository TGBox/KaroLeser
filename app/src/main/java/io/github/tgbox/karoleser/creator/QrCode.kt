package io.github.tgbox.karoleser.creator

import com.google.zxing.EncodeHintType
import com.google.zxing.WriterException
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.google.zxing.qrcode.encoder.ByteMatrix
import com.google.zxing.qrcode.encoder.Encoder

/**
 * A generated QR code as a square grid of dark and light modules, without the white border.
 */
class QrCode private constructor(private val matrix: ByteMatrix) {

    val size: Int get() = matrix.width

    fun isDark(x: Int, y: Int): Boolean = matrix.get(x, y).toInt() == 1

    companion object {
        /** Returns null if the text does not fit into a QR code. */
        fun create(text: String): QrCode? {
            // Plain ASCII needs no charset marker, which some older scanners do not understand.
            val hints = if (text.all { it.code < 128 }) {
                emptyMap()
            } else {
                mapOf(EncodeHintType.CHARACTER_SET to "UTF-8")
            }
            return try {
                QrCode(Encoder.encode(text, ErrorCorrectionLevel.M, hints).matrix)
            } catch (_: WriterException) {
                null
            }
        }
    }
}
