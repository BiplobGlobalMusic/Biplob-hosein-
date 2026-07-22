package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.ActiveSheet
import com.example.ui.viewmodel.BrowserUiState
import com.example.ui.viewmodel.BrowserViewModel
import com.example.ui.viewmodel.SslStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopUrlBar(
    uiState: BrowserUiState,
    viewModel: BrowserViewModel,
    onVoiceSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTab = uiState.activeTab
    val focusManager = LocalFocusManager.current
    var isEditing by remember { mutableStateOf(false) }
    var textInput by remember(activeTab.url, isEditing) { mutableStateOf(if (activeTab.url == "about:blank") "" else activeTab.url) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // URL / Search Input Pill
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp)
                ) {
                    // Security Lock / Incognito Icon
                    IconButton(
                        onClick = {
                            if (activeTab.sslStatus != SslStatus.NONE) {
                                viewModel.showSheet(ActiveSheet.SSL_INFO)
                            }
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("ssl_lock_button")
                    ) {
                        val lockIcon = when {
                            activeTab.isIncognito -> Icons.Default.Security
                            activeTab.sslStatus == SslStatus.SECURE -> Icons.Default.Lock
                            activeTab.sslStatus == SslStatus.UNSECURE -> Icons.Default.LockOpen
                            else -> Icons.Default.Search
                        }
                        val tint = when {
                            activeTab.isIncognito -> MaterialTheme.colorScheme.primary
                            activeTab.sslStatus == SslStatus.SECURE -> Color(0xFF10B981)
                            activeTab.sslStatus == SslStatus.UNSECURE -> Color(0xFFEF4444)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Icon(lockIcon, contentDescription = "Security Status", tint = tint, modifier = Modifier.size(18.dp))
                    }

                    // Text Field for URL or Search input
                    TextField(
                        value = textInput,
                        onValueChange = {
                            textInput = it
                            isEditing = true
                        },
                        placeholder = {
                            Text(
                                text = "Search or enter web address",
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(
                            onGo = {
                                viewModel.navigateTo(textInput)
                                isEditing = false
                                focusManager.clearFocus()
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("url_input_field")
                    )

                    // Clear button or Voice/QR buttons
                    if (textInput.isNotBlank() && isEditing) {
                        IconButton(
                            onClick = {
                                textInput = ""
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                        }
                    } else {
                        // Voice search mic icon
                        IconButton(
                            onClick = onVoiceSearchClick,
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("voice_search_button")
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice Search", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }

                        // QR Code Scanner icon
                        IconButton(
                            onClick = { viewModel.showSheet(ActiveSheet.QR_CODE) },
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("qr_scanner_button")
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = "QR Scanner", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Reader Mode Toggle Button (if URL is valid)
            if (activeTab.url.isNotBlank() && !activeTab.url.startsWith("about:")) {
                IconButton(
                    onClick = { viewModel.toggleReaderMode() },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = if (activeTab.isReaderMode) Icons.Default.MenuBook else Icons.Outlined.MenuBook,
                        contentDescription = "Reader Mode",
                        tint = if (activeTab.isReaderMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Tab Counter Pill
            Surface(
                onClick = { viewModel.showSheet(ActiveSheet.TABS) },
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(36.dp)
                    .testTag("tab_manager_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = uiState.tabs.size.toString(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Menu Overflow Button
            IconButton(
                onClick = { viewModel.showSheet(ActiveSheet.SETTINGS) },
                modifier = Modifier
                    .size(36.dp)
                    .testTag("menu_button")
            ) {
                Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = MaterialTheme.colorScheme.onSurface)
            }
        }

        // Loading Linear Progress Bar
        if (activeTab.isLoading) {
            LinearProgressIndicator(
                progress = { activeTab.loadingProgress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .padding(top = 4.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}
