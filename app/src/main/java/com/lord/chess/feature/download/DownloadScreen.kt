package com.lord.chess.feature.download

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lord.chess.ui.components.AppTopBar
import com.lord.chess.util.QrCodeGenerator

@Composable
fun DownloadRoute(
    onBack: () -> Unit,
    viewModel: DownloadViewModel = hiltViewModel(),
) {
    val url by viewModel.downloadUrl.collectAsStateWithLifecycle()
    DownloadScreen(url = url, onBack = onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadScreen(
    url: String,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val qrBitmap: Bitmap? = remember(url) { QrCodeGenerator.generate(url, 480) }

    Scaffold(
        topBar = {
            AppTopBar(title = "Скачать приложение", showBack = true, onBack = onBack)
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Отсканируйте QR-код или используйте кнопки ниже для установки APK на другое устройство.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )

            if (qrBitmap != null) {
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "QR-код для скачивания APK",
                    modifier = Modifier.size(240.dp),
                )
            }

            Text(
                text = url,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                    context.startActivity(Intent.createChooser(intent, "Скачать APK"))
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Скачать APK")
            }

            OutlinedButton(
                onClick = {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, url)
                    }
                    context.startActivity(Intent.createChooser(share, "Поделиться ссылкой"))
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Поделиться ссылкой")
            }
        }
    }
}
