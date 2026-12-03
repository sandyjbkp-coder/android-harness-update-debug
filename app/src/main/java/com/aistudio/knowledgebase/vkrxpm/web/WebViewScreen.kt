package com.aistudio.knowledgebase.vkrxpm.web

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewClientCompat
import androidx.webkit.WebViewAssetLoader

/**
 * WebViewScreen - Composable wrapper for WebView with full architecture integration.
 *
 * Integrates:
 * - AppHtmlInjector for HTML security injection
 * - AndroidBridge for JS ↔ Native communication
 * - LocalAssetServer for asset delivery
 * - CoreEngine for RPC transport (placeholder)
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebViewScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val appHtmlInjector = remember { AppHtmlInjector.create(context) }
    val androidBridge = remember { AndroidBridge.getInstance() }
    val localAssetServer = remember { LocalAssetServer.create(context) }

    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                // Configure WebView with security settings
                appHtmlInjector.configureWebView(this, androidBridge)

                // Set web client for asset loading
                webViewClient = localAssetServer.createWebViewClient()

                // Load initial HTML (placeholder React index.html)
                val initialHtml = """
                    <!DOCTYPE html>
                    <html>
                        <head>
                            <title>AndroidHarness</title>
                        </head>
                        <body>
                            <div id="root">
                                <h1>AndroidHarness Web UI</h1>
                                <p>React frontend will load here</p>
                            </div>
                            <script>
                                console.log("WebView loaded with AndroidBridge:", !!window.AndroidBridge);
                            </script>
                        </body>
                    </html>
                """.trimIndent()

                val secureHtml = appHtmlInjector.inject(initialHtml)
                loadDataWithBaseURL(
                    "https://app.local/",
                    secureHtml,
                    "text/html",
                    "UTF-8",
                    null
                )
            }
        },
        modifier = modifier
    )
}
