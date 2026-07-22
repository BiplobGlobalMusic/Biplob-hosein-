package com.example.ui.components

import android.content.Intent
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.viewmodel.ActiveSheet
import com.example.ui.viewmodel.BrowserUiState
import com.example.ui.viewmodel.BrowserViewModel

@Composable
fun BottomToolbar(
    uiState: BrowserUiState,
    viewModel: BrowserViewModel,
    webView: WebView?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeTab = uiState.activeTab

    Surface(
        tonalElevation = 6.dp,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(56.dp)
                .padding(horizontal = 4.dp)
        ) {
            // Back
            IconButton(
                onClick = { webView?.goBack() },
                enabled = activeTab.canGoBack,
                modifier = Modifier.testTag("back_button")
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = if (activeTab.canGoBack) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                )
            }

            // Forward
            IconButton(
                onClick = { webView?.goForward() },
                enabled = activeTab.canGoForward,
                modifier = Modifier.testTag("forward_button")
            ) {
                Icon(
                    Icons.Default.ArrowForward,
                    contentDescription = "Forward",
                    tint = if (activeTab.canGoForward) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                )
            }

            // Home Button
            IconButton(
                onClick = {
                    viewModel.updateActiveTab { it.copy(url = "", title = "New Tab", isLoading = false) }
                },
                modifier = Modifier.testTag("home_button")
            ) {
                Icon(Icons.Default.Home, contentDescription = "Home", tint = MaterialTheme.colorScheme.onSurface)
            }

            // Bookmark Toggle
            IconButton(
                onClick = { viewModel.toggleBookmark() },
                modifier = Modifier.testTag("bookmark_button")
            ) {
                Icon(
                    imageVector = if (uiState.isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Bookmark",
                    tint = if (uiState.isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }

            // Reload / Refresh
            IconButton(
                onClick = {
                    if (activeTab.isLoading) {
                        webView?.stopLoading()
                    } else {
                        webView?.reload()
                    }
                },
                modifier = Modifier.testTag("refresh_button")
            ) {
                Icon(
                    imageVector = if (activeTab.isLoading) Icons.Default.Close else Icons.Default.Refresh,
                    contentDescription = "Reload",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            // Bookmarks & History Drawer
            IconButton(
                onClick = { viewModel.showSheet(ActiveSheet.BOOKMARKS_HISTORY) },
                modifier = Modifier.testTag("bookmarks_history_button")
            ) {
                Icon(Icons.Outlined.History, contentDescription = "Bookmarks & History", tint = MaterialTheme.colorScheme.onSurface)
            }

            // Share Page URL
            IconButton(
                onClick = {
                    if (activeTab.url.isNotBlank()) {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, activeTab.title)
                            putExtra(Intent.EXTRA_TEXT, activeTab.url)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Page"))
                    }
                },
                modifier = Modifier.testTag("share_button")
            ) {
                Icon(Icons.Default.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
