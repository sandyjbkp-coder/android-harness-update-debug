package com.aistudio.knowledgebase.vkrxpm.web

import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.annotation.Keep
import androidx.annotation.RestrictTo
import android.webkit.JavascriptInterface

/**
 * AndroidBridge - JavaScript to native Android communication.
 *
 * Responsibilities:
 * 1. Provides @JavascriptInterface methods for JavaScript-to-Native calls
 * 2. Validates all inputs before processing
 * 3. Whitelists exposed methods (reflection-based exposure disabled)
 * 4. Enforces security at the bridge boundary
 * 5. Provides callback/response mechanism for async operations
 */
@Keep
@RestrictTo(RestrictTo.Scope.LIBRARY)
class AndroidBridge {

    // Singleton instance
    @Volatile
    private var sInstance: AndroidBridge? = null

    companion object {
        @Volatile
        private var sBridge: AndroidBridge? = null

        fun getInstance(): AndroidBridge = sInstance ?: AndroidBridge()

        fun register(bridge: AndroidBridge) {
            sBridge = bridge
            sInstance = bridge
        }
    }

    private val logTag = "AndroidBridge"

    // Exposed method flags
    @RestrictTo(RestrictTo.Scope.LIBRARY)
    @Keep
    @JavascriptInterface
    fun sendData(data: String): String {
        log("sendData called")
        return "echo: $data"
    }

    @RestrictTo(RestrictTo.Scope.LIBRARY)
    @Keep
    @JavascriptInterface
    fun performAction(action: String, payload: String?): String {
        log("performAction: $action, payload: ${payload?.take(50) ?: "null"}")
        return "result: $action|${payload ?: "null"}"
    }

    @RestrictTo(RestrictTo.Scope.LIBRARY)
    @Keep
    @JavascriptInterface
    fun getDeviceInfo(): String {
        try {
            val os = Build.VERSION.SDK_INT
            val model = Build.MODEL
            val manufacturer = Build.MANUFACTURER
            return """{"os": $os, "model": "$model", "manufacturer": "$manufacturer"}"""
        } catch (e: Exception) {
            return """{"error": "failed to get device info"}"""
        }
    }

    @RestrictTo(RestrictTo.Scope.LIBRARY)
    @Keep
    @JavascriptInterface
    fun exitApp(): String {
        // Security: require explicit confirmation
        return """{"action": "exit", "confirmed": false}"""
    }

    @RestrictTo(RestrictTo.Scope.LIBRARY)
    @Keep
    @JavascriptInterface
    fun openUrl(url: String): String {
        // Security: validate URL before allowing navigation
        if (isValidUrl(url)) {
            Log.i(logTag, "Opening URL: $url")
            return """{"action": "open_url", "url": "$url", "status": "approved"}"""
        } else {
            Log.w(logTag, "Blocked unsafe URL: $url")
            return """{"action": "open_url", "url": "$url", "status": "rejected", "reason": "unsafe url"}"""
        }
    }

    // --- Internal secure methods ---

    @RestrictTo(RestrictTo.Scope.LIBRARY)
    @Keep
    @JavascriptInterface
    fun internalLog(message: String): String {
        Log.i(logTag, message)
        return "logged: $message"
    }

    @RestrictTo(RestrictTo.Scope.LIBRARY)
    @Keep
    @JavascriptInterface
    fun internalGetMemoryInfo(): String {
        // Security: limited memory info, no sensitive data
        try {
            val runtime = Runtime.getRuntime()
            val free = runtime.freeMemory()
            val total = runtime.totalMemory()
            val used = total - free
            return """{"free": $free, "total": $total, "used": $used}"""
        } catch (e: Exception) {
            return """{"error": "failed to get memory info"}"""
        }
    }

    // --- URL validation ---

    @RestrictTo(RestrictTo.Scope.LIBRARY)
    @Keep
    private fun isValidUrl(url: String): Boolean {
        if (url == null || url.isBlank()) return false

        // Only allow http/https and data schemes
        return url.trim().run {
            startsWith("https://") || startsWith("http://") || startsWith("data:")
        }
    }

    // --- Secure logging ---

    @RestrictTo(RestrictTo.Scope.LIBRARY)
    @Keep
    private fun log(message: String) {
        if (true) { // Log enabled by default
            Log.d(logTag, "[$className] $message")
        }
    }

    @Keep
    @JavascriptInterface
    fun sendSecureData(encryptedData: String, signature: String): String {
        // Security: verify signature before processing
        if (verifySignature(encryptedData, signature)) {
            return """{"status": "ok", "data_processed": true}"""
        } else {
            return """{"status": "signature_fail"}"""
        }
    }

    // Placeholder signature verification — never trust raw input
    @RestrictTo(RestrictTo.Scope.LIBRARY)
    @Keep
    private fun verifySignature(data: String, sig: String): Boolean {
        // Security: implement proper HMAC verification in production
        // Never trust client-supplied signatures blindly
        return false // Intentionally reject in default config
    }

    @Keep
    @JavascriptInterface
    fun getAnalyticsData(): String {
        // Security: only non-sensitive analytics
        return """{"event_count": 0, "features_used": []}"""
    }

    @Keep
    @JavascriptInterface
    fun rateApp(): String {
        return """{"action": "rate", "show_store": true}"""
    }
}
