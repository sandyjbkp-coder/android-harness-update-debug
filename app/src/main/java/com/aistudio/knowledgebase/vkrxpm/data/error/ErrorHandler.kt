package com.aistudio.knowledgebase.vkrxpm.data.error

import android.util.Log
import com.aistudio.knowledgebase.vkrxpm.BuildConfig
import com.aistudio.knowledgebase.vkrxpm.data.repository.ApiException
import com.aistudio.knowledgebase.vkrxpm.data.repository.EmptyResponseException
import com.aistudio.knowledgebase.vkrxpm.data.repository.NetworkException
import com.aistudio.knowledgebase.vkrxpm.data.repository.UnexpectedException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Centralized error handling utility.
 * Maps technical exceptions to user-friendly messages.
 * Logs technical details for debugging without exposing secrets.
 */
object ErrorHandler {

    private const val TAG = "ErrorHandler"

    /**
     * Maps any throwable to a user-friendly error message.
     * Logs technical details in debug builds.
     */
    fun getUserMessage(throwable: Throwable): String {
        val technicalMessage = throwable.message ?: throwable.javaClass.simpleName

        // Log technical details for debugging (no secrets)
        if (BuildConfig.DEBUG) {
            val cause = throwable.cause?.message ?: "no cause"
            Log.d(TAG, "Error: ${throwable.javaClass.simpleName} | Msg: $technicalMessage | Cause: $cause")
        }

        return when (throwable) {
            is NetworkException -> getNetworkErrorMessage(throwable.cause)
            is ApiException -> getApiErrorMessage(throwable.statusCode)
            is EmptyResponseException -> "Received empty response. Please try again."
            is UnexpectedException -> "An unexpected error occurred. Please try again."
            is SocketTimeoutException -> "Request timed out. Please check your connection and try again."
            is UnknownHostException -> "Unable to reach server. Please check your internet connection."
            is IOException -> "Network error. Please check your connection and try again."
            is IllegalArgumentException -> "Invalid request. Please try again."
            else -> "Something went wrong. Please try again."
        }
    }

    /**
     * Maps network-related exceptions to user-friendly messages.
     */
    private fun getNetworkErrorMessage(cause: Throwable?): String {
        val causeMessage = cause?.message ?: ""
        return when {
            cause is SocketTimeoutException -> "Connection timed out. Please try again."
            cause is UnknownHostException -> "No internet connection. Please check your network settings."
            cause is IOException && causeMessage.contains("Canceled", ignoreCase = true) ->
                "Request was cancelled. Please try again."
            cause is IOException -> "Network error. Please check your connection."
            else -> "Network error. Please check your connection and try again."
        }
    }

    /**
     * Maps HTTP status codes to user-friendly messages.
     */
    private fun getApiErrorMessage(statusCode: Int): String {
        return when (statusCode) {
            400 -> "Invalid request. Please try again."
            401 -> "Session expired. Please restart the app."
            403 -> "Access denied. You don't have permission to access this resource."
            404 -> "Resource not found. The requested data may have been removed."
            408 -> "Request timed out. Please try again."
            422 -> "Invalid data provided. Please check your input."
            429 -> "Too many requests. Please wait a moment and try again."
            500 -> "Server error. Please try again later."
            502 -> "Service temporarily unavailable. Please try again."
            503 -> "Service unavailable. Please try again later."
            504 -> "Gateway timeout. Please try again."
            else -> "Request failed with status $statusCode. Please try again."
        }
    }

    /**
     * Determines if an error is retryable based on its type.
     */
    fun isRetryable(throwable: Throwable): Boolean {
        return when (throwable) {
            is NetworkException -> true
            is ApiException -> throwable.statusCode in setOf(408, 429, 500, 502, 503, 504)
            is SocketTimeoutException, is UnknownHostException, is IOException -> true
            is EmptyResponseException -> true
            is UnexpectedException -> false
            else -> false
        }
    }

    /**
     * Gets a short error code for analytics/reporting (no sensitive data).
     */
    fun getErrorCode(throwable: Throwable): String {
        return when (throwable) {
            is NetworkException -> "NETWORK_${throwable.cause?.javaClass?.simpleName ?: "UNKNOWN"}"
            is ApiException -> "HTTP_${throwable.statusCode}"
            is EmptyResponseException -> "EMPTY_RESPONSE"
            is UnexpectedException -> "UNEXPECTED_${throwable.cause?.javaClass?.simpleName ?: "UNKNOWN"}"
            is SocketTimeoutException -> "TIMEOUT"
            is UnknownHostException -> "NO_HOST"
            is IOException -> "IO_ERROR"
            else -> "UNKNOWN_${throwable.javaClass.simpleName}"
        }
    }
}
