package com.aistudio.knowledgebase.vkrxpm.data.api

import com.aistudio.knowledgebase.vkrxpm.BuildConfig
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody
import okio.Buffer
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.min
import kotlin.math.pow
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.random.Random

/**
 * Centralized retry interceptor for handling rate limits and transient failures.
 *
 * Retry Policy:
 * - Retryable status codes: 408, 429, 500, 502, 503, 504
 * - Retryable exceptions: SocketTimeoutException, UnknownHostException, IOException (network)
 * - Non-retryable status codes: 400, 401, 403, 404, 422
 * - Max attempts: 5 (1 initial + 4 retries)
 * - Initial delay: 1 second
 * - Max delay: 32 seconds
 * - Backoff: truncated exponential with jitter
 * - Honors Retry-After header (seconds or HTTP date)
 * - No infinite retries
 * - No secrets in logs
 */
class RetryInterceptor internal constructor(
    private val maxAttempts: Int = 5,
    private val initialDelayMs: Long = 1000,
    private val maxDelayMs: Long = 32000,
    private val jitterMaxMs: Long = 1000,
    private val retryableCodes: Set<Int> = setOf(408, 429, 500, 502, 503, 504),
    private val nonRetryableCodes: Set<Int> = setOf(400, 401, 403, 404, 422)
) : Interceptor {

    companion object {
        private const val TAG = "RetryInterceptor"
        private const val RETRY_AFTER_HEADER = "Retry-After"
        private const val MAX_RETRY_AFTER_SECONDS = 300L // 5 minutes max

        @JvmStatic
        fun create(): RetryInterceptor = RetryInterceptor()
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val attemptCounter = AtomicInteger(0)

        return interceptWithRetry(chain, request, attemptCounter)
    }

    private fun interceptWithRetry(
        chain: Interceptor.Chain,
        request: Request,
        attemptCounter: AtomicInteger
    ): Response {
        var lastResponse: Response? = null
        var lastException: Exception? = null

        while (true) {
            val currentAttempt = attemptCounter.incrementAndGet()

            try {
                val response = chain.proceed(request)
                lastResponse = response

                // Check if we should retry based on status code
                if (shouldRetry(response.code) && currentAttempt < maxAttempts) {
                    val delayMs = calculateDelay(response, currentAttempt)
                    logRetryAttempt(request, response.code, currentAttempt, delayMs, "Status code ${response.code}")

                    // Consume response body to release connection
                    response.body?.close()

                    Thread.sleep(delayMs)
                    continue
                }

                // Success or non-retryable error - return response
                return response

            } catch (e: Exception) {
                lastException = e

                // Check if we should retry based on exception type
                if (shouldRetryException(e) && currentAttempt < maxAttempts) {
                    val delayMs = calculateDelayFromException(e, currentAttempt)
                    logRetryAttempt(request, null, currentAttempt, delayMs, "Exception: ${e.javaClass.simpleName}: ${e.message}")

                    Thread.sleep(delayMs)
                    continue
                }

                // Non-retryable exception or max attempts reached - rethrow
                throw e
            }
        }
    }

    private fun shouldRetry(statusCode: Int): Boolean {
        return retryableCodes.contains(statusCode) && !nonRetryableCodes.contains(statusCode)
    }

    private fun shouldRetryException(e: Exception): Boolean {
        return when (e) {
            is SocketTimeoutException -> true
            is UnknownHostException -> true
            is IOException -> true // Network-level failures
            else -> false
        }
    }

    private fun calculateDelay(response: Response, attempt: Int): Long {
        // First, check Retry-After header
        val retryAfterDelay = parseRetryAfterHeader(response)
        if (retryAfterDelay > 0) {
            return min(retryAfterDelay, maxDelayMs)
        }

        // Exponential backoff with jitter: min(maxDelay, initialDelay * 2^attempt + jitter)
        val exponentialDelay = initialDelayMs * (2.0.pow(attempt - 1)).toLong()
        val jitter = Random.nextLong(jitterMaxMs + 1)
        val totalDelay = exponentialDelay + jitter

        return min(totalDelay, maxDelayMs)
    }

    private fun calculateDelayFromException(e: Exception, attempt: Int): Long {
        // For exceptions, use exponential backoff with jitter
        val exponentialDelay = initialDelayMs * (2.0.pow(attempt - 1)).toLong()
        val jitter = Random.nextLong(jitterMaxMs + 1)
        val totalDelay = exponentialDelay + jitter

        return min(totalDelay, maxDelayMs)
    }

    private fun parseRetryAfterHeader(response: Response): Long {
        val retryAfter = response.header(RETRY_AFTER_HEADER)
        if (retryAfter.isNullOrEmpty()) {
            return 0
        }

        return try {
            // Try parsing as seconds (integer)
            val seconds = retryAfter.toLong()
            if (seconds > 0) {
                min(seconds * 1000, MAX_RETRY_AFTER_SECONDS * 1000)
            } else {
                0
            }
        } catch (nfe: NumberFormatException) {
            // Try parsing as HTTP date
            try {
                val date = SimpleDateFormat(
                    "EEE, dd MMM yyyy HH:mm:ss zzz",
                    Locale.US
                ).parse(retryAfter) ?: return 0
                val now = System.currentTimeMillis()
                val delay = date.time - now
                if (delay > 0) {
                    min(delay, MAX_RETRY_AFTER_SECONDS * 1000)
                } else {
                    0
                }
            } catch (e: Exception) {
                0
            }
        }
    }

    private fun logRetryAttempt(
        request: Request,
        statusCode: Int?,
        attempt: Int,
        delayMs: Long,
        reason: String
    ) {
        if (!BuildConfig.DEBUG) return

        val url = request.url
        val host = url.host
        val path = url.encodedPath
        val statusStr = statusCode?.toString() ?: "N/A"

        // Safe logging - no sensitive headers, auth tokens, or request bodies
        android.util.Log.d(TAG, "Retry attempt $attempt/$maxAttempts for $host$path | " +
                "Status: $statusStr | Reason: $reason | " +
                "Wait: ${delayMs}ms")
    }
}

/**
 * Builder for customizing retry behavior
 */
class RetryInterceptorBuilder {
    private var maxAttempts = 5
    private var initialDelayMs = 1000L
    private var maxDelayMs = 32000L
    private var jitterMaxMs = 1000L
    private var retryableCodes = mutableSetOf<Int>(408, 429, 500, 502, 503, 504)
    private var nonRetryableCodes = mutableSetOf<Int>(400, 401, 403, 404, 422)

    fun maxAttempts(value: Int): RetryInterceptorBuilder {
        maxAttempts = value
        return this
    }

    fun initialDelayMs(value: Long): RetryInterceptorBuilder {
        initialDelayMs = value
        return this
    }

    fun maxDelayMs(value: Long): RetryInterceptorBuilder {
        maxDelayMs = value
        return this
    }

    fun jitterMaxMs(value: Long): RetryInterceptorBuilder {
        jitterMaxMs = value
        return this
    }

    fun addRetryableCode(code: Int): RetryInterceptorBuilder {
        retryableCodes.add(code)
        return this
    }

    fun addNonRetryableCode(code: Int): RetryInterceptorBuilder {
        nonRetryableCodes.add(code)
        return this
    }

    fun build(): RetryInterceptor {
        return RetryInterceptor(
            maxAttempts = maxAttempts,
            initialDelayMs = initialDelayMs,
            maxDelayMs = maxDelayMs,
            jitterMaxMs = jitterMaxMs,
            retryableCodes = retryableCodes.toSet(),
            nonRetryableCodes = nonRetryableCodes.toSet()
        )
    }
}
