// Menentukan lokasi package (folder) tempat file navigasi aplikasi ini disimpan
package com.example.ternakku.navigation

// Mengimpor komponen Box untuk wadah layout yang bisa menumpuk/memposisikan elemen di tengah
import androidx.compose.foundation.layout.Box
// Mengimpor modifier fillMaxSize agar komponen mengisi seluruh ukuran layar
import androidx.compose.foundation.layout.fillMaxSize
// Mengimpor indikator loading berbentuk lingkaran berputar dari Material 3
import androidx.compose.material3.CircularProgressIndicator
// Mengimpor anotasi @Composable untuk menandai fungsi tampilan UI Jetpack Compose
import androidx.compose.runtime.Composable
// Mengimpor collectAsState untuk mengubah StateFlow dari ViewModel menjadi State Compose
import androidx.compose.runtime.collectAsState
// Mengimpor delegate getValue agar bisa menggunakan kata kunci 'by' saat membaca state
import androidx.compose.runtime.getValue
// Mengimpor Alignment untuk mengatur perataan posisi elemen (misalnya di tengah layar)
import androidx.compose.ui.Alignment
// Mengimpor Modifier untuk mengatur tampilan, ukuran, dan perilaku komponen UI
import androidx.compose.ui.Modifier
// Mengimpor NavType untuk menentukan tipe data argumen yang dikirim antar halaman (misalnya Int)
import androidx.navigation.NavType
// Mengimpor NavHost sebagai wadah utama yang menampilkan halaman sesuai rute aktif
import androidx.navigation.compose.NavHost
// Mengimpor fungsi composable untuk mendaftarkan setiap halaman ke dalam NavHost
import androidx.navigation.compose.composable
// Mengimpor rememberNavController untuk membuat dan mengingat pengontrol navigasi
import androidx.navigation.compose.rememberNavController
// Mengimpor navArgument untuk mendefinisikan parameter/argumen yang diterima oleh suatu rute
import androidx.navigation.navArgument
// Mengimpor halaman DetailHewanScreen
import com.example.ternakku.screen.DetailHewanScreen
// Mengimpor halaman FormHewanScreen (dipakai untuk tambah dan edit hewan)
import com.example.ternakku.screen.FormHewanScreen
// Mengimpor halaman HomeScreen
import com.example.ternakku.screen.HomeScreen
// Mengimpor halaman LoginScreen
import com.example.ternakku.screen.LoginScreen
// Mengimpor halaman RegisterScreen
import com.example.ternakku.screen.RegisterScreen
// Mengimpor AuthViewModel untuk mengelola state autentikasi dan sesi login
import com.example.ternakku.viewmodel.AuthViewModel
// Mengimpor HewanViewModel untuk mengelola data dan aksi CRUD hewan
import com.example.ternakku.viewmodel.HewanViewModel
// Mengimpor SessionState untuk memantau status sesi (Loading, Authenticated, Unauthenticated)
import com.example.ternakku.viewmodel.SessionState

// Sealed class untuk mendefinisikan daftar alamat/rute setiap halaman secara terpusat dan aman
sealed class ScreenRoute(val route: String) {
    // Rute untuk halaman Login
    data object Login : ScreenRoute("login")
    // Rute untuk halaman Register
    data object Register : ScreenRoute("register")
    // Rute untuk halaman Utama (Home)
    data object Home : ScreenRoute("home")
    // Rute untuk halaman Tambah Hewan
    data object Tambah : ScreenRoute("tambah")
    // Rute untuk halaman Detail Hewan yang membawa parameter dinamis {hewanId}
    data object Detail : ScreenRoute("detail/{hewanId}") {
        // Fungsi bantu untuk membentuk string rute detail dengan ID hewan asli (contoh: "detail/5")
        fun createRoute(hewanId: Int) = "detail/$hewanId"
    }
    // Rute untuk halaman Edit Hewan yang membawa parameter dinamis {hewanId}
    data object Edit : ScreenRoute("edit/{hewanId}") {
        // Fungsi bantu untuk membentuk string rute edit dengan ID hewan asli (contoh: "edit/5")
        fun createRoute(hewanId: Int) = "edit/$hewanId"
    }
}

// Fungsi Composable utama yang mengatur seluruh alur perpindahan halaman di dalam aplikasi
@Composable
fun AppNavigation(
    // Menerima AuthViewModel untuk mengecek status login dan diteruskan ke halaman yang membutuhkan
    authViewModel: AuthViewModel,
    // Menerima HewanViewModel untuk diteruskan ke halaman-halaman yang mengelola data hewan
    hewanViewModel: HewanViewModel
) {
    // Memantau perubahan status sesi pengguna secara real-time dari AuthViewModel
    val sessionState by authViewModel.sessionState.collectAsState()

    // Menentukan tampilan berdasarkan status sesi saat ini
    when (sessionState) {
        // Jika status sesi masih Loading (sedang mengecek token di DataStore)
        is SessionState.Loading -> {
            // Menampilkan wadah penuh layar dengan posisi isi tepat di tengah
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                // Menampilkan animasi loading berputar
                CircularProgressIndicator()
            }
        }

        // Jika pengecekan sesi selesai (baik sudah login maupun belum login)
        is SessionState.Unauthenticated,
        is SessionState.Authenticated -> {
            // Membuat dan mengingat instance NavController untuk mengendalikan perpindahan halaman
            val navController = rememberNavController()
            // Menentukan halaman awal: langsung ke Home jika sudah login, atau ke Login jika belum
            val startDestination = if (sessionState is SessionState.Authenticated) {
                ScreenRoute.Home.route
            } else {
                ScreenRoute.Login.route
            }

            // Wadah utama navigasi yang menghubungkan navController dengan daftar halaman
            NavHost(
                navController = navController,
                startDestination = startDestination
            ) {
                // Mendaftarkan rute halaman Login
                composable(ScreenRoute.Login.route) {
                    LoginScreen(
                        authViewModel = authViewModel,
                        // Aksi ketika login berhasil: pindah ke halaman Home
                        onLoginSuccess = {
                            navController.navigate(ScreenRoute.Home.route) {
                                // Menghapus halaman Login dari tumpukan riwayat agar tombol Back tidak kembali ke Login
                                popUpTo(ScreenRoute.Login.route) { inclusive = true }
                            }
                        },
                        // Aksi ketika tombol daftar ditekan: pindah ke halaman Register
                        onNavigateToRegister = {
                            navController.navigate(ScreenRoute.Register.route)
                        }
                    )
                }

                // Mendaftarkan rute halaman Register
                composable(ScreenRoute.Register.route) {
                    RegisterScreen(
                        authViewModel = authViewModel,
                        // Aksi ketika registrasi berhasil: kembali ke halaman sebelumnya (Login)
                        onRegisterSuccess = {
                            navController.popBackStack()
                        },
                        // Aksi ketika tombol kembali ditekan: kembali ke halaman sebelumnya
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }

                // Mendaftarkan rute halaman Home
                composable(ScreenRoute.Home.route) {
                    HomeScreen(
                        authViewModel = authViewModel,
                        hewanViewModel = hewanViewModel,
                        // Aksi ketika salah satu kartu hewan diklik: pindah ke halaman Detail dengan membawa hewanId
                        onHewanClick = { hewanId ->
                            navController.navigate(ScreenRoute.Detail.createRoute(hewanId))
                        },
                        // Aksi ketika tombol tambah (+) diklik: pindah ke halaman Tambah Hewan
                        onAddClick = {
                            navController.navigate(ScreenRoute.Tambah.route)
                        },
                        // Aksi ketika pengguna logout: pindah ke halaman Login
                        onLogout = {
                            navController.navigate(ScreenRoute.Login.route) {
                                // Menghapus seluruh riwayat halaman (backstack) agar pengguna tidak bisa kembali ke Home
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                // Mendaftarkan rute halaman Tambah Hewan
                composable(ScreenRoute.Tambah.route) {
                    // Memanggil FormHewanScreen dengan hewanId = null sebagai penanda mode Tambah data baru
                    FormHewanScreen(
                        hewanId = null,
                        hewanViewModel = hewanViewModel,
                        // Aksi ketika selesai atau tombol kembali ditekan: kembali ke halaman sebelumnya
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }

                // Mendaftarkan rute halaman Detail Hewan dengan argumen "hewanId" bertipe Integer
                composable(
                    route = ScreenRoute.Detail.route,
                    arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
                ) { backStackEntry ->
                    // Mengambil nilai hewanId dari argumen rute; jika null, hentikan rendering halaman ini
                    val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
                    // Memanggil DetailHewanScreen dengan hewanId yang diterima
                    DetailHewanScreen(
                        hewanId = hewanId,
                        hewanViewModel = hewanViewModel,
                        // Aksi kembali ke halaman sebelumnya (Home)
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        // Aksi ketika tombol Edit diklik: pindah ke halaman Edit dengan membawa ID hewan
                        onEditClick = { id ->
                            navController.navigate(ScreenRoute.Edit.createRoute(id))
                        }
                    )
                }

                // Mendaftarkan rute halaman Edit Hewan dengan argumen "hewanId" bertipe Integer
                composable(
                    route = ScreenRoute.Edit.route,
                    arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
                ) { backStackEntry ->
                    // Mengambil nilai hewanId dari argumen rute; jika null, hentikan rendering halaman ini
                    val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
                    // Memanggil FormHewanScreen dengan hewanId terisi sebagai penanda mode Edit data
                    FormHewanScreen(
                        hewanId = hewanId,
                        hewanViewModel = hewanViewModel,
                        // Aksi ketika selesai edit atau tombol kembali ditekan: kembali ke halaman sebelumnya
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}