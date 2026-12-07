package com.example.ternakku.data.model


import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class RegisterRequest(
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class UserData(
    @SerializedName("id") val id: String,
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String? = null
)

data class LoginResponse(
    @SerializedName("message") val message: String,
    @SerializedName("token") val token: String,
    @SerializedName("user") val user: UserData
)

data class RegisterResponse(
    @SerializedName("message") val message: String,
    @SerializedName("com/example/ternakku/local/data") val data: UserData? = null
)

data class ValidationErrorItem(
    @SerializedName("msg") val msg: String? = null,
    @SerializedName("path") val path: String? = null
)

data class ErrorResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("errors") val errors: List<ValidationErrorItem>? = null
)