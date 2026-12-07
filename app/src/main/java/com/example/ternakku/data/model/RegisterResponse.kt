package com.example.ternakku.data.model

import kotlinx.serialization.Serializable

@Serializable
data class RegisterResponse(
    val message: String,
    val data: UserDto? = null
)