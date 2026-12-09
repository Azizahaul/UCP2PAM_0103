// Menentukan lokasi package (folder) tempat file AuthViewModel ini disimpan
package com.example.ternakku.viewmodel

// Mengimpor Patterns bawaan Android untuk memvalidasi format alamat email
import android.util.Patterns
// Mengimpor class dasar ViewModel dari AndroidX Lifecycle
import androidx.lifecycle.ViewModel
// Mengimpor ViewModelProvider untuk membuat Factory pembangkit ViewModel dengan parameter
import androidx.lifecycle.ViewModelProvider
// Mengimpor viewModelScope agar coroutine otomatis berhenti saat ViewModel dihancurkan
import androidx.lifecycle.viewModelScope
// Mengimpor AuthRepository untuk memanggil fungsi login, register, logout, dan aliran sesi
import com.example.ternakku.repository.AuthRepository
// Mengimpor MutableStateFlow untuk menyimpan state yang nilainya bisa diubah di dalam ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
// Mengimpor SharingStarted untuk mengatur kapan StateFlow mulai dan berhenti aktif
import kotlinx.coroutines.flow.SharingStarted
// Mengimpor StateFlow untuk mengekspos state secara read-only ke UI
import kotlinx.coroutines.flow.StateFlow
// Mengimpor asStateFlow untuk mengubah MutableStateFlow menjadi StateFlow yang aman (tidak bisa diubah dari luar)
import kotlinx.coroutines.flow.asStateFlow
// Mengimpor operator map untuk mengubah data yang mengalir di dalam Flow
import kotlinx.coroutines.flow.map
// Mengimpor operator stateIn untuk mengonversi Flow biasa menjadi StateFlow
import kotlinx.coroutines.flow.stateIn
// Mengimpor fungsi update untuk memperbarui nilai MutableStateFlow secara aman (thread-safe)
import kotlinx.coroutines.flow.update
// Mengimpor launch untuk menjalankan blok kode asinkron (coroutine)
import kotlinx.coroutines.launch

// Sealed interface untuk merepresentasikan 3 kemungkinan status sesi login pengguna
sealed interface SessionState {
    // Status saat aplikasi masih mengecek token di DataStore
    data object Loading : SessionState
    // Status saat token tidak ada / pengguna belum login
    data object Unauthenticated : SessionState
    // Status saat token ditemukan / pengguna sudah login dengan membawa nilai token
    data class Authenticated(val token: String) : SessionState
}

// Data class untuk menampung seluruh state tampilan (UI) pada halaman Login dan Register
data class AuthUiState(
    // Menandakan apakah proses login/register sedang berjalan (untuk menampilkan loading)
    val isLoading: Boolean = false,
    // Menyimpan pesan error jika validasi atau request ke server gagal (null jika tidak ada error)
    val errorMessage: String? = null,
    // Menyimpan pesan sukses dari server (null jika belum ada)
    val successMessage: String? = null,
    // Penanda bahwa login berhasil agar UI langsung berpindah ke halaman Home
    val isLoginSuccess: Boolean = false,
    // Penanda bahwa registrasi berhasil agar UI menampilkan Toast dan kembali ke Login
    val isRegisterSuccess: Boolean = false
)

// Mendefinisikan class AuthViewModel sebagai pengelola logika dan state autentikasi
class AuthViewModel(
    // Menerima AuthRepository melalui constructor (Dependency Injection manual)
    private val authRepository: AuthRepository
) : ViewModel() {

    // State internal yang bisa dimodifikasi di dalam AuthViewModel
    private val _uiState = MutableStateFlow(AuthUiState())
    // State publik (read-only) yang diamati oleh LoginScreen dan RegisterScreen
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Mengubah aliran tokenFlow dari repository menjadi SessionState (Unauthenticated / Authenticated)
    val sessionState: StateFlow<SessionState> = authRepository.tokenFlow
        .map { token ->
            // Jika token null atau kosong, berarti belum login; jika ada, berarti sudah terautentikasi
            if (token.isNullOrBlank()) {
                SessionState.Unauthenticated
            } else {
                SessionState.Authenticated(token)
            }
        }
        // Mengonversi Flow menjadi StateFlow yang tetap aktif hingga 5 detik setelah UI tidak mengamati
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            // Nilai awal sebelum DataStore selesai dibaca adalah Loading
            initialValue = SessionState.Loading
        )

    // Mengambil aliran username dari repository (jika null, gunakan nilai default "Peternak")
    val username: StateFlow<String> = authRepository.usernameFlow
        .map { it ?: "Peternak" }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "Peternak"
        )

    // Fungsi untuk memvalidasi input dan memproses login pengguna
    fun login(email: String, password: String) {
        // Menghapus spasi di awal dan akhir teks email
        val cleanEmail = email.trim()
        // Validasi: pastikan email dan password tidak kosong
        if (cleanEmail.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Email dan password wajib diisi") }
            return
        }
        // Validasi: pastikan format penulisan email sudah benar menggunakan Patterns.EMAIL_ADDRESS
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid") }
            return
        }

        // Menjalankan request login secara asinkron di dalam viewModelScope
        viewModelScope.launch {
            // Mengubah state menjadi loading dan membersihkan pesan error/sukses sebelumnya
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, successMessage = null)
            }
            // Memanggil fungsi login di AuthRepository
            val result = authRepository.login(cleanEmail, password)
            // Menangani hasil Result (sukses atau gagal) menggunakan fold
            result.fold(
                // Jika login berhasil: matikan loading, tandai isLoginSuccess = true, simpan pesan sukses
                onSuccess = { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoginSuccess = true,
                            successMessage = response.message
                        )
                    }
                },
                // Jika login gagal: matikan loading dan tampilkan pesan error
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Login gagal"
                        )
                    }
                }
            )
        }
    }

    // Fungsi untuk memvalidasi input dan memproses pendaftaran akun baru (Register)
    fun register(username: String, email: String, password: String) {
        // Menghapus spasi di awal dan akhir teks username dan email
        val cleanUsername = username.trim()
        val cleanEmail = email.trim()

        // Validasi beruntun untuk username, email, dan password sebelum dikirim ke server
        when {
            // Cek panjang username minimal 3 karakter
            cleanUsername.length < 3 -> {
                _uiState.update { it.copy(errorMessage = "Username minimal 3 karakter") }
                return
            }
            // Cek agar username tidak mengandung spasi
            cleanUsername.contains(" ") -> {
                _uiState.update { it.copy(errorMessage = "Username tidak boleh mengandung spasi") }
                return
            }
            // Cek apakah format email valid
            !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> {
                _uiState.update { it.copy(errorMessage = "Format email tidak valid") }
                return
            }
            // Cek panjang password minimal 8 karakter
            password.length < 8 -> {
                _uiState.update { it.copy(errorMessage = "Password minimal 8 karakter") }
                return
            }
        }

        // Menjalankan request registrasi secara asinkron di dalam viewModelScope
        viewModelScope.launch {
            // Mengaktifkan loading dan membersihkan pesan sebelumnya
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, successMessage = null)
            }
            // Memanggil fungsi register di AuthRepository
            val result = authRepository.register(cleanUsername, cleanEmail, password)
            // Menangani hasil Result (sukses atau gagal)
            result.fold(
                // Jika registrasi berhasil: matikan loading, tandai isRegisterSuccess = true, simpan pesan sukses
                onSuccess = { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRegisterSuccess = true,
                            successMessage = response.message
                        )
                    }
                },
                // Jika registrasi gagal: matikan loading dan tampilkan pesan error
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Registrasi gagal"
                        )
                    }
                }
            )
        }
    }

    // Fungsi untuk mengeluarkan akun dengan menghapus sesi di DataStore dan mereset uiState
    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = AuthUiState()
        }
    }

    // Fungsi untuk menghapus pesan error dari layar (dipanggil saat pengguna mulai mengetik ulang)
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // Fungsi untuk mereset flag sukses dan pesan setelah navigasi selesai dilakukan
    fun resetState() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                successMessage = null,
                isLoginSuccess = false,
                isRegisterSuccess = false
            )
        }
    }
}

// Class Factory untuk membuat instance AuthViewModel karena AuthViewModel memiliki parameter constructor (authRepository)
class AuthViewModelFactory(
    private val authRepository: AuthRepository
) : ViewModelProvider.Factory {
    // Menekan peringatan compiler terkait unchecked cast saat mengembalikan tipe generik T
    @Suppress("UNCHECKED_CAST")
    // Fungsi bawaan ViewModelProvider.Factory untuk instansiasi ViewModel
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Mengecek apakah class yang diminta adalah AuthViewModel, lalu mengembalikan instance-nya
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(authRepository) as T
        }
        // Melempar exception jika class ViewModel yang diminta tidak dikenali
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}