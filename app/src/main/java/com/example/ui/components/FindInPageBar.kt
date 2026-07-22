package com.example.ui.components

import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.BrowserUiState
import com.example.ui.viewmodel.BrowserViewModel

@Composable
fun FindInPageBar(
    uiState: BrowserUiState,
    viewModel: BrowserViewModel,
    webView: WebView?,
    modifier: Modifier = Modifier
) {
    Surface(
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            // Text Search Input
            OutlinedTextField(
                value = uiState.findInPageQuery,
                onValueChange = { query ->
                    viewModel.setFindInPageQuery(query)
                    webView?.findAllAsync(query)
                },
                placeholder = { Text("Find in page...", fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Match Count
            Text(
                text = if (uiState.findMatchCount > 0) "${uiState.findMatchIndex + 1}/${uiState.findMatchCount}" else "0 matches",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            // Previous match
            IconButton(
                onClick = { webView?.findNext(false) },
                enabled = uiState.findMatchCount > 0
            ) {
                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Previous")
            }

            // Next match
            IconButton(
                onClick = { webView?.findNext(true) },
                enabled = uiState.findMatchCount > 0
            ) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Next")
            }

            // Close Find In Page
            IconButton(
                onClick = {
                    webView?.clearMatches()
                    viewModel.closeFindInPage()
                }
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close Find")
            }
        }
    }
}
