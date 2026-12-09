// Menentukan lokasi package (folder) tempat file halaman Login ini disimpan
package com.example.ternakku.screen

// Mengimpor BorderStroke untuk memberikan garis tepi pada komponen Card
import androidx.compose.foundation.BorderStroke
// Mengimpor Image untuk menampilkan gambar latar belakang dari resource drawable
import androidx.compose.foundation.Image
// Mengimpor modifier clickable agar teks "Daftar sekarang" dapat diklik
import androidx.compose.foundation.clickable
// Mengimpor Arrangement untuk mengatur posisi/perataan elemen di dalam Column
import androidx.compose.foundation.layout.Arrangement
// Mengimpor Box sebagai wadah layout untuk menumpuk gambar background dan form login
import androidx.compose.foundation.layout.Box
// Mengimpor Column untuk menyusun elemen UI secara vertikal (atas ke bawah)
import androidx.compose.foundation.layout.Column
// Mengimpor Row untuk menyusun elemen UI secara horizontal (kiri ke kanan)
import androidx.compose.foundation.layout.Row
// Mengimpor Spacer untuk memberi jarak kosong antar komponen
import androidx.compose.foundation.layout.Spacer
// Mengimpor fillMaxSize agar komponen mengisi seluruh ukuran layar
import androidx.compose.foundation.layout.fillMaxSize
// Mengimpor fillMaxWidth agar komponen mengisi seluruh lebar wadahnya
import androidx.compose.foundation.layout.fillMaxWidth
// Mengimpor height untuk mengatur tinggi komponen
import androidx.compose.foundation.layout.height
// Mengimpor padding untuk mengatur jarak dalam komponen
import androidx.compose.foundation.layout.padding
// Mengimpor size untuk mengatur lebar dan tinggi komponen sekaligus
import androidx.compose.foundation.layout.size
// Mengimpor statusBarsPadding agar konten tidak tertutup oleh status bar HP
import androidx.compose.foundation.layout.statusBarsPadding
// Mengimpor rememberScrollState untuk menyimpan posisi scroll layar
import androidx.compose.foundation.rememberScrollState
// Mengimpor RoundedCornerShape untuk membuat sudut melengkung pada kartu, tombol, dan input
import androidx.compose.foundation.shape.RoundedCornerShape
// Mengimpor KeyboardOptions untuk mengatur jenis keyboard (Email/Password) dan tombol aksi (Next/Done)
import androidx.compose.foundation.text.KeyboardOptions
// Mengimpor verticalScroll agar halaman bisa digulir ke atas/bawah saat keyboard muncul
import androidx.compose.foundation.verticalScroll
// Mengimpor kumpulan ikon bawaan Material Design
import androidx.compose.material.icons.Icons
// Mengimpor ikon amplop (Email)
import androidx.compose.material.icons.filled.Email
// Mengimpor ikon gembok (Lock) untuk kolom password
import androidx.compose.material.icons.filled.Lock
// Mengimpor Button utama Material 3
import androidx.compose.material3.Button
// Mengimpor ButtonDefaults untuk mengatur warna tombol
import androidx.compose.material3.ButtonDefaults
// Mengimpor Card untuk wadah kartu form login
import androidx.compose.material3.Card
// Mengimpor CardDefaults untuk mengatur warna dan elevasi Card
import androidx.compose.material3.CardDefaults
// Mengimpor CircularProgressIndicator untuk animasi loading berputar di dalam tombol Masuk
import androidx.compose.material3.CircularProgressIndicator
// Mengimpor komponen Icon untuk menampilkan ikon vektor
import androidx.compose.material3.Icon
// Mengimpor MaterialTheme untuk mengakses gaya tipografi dan warna tema aplikasi
import androidx.compose.material3.MaterialTheme
// Mengimpor OutlinedTextField untuk kolom input email dan password
import androidx.compose.material3.OutlinedTextField
// Mengimpor OutlinedTextFieldDefaults untuk kustomisasi warna kolom input
import androidx.compose.material3.OutlinedTextFieldDefaults
// Mengimpor Scaffold sebagai kerangka dasar halaman Material 3
import androidx.compose.material3.Scaffold
// Mengimpor Text untuk menampilkan tulisan di layar
import androidx.compose.material3.Text
// Mengimpor TextButton untuk tombol teks "Lihat/Sembunyi" password
import androidx.compose.material3.TextButton
// Mengimpor anotasi @Composable untuk menandai fungsi UI Jetpack Compose
import androidx.compose.runtime.Composable
// Mengimpor LaunchedEffect untuk menjalankan aksi navigasi otomatis saat login berhasil
import androidx.compose.runtime.LaunchedEffect
// Mengimpor collectAsState untuk membaca StateFlow dari ViewModel sebagai State Compose
import androidx.compose.runtime.collectAsState
// Mengimpor getValue untuk membaca nilai state menggunakan kata kunci 'by'
import androidx.compose.runtime.getValue
// Mengimpor mutableStateOf untuk membuat state lokal yang dapat berubah
import androidx.compose.runtime.mutableStateOf
// Mengimpor remember agar state lokal tetap terjaga saat UI digambar ulang (recomposition)
import androidx.compose.runtime.remember
// Mengimpor setValue untuk mengubah nilai state menggunakan kata kunci 'by'
import androidx.compose.runtime.setValue
// Mengimpor Alignment untuk mengatur perataan posisi elemen
import androidx.compose.ui.Alignment
// Mengimpor Modifier untuk mengatur gaya, ukuran, dan perilaku komponen UI
import androidx.compose.ui.Modifier
// Mengimpor Color untuk mendefinisikan warna
import androidx.compose.ui.graphics.Color
// Mengimpor ContentScale untuk mengatur cara gambar memenuhi layar (Crop)
import androidx.compose.ui.layout.ContentScale
// Mengimpor painterResource untuk memuat gambar dari folder res/drawable
import androidx.compose.ui.res.painterResource
// Mengimpor FontWeight untuk mengatur ketebalan huruf (Bold, SemiBold)
import androidx.compose.ui.text.font.FontWeight
// Mengimpor ImeAction untuk mengatur tombol enter di keyboard (Next / Done)
import androidx.compose.ui.text.input.ImeAction
// Mengimpor KeyboardType untuk mengatur tipe keyboard (Email / Password)
import androidx.compose.ui.text.input.KeyboardType
// Mengimpor PasswordVisualTransformation untuk menyamarkan teks password menjadi titik-titik
import androidx.compose.ui.text.input.PasswordVisualTransformation
// Mengimpor VisualTransformation untuk menampilkan teks password secara normal saat tombol "Lihat" aktif
import androidx.compose.ui.text.input.VisualTransformation
// Mengimpor satuan dp untuk ukuran layout
import androidx.compose.ui.unit.dp
// Mengimpor class R untuk mengakses resource drawable proyek
import com.example.ternakku.R
// Mengimpor palet warna kustom dari tema aplikasi TernakKU
import com.example.ternakku.ui.theme.DangerRed
import com.example.ternakku.ui.theme.DangerRedSoft
import com.example.ternakku.ui.theme.TextDark
import com.example.ternakku.ui.theme.TextMuted
import com.example.ternakku.ui.theme.WarmOrange
// Mengimpor AuthViewModel untuk memproses login dan memantau state autentikasi
import com.example.ternakku.viewmodel.AuthViewModel

// Fungsi Composable untuk menampilkan halaman Login
@Composable
fun LoginScreen(
    // ViewModel autentikasi untuk menjalankan fungsi login dan membaca status loading/error/sukses
    authViewModel: AuthViewModel,
    // Callback navigasi yang dipanggil ketika login berhasil (pindah ke halaman Home)
    onLoginSuccess: () -> Unit,
    // Callback navigasi yang dipanggil ketika pengguna mengklik "Daftar sekarang"
    onNavigateToRegister: () -> Unit
) {
    // Memantau perubahan state autentikasi dari AuthViewModel secara real-time
    val authState by authViewModel.uiState.collectAsState()

    // State lokal untuk menampung input email dari pengguna
    var email by remember { mutableStateOf("") }
    // State lokal untuk menampung input password dari pengguna
    var password by remember { mutableStateOf("") }
    // State lokal untuk mengontrol apakah teks password ditampilkan (true) atau disembunyikan (false)
    var passwordVisible by remember { mutableStateOf(false) }

    // Dijalankan otomatis ketika status isLoginSuccess berubah menjadi true: reset state lalu pindah ke Home
    LaunchedEffect(authState.isLoginSuccess) {
        if (authState.isLoginSuccess) {
            authViewModel.resetState()
            onLoginSuccess()
        }
    }

    // Konfigurasi warna semi-transparan untuk semua kolom input OutlinedTextField
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White.copy(alpha = 0.85f),
        unfocusedContainerColor = Color.White.copy(alpha = 0.65f),
        focusedBorderColor = WarmOrange,
        unfocusedBorderColor = Color.White.copy(alpha = 0.9f),
        focusedTextColor = TextDark,
        unfocusedTextColor = TextDark,
        focusedLabelColor = WarmOrange,
        unfocusedLabelColor = TextMuted
    )

    // Kerangka halaman Scaffold dengan latar belakang transparan agar gambar bg_auth terlihat penuh
    Scaffold(containerColor = Color.Transparent) { innerPadding ->
        // Box utama untuk menumpuk gambar background di belakang konten form login
        Box(modifier = Modifier.fillMaxSize()) {
            // Background tetap utuh
            Image(
                painter = painterResource(id = R.drawable.bg_auth),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Column utama yang memposisikan kartu form di bagian bawah layar dan mendukung scroll vertikal
            Column(
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .verticalScroll(rememberScrollState())
            ) {
                // Ruang kosong di bagian atas agar ilustrasi background bg_auth tetap terlihat jelas
                Spacer(modifier = Modifier.height(250.dp))

                // Kartu form putih semi-transparan (glass)
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.78f)
                    ),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.9f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    // Column di dalam kartu untuk menyusun judul, pesan error, kolom input, dan tombol
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 24.dp)
                    ) {
                        // Teks judul sambutan
                        Text(
                            text = "Selamat Datang",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        // Teks subjudul penjelas
                        Text(
                            text = "Masuk untuk mengelola katalog TernakKU",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextDark.copy(alpha = 0.7f)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Menampilkan kartu peringatan berwarna merah jika terjadi error saat login
                        if (authState.errorMessage != null) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = DangerRedSoft.copy(alpha = 0.9f)
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = authState.errorMessage ?: "",
                                    color = DangerRed,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        // Kolom input Email (otomatis menghapus pesan error saat pengguna mulai mengetik)
                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                if (authState.errorMessage != null) authViewModel.clearError()
                            },
                            label = { Text("Email") },
                            placeholder = { Text("contoh@email.com", color = TextMuted) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = "Email",
                                    tint = TextMuted
                                )
                            },
                            singleLine = true,
                            colors = fieldColors,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Kolom input Password dengan tombol "Lihat/Sembunyi" di sisi kanan
                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                if (authState.errorMessage != null) authViewModel.clearError()
                            },
                            label = { Text("Password") },
                            placeholder = { Text("Masukkan password", color = TextMuted) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Password",
                                    tint = TextMuted
                                )
                            },
                            trailingIcon = {
                                TextButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Text(
                                        text = if (passwordVisible) "Sembunyi" else "Lihat",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = WarmOrange,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            },
                            singleLine = true,
                            colors = fieldColors,
                            // Mengatur tampilan karakter password: terlihat biasa atau disamarkan jadi titik-titik
                            visualTransformation = if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        // Tombol Masuk untuk mengirim email dan password ke fungsi login di AuthViewModel
                        Button(
                            onClick = { authViewModel.login(email, password) },
                            // Menonaktifkan tombol saat sedang proses login agar tidak terjadi klik ganda
                            enabled = !authState.isLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = WarmOrange),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            // Menampilkan indikator loading saat proses login berjalan, atau teks "Masuk" jika tidak
                            if (authState.isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                Text(
                                    text = "Masuk",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Baris tautan teks di bagian bawah untuk berpindah ke halaman Registrasi
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = "Belum punya akun? ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextDark.copy(alpha = 0.75f)
                            )
                            Text(
                                text = "Daftar sekarang",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmOrange,
                                fontWeight = FontWeight.Bold,
                                // Menghapus pesan error sebelumnya lalu berpindah ke halaman Register saat diklik
                                modifier = Modifier.clickable {
                                    authViewModel.clearError()
                                    onNavigateToRegister()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}