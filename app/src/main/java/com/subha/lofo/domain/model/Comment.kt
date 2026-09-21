package com.subha.lofo.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Comment(
    val id: String = "",
    @SerialName("post_id")
    val postId: String,
    @SerialName("author_id")
    val authorId: String,
    val content: String,
    @SerialName("created_at")
    val createdAt: String = "",
    // Relational join to get the author's name
    val author: Profile? = null
)