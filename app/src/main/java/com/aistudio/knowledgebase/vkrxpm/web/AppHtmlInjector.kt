package com.aistudio.knowledgebase.vkrxpm.web

import android.content.Context
import android.webkit.WebView
import androidx.webkit.WebViewAssetLoader

/**
 * AppHtmlInjector - HTML configuration and security injection for WebView.
 *
 * Responsibilities:
 * 1. Injects CSP, viewport meta, security headers into HTML content
 * 2. Registers AndroidBridge JavaScript interface
 * 3. Configures WebViewAssetLoader for local asset delivery
 * 4. Provides secure HTML template for React app loading
 */
class AppHtmlInjector private constructor(
    private val context: Context,
    private val assetLoader: WebViewAssetLoader,
    private val enableCsp: Boolean,
    private val allowedOrigins: List<String>,
    private val allowedScripts: List<String>,
    private val allowedStyles: List<String>,
    private val customMetaTags: Map<String, String>
) {

    /**
     * Builder for creating AppHtmlInjector with custom configuration.
     */
    class Builder(private val context: Context) {
        private var enableCsp = true
        private var allowedOrigins = mutableListOf("'self'")
        private var allowedScripts = mutableListOf("'self'")
        private var allowedStyles = mutableListOf("'self'")
        private var customMetaTags = mutableMapOf<String, String>()

        fun enableCsp(value: Boolean): Builder {
            enableCsp = value
            return this
        }

        fun addAllowedOrigin(origin: String): Builder {
            allowedOrigins.add(origin)
            return this
        }

        fun addAllowedScript(script: String): Builder {
            allowedScripts.add(script)
            return this
        }

        fun addAllowedStyle(style: String): Builder {
            allowedStyles.add(style)
            return this
        }

        fun addMetaTag(name: String, content: String): Builder {
            customMetaTags[name] = content
            return this
        }

        fun build(): AppHtmlInjector {
            val assetLoader = WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
                .addPathHandler("/res/", WebViewAssetLoader.ResourcesPathHandler(context))
                .setDomain("app.local")
                .build()

            return AppHtmlInjector(
                context = context,
                assetLoader = assetLoader,
                enableCsp = enableCsp,
                allowedOrigins = allowedOrigins.toList(),
                allowedScripts = allowedScripts.toList(),
                allowedStyles = allowedStyles.toList(),
                customMetaTags = customMetaTags.toMap()
            )
        }
    }

    /**
     * Creates an AppHtmlInjector with default secure configuration.
     */
    companion object {
        fun create(context: Context): AppHtmlInjector {
            return Builder(context).build()
        }
    }

    /**
     * Injects security headers and configuration into HTML content.
     *
     * @param htmlContent Raw HTML content (e.g., index.html from assets)
     * @param bridgeInterfaceName Name of the JavaScript interface (default: "AndroidBridge")
     * @return HTML with injected security configuration
     */
    fun inject(htmlContent: String, bridgeInterfaceName: String = "AndroidBridge"): String {
        val cspHeader = if (enableCsp) buildCspHeader() else ""
        val metaTags = buildMetaTags()
        val bridgeRegistration = buildBridgeRegistration(bridgeInterfaceName)

        return htmlContent
            .replace("<head>", "<head>\n$cspHeader\n$metaTags")
            .replace("</body>", "$bridgeRegistration\n</body>")
    }

    /**
     * Builds Content-Security-Policy meta tag.
     */
    private fun buildCspHeader(): String {
        val origins = allowedOrigins.joinToString(" ")
        val scripts = allowedScripts.joinToString(" ")
        val styles = allowedStyles.joinToString(" ")

        return """<meta http-equiv="Content-Security-Policy" content="
            default-src $origins;
            script-src $scripts;
            style-src $styles;
            img-src $origins data: blob:;
            font-src $origins data:;
            connect-src $origins wss: https:;
            frame-ancestors 'none';
            base-uri 'self';
            form-action 'self';
        ">""".trimIndent()
    }

    /**
     * Builds security and viewport meta tags.
     */
    private fun buildMetaTags(): String {
        val builder = StringBuilder()
        builder.append("""<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=5.0, user-scalable=yes">""")
        builder.append("""<meta http-equiv="X-Content-Type-Options" content="nosniff">""")
        builder.append("""<meta http-equiv="X-Frame-Options" content="DENY">""")
        builder.append("""<meta http-equiv="Referrer-Policy" content="strict-origin-when-cross-origin">""")

        for ((name, content) in customMetaTags) {
            builder.append("<meta name=\"$name\" content=\"$content\">")
        }

        return builder.toString()
    }

    /**
     * Builds JavaScript bridge registration code.
     */
    private fun buildBridgeRegistration(interfaceName: String): String {
        return """
        <script>
            // AndroidBridge availability check and initialization
            (function() {
                var bridge = window.$interfaceName;
                if (bridge) {
                    // Signal to React app that bridge is ready
                    window.dispatchEvent(new CustomEvent('android-bridge-ready', { detail: bridge }));
                } else {
                    console.warn('AndroidBridge not available');
                }
            })();
        </script>
        """.trimIndent()
    }

    /**
     * Returns the WebViewAssetLoader for loading local assets.
     */
    fun getAssetLoader(): WebViewAssetLoader = assetLoader

    /**
     * Configures WebView with security settings and asset loader.
     */
    fun configureWebView(webView: WebView, bridge: AndroidBridge) {
        val settings = webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
            // Security: disable file access
            allowFileAccess = false
            allowFileAccessFromFileURLs = false
            allowUniversalAccessFromFileURLs = false
            // Enable safe browsing if available
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                // Safe browsing enabled by default on API 26+
            }
        }

        webView.webViewClient = object : androidx.webkit.WebViewClientCompat() {
            override fun shouldInterceptRequest(
                view: WebView?,
                request: android.webkit.WebResourceRequest?
            ): android.webkit.WebResourceResponse? {
                return request?.let { assetLoader.shouldInterceptRequest(it.url) }
            }

            override fun shouldInterceptRequest(
                view: WebView?,
                url: String?
            ): android.webkit.WebResourceResponse? {
                return url?.let { assetLoader.shouldInterceptRequest(android.net.Uri.parse(it)) }
            }
        }

        // Register JavaScript interface
        webView.addJavascriptInterface(bridge, "AndroidBridge")
    }
}
