package com.example.ui.sheets

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.BrowserUiState
import com.example.ui.viewmodel.BrowserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrCodeBottomSheet(
    uiState: BrowserUiState,
    viewModel: BrowserViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val currentUrl = uiState.activeTab.url.ifBlank { "https://www.google.com" }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "QR Code Share & Scan",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Simulated High-Fidelity Canvas Matrix for QR Code
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 6.dp,
                modifier = Modifier.size(200.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val side = size.minDimension
                        val cellSize = side / 10f

                        // Draw corner finder patterns
                        drawRect(Color.Black, topLeft = Offset(0f, 0f), size = Size(cellSize * 3, cellSize * 3))
                        drawRect(Color.White, topLeft = Offset(cellSize * 0.5f, cellSize * 0.5f), size = Size(cellSize * 2, cellSize * 2))
                        drawRect(Color.Black, topLeft = Offset(cellSize, cellSize), size = Size(cellSize, cellSize))

                        drawRect(Color.Black, topLeft = Offset(side - cellSize * 3, 0f), size = Size(cellSize * 3, cellSize * 3))
                        drawRect(Color.White, topLeft = Offset(side - cellSize * 2.5f, cellSize * 0.5f), size = Size(cellSize * 2, cellSize * 2))
                        drawRect(Color.Black, topLeft = Offset(side - cellSize * 2, cellSize), size = Size(cellSize, cellSize))

                        drawRect(Color.Black, topLeft = Offset(0f, side - cellSize * 3), size = Size(cellSize * 3, cellSize * 3))
                        drawRect(Color.White, topLeft = Offset(cellSize * 0.5f, side - cellSize * 2.5f), size = Size(cellSize * 2, cellSize * 2))
                        drawRect(Color.Black, topLeft = Offset(cellSize, side - cellSize * 2), size = Size(cellSize, cellSize))

                        // Draw matrix dots
                        val grid = listOf(
                            Pair(4, 1), Pair(5, 1), Pair(4, 2), Pair(6, 2), Pair(2, 4), Pair(3, 4), Pair(5, 4), Pair(7, 4),
                            Pair(1, 5), Pair(4, 5), Pair(6, 5), Pair(8, 5), Pair(2, 6), Pair(5, 6), Pair(7, 6), Pair(4, 7),
                            Pair(6, 7), Pair(8, 7), Pair(5, 8), Pair(7, 8)
                        )
                        for ((gx, gy) in grid) {
                            drawRect(Color.Black, topLeft = Offset(gx * cellSize, gy * cellSize), size = Size(cellSize * 0.8f, cellSize * 0.8f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = currentUrl,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Copy Link
                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("URL", currentUrl)
                        clipboard.setPrimaryClip(clip)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy Link")
                }

                // Share Link
                Button(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, currentUrl)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share QR Code Link"))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share")
                }
            }
        }
    }
}
