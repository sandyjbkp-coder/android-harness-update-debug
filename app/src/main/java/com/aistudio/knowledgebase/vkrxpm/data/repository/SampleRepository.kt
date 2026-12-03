package com.aistudio.knowledgebase.vkrxpm.data.repository

import com.aistudio.knowledgebase.vkrxpm.data.model.SampleResponse
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for sample data operations.
 * Abstracts the data source from the ViewModel.
 */
interface SampleRepository {

    /**
     * Fetches sample data from the API.
     * Returns a Flow that emits the result or throws an exception.
     */
    fun getSampleData(): Flow<Result<SampleResponse>>

    /**
     * Fetches alternative sample data for testing different scenarios.
     */
    fun getSampleDataAlt(): Flow<Result<SampleResponse>>
}

/**
 * Sealed class representing the result of a repository operation.
 * Success wraps the data, Error wraps the exception.
 */
sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>()
}
