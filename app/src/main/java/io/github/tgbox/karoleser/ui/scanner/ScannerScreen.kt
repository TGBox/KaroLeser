package io.github.tgbox.karoleser.ui.scanner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.tgbox.karoleser.R
import io.github.tgbox.karoleser.ui.theme.KaroLeserTheme

/**
 * Full-screen camera with a viewfinder, a short hint and the torch button.
 *
 * @param camera slot for the live camera image, so the screen can be shown without a camera.
 */
@Composable
fun ScannerScreen(
    uiState: ScannerUiState,
    hasTorch: Boolean,
    onTorchChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    camera: @Composable (Modifier) -> Unit,
) {
    Surface(modifier = modifier.fillMaxSize(), color = Color.Black) {
        if (!uiState.hasCameraError) camera(Modifier.fillMaxSize())

        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(24.dp),
        ) {
            if (uiState.hasCameraError) {
                Hint(text = stringResource(R.string.camera_error), modifier = Modifier.align(Alignment.Center))
            } else {
                Hint(text = stringResource(R.string.scan_hint), modifier = Modifier.align(Alignment.TopCenter))
                Viewfinder(modifier = Modifier.align(Alignment.Center))
                if (hasTorch) {
                    TorchButton(
                        isOn = uiState.isTorchOn,
                        onChange = onTorchChange,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }
    }
}

@Composable
private fun Hint(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = Color.White,
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@Composable
private fun Viewfinder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .widthIn(max = 260.dp)
            .fillMaxWidth()
            .aspectRatio(1f)
            .border(3.dp, Color.White, RoundedCornerShape(24.dp)),
    )
}

@Composable
private fun TorchButton(
    isOn: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledIconToggleButton(
        checked = isOn,
        onCheckedChange = onChange,
        modifier = modifier.size(64.dp),
    ) {
        Icon(
            imageVector = if (isOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
            contentDescription = stringResource(R.string.torch),
        )
    }
}

@Preview
@Composable
private fun ScannerScreenPreview() {
    KaroLeserTheme {
        ScannerScreen(uiState = ScannerUiState(), hasTorch = true, onTorchChange = {}) {}
    }
}
