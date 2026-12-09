// Menentukan lokasi package (folder) tempat file AuthInterceptor ini disimpan
package com.example.ternakku.remote

// Mengimpor SessionManager untuk mengambil token JWT yang tersimpan di penyimpanan lokal (DataStore)
import com.example.ternakku.local.SessionManager
// Mengimpor runBlocking untuk menjalankan fungsi suspend (getToken) secara sinkron di dalam interceptor
import kotlinx.coroutines.runBlocking
// Mengimpor interface Interceptor dari OkHttp untuk mencegat dan memodifikasi setiap request HTTP
import okhttp3.Interceptor
// Mengimpor class Response dari OkHttp sebagai tipe kembalian hasil eksekusi request
import okhttp3.Response

// Mendefinisikan class AuthInterceptor yang mengimplementasikan OkHttp Interceptor dan menerima SessionManager
class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {

    // Fungsi utama yang otomatis dijalankan setiap kali aplikasi mengirim request HTTP ke server
    override fun intercept(chain: Interceptor.Chain): Response {
        // Mengambil objek request asli sebelum dimodifikasi
        val originalRequest = chain.request()
        // Mengambil path URL dari request (contoh: "/api/v1/hewan")
        val path = originalRequest.url.encodedPath

        // Endpoint login dan register tidak perlu membawa token JWT
        // Mengecek apakah URL mengarah ke login atau register; jika ya, langsung teruskan request tanpa header token
        if (path.contains("/auth/login") || path.contains("/auth/register")) {
            return chain.proceed(originalRequest)
        }

        // Mengambil token JWT dari SessionManager menggunakan runBlocking karena intercept() bukan fungsi suspend
        val token = runBlocking { sessionManager.getToken() }
        // Membuat builder dari request asli agar kita bisa menambahkan header baru
        val requestBuilder = originalRequest.newBuilder()

        // Jika token tidak null dan tidak kosong, tambahkan header "Authorization: Bearer <token>"
        if (!token.isNullOrBlank()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        // Membangun request yang sudah dimodifikasi dan meneruskannya ke server
        return chain.proceed(requestBuilder.build())
    }
}