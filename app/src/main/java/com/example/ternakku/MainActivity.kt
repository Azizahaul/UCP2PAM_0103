// Menentukan lokasi package (folder) utama tempat file MainActivity ini disimpan
package com.example.ternakku

// Mengimpor Bundle untuk menyimpan dan memulihkan state aktivitas saat dibuat/dibuat ulang
import android.os.Bundle
// Mengimpor ComponentActivity sebagai kelas dasar Activity modern yang mendukung Jetpack Compose
import androidx.activity.ComponentActivity
// Mengimpor setContent untuk menampilkan tampilan UI Jetpack Compose di dalam Activity
import androidx.activity.compose.setContent
// Mengimpor enableEdgeToEdge agar tampilan aplikasi membentang penuh hingga belakang status bar & navigation bar
import androidx.activity.enableEdgeToEdge
// Mengimpor fungsi viewModel() dari Compose untuk membuat/mengambil instance ViewModel yang terikat lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
// Mengimpor SessionManager untuk mengelola penyimpanan token JWT dan sesi pengguna secara lokal
import com.example.ternakku.local.SessionManager
// Mengimpor AppNavigation sebagai pengatur seluruh alur navigasi antar halaman aplikasi
import com.example.ternakku.navigation.AppNavigation
// Mengimpor RetrofitClient untuk membuat instance ApiService yang terhubung ke server backend
import com.example.ternakku.remote.RetrofitClient
// Mengimpor AuthRepository sebagai perantara autentikasi antara ViewModel, API, dan SessionManager
import com.example.ternakku.repository.AuthRepository
// Mengimpor HewanRepository sebagai perantara operasi CRUD hewan antara ViewModel dan API
import com.example.ternakku.repository.HewanRepository
// Mengimpor tema kustom TernakKUTheme (warna, tipografi, dan gaya Material 3 aplikasi)
import com.example.ternakku.ui.theme.TernakKUTheme
// Mengimpor AuthViewModel untuk mengelola state login, register, dan sesi pengguna
import com.example.ternakku.viewmodel.AuthViewModel
// Mengimpor AuthViewModelFactory untuk membuat instance AuthViewModel dengan parameter AuthRepository
import com.example.ternakku.viewmodel.AuthViewModelFactory
// Mengimpor HewanViewModel untuk mengelola state daftar, detail, tambah, edit, dan hapus hewan
import com.example.ternakku.viewmodel.HewanViewModel
// Mengimpor HewanViewModelFactory untuk membuat instance HewanViewModel dengan parameter HewanRepository
import com.example.ternakku.viewmodel.HewanViewModelFactory

// Mendefinisikan MainActivity sebagai titik masuk (entry point) utama saat aplikasi TernakKU dibuka
class MainActivity : ComponentActivity() {
    // Fungsi lifecycle yang pertama kali dipanggil sistem Android saat Activity dibuat
    override fun onCreate(savedInstanceState: Bundle?) {
        // Memanggil implementasi onCreate bawaan dari kelas induk ComponentActivity
        super.onCreate(savedInstanceState)
        // Mengaktifkan tampilan layar penuh (edge-to-edge) hingga area bar sistem
        enableEdgeToEdge()

        // Menginisialisasi SessionManager menggunakan applicationContext agar aman dari kebocoran memori
        val sessionManager = SessionManager(applicationContext)
        // Membuat instance ApiService melalui RetrofitClient yang sudah dilengkapi AuthInterceptor
        val apiService = RetrofitClient.createApiService(sessionManager)
        // Membuat instance AuthRepository dengan menyuntikkan apiService dan sessionManager
        val authRepository = AuthRepository(apiService, sessionManager)
        // Membuat instance HewanRepository dengan menyuntikkan apiService
        val hewanRepository = HewanRepository(apiService)

        // Menetapkan konten UI berbasis Jetpack Compose untuk Activity ini
        setContent {
            // Membungkus seluruh tampilan aplikasi dengan tema TernakKUTheme
            TernakKUTheme {
                // Membuat/mengambil instance AuthViewModel menggunakan AuthViewModelFactory
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModelFactory(authRepository)
                )
                // Membuat/mengambil instance HewanViewModel menggunakan HewanViewModelFactory
                val hewanViewModel: HewanViewModel = viewModel(
                    factory = HewanViewModelFactory(hewanRepository)
                )

                // Menjalankan sistem navigasi utama aplikasi dengan meneruskan kedua ViewModel
                AppNavigation(
                    authViewModel = authViewModel,
                    hewanViewModel = hewanViewModel
                )
            }
        }
    }
}