package com.subha.lofo.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Comment(
    val id: String = "",
    @SerialName("post_id") val postId: String = "",
    val content: String = "",
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("author_id") val authorId: String? = null,
    @SerialName("profiles") val author: Profile? = null // This catches the nested profile!
)