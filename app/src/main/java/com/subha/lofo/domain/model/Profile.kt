package com.subha.lofo.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val id: String,
    @SerialName("full_name") val fullName: String? = null,
    @SerialName("registration_number") val registrationNumber: String? = null,
    val department: String? = null,
    val dob: String? = null,
    val semester: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null
)