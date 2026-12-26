package io.github.tgbox.karoleser.ui.scanner

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.tgbox.karoleser.R
import io.github.tgbox.karoleser.scanner.ScanContentType
import io.github.tgbox.karoleser.scanner.ScanResult
import io.github.tgbox.karoleser.scanner.parseScanResult
import io.github.tgbox.karoleser.ui.theme.KaroLeserTheme

/**
 * Bottom sheet showing the complete content of a scanned code before anything is opened.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanResultSheet(
    result: ScanResult,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        ScanResultContent(result = result, onOpen = onOpen, onCopy = onCopy, onShare = onShare)
    }
}

@Composable
fun ScanResultContent(
    result: ScanResult,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(result.type.titleRes),
            style = MaterialTheme.typography.titleLarge,
        )
        result.host?.let { host ->
            Text(
                text = stringResource(R.string.result_link_target, host),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        // Long content scrolls, so the buttons always stay visible.
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
        ) {
            SelectionContainer {
                Text(text = result.text, style = MaterialTheme.typography.bodyLarge)
            }
        }
        if (result.actionUri != null) {
            Button(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
                Text(text = stringResource(result.type.openLabelRes))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SecondaryAction(R.string.action_copy, Icons.Default.ContentCopy, onCopy, Modifier.weight(1f))
            SecondaryAction(R.string.action_share, Icons.Default.Share, onShare, Modifier.weight(1f))
        }
    }
}

@Composable
private fun SecondaryAction(
    @StringRes labelRes: Int,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(onClick = onClick, modifier = modifier) {
        Icon(imageVector = icon, contentDescription = null)
        Text(
            text = stringResource(labelRes),
            modifier = Modifier.padding(start = ButtonDefaults.IconSpacing),
        )
    }
}

private val ScanContentType.titleRes: Int
    @StringRes get() = when (this) {
        ScanContentType.LINK -> R.string.result_title_link
        ScanContentType.EMAIL -> R.string.result_title_email
        ScanContentType.PHONE -> R.string.result_title_phone
        ScanContentType.TEXT -> R.string.result_title_text
    }

private val ScanContentType.openLabelRes: Int
    @StringRes get() = when (this) {
        ScanContentType.EMAIL -> R.string.action_write_email
        ScanContentType.PHONE -> R.string.action_dial
        ScanContentType.LINK, ScanContentType.TEXT -> R.string.action_open_link
    }

@Preview
@Composable
private fun ScanResultContentPreview() {
    KaroLeserTheme {
        Surface {
            ScanResultContent(
                result = parseScanResult("https://example.com/speisekarte?tisch=12"),
                onOpen = {},
                onCopy = {},
                onShare = {},
            )
        }
    }
}
