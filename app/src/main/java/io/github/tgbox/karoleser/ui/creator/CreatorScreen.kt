package io.github.tgbox.karoleser.ui.creator

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.tgbox.karoleser.R
import io.github.tgbox.karoleser.creator.QrCode
import io.github.tgbox.karoleser.creator.toBitmap
import io.github.tgbox.karoleser.ui.theme.KaroLeserTheme

/**
 * Lets the user enter text or a link and shows the matching QR code right away.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatorScreen(
    uiState: CreatorUiState,
    onTextChange: (String) -> Unit,
    onShare: (QrCode) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.create_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            OutlinedTextField(
                value = uiState.text,
                onValueChange = onTextChange,
                label = { Text(text = stringResource(R.string.create_input_label)) },
                isError = uiState.isTooLong,
                supportingText = if (uiState.isTooLong) {
                    { Text(text = stringResource(R.string.create_too_long)) }
                } else {
                    null
                },
                maxLines = 5,
                modifier = Modifier.fillMaxWidth(),
            )
            uiState.code?.let { code ->
                Image(
                    bitmap = remember(code) { code.toBitmap().asImageBitmap() },
                    contentDescription = stringResource(R.string.create_code_description),
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .fillMaxWidth(),
                )
                Button(onClick = { onShare(code) }) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null)
                    Text(
                        text = stringResource(R.string.create_share),
                        modifier = Modifier.padding(start = ButtonDefaults.IconSpacing),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun CreatorScreenPreview() {
    KaroLeserTheme {
        CreatorScreen(
            uiState = CreatorUiState(text = "https://example.com", code = QrCode.create("https://example.com")),
            onTextChange = {},
            onShare = {},
            onBack = {},
        )
    }
}
