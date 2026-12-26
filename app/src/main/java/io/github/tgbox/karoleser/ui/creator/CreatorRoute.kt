package io.github.tgbox.karoleser.ui.creator

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tgbox.karoleser.R
import io.github.tgbox.karoleser.creator.saveForSharing
import io.github.tgbox.karoleser.creator.toBitmap
import java.io.IOException
import kotlinx.coroutines.launch

/**
 * Connects the creator UI to its ViewModel and the system share dialog.
 */
@Composable
fun CreatorRoute(
    onBack: () -> Unit,
    viewModel: CreatorViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CreatorScreen(
        uiState = uiState,
        onTextChange = viewModel::onTextChange,
        onShare = { code ->
            scope.launch {
                try {
                    context.shareImage(context.saveForSharing(code.toBitmap()))
                } catch (_: IOException) {
                    Toast.makeText(context, R.string.create_share_failed, Toast.LENGTH_LONG).show()
                }
            }
        },
        onBack = onBack,
    )
}

private fun Context.shareImage(image: Uri) {
    val intent = Intent(Intent.ACTION_SEND)
        .setType("image/png")
        .putExtra(Intent.EXTRA_STREAM, image)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    // The clip data lets the share dialog show a preview.
    intent.clipData = ClipData.newRawUri(null, image)
    startActivity(Intent.createChooser(intent, null))
}
