// Menentukan lokasi package (folder) tempat file AuthRepository ini disimpan
package com.example.ternakku.repository

// Mengimpor model ErrorResponse untuk membaca pesan error dari server
import com.example.ternakku.data.model.ErrorResponse
// Mengimpor model LoginRequest sebagai body JSON saat login
import com.example.ternakku.data.model.LoginRequest
// Mengimpor model LoginResponse sebagai tipe data hasil respons login
import com.example.ternakku.data.model.LoginResponse
// Mengimpor model RegisterRequest sebagai body JSON saat registrasi
import com.example.ternakku.data.model.RegisterRequest
// Mengimpor model RegisterResponse sebagai tipe data hasil respons registrasi
import com.example.ternakku.data.model.RegisterResponse
// Mengimpor SessionManager untuk menyimpan, membaca, dan menghapus sesi login lokal
import com.example.ternakku.local.SessionManager
// Mengimpor ApiService untuk memanggil endpoint API login dan register
import com.example.ternakku.remote.ApiService
// Mengimpor Gson untuk mengubah string JSON error dari server menjadi objek ErrorResponse
import com.google.gson.Gson
// Mengimpor Flow untuk mengalirkan data token dan username secara reaktif
import kotlinx.coroutines.flow.Flow

// Mendefinisikan class AuthRepository sebagai perantara antara ViewModel dengan API dan penyimpanan sesi lokal
class AuthRepository(
    // Instance ApiService untuk komunikasi jaringan
    private val apiService: ApiService,
    // Instance SessionManager untuk manajemen sesi lokal
    private val sessionManager: SessionManager
) {

    // Mengekspos aliran data token JWT dari SessionManager agar bisa dipantau oleh ViewModel
    val tokenFlow: Flow<String?> = sessionManager.tokenFlow
    // Mengekspos aliran data username dari SessionManager agar bisa dipantau oleh ViewModel
    val usernameFlow: Flow<String?> = sessionManager.usernameFlow

    // Fungsi suspend untuk memproses login ke server dan mengembalikan hasil sukses/gagal (Result)
    suspend fun login(email: String, password: String): Result<LoginResponse> {
        // Blok try-catch untuk menangkap error jaringan (misalnya server mati atau tidak ada internet)
        return try {
            // Memanggil endpoint login dengan email yang sudah dibersihkan dari spasi berlebih (.trim())
            val response = apiService.login(LoginRequest(email.trim(), password))
            // Mengecek apakah respons HTTP sukses (kode 2xx) dan body respons tidak null
            if (response.isSuccessful && response.body() != null) {
                // Mengambil isi body respons yang sudah dipastikan tidak null
                val body = response.body()!!
                // Menyimpan token JWT, ID user, dan username ke penyimpanan lokal (DataStore)
                sessionManager.saveSession(
                    token = body.token,
                    userId = body.user.id,
                    username = body.user.username
                )
                // Mengembalikan hasil sukses berisi data LoginResponse
                Result.success(body)
            } else {
                // Jika gagal (misalnya 400/401), ambil pesan error dari body error server atau pakai pesan default
                val errorMsg = parseErrorMessage(
                    response.errorBody()?.string(),
                    "Login gagal, periksa email dan password Anda"
                )
                // Mengembalikan hasil gagal berisi Exception dengan pesan error yang sudah diparsing
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            // Menangani kegagalan koneksi ke server dan mengembalikan pesan error yang ramah pengguna
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    // Fungsi suspend untuk mendaftarkan akun baru ke server dan mengembalikan Result<RegisterResponse>
    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse> {
        // Blok try-catch untuk menangani potensi error jaringan
        return try {
            // Memanggil endpoint register dengan username dan email yang sudah dibersihkan spasinya
            val response = apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            // Jika respons sukses dan body tidak null, kembalikan Result.success
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                // Jika gagal (misalnya validasi salah atau email sudah terdaftar), parsing pesan error dari server
                val errorMsg = parseErrorMessage(
                    response.errorBody()?.string(),
                    "Registrasi gagal, silakan periksa kembali data Anda"
                )
                // Mengembalikan hasil gagal dengan pesan error tersebut
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            // Menangani kegagalan koneksi ke server
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"))
        }
    }

    // Fungsi suspend untuk keluar dari akun dengan cara menghapus seluruh data sesi di DataStore
    suspend fun logout() {
        sessionManager.clearSession()
    }

    // Fungsi bantu private untuk mengekstrak pesan error yang rapi dari JSON error respons server
    private fun parseErrorMessage(errorJson: String?, defaultMessage: String): String {
        // Jika string JSON error kosong/null, langsung kembalikan pesan default
        if (errorJson.isNullOrBlank()) return defaultMessage
        return try {
            // Mengonversi string JSON error menjadi objek ErrorResponse menggunakan Gson
            val errorResponse = Gson().fromJson(errorJson, ErrorResponse::class.java)
            // Mengambil semua pesan error validasi (jika ada array errors) lalu menggabungkannya dengan baris baru (\n)
            val validationMsg = errorResponse?.errors
                ?.mapNotNull { it.msg }
                ?.joinToString("\n")

            // Menentukan pesan error mana yang diprioritaskan untuk ditampilkan
            when {
                // Prioritas 1: pesan error validasi field (misalnya "Password minimal 8 karakter")
                !validationMsg.isNullOrBlank() -> validationMsg
                // Prioritas 2: pesan error umum dari field "message" server
                !errorResponse?.message.isNullOrBlank() -> errorResponse.message!!
                // Prioritas 3: pesan default bawaan jika keduanya kosong
                else -> defaultMessage
            }
        } catch (e: Exception) {
            // Jika format JSON dari server tidak bisa dibaca Gson, kembalikan pesan default
            defaultMessage
        }
    }
}