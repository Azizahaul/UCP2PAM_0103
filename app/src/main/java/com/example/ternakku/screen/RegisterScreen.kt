// Menentukan lokasi package (folder) tempat file halaman Registrasi ini disimpan
package com.example.ternakku.screen

// Mengimpor Toast untuk menampilkan pesan keberhasilan pendaftaran
import android.widget.Toast
// Mengimpor komponen layout, gambar, scroll, keyboard, dan bentuk dari Jetpack Compose
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
// Mengimpor ikon panah kembali, email, gembok (password), dan orang (username)
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
// Mengimpor komponen UI Material 3
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
// Mengimpor fungsi runtime Compose untuk state dan efek samping
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
// Mengimpor utilitas UI, warna, konteks, resource, tipografi, dan transformasi password
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
// Mengimpor resource drawable, warna tema, dan AuthViewModel
import com.example.ternakku.R
import com.example.ternakku.ui.theme.DangerRed
import com.example.ternakku.ui.theme.DangerRedSoft
import com.example.ternakku.ui.theme.TextDark
import com.example.ternakku.ui.theme.TextMuted
import com.example.ternakku.ui.theme.WarmOrange
import com.example.ternakku.viewmodel.AuthViewModel

// Fungsi Composable untuk halaman Pendaftaran Akun Baru (Register)
@Composable
fun RegisterScreen(
    // ViewModel autentikasi untuk memproses registrasi dan memantau state loading/error
    authViewModel: AuthViewModel,
    // Callback navigasi saat registrasi berhasil (kembali ke Login)
    onRegisterSuccess: () -> Unit,
    // Callback navigasi saat tombol kembali atau "Masuk" ditekan
    onNavigateBack: () -> Unit
) {
    // Memantau state autentikasi dari AuthViewModel
    val authState by authViewModel.uiState.collectAsState()
    // Mengambil Context Android untuk menampilkan Toast
    val context = LocalContext.current

    // State lokal untuk menampung input username, email, password, dan visibilitas password
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // Dijalankan otomatis saat registrasi berhasil: tampilkan Toast, reset state, lalu kembali ke Login
    LaunchedEffect(authState.isRegisterSuccess) {
        if (authState.isRegisterSuccess) {
            Toast.makeText(
                context,
                authState.successMessage ?: "Registrasi berhasil! Silakan login.",
                Toast.LENGTH_LONG
            ).show()
            authViewModel.resetState()
            onRegisterSuccess()
        }
    }

    // Konfigurasi warna semi-transparan untuk semua kolom input teks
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

    // Scaffold transparan agar gambar background bg_auth terlihat penuh
    Scaffold(containerColor = Color.Transparent) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Background tetap utuh
            Image(
                painter = painterResource(id = R.drawable.bg_auth),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Tombol kembali bulat semi-transparan di pojok kiri atas
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.9f)),
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(16.dp)
                    .size(42.dp)
                    .align(Alignment.TopStart)
            ) {
                IconButton(onClick = {
                    authViewModel.clearError()
                    onNavigateBack()
                }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = TextDark
                    )
                }
            }

            // Column utama yang mendorong kartu form ke bagian bawah layar dan bisa di-scroll
            Column(
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .verticalScroll(rememberScrollState())
            ) {
                // Ruang kosong di atas agar ilustrasi background tetap terlihat
                Spacer(modifier = Modifier.height(190.dp))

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
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 24.dp)
                    ) {
                        // Judul dan subjudul form registrasi
                        Text(
                            text = "Daftar Akun Baru",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Buat akun untuk mulai mengelola data TernakKU",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextDark.copy(alpha = 0.7f)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Menampilkan kartu pesan error jika proses registrasi gagal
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

                        // Kolom input Username (otomatis menghapus pesan error saat pengguna mulai mengetik)
                        OutlinedTextField(
                            value = username,
                            onValueChange = {
                                username = it
                                if (authState.errorMessage != null) authViewModel.clearError()
                            },
                            label = { Text("Username") },
                            placeholder = { Text("Minimal 3 karakter, tanpa spasi", color = TextMuted) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Username",
                                    tint = TextMuted
                                )
                            },
                            singleLine = true,
                            colors = fieldColors,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Kolom input Email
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

                        // Kolom input Password dengan tombol "Lihat/Sembunyi"
                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                if (authState.errorMessage != null) authViewModel.clearError()
                            },
                            label = { Text("Password") },
                            placeholder = { Text("Minimal 8 karakter", color = TextMuted) },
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
                            // Menyembunyikan karakter password menjadi titik-titik jika passwordVisible == false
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

                        // Tombol Daftar untuk mengirim data registrasi ke AuthViewModel
                        Button(
                            onClick = { authViewModel.register(username, email, password) },
                            enabled = !authState.isLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = WarmOrange),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            if (authState.isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                Text(
                                    text = "Daftar",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Tautan teks di bagian bawah untuk kembali ke halaman Login
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = "Sudah punya akun? ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextDark.copy(alpha = 0.75f)
                            )
                            Text(
                                text = "Masuk",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmOrange,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    authViewModel.clearError()
                                    onNavigateBack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}