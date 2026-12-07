package com.example.ternakku.repository

import com.example.ternakku.data.model.ErrorResponse
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.remote.ApiService
import com.google.gson.Gson

class HewanRepository(
    private val apiService: ApiService
) {

    suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            val response = apiService.getAllHewan()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data.orEmpty())
            } else {
                val errorMsg = parseErrorMessage(
                    response.code(),
                    response.errorBody()?.string(),
                    "Gagal memuat daftar hewan"
                )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val response = apiService.getHewanById(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                val errorMsg = parseErrorMessage(
                    response.code(),
                    response.errorBody()?.string(),
                    "Data hewan tidak ditemukan"
                )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.createHewan(request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                val errorMsg = parseErrorMessage(
                    response.code(),
                    response.errorBody()?.string(),
                    "Gagal menambahkan data hewan"
                )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.updateHewan(id, request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                val errorMsg = parseErrorMessage(
                    response.code(),
                    response.errorBody()?.string(),
                    "Gagal memperbarui data hewan"
                )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                val errorMsg = parseErrorMessage(
                    response.code(),
                    response.errorBody()?.string(),
                    "Gagal menghapus data hewan"
                )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    private fun parseErrorMessage(code: Int, errorJson: String?, defaultMessage: String): String {
        if (code == 401) {
            return "Sesi Anda telah berakhir, silakan login kembali"
        }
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