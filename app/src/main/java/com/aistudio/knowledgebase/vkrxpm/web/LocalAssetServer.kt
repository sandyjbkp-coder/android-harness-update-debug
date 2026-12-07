package com.aistudio.knowledgebase.vkrxpm.web

import android.content.Context
import android.webkit.WebResourceResponse
import android.webkit.WebView
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewClientCompat

/**
 * LocalAssetServer - Local web asset delivery via WebViewAssetLoader.
 *
 * Responsibilities:
 * 1. Configures WebViewAssetLoader for assets:// and res:// schemes
 * 2. Provides custom asset loading logic if needed
 * 3. Handles CORS and security headers for local assets
 * 4. Manages asset path mapping
 *
 * Uses AndroidX WebKit WebViewAssetLoader (no embedded HTTP server needed)
 */
class LocalAssetServer private constructor(
    private val context: Context,
    private val assetLoader: WebViewAssetLoader,
    private val domain: String,
    private val allowedDomains: Set<String>
) {

    /**
     * Builder for configuring LocalAssetServer.
     */
    class Builder(private val context: Context) {
        private val pathHandlers = mutableListOf<Pair<String, WebViewAssetLoader.PathHandler>>()
        private var domain = "app.local"
        private var allowedDomains = mutableSetOf("app.local", "localhost")

        fun addAssetsPathHandler(pathPrefix: String): Builder {
            pathHandlers.add(pathPrefix to WebViewAssetLoader.AssetsPathHandler(context))
            return this
        }

        fun addResourcesPathHandler(pathPrefix: String): Builder {
            pathHandlers.add(pathPrefix to WebViewAssetLoader.ResourcesPathHandler(context))
            return this
        }

        fun addCustomPathHandler(pathPrefix: String, handler: WebViewAssetLoader.PathHandler): Builder {
            pathHandlers.add(pathPrefix to handler)
            return this
        }

        fun setDomain(domain: String): Builder {
            this.domain = domain
            return this
        }

        fun addAllowedDomain(domain: String): Builder {
            allowedDomains.add(domain)
            return this
        }

        fun build(): LocalAssetServer {
            val assetLoaderBuilder = WebViewAssetLoader.Builder()
            for ((prefix, handler) in pathHandlers) {
                assetLoaderBuilder.addPathHandler(prefix, handler)
            }
            assetLoaderBuilder.setDomain(domain)

            val assetLoader = assetLoaderBuilder.build()
            return LocalAssetServer(context, assetLoader, domain, allowedDomains.toSet())
        }
    }

    companion object {
        /**
         * Creates a default LocalAssetServer with standard asset and resource handlers.
         */
        fun create(context: Context): LocalAssetServer {
            return Builder(context)
                .addAssetsPathHandler("/assets/")
                .addResourcesPathHandler("/res/")
                .setDomain("app.local")
                .build()
        }
    }

    /**
     * Returns the WebViewAssetLoader for use with WebView.
     */
    fun getAssetLoader(): WebViewAssetLoader = assetLoader

    /**
     * Creates a WebViewClient that uses this asset loader.
     */
    fun createWebViewClient(): WebViewClientCompat {
        return object : WebViewClientCompat() {
            override fun shouldInterceptRequest(
                view: WebView?,
                request: android.webkit.WebResourceRequest?
            ): WebResourceResponse? {
                return request?.let { assetLoader.shouldInterceptRequest(it.url) }
            }

            override fun shouldInterceptRequest(
                view: WebView?,
                url: String?
            ): WebResourceResponse? {
                return url?.let { assetLoader.shouldInterceptRequest(android.net.Uri.parse(it)) }
            }
        }
    }

    /**
     * Checks if a URL should be handled by this asset server.
     */
    fun handlesUrl(url: String): Boolean {
        return allowedDomains.any { allowedDomain -> url.contains(allowedDomain) } ||
            url.startsWith("https://$domain/")
    }

    /**
     * Gets the asset URL for a local file.
     */
    fun getAssetUrl(assetPath: String): String {
        return "https://$domain/assets/$assetPath"
    }

    /**
     * Gets the resource URL for a resource file.
     */
    fun getResourceUrl(resourcePath: String): String {
        return "https://$domain/res/$resourcePath"
    }

    /**
     * Preloads an asset into WebView cache (optional optimization).
     */
    fun preloadAsset(assetPath: String) {
        // WebViewAssetLoader handles caching internally
    }
}
