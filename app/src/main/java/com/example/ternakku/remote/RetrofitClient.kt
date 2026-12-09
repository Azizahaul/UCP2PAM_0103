// Menentukan lokasi package (folder) tempat file RetrofitClient ini disimpan
package com.example.ternakku.remote

// Mengimpor SessionManager untuk diteruskan ke AuthInterceptor
import com.example.ternakku.local.SessionManager
// Mengimpor OkHttpClient sebagai mesin pengirim request HTTP di balik Retrofit
import okhttp3.OkHttpClient
// Mengimpor HttpLoggingInterceptor untuk menampilkan log detail request & response API di Logcat
import okhttp3.logging.HttpLoggingInterceptor
// Mengimpor Retrofit untuk membangun koneksi dan menerjemahkan interface ApiService
import retrofit2.Retrofit
// Mengimpor GsonConverterFactory untuk mengonversi data JSON dari server menjadi objek Kotlin secara otomatis
import retrofit2.converter.gson.GsonConverterFactory
// Mengimpor TimeUnit untuk menentukan satuan waktu timeout (detik/SECONDS)
import java.util.concurrent.TimeUnit

// Mendefinisikan singleton object RetrofitClient sebagai pusat konfigurasi koneksi jaringan ke backend
object RetrofitClient {
    // 10.0.2.2 adalah alamat khusus Android Emulator untuk mengakses localhost laptop
    // Jika nanti dijalankan di HP fisik, ganti 10.0.2.2 dengan IP Wi-Fi laptop kamu
    // Menyimpan alamat URL dasar (base URL) server backend API
    private const val BASE_URL = "http://192.168.100.12:3000/api/v1/"

    // Fungsi untuk membuat dan mengembalikan instance ApiService yang siap digunakan
    fun createApiService(sessionManager: SessionManager): ApiService {
        // Membuat interceptor logging dengan level BODY agar seluruh isi request dan response tercetak di Logcat
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Membangun konfigurasi OkHttpClient beserta interceptor dan batas waktu tunggu (timeout)
        val okHttpClient = OkHttpClient.Builder()
            // Menambahkan AuthInterceptor agar setiap request otomatis menyisipkan token JWT
            .addInterceptor(AuthInterceptor(sessionManager))
            // Menambahkan loggingInterceptor untuk keperluan debugging jaringan
            .addInterceptor(loggingInterceptor)
            // Mengatur batas waktu maksimal saat mencoba terhubung ke server (30 detik)
            .connectTimeout(30, TimeUnit.SECONDS)
            // Mengatur batas waktu maksimal saat membaca data respons dari server (30 detik)
            .readTimeout(30, TimeUnit.SECONDS)
            // Mengatur batas waktu maksimal saat mengirim data request ke server (30 detik)
            .writeTimeout(30, TimeUnit.SECONDS)
            // Menyelesaikan pembuatan objek OkHttpClient
            .build()

        // Membangun instance Retrofit dengan base URL, OkHttpClient, dan konverter Gson, lalu membuat ApiService
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}