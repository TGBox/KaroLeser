package io.github.tgbox.karoleser.ui.scanner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.tgbox.karoleser.R
import io.github.tgbox.karoleser.ui.theme.KaroLeserTheme

/**
 * Explains why the camera is needed.
 *
 * @param mustUseSettings true if Android no longer shows its permission dialog.
 */
@Composable
fun CameraPermissionScreen(
    mustUseSettings: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        ) {
            Text(
                text = stringResource(R.string.permission_title),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(
                    if (mustUseSettings) R.string.permission_text_settings else R.string.permission_text,
                ),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
            Button(onClick = if (mustUseSettings) onOpenSettings else onRequestPermission) {
                Text(
                    text = stringResource(
                        if (mustUseSettings) R.string.permission_open_settings else R.string.permission_allow,
                    ),
                )
            }
        }
    }
}

@Preview
@Composable
private fun CameraPermissionScreenPreview() {
    KaroLeserTheme {
        CameraPermissionScreen(mustUseSettings = false, onRequestPermission = {}, onOpenSettings = {})
    }
}
