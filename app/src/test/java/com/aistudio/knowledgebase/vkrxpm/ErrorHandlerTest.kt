package com.aistudio.knowledgebase.vkrxpm.data.error

import com.aistudio.knowledgebase.vkrxpm.data.repository.ApiException
import com.aistudio.knowledgebase.vkrxpm.data.repository.EmptyResponseException
import com.aistudio.knowledgebase.vkrxpm.data.repository.NetworkException
import com.aistudio.knowledgebase.vkrxpm.data.repository.UnexpectedException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Unit tests for ErrorHandler.
 * Tests cover:
 * - Network error messages
 * - HTTP error messages
 * - Retryable classification
 * - Error codes
 */
class ErrorHandlerTest {

    @Test
    fun `network exception - timeout`() {
        val exception = NetworkException(SocketTimeoutException("timeout"))
        val message = ErrorHandler.getUserMessage(exception)

        assertTrue(message.contains("timed out") || message.contains("timeout"))
        assertTrue(ErrorHandler.isRetryable(exception))
    }

    @Test
    fun `network exception - unknown host`() {
        val exception = NetworkException(UnknownHostException("unknown host"))
        val message = ErrorHandler.getUserMessage(exception)

        assertTrue(message.contains("internet") || message.contains("connection"))
        assertTrue(ErrorHandler.isRetryable(exception))
    }

    @Test
    fun `network exception - generic IO`() {
        val exception = NetworkException(IOException("connection failed"))
        val message = ErrorHandler.getUserMessage(exception)

        assertTrue(message.contains("Network error") || message.contains("connection"))
        assertTrue(ErrorHandler.isRetryable(exception))
    }

    @Test
    fun `api exception - 429 rate limit`() {
        val exception = ApiException(429, "Too Many Requests")
        val message = ErrorHandler.getUserMessage(exception)

        assertTrue(message.contains("many requests") || message.contains("wait"))
        assertTrue(ErrorHandler.isRetryable(exception))
    }

    @Test
    fun `api exception - 500 server error`() {
        val exception = ApiException(500, "Internal Server Error")
        val message = ErrorHandler.getUserMessage(exception)

        assertTrue(message.contains("Server error") || message.contains("try again"))
        assertTrue(ErrorHandler.isRetryable(exception))
    }

    @Test
    fun `api exception - 503 service unavailable`() {
        val exception = ApiException(503, "Service Unavailable")
        val message = ErrorHandler.getUserMessage(exception)

        assertTrue(message.contains("unavailable") || message.contains("try again"))
        assertTrue(ErrorHandler.isRetryable(exception))
    }

    @Test
    fun `api exception - 504 gateway timeout`() {
        val exception = ApiException(504, "Gateway Timeout")
        val message = ErrorHandler.getUserMessage(exception)

        assertTrue(message.contains("timeout") || message.contains("try again"))
        assertTrue(ErrorHandler.isRetryable(exception))
    }

    @Test
    fun `api exception - 400 bad request not retryable`() {
        val exception = ApiException(400, "Bad Request")
        val message = ErrorHandler.getUserMessage(exception)

        assertTrue(message.contains("Invalid request"))
        assertFalse(ErrorHandler.isRetryable(exception))
    }

    @Test
    fun `api exception - 401 unauthorized not retryable`() {
        val exception = ApiException(401, "Unauthorized")
        val message = ErrorHandler.getUserMessage(exception)

        assertTrue(message.contains("Session expired") || message.contains("restart"))
        assertFalse(ErrorHandler.isRetryable(exception))
    }

    @Test
    fun `api exception - 403 forbidden not retryable`() {
        val exception = ApiException(403, "Forbidden")
        val message = ErrorHandler.getUserMessage(exception)

        assertTrue(message.contains("Access denied") || message.contains("permission"))
        assertFalse(ErrorHandler.isRetryable(exception))
    }

    @Test
    fun `api exception - 404 not found not retryable`() {
        val exception = ApiException(404, "Not Found")
        val message = ErrorHandler.getUserMessage(exception)

        assertTrue(message.contains("not found") || message.contains("removed"))
        assertFalse(ErrorHandler.isRetryable(exception))
    }

    @Test
    fun `api exception - 422 unprocessable not retryable`() {
        val exception = ApiException(422, "Unprocessable Entity")
        val message = ErrorHandler.getUserMessage(exception)

        assertTrue(message.contains("Invalid data"))
        assertFalse(ErrorHandler.isRetryable(exception))
    }

    @Test
    fun `empty response exception`() {
        val exception = EmptyResponseException()
        val message = ErrorHandler.getUserMessage(exception)

        assertTrue(message.contains("empty"))
        assertTrue(ErrorHandler.isRetryable(exception))
    }

    @Test
    fun `unexpected exception not retryable`() {
        val exception = UnexpectedException(RuntimeException("unexpected"))
        val message = ErrorHandler.getUserMessage(exception)

        assertTrue(message.contains("unexpected") || message.contains("try again"))
        assertFalse(ErrorHandler.isRetryable(exception))
    }

    @Test
    fun `socket timeout exception directly`() {
        val exception = SocketTimeoutException("timeout")
        val message = ErrorHandler.getUserMessage(exception)

        assertTrue(message.contains("timed out"))
        assertTrue(ErrorHandler.isRetryable(exception))
    }

    @Test
    fun `unknown host exception directly`() {
        val exception = UnknownHostException("unknown")
        val message = ErrorHandler.getUserMessage(exception)

        assertTrue(message.contains("internet") || message.contains("connection"))
        assertTrue(ErrorHandler.isRetryable(exception))
    }

    @Test
    fun `io exception directly`() {
        val exception = IOException("connection failed")
        val message = ErrorHandler.getUserMessage(exception)

        assertTrue(message.contains("Network error"))
        assertTrue(ErrorHandler.isRetryable(exception))
    }

    @Test
    fun `error codes for analytics`() {
        assertEquals("HTTP_429", ErrorHandler.getErrorCode(ApiException(429, "Rate limited")))
        assertEquals("HTTP_500", ErrorHandler.getErrorCode(ApiException(500, "Server error")))
        assertEquals("EMPTY_RESPONSE", ErrorHandler.getErrorCode(EmptyResponseException()))
        assertEquals("TIMEOUT", ErrorHandler.getErrorCode(SocketTimeoutException("timeout")))
        assertEquals("NO_HOST", ErrorHandler.getErrorCode(UnknownHostException("unknown")))
        assertEquals("IO_ERROR", ErrorHandler.getErrorCode(IOException("io error")))
        assertTrue(ErrorHandler.getErrorCode(NetworkException(IOException("io"))).startsWith("NETWORK_"))
    }
}
