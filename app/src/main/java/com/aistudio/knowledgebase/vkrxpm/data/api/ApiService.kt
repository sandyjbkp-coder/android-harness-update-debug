package com.aistudio.knowledgebase.vkrxpm.data.api

import com.aistudio.knowledgebase.vkrxpm.data.model.SampleResponse
import retrofit2.Response
import retrofit2.http.GET

/**
 * API service interface defining the endpoints.
 * Uses a mock/sample endpoint for demonstration.
 */
interface ApiService {

    /**
     * Example GET endpoint returning sample data.
     * Uses a public test API that returns JSON placeholder data.
     */
    @GET("posts/1")
    suspend fun getSampleData(): Response<SampleResponse>

    /**
     * Alternative endpoint for testing different scenarios.
     * Can be used to simulate various HTTP responses.
     */
    @GET("posts/2")
    suspend fun getSampleDataAlt(): Response<SampleResponse>
}
