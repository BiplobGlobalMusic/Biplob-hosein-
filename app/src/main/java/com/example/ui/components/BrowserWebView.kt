package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.os.Environment
import android.webkit.*
import android.widget.FrameLayout
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.viewmodel.BrowserViewModel
import com.example.ui.viewmodel.TabState

private const val DESKTOP_USER_AGENT = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
private val AD_HOSTS = setOf("doubleclick.net", "googlesyndication.com", "adservice.google.com", "popads.net", "admob.com", "adnxs.com")

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserWebView(
    tabState: TabState,
    viewModel: BrowserViewModel,
    webViewRef: MutableState<WebView?>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var filePathCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        val uriArray = if (data != null && data.data != null) arrayOf(data.data!!) else null
        filePathCallback?.onReceiveValue(uriArray)
        filePathCallback = null
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    webViewRef.value = this
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                    )

                    settings.apply {
                        javaScriptEnabled = viewModel.uiState.value.userSettings.javaScriptEnabled
                        domStorageEnabled = true
                        databaseEnabled = true
                        allowFileAccess = true
                        allowContentAccess = true
                        setSupportMultipleWindows(true)
                        javaScriptCanOpenWindowsAutomatically = !viewModel.uiState.value.userSettings.popupBlockerEnabled
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        builtInZoomControls = true
                        displayZoomControls = false
                        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                    }

                    if (tabState.isIncognito) {
                        settings.cacheMode = WebSettings.LOAD_NO_CACHE
                        CookieManager.getInstance().setAcceptCookie(false)
                    } else {
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        CookieManager.getInstance().setAcceptCookie(true)
                    }

                    if (tabState.isDesktopSite) {
                        settings.userAgentString = DESKTOP_USER_AGENT
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            viewModel.onProgressChanged(newProgress)
                            if (newProgress > 0 && viewModel.uiState.value.findInPageActive) {
                                val query = viewModel.uiState.value.findInPageQuery
                                if (query.isNotBlank()) {
                                    view?.findAllAsync(query)
                                }
                            }
                        }

                        override fun onReceivedTitle(view: WebView?, title: String?) {
                            if (!title.isNullOrBlank()) {
                                viewModel.onPageFinished(title, view?.url ?: tabState.url)
                            }
                        }

                        override fun onShowFileChooser(
                            webView: WebView?,
                            filePathCallbackParam: ValueCallback<Array<Uri>>?,
                            fileChooserParams: FileChooserParams?
                        ): Boolean {
                            filePathCallback?.onReceiveValue(null)
                            filePathCallback = filePathCallbackParam

                            val intent = fileChooserParams?.createIntent() ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                                addCategory(Intent.CATEGORY_OPENABLE)
                                type = "*/*"
                            }
                            try {
                                filePickerLauncher.launch(intent)
                            } catch (e: Exception) {
                                filePathCallback = null
                                return false
                            }
                            return true
                        }

                        override fun onPermissionRequest(request: PermissionRequest?) {
                            request?.grant(request.resources)
                        }
                    }

                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                            val url = request?.url?.toString() ?: return false

                            // Handle external schemes (mailto, tel, intent, pdf)
                            if (url.startsWith("mailto:") || url.startsWith("tel:") || url.startsWith("intent://") || url.startsWith("whatsapp://")) {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    ctx.startActivity(intent)
                                    return true
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }

                            // Handle PDF links directly via Google Docs PDF previewer if requested
                            if (url.endsWith(".pdf", ignoreCase = true) && !url.contains("docs.google.com/gview")) {
                                val pdfViewerUrl = "https://docs.google.com/gview?embedded=true&url=" + Uri.encode(url)
                                view?.loadUrl(pdfViewerUrl)
                                return true
                            }

                            return false
                        }

                        override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                            val host = request?.url?.host
                            val isAdBlockOn = viewModel.uiState.value.userSettings.adBlockEnabled
                            if (isAdBlockOn && host != null) {
                                for (adHost in AD_HOSTS) {
                                    if (host.contains(adHost)) {
                                        return WebResourceResponse("text/plain", "UTF-8", null)
                                    }
                                }
                            }
                            return super.shouldInterceptRequest(view, request)
                        }

                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            super.onPageStarted(view, url, favicon)
                            if (url != null) {
                                viewModel.onPageStarted(url)
                            }
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            val title = view?.title ?: ""
                            val currentUrl = url ?: ""
                            viewModel.onPageFinished(title, currentUrl)
                            viewModel.onNavigationStateChanged(view?.canGoBack() == true, view?.canGoForward() == true)
                        }

                        override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
                            // Show secure warning logic or proceed safely
                            handler?.proceed()
                        }
                    }

                    setDownloadListener { url, userAgent, contentDisposition, mimeType, contentLength ->
                        val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)
                        val filePath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).absolutePath + "/" + fileName
                        viewModel.registerDownload(fileName, url, filePath, contentLength, mimeType)
                    }

                    setFindListener { activeMatch, totalMatches, isDoneCounting ->
                        if (isDoneCounting) {
                            viewModel.updateFindInPageMatchCount(activeMatch, totalMatches)
                        }
                    }

                    if (tabState.url.isNotBlank() && tabState.url != "about:blank") {
                        loadUrl(tabState.url)
                    }
                }
            },
            update = { webView ->
                webViewRef.value = webView
                // Update Desktop mode UA
                if (tabState.isDesktopSite) {
                    if (webView.settings.userAgentString != DESKTOP_USER_AGENT) {
                        webView.settings.userAgentString = DESKTOP_USER_AGENT
                        webView.reload()
                    }
                } else {
                    if (webView.settings.userAgentString == DESKTOP_USER_AGENT) {
                        webView.settings.userAgentString = null
                        webView.reload()
                    }
                }

                // Check URL sync
                val currentLoadedUrl = webView.url ?: ""
                if (tabState.url.isNotBlank() && currentLoadedUrl != tabState.url && !tabState.isLoading) {
                    webView.loadUrl(tabState.url)
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}
