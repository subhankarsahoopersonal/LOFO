package com.subha.lofo.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InsertLike(
    @SerialName("post_id") val postId: String,
    @SerialName("user_id") val userId: String
)