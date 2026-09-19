package com.subha.lofo.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Post(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    @SerialName("created_at") val createdAt: String = "",
    // The foreign key relation. Must match exactly how you query it below.
    val author: Profile? = null
)