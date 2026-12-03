package com.aistudio.knowledgebase.vkrxpm.data.model

import kotlinx.serialization.Serializable

/**
 * Sample response model matching the JSONPlaceholder API structure.
 * https://jsonplaceholder.typicode.com/posts/1
 */
@Serializable
data class SampleResponse(
    val userId: Int,
    val id: Int,
    val title: String,
    val body: String
)
