package com.example.ui

import android.content.Intent
import android.speech.RecognizerIntent
import android.webkit.WebView
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.components.*
import com.example.ui.sheets.*
import com.example.ui.theme.NovaBrowserTheme
import com.example.ui.viewmodel.*

@Composable
fun MainScreen(viewModel: BrowserViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val webViewRef = remember { mutableStateOf<WebView?>(null) }

    // Snackbar for Status Messages
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    // Voice Search Speech Recognizer Launcher
    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (data != null) {
            val matches = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!matches.isNullOrEmpty()) {
                val spokenText = matches[0]
                viewModel.navigateTo(spokenText)
            }
        }
    }

    fun launchVoiceSearch() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to search the web...")
        }
        try {
            speechRecognizerLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Voice search is not supported on this device", Toast.LENGTH_SHORT).show()
        }
    }

    NovaBrowserTheme(
        themeMode = uiState.userSettings.appTheme,
        isIncognito = uiState.activeTab.isIncognito
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopUrlBar(
                    uiState = uiState,
                    viewModel = viewModel,
                    onVoiceSearchClick = { launchVoiceSearch() }
                )
            },
            bottomBar = {
                BottomToolbar(
                    uiState = uiState,
                    viewModel = viewModel,
                    webView = webViewRef.value
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val activeTab = uiState.activeTab

                // Active Content View: HomePage vs WebView vs ReaderMode
                when {
                    activeTab.isReaderMode -> {
                        ReaderModeView(
                            tabState = activeTab,
                            onClose = { viewModel.toggleReaderMode() }
                        )
                    }
                    activeTab.url.isBlank() || activeTab.url == "about:blank" -> {
                        HomePage(
                            uiState = uiState,
                            viewModel = viewModel,
                            onVoiceSearchClick = { launchVoiceSearch() }
                        )
                    }
                    else -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Find in page bar if active
                            if (uiState.findInPageActive) {
                                FindInPageBar(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    webView = webViewRef.value
                                )
                            }

                            // WebView
                            BrowserWebView(
                                tabState = activeTab,
                                viewModel = viewModel,
                                webViewRef = webViewRef,
                                modifier = Modifier.weight(1f)
                            )

                            // Optional AdMob Test Banner
                            if (uiState.showAdBanner && !activeTab.isIncognito) {
                                AdBanner(
                                    onDismiss = {
                                        viewModel.updateActiveTab { it.copy() }
                                    }
                                )
                            }
                        }
                    }
                }

                // Malware Warning Alert Dialog
                uiState.malwareWarningUrl?.let { warnUrl ->
                    MalwareWarningDialog(
                        url = warnUrl,
                        onProceed = { viewModel.dismissMalwareWarning() },
                        onGoBack = {
                            viewModel.dismissMalwareWarning()
                            viewModel.updateActiveTab { it.copy(url = "") }
                        }
                    )
                }

                // Active Bottom Sheets
                when (uiState.activeSheet) {
                    ActiveSheet.TABS -> {
                        TabManagerBottomSheet(
                            uiState = uiState,
                            viewModel = viewModel,
                            onDismiss = { viewModel.closeSheet() }
                        )
                    }
                    ActiveSheet.BOOKMARKS_HISTORY -> {
                        BookmarksHistoryBottomSheet(
                            uiState = uiState,
                            viewModel = viewModel,
                            onDismiss = { viewModel.closeSheet() }
                        )
                    }
                    ActiveSheet.DOWNLOADS -> {
                        DownloadsBottomSheet(
                            uiState = uiState,
                            viewModel = viewModel,
                            onDismiss = { viewModel.closeSheet() }
                        )
                    }
                    ActiveSheet.QR_CODE -> {
                        QrCodeBottomSheet(
                            uiState = uiState,
                            viewModel = viewModel,
                            onDismiss = { viewModel.closeSheet() }
                        )
                    }
                    ActiveSheet.SETTINGS -> {
                        SettingsBottomSheet(
                            uiState = uiState,
                            viewModel = viewModel,
                            onDismiss = { viewModel.closeSheet() }
                        )
                    }
                    ActiveSheet.ABOUT -> {
                        AboutBottomSheet(
                            onDismiss = { viewModel.closeSheet() }
                        )
                    }
                    ActiveSheet.SSL_INFO -> {
                        SslCertificateDialog(
                            tabState = uiState.activeTab,
                            onDismiss = { viewModel.closeSheet() }
                        )
                    }
                    else -> {}
                }
            }
        }
    }
}
