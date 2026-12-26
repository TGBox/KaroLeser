package io.github.tgbox.karoleser.creator

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Width of the white border that scanners need, as defined by the QR code standard. */
private const val BORDER_MODULES = 4
private const val TARGET_IMAGE_SIZE = 1024

/** Draws the code black on white with sharp edges, about 1000 pixels wide. */
fun QrCode.toBitmap(): Bitmap {
    val modules = size + 2 * BORDER_MODULES
    val scale = TARGET_IMAGE_SIZE / modules
    val side = modules * scale
    val pixels = IntArray(side * side) { index ->
        val x = index % side / scale - BORDER_MODULES
        val y = index / side / scale - BORDER_MODULES
        val isDark = x in 0 until size && y in 0 until size && isDark(x, y)
        if (isDark) Color.BLACK else Color.WHITE
    }
    return Bitmap.createBitmap(pixels, side, side, Bitmap.Config.ARGB_8888)
}

/**
 * Stores the image in the app's cache and returns a URI that other apps can be allowed to read.
 *
 * @throws IOException if the image cannot be stored.
 */
suspend fun Context.saveForSharing(image: Bitmap): Uri = withContext(Dispatchers.IO) {
    val directory = File(cacheDir, "qr_codes")
    if (!directory.isDirectory && !directory.mkdirs()) throw IOException("Could not create $directory")
    val file = File(directory, "qr-code.png")
    file.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    FileProvider.getUriForFile(this@saveForSharing, "$packageName.files", file)
}
