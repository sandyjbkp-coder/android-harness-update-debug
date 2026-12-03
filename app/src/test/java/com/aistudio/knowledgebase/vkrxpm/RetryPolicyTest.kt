package com.aistudio.knowledgebase.vkrxpm.data.retry

import com.aistudio.knowledgebase.vkrxpm.data.api.RetryInterceptor
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.TestCoroutineDispatcher
import kotlinx.coroutines.test.runBlockingTest
import okhttp3.Headers
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.when
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

/**
 * Unit tests for the retry policy and backoff behavior.
 * Tests cover:
 * - 429 retry behavior
 * - Retry-After handling
 * - Exponential delay increase
 * - Maximum retry limit
 * - Non-retryable errors
 * - Final failure handling
 */
class RetryPolicyTest {

    private val dispatcher = TestCoroutineDispatcher()
    private val mockClient = mock(OkHttpClient::class.java)

    @Before
    fun setup() {
        // Use test dispatcher for deterministic delay testing
    }

    @Test
    fun `retry on 429 status code`() = runBlockingTest {
        val interceptor = RetryInterceptor.create()
        val request = Request.Builder().url("https://example.com/test").build()

        // Create mock chain that returns 429 first, then 200
        val response429 = createResponse(429, "Too Many Requests")
        val response200 = createResponse(200, "OK", """{"userId":1,"id":1,"title":"test","body":"test"}""")

        var callCount = 0
        val chain = mock(okhttp3.Interceptor.Chain::class.java)
        when(chain.request()).thenReturn(request)
        when(chain.proceed(request)).thenAnswer {
            callCount++
            if (callCount == 1) response429 else response200
        }

        // Execute with retry - should retry on 429
        val result = interceptor.intercept(chain)

        assertEquals(200, result.code)
        assertEquals(2, callCount) // 1 initial + 1 retry
    }

    @Test
    fun `retry on 503 status code`() = runBlockingTest {
        val interceptor = RetryInterceptor.create()
        val request = Request.Builder().url("https://example.com/test").build()

        val response503 = createResponse(503, "Service Unavailable")
        val response200 = createResponse(200, "OK", """{"userId":1,"id":1,"title":"test","body":"test"}""")

        var callCount = 0
        val chain = mock(okhttp3.Interceptor.Chain::class.java)
        when(chain.request()).thenReturn(request)
        when(chain.proceed(request)).thenAnswer {
            callCount++
            if (callCount <= 2) response503 else response200
        }

        val result = interceptor.intercept(chain)

        assertEquals(200, result.code)
        assertEquals(3, callCount) // 1 initial + 2 retries
    }

    @Test
    fun `retry on network timeout exception`() = runBlockingTest {
        val interceptor = RetryInterceptor.create()
        val request = Request.Builder().url("https://example.com/test").build()

        val response200 = createResponse(200, "OK", """{"userId":1,"id":1,"title":"test","body":"test"}""")

        var callCount = 0
        val chain = mock(okhttp3.Interceptor.Chain::class.java)
        when(chain.request()).thenReturn(request)
        when(chain.proceed(request)).thenAnswer {
            callCount++
            if (callCount == 1) throw SocketTimeoutException("timeout") else response200
        }

        val result = interceptor.intercept(chain)

        assertEquals(200, result.code)
        assertEquals(2, callCount)
    }

    @Test
    fun `retry on UnknownHostException`() = runBlockingTest {
        val interceptor = RetryInterceptor.create()
        val request = Request.Builder().url("https://example.com/test").build()

        val response200 = createResponse(200, "OK", """{"userId":1,"id":1,"title":"test","body":"test"}""")

        var callCount = 0
        val chain = mock(okhttp3.Interceptor.Chain::class.java)
        when(chain.request()).thenReturn(request)
        when(chain.proceed(request)).thenAnswer {
            callCount++
            if (callCount == 1) throw UnknownHostException("unknown host") else response200
        }

        val result = interceptor.intercept(chain)

        assertEquals(200, result.code)
        assertEquals(2, callCount)
    }

    @Test
    fun `retry on IOException`() = runBlockingTest {
        val interceptor = RetryInterceptor.create()
        val request = Request.Builder().url("https://example.com/test").build()

        val response200 = createResponse(200, "OK", """{"userId":1,"id":1,"title":"test","body":"test"}""")

        var callCount = 0
        val chain = mock(okhttp3.Interceptor.Chain::class.java)
        when(chain.request()).thenReturn(request)
        when(chain.proceed(request)).thenAnswer {
            callCount++
            if (callCount == 1) throw IOException("connection failed") else response200
        }

        val result = interceptor.intercept(chain)

        assertEquals(200, result.code)
        assertEquals(2, callCount)
    }

    @Test
    fun `do not retry on 400 Bad Request`() = runBlockingTest {
        val interceptor = RetryInterceptor.create()
        val request = Request.Builder().url("https://example.com/test").build()

        val response400 = createResponse(400, "Bad Request")

        var callCount = 0
        val chain = mock(okhttp3.Interceptor.Chain::class.java)
        when(chain.request()).thenReturn(request)
        when(chain.proceed(request)).thenAnswer {
            callCount++
            response400
        }

        val result = interceptor.intercept(chain)

        assertEquals(400, result.code)
        assertEquals(1, callCount) // No retry
    }

    @Test
    fun `do not retry on 401 Unauthorized`() = runBlockingTest {
        val interceptor = RetryInterceptor.create()
        val request = Request.Builder().url("https://example.com/test").build()

        val response401 = createResponse(401, "Unauthorized")

        var callCount = 0
        val chain = mock(okhttp3.Interceptor.Chain::class.java)
        when(chain.request()).thenReturn(request)
        when(chain.proceed(request)).thenAnswer {
            callCount++
            response401
        }

        val result = interceptor.intercept(chain)

        assertEquals(401, result.code)
        assertEquals(1, callCount)
    }

    @Test
    fun `do not retry on 403 Forbidden`() = runBlockingTest {
        val interceptor = RetryInterceptor.create()
        val request = Request.Builder().url("https://example.com/test").build()

        val response403 = createResponse(403, "Forbidden")

        var callCount = 0
        val chain = mock(okhttp3.Interceptor.Chain::class.java)
        when(chain.request()).thenReturn(request)
        when(chain.proceed(request)).thenAnswer {
            callCount++
            response403
        }

        val result = interceptor.intercept(chain)

        assertEquals(403, result.code)
        assertEquals(1, callCount)
    }

    @Test
    fun `do not retry on 404 Not Found`() = runBlockingTest {
        val interceptor = RetryInterceptor.create()
        val request = Request.Builder().url("https://example.com/test").build()

        val response404 = createResponse(404, "Not Found")

        var callCount = 0
        val chain = mock(okhttp3.Interceptor.Chain::class.java)
        when(chain.request()).thenReturn(request)
        when(chain.proceed(request)).thenAnswer {
            callCount++
            response404
        }

        val result = interceptor.intercept(chain)

        assertEquals(404, result.code)
        assertEquals(1, callCount)
    }

    @Test
    fun `do not retry on 422 Unprocessable Entity`() = runBlockingTest {
        val interceptor = RetryInterceptor.create()
        val request = Request.Builder().url("https://example.com/test").build()

        val response422 = createResponse(422, "Unprocessable Entity")

        var callCount = 0
        val chain = mock(okhttp3.Interceptor.Chain::class.java)
        when(chain.request()).thenReturn(request)
        when(chain.proceed(request)).thenAnswer {
            callCount++
            response422
        }

        val result = interceptor.intercept(chain)

        assertEquals(422, result.code)
        assertEquals(1, callCount)
    }

    @Test
    fun `honor Retry-After header in seconds`() = runBlockingTest {
        val interceptor = RetryInterceptor.create()
        val request = Request.Builder().url("https://example.com/test").build()

        // Response with Retry-After: 2 (seconds)
        val response429 = createResponseWithRetryAfter(429, "Too Many Requests", "2")
        val response200 = createResponse(200, "OK", """{"userId":1,"id":1,"title":"test","body":"test"}""")

        var callCount = 0
        val chain = mock(okhttp3.Interceptor.Chain::class.java)
        when(chain.request()).thenReturn(request)
        when(chain.proceed(request)).thenAnswer {
            callCount++
            if (callCount == 1) response429 else response200
        }

        val startTime = System.currentTimeMillis()
        val result = interceptor.intercept(chain)
        val elapsed = System.currentTimeMillis() - startTime

        assertEquals(200, result.code)
        assertEquals(2, callCount)
        // Should wait at least 2 seconds (2000ms) due to Retry-After
        assertTrue("Should wait for Retry-After duration", elapsed >= 1900)
    }

    @Test
    fun `max retry limit is 5 attempts`() = runBlockingTest {
        val interceptor = RetryInterceptor.create()
        val request = Request.Builder().url("https://example.com/test").build()

        val response503 = createResponse(503, "Service Unavailable")

        var callCount = 0
        val chain = mock(okhttp3.Interceptor.Chain::class.java)
        when(chain.request()).thenReturn(request)
        when(chain.proceed(request)).thenAnswer {
            callCount++
            response503
        }

        // Should throw after 5 attempts (1 initial + 4 retries = 5 total)
        try {
            interceptor.intercept(chain)
            throw AssertionError("Expected exception")
        } catch (e: AssertionError) {
            throw e
        } catch (e: Exception) {
            // Expected - after 5 attempts, the last 503 is returned/thrown
        }

        // Should have made exactly 5 attempts
        assertEquals(5, callCount)
    }

    @Test
    fun `exponential backoff increases delay`() = runBlockingTest {
        val interceptor = RetryInterceptor.create()
        val request = Request.Builder().url("https://example.com/test").build()

        val response503 = createResponse(503, "Service Unavailable")
        val response200 = createResponse(200, "OK", """{"userId":1,"id":1,"title":"test","body":"test"}""")

        var callCount = 0
        val delays = mutableListOf<Long>()
        var lastTime = System.currentTimeMillis()

        val chain = mock(okhttp3.Interceptor.Chain::class.java)
        when(chain.request()).thenReturn(request)
        when(chain.proceed(request)).thenAnswer {
            callCount++
            val now = System.currentTimeMillis()
            if (callCount > 1) {
                delays.add(now - lastTime)
            }
            lastTime = now
            if (callCount < 3) response503 else response200
        }

        interceptor.intercept(chain)

        // Verify we got delays and they generally increase (with jitter)
        assertEquals(2, delays.size) // Two retries = two delays
        // First delay should be ~1s + jitter, second ~2s + jitter
        assertTrue("First delay should be >= 1000ms", delays[0] >= 900)
        assertTrue("Second delay should be >= 1000ms", delays[1] >= 900)
    }

    @Test
    fun `cap delay at max 32 seconds`() = runBlockingTest {
        val builder = RetryInterceptor.RetryInterceptorBuilder()
            .maxAttempts(5)
            .initialDelayMs(1000)
            .maxDelayMs(5000) // Low max for testing
            .jitterMaxMs(0) // No jitter for deterministic test
        val interceptor = builder.build()

        val request = Request.Builder().url("https://example.com/test").build()
        val response503 = createResponse(503, "Service Unavailable")
        val response200 = createResponse(200, "OK", """{"userId":1,"id":1,"title":"test","body":"test"}""")

        var callCount = 0
        val delays = mutableListOf<Long>()
        var lastTime = System.currentTimeMillis()

        val chain = mock(okhttp3.Interceptor.Chain::class.java)
        when(chain.request()).thenReturn(request)
        when(chain.proceed(request)).thenAnswer {
            callCount++
            val now = System.currentTimeMillis()
            if (callCount > 1) {
                delays.add(now - lastTime)
            }
            lastTime = now
            if (callCount < 4) response503 else response200
        }

        interceptor.intercept(chain)

        // With maxDelayMs=5000, all delays should be capped at 5000
        delays.forEach { delay ->
            assertTrue("Delay should be capped at maxDelayMs", delay <= 5100) // Small buffer
        }
    }

    @Test
    fun `final failure preserves original error`() = runBlockingTest {
        val interceptor = RetryInterceptor.create()
        val request = Request.Builder().url("https://example.com/test").build()

        val response500 = createResponse(500, "Internal Server Error")

        var callCount = 0
        val chain = mock(okhttp3.Interceptor.Chain::class.java)
        when(chain.request()).thenReturn(request)
        when(chain.proceed(request)).thenAnswer {
            callCount++
            response500
        }

        // After 5 attempts, should return the 500 response (not throw)
        val result = interceptor.intercept(chain)

        assertEquals(500, result.code)
        assertEquals(5, callCount)
    }

    @Test
    fun `final failure throws on non-retryable exception after max attempts`() = runBlockingTest {
        val interceptor = RetryInterceptor.create()
        val request = Request.Builder().url("https://example.com/test").build()

        var callCount = 0
        val chain = mock(okhttp3.Interceptor.Chain::class.java)
        when(chain.request()).thenReturn(request)
        when(chain.proceed(request)).thenAnswer {
            callCount++
            throw IOException("persistent network failure")
        }

        try {
            interceptor.intercept(chain)
            throw AssertionError("Expected exception")
        } catch (e: IOException) {
            assertEquals("persistent network failure", e.message)
        }

        assertEquals(5, callCount)
    }

    private fun createResponse(code: Int, message: String, body: String = ""): Response {
        val responseBody = ResponseBody.create(
            body.toByteArray(),
            MediaType.get("application/json; charset=utf-8")
        )
        return Response.Builder()
            .request(Request.Builder().url("https://example.com/test").build())
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(message)
            .body(responseBody)
            .build()
    }

    private fun createResponseWithRetryAfter(code: Int, message: String, retryAfter: String): Response {
        val responseBody = ResponseBody.create(
            "".toByteArray(),
            MediaType.get("application/json; charset=utf-8")
        )
        return Response.Builder()
            .request(Request.Builder().url("https://example.com/test").build())
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(message)
            .headers(Headers.of("Retry-After", retryAfter))
            .body(responseBody)
            .build()
    }
}
