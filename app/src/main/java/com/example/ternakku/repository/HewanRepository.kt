// Menentukan lokasi package (folder) tempat file HewanRepository ini disimpan
package com.example.ternakku.repository

// Mengimpor model ErrorResponse untuk membaca pesan error dari server
import com.example.ternakku.data.model.ErrorResponse
// Mengimpor model Hewan sebagai representasi data satu hewan ternak
import com.example.ternakku.data.model.Hewan
// Mengimpor model HewanRequest sebagai body JSON untuk tambah dan edit hewan
import com.example.ternakku.data.model.HewanRequest
// Mengimpor ApiService untuk memanggil endpoint CRUD hewan
import com.example.ternakku.remote.ApiService
// Mengimpor Gson untuk memparsing JSON error dari server
import com.google.gson.Gson

// Mendefinisikan class HewanRepository sebagai perantara antara HewanViewModel dan ApiService
class HewanRepository(
    // Instance ApiService untuk komunikasi dengan endpoint hewan di backend
    private val apiService: ApiService
) {

    // Fungsi suspend untuk mengambil seluruh daftar hewan dari server (GET /hewan)
    suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            // Memanggil endpoint getAllHewan melalui ApiService
            val response = apiService.getAllHewan()
            // Jika respons sukses dan body tidak null, kembalikan list hewan (atau list kosong jika null)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data.orEmpty())
            } else {
                // Jika gagal, parsing pesan error berdasarkan status code HTTP dan errorBody
                val errorMsg = parseErrorMessage(
                    response.code(),
                    response.errorBody()?.string(),
                    "Gagal memuat daftar hewan"
                )
                // Mengembalikan hasil gagal dengan pesan error
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            // Menangani error koneksi jaringan ke server
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    // Fungsi suspend untuk mengambil detail satu hewan berdasarkan ID (GET /hewan/{id})
    suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            // Memanggil endpoint getHewanById dengan parameter id
            val response = apiService.getHewanById(id)
            // Mengambil objek Hewan dari properti data di dalam body respons
            val data = response.body()?.data
            // Jika respons sukses dan data hewan ditemukan (tidak null), kembalikan Result.success
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                // Jika gagal atau data tidak ditemukan, parsing pesan error
                val errorMsg = parseErrorMessage(
                    response.code(),
                    response.errorBody()?.string(),
                    "Data hewan tidak ditemukan"
                )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            // Menangani error koneksi jaringan ke server
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    // Fungsi suspend untuk menambahkan data hewan baru ke server (POST /hewan)
    suspend fun createHewan(request: HewanRequest): Result<Hewan> {
        return try {
            // Memanggil endpoint createHewan dengan mengirim data HewanRequest
            val response = apiService.createHewan(request)
            // Mengambil objek hewan yang baru dibuat dari respons server
            val data = response.body()?.data
            // Jika respons sukses dan data tidak null, kembalikan Result.success
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                // Jika gagal (misalnya validasi gagal), parsing pesan error dari server
                val errorMsg = parseErrorMessage(
                    response.code(),
                    response.errorBody()?.string(),
                    "Gagal menambahkan data hewan"
                )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            // Menangani error koneksi jaringan ke server
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    // Fungsi suspend untuk memperbarui data hewan yang sudah ada berdasarkan ID (PUT /hewan/{id})
    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> {
        return try {
            // Memanggil endpoint updateHewan dengan parameter id dan data baru (request)
            val response = apiService.updateHewan(id, request)
            // Mengambil objek hewan yang sudah diperbarui dari respons server
            val data = response.body()?.data
            // Jika respons sukses dan data tidak null, kembalikan Result.success
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                // Jika gagal, parsing pesan error dari server
                val errorMsg = parseErrorMessage(
                    response.code(),
                    response.errorBody()?.string(),
                    "Gagal memperbarui data hewan"
                )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            // Menangani error koneksi jaringan ke server
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    // Fungsi suspend untuk menghapus data hewan berdasarkan ID (DELETE /hewan/{id})
    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            // Memanggil endpoint deleteHewan dengan parameter id
            val response = apiService.deleteHewan(id)
            // Jika respons sukses dan body tidak null, kembalikan pesan konfirmasi penghapusan dari server
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                // Jika gagal, parsing pesan error dari server
                val errorMsg = parseErrorMessage(
                    response.code(),
                    response.errorBody()?.string(),
                    "Gagal menghapus data hewan"
                )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            // Menangani error koneksi jaringan ke server
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    // Fungsi bantu private untuk mengolah kode HTTP dan JSON error menjadi pesan teks yang jelas
    private fun parseErrorMessage(code: Int, errorJson: String?, defaultMessage: String): String {
        // Jika server mengembalikan kode 401 (Unauthorized), beri tahu pengguna bahwa sesi/token sudah kedaluwarsa
        if (code == 401) {
            return "Sesi Anda telah berakhir, silakan login kembali"
        }
        // Jika string JSON error kosong/null, kembalikan pesan default
        if (errorJson.isNullOrBlank()) return defaultMessage
        return try {
            // Mengonversi JSON error menjadi objek ErrorResponse menggunakan Gson
            val errorResponse = Gson().fromJson(errorJson, ErrorResponse::class.java)
            // Mengambil daftar pesan error validasi (jika ada) dan menggabungkannya dengan baris baru
            val validationMsg = errorResponse?.errors
                ?.mapNotNull { it.msg }
                ?.joinToString("\n")

            // Memilih pesan error berdasarkan prioritas: error validasi -> pesan umum server -> pesan default
            when {
                !validationMsg.isNullOrBlank() -> validationMsg
                !errorResponse?.message.isNullOrBlank() -> errorResponse.message!!
                else -> defaultMessage
            }
        } catch (e: Exception) {
            // Jika JSON gagal diparsing, kembalikan pesan default
            defaultMessage
        }
    }
}