package io.github.tgbox.karoleser.scanner

import android.graphics.Bitmap
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import zxingcpp.BarcodeReader

/**
 * Decodes QR codes on the device, without any network access.
 */
class QrCodeDecoder {

    private val reader = BarcodeReader(
        BarcodeReader.Options(
            formats = setOf(BarcodeReader.Format.QR_CODE, BarcodeReader.Format.MICRO_QR_CODE),
            tryHarder = true,
            tryInvert = true,
            tryDownscale = true,
        ),
    )

    fun decode(image: ImageProxy): String? = reader.read(image).firstText()

    fun decode(bitmap: Bitmap): String? = reader.read(bitmap).firstText()

    private fun List<BarcodeReader.Result>.firstText(): String? =
        firstNotNullOfOrNull { result -> result.text?.takeIf(String::isNotBlank) }
}

/**
 * Feeds camera frames to the decoder. [onDecoded] is called on the analyzer's thread.
 */
class QrCodeAnalyzer(
    private val decoder: QrCodeDecoder = QrCodeDecoder(),
    private val onDecoded: (String) -> Unit,
) : ImageAnalysis.Analyzer {

    override fun analyze(image: ImageProxy) {
        val text = image.use {
            try {
                decoder.decode(it)
            } catch (e: RuntimeException) {
                // A single unreadable frame must not stop the scanner.
                Log.w(TAG, "Could not analyze camera frame", e)
                null
            }
        }
        text?.let(onDecoded)
    }

    private companion object {
        const val TAG = "QrCodeAnalyzer"
    }
}
