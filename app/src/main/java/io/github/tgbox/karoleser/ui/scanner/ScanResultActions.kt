package io.github.tgbox.karoleser.ui.scanner

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.core.net.toUri
import io.github.tgbox.karoleser.R
import io.github.tgbox.karoleser.scanner.ScanContentType
import io.github.tgbox.karoleser.scanner.ScanResult

/** Hands an openable result to the matching app, e.g. browser, mail or dialer. */
internal fun Context.openScanResult(result: ScanResult) {
    val uri = result.actionUri?.toUri() ?: return
    val action = when (result.type) {
        ScanContentType.EMAIL -> Intent.ACTION_SENDTO
        // Only fills in the number; the user still has to start the call.
        ScanContentType.PHONE -> Intent.ACTION_DIAL
        ScanContentType.LINK, ScanContentType.TEXT -> Intent.ACTION_VIEW
    }
    try {
        startActivity(Intent(action, uri))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, R.string.no_app_found, Toast.LENGTH_LONG).show()
    }
}

internal fun Context.copyToClipboard(text: String) {
    val clipboard = getSystemService(ClipboardManager::class.java)
    clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.app_name), text))
    // Android 13 and newer show their own confirmation.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show()
    }
}

internal fun Context.shareText(text: String) {
    val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    startActivity(Intent.createChooser(intent, null))
}
