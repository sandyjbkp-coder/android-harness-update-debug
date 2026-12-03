package com.aistudio.knowledgebase.vkrxpm.data.repository

import com.aistudio.knowledgebase.vkrxpm.data.api.ApiClient
import com.aistudio.knowledgebase.vkrxpm.data.model.SampleResponse
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emit

/**
 * Implementation of SampleRepository using the API client.
 * Handles network errors and converts them to Result types.
 */
class SampleRepositoryImpl : SampleRepository {

    override fun getSampleData(): Flow<Result<SampleResponse>> = flow {
        try {
            val response = ApiClient.apiService.getSampleData()
            if (response.isSuccessful) {
                response.body()?.let { data ->
                    emit(Result.Success(data))
                } ?: emit(Result.Error(EmptyResponseException()))
            } else {
                emit(Result.Error(ApiException(response.code(), response.message())))
            }
        } catch (e: Exception) {
            emit(Result.Error(NetworkException(e)))
        }
    }.catch { e ->
        // Catch any unexpected errors in the flow itself
        emit(Result.Error(UnexpectedException(e)))
    }

    override fun getSampleDataAlt(): Flow<Result<SampleResponse>> = flow {
        try {
            val response = ApiClient.apiService.getSampleDataAlt()
            if (response.isSuccessful) {
                response.body()?.let { data ->
                    emit(Result.Success(data))
                } ?: emit(Result.Error(EmptyResponseException()))
            } else {
                emit(Result.Error(ApiException(response.code(), response.message())))
            }
        } catch (e: Exception) {
            emit(Result.Error(NetworkException(e)))
        }
    }.catch { e ->
        emit(Result.Error(UnexpectedException(e)))
    }
}

/**
 * Exception thrown when API returns an error status code.
 */
class ApiException(
    val statusCode: Int,
    message: String?
) : Exception("API Error: $statusCode - $message")

/**
 * Exception thrown when API returns empty/null body on success.
 */
class EmptyResponseException : Exception("Empty response body")

/**
 * Exception wrapper for network-level failures.
 */
class NetworkException(cause: Exception) : Exception("Network error: ${cause.message}", cause)

/**
 * Exception wrapper for unexpected errors.
 */
class UnexpectedException(cause: Exception) : Exception("Unexpected error: ${cause.message}", cause)
