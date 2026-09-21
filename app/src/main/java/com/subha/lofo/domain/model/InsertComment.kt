package com.subha.lofo.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InsertComment(
    @SerialName("post_id") val postId: String,
    @SerialName("author_id") val authorId: String,
    val content: String
)