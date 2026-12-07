package com.example.ternakku.repository

import com.example.ternakku.data.model.ErrorResponse
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import com.example.ternakku.local.SessionManager
import com.example.ternakku.remote.ApiService
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {

    val tokenFlow: Flow<String?> = sessionManager.tokenFlow
    val usernameFlow: Flow<String?> = sessionManager.usernameFlow

    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email.trim(), password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                sessionManager.saveSession(
                    token = body.token,
                    userId = body.user.id,
                    username = body.user.username
                )
                Result.success(body)
            } else {
                val errorMsg = parseErrorMessage(
                    response.errorBody()?.string(),
                    "Login gagal, periksa email dan password Anda"
                )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = parseErrorMessage(
                    response.errorBody()?.string(),
                    "Registrasi gagal, silakan periksa kembali data Anda"
                )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    suspend fun logout() {
        sessionManager.clearSession()
    }

    private fun parseErrorMessage(errorJson: String?, defaultMessage: String): String {
        if (errorJson.isNullOrBlank()) return defaultMessage
        return try {
            val errorResponse = Gson().fromJson(errorJson, ErrorResponse::class.java)
            val validationMsg = errorResponse?.errors
                ?.mapNotNull { it.msg }
                ?.joinToString("\n")

            when {
                !validationMsg.isNullOrBlank() -> validationMsg
                !errorResponse?.message.isNullOrBlank() -> errorResponse.message!!
                else -> defaultMessage
            }
        } catch (e: Exception) {
            defaultMessage
        }
    }
}