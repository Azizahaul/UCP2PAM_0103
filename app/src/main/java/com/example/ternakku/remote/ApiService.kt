// Menentukan lokasi package (folder) tempat file ApiService ini disimpan
package com.example.ternakku.remote


// Mengimpor model respons untuk aksi hapus hewan
import com.example.ternakku.data.model.DeleteResponse
// Mengimpor model respons untuk detail/tambah/edit satu hewan
import com.example.ternakku.data.model.HewanDetailResponse
// Mengimpor model respons untuk daftar seluruh hewan
import com.example.ternakku.data.model.HewanListResponse
// Mengimpor model body request untuk mengirim data hewan (tambah/edit)
import com.example.ternakku.data.model.HewanRequest
// Mengimpor model body request untuk mengirim email dan password saat login
import com.example.ternakku.data.model.LoginRequest
// Mengimpor model respons yang diterima saat login berhasil
import com.example.ternakku.data.model.LoginResponse
// Mengimpor model body request untuk mengirim data pendaftaran akun baru
import com.example.ternakku.data.model.RegisterRequest
// Mengimpor model respons yang diterima saat registrasi berhasil
import com.example.ternakku.data.model.RegisterResponse
// Mengimpor class Response dari Retrofit untuk membungkus hasil respons HTTP (status code, body, error)
import retrofit2.Response
// Mengimpor anotasi @Body untuk menandai parameter yang dikirim sebagai body JSON
import retrofit2.http.Body
// Mengimpor anotasi @DELETE untuk mendefinisikan HTTP request method DELETE
import retrofit2.http.DELETE
// Mengimpor anotasi @GET untuk mendefinisikan HTTP request method GET
import retrofit2.http.GET
// Mengimpor anotasi @POST untuk mendefinisikan HTTP request method POST
import retrofit2.http.POST
// Mengimpor anotasi @PUT untuk mendefinisikan HTTP request method PUT
import retrofit2.http.PUT
// Mengimpor anotasi @Path untuk mengganti parameter dinamis (seperti {id}) di dalam URL endpoint
import retrofit2.http.Path

// Mendefinisikan interface ApiService yang berisi daftar seluruh endpoint API backend untuk Retrofit
interface ApiService {

    // Endpoint Autentikasi
    // Mendefinisikan request POST ke endpoint "auth/register" untuk mendaftarkan akun baru
    @POST("auth/register")
    // Fungsi suspend (asinkron) yang mengirim RegisterRequest di body dan mengembalikan Response<RegisterResponse>
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    // Mendefinisikan request POST ke endpoint "auth/login" untuk masuk ke aplikasi
    @POST("auth/login")
    // Fungsi suspend yang mengirim LoginRequest di body dan mengembalikan Response<LoginResponse> berisi token JWT
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    // Endpoint CRUDS Katalog Hewan (otomatis membawa token JWT via Interceptor)
    // Mendefinisikan request GET ke endpoint "hewan" untuk mengambil semua data hewan
    @GET("hewan")
    // Fungsi suspend yang mengembalikan daftar hewan dalam bentuk Response<HewanListResponse>
    suspend fun getAllHewan(): Response<HewanListResponse>

    // Mendefinisikan request GET ke endpoint "hewan/{id}" untuk mengambil detail satu hewan berdasarkan ID
    @GET("hewan/{id}")
    // Fungsi suspend yang menyisipkan nilai id ke URL {id} dan mengembalikan Response<HewanDetailResponse>
    suspend fun getHewanById(
        @Path("id") id: Int
    ): Response<HewanDetailResponse>

    // Mendefinisikan request POST ke endpoint "hewan" untuk menambahkan data hewan baru
    @POST("hewan")
    // Fungsi suspend yang mengirim HewanRequest di body dan mengembalikan Response<HewanDetailResponse>
    suspend fun createHewan(
        @Body request: HewanRequest
    ): Response<HewanDetailResponse>

    // Mendefinisikan request PUT ke endpoint "hewan/{id}" untuk memperbarui data hewan berdasarkan ID
    @PUT("hewan/{id}")
    // Fungsi suspend yang menyisipkan id ke URL dan mengirim data baru (HewanRequest) di body
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanDetailResponse>

    // Mendefinisikan request DELETE ke endpoint "hewan/{id}" untuk menghapus data hewan berdasarkan ID
    @DELETE("hewan/{id}")
    // Fungsi suspend yang menyisipkan id ke URL dan mengembalikan Response<DeleteResponse>
    suspend fun deleteHewan(
        @Path("id") id: Int
    ): Response<DeleteResponse>
}