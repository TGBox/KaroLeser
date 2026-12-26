package io.github.tgbox.karoleser.scanner

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import androidx.core.graphics.createBitmap
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads QR codes from image files.
 */
fun interface QrImageReader {
    /**
     * Returns the content of the QR code in the image, or null if there is none.
     *
     * @throws IOException if the image cannot be opened.
     */
    suspend fun read(imageUri: String): String?
}

class ContentQrImageReader @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : QrImageReader {

    override suspend fun read(imageUri: String): String? = withContext(Dispatchers.IO) {
        QrCodeDecoder().decode(loadBitmap(imageUri))
    }

    private fun loadBitmap(imageUri: String): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        decodeStream(imageUri, bounds)
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSizeFor(maxOf(bounds.outWidth, bounds.outHeight))
        }
        val bitmap = decodeStream(imageUri, options) ?: throw IOException("Not a readable image")
        return if (bitmap.hasAlpha()) bitmap.onWhiteBackground() else bitmap
    }

    private fun decodeStream(imageUri: String, options: BitmapFactory.Options): Bitmap? =
        try {
            context.contentResolver.openInputStream(imageUri.toUri()).use { stream ->
                BitmapFactory.decodeStream(stream ?: throw IOException("Image has no content"), null, options)
            }
        } catch (e: SecurityException) {
            throw IOException("No access to image", e)
        }

    /** Codes on a transparent background would otherwise be black on black. */
    private fun Bitmap.onWhiteBackground(): Bitmap {
        val opaque = createBitmap(width, height)
        Canvas(opaque).apply {
            drawColor(Color.WHITE)
            drawBitmap(this@onWhiteBackground, 0f, 0f, null)
        }
        return opaque
    }
}

private const val MAX_IMAGE_SIDE = 4096

/** Limits memory use for very large photos. BitmapFactory only supports powers of two. */
internal fun sampleSizeFor(longestSide: Int): Int {
    var sampleSize = 1
    while (longestSide / sampleSize > MAX_IMAGE_SIDE) sampleSize *= 2
    return sampleSize
}
