// Menentukan lokasi package (folder) tempat file model autentikasi ini disimpan
package com.example.ternakku.data.model

// Mengimpor anotasi SerializedName dari library Gson untuk memetakan nama field JSON dari/ke server ke variabel Kotlin
import com.google.gson.annotations.SerializedName

// Model data (body JSON) yang dikirim ke server saat pengguna melakukan Login
data class LoginRequest(
    // Menyimpan alamat email pengguna dan memetakannya ke key JSON "email"
    @SerializedName("email") val email: String,
    // Menyimpan kata sandi pengguna dan memetakannya ke key JSON "password"
    @SerializedName("password") val password: String
)

// Model data (body JSON) yang dikirim ke server saat pengguna mendaftar akun baru (Register)
data class RegisterRequest(
    // Menyimpan nama pengguna dan memetakannya ke key JSON "username"
    @SerializedName("username") val username: String,
    // Menyimpan alamat email pengguna dan memetakannya ke key JSON "email"
    @SerializedName("email") val email: String,
    // Menyimpan kata sandi pengguna dan memetakannya ke key JSON "password"
    @SerializedName("password") val password: String
)

// Model data untuk menampung informasi profil pengguna yang diterima dari respons server
data class UserData(
    // Menyimpan ID unik pengguna dari key JSON "id"
    @SerializedName("id") val id: String,
    // Menyimpan username pengguna dari key JSON "username"
    @SerializedName("username") val username: String,
    // Menyimpan email pengguna dari key JSON "email" (bersifat opsional/nullable, default-nya null jika tidak dikirim server)
    @SerializedName("email") val email: String? = null
)

// Model data untuk menampung respons dari server ketika proses Login berhasil
data class LoginResponse(
    // Menyimpan pesan status dari server (misalnya: "Login Berhasil")
    @SerializedName("message") val message: String,
    // Menyimpan token JWT yang digunakan untuk autentikasi ke endpoint lain
    @SerializedName("token") val token: String,
    // Menyimpan objek data pengguna yang sedang login menggunakan model UserData
    @SerializedName("user") val user: UserData
)

// Model data untuk menampung respons dari server ketika proses Register berhasil
data class RegisterResponse(
    // Menyimpan pesan status dari server (misalnya: "Registrasi Berhasil")
    @SerializedName("message") val message: String,
    // Menyimpan objek data pengguna yang baru terdaftar (opsional/nullable, default-nya null)
    @SerializedName("data") val data: UserData? = null
)

// Model data untuk menampung satu item detail kesalahan validasi input (dari express-validator di backend)
data class ValidationErrorItem(
    // Menyimpan pesan error validasi (misalnya: "Password minimal 8 karakter"), boleh null
    @SerializedName("msg") val msg: String? = null,
    // Menyimpan nama field yang mengalami error (misalnya: "email" atau "password"), boleh null
    @SerializedName("path") val path: String? = null
)

// Model data untuk menampung respons error dari server saat request gagal (misalnya 400 Bad Request atau 401 Unauthorized)
data class ErrorResponse(
    // Menyimpan status keberhasilan request (biasanya false jika error), boleh null
    @SerializedName("success") val success: Boolean? = null,
    // Menyimpan pesan error umum dari server, boleh null
    @SerializedName("message") val message: String? = null,
    // Menyimpan daftar (List) detail error validasi jika ada lebih dari satu kesalahan input, boleh null
    @SerializedName("errors") val errors: List<ValidationErrorItem>? = null
)