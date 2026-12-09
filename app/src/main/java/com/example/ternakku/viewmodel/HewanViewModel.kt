// Menentukan lokasi package (folder) tempat file HewanViewModel ini disimpan
package com.example.ternakku.viewmodel

// Mengimpor class dasar ViewModel dari AndroidX Lifecycle
import androidx.lifecycle.ViewModel
// Mengimpor ViewModelProvider untuk membuat Factory pembangkit ViewModel dengan parameter
import androidx.lifecycle.ViewModelProvider
// Mengimpor viewModelScope agar coroutine otomatis berhenti saat ViewModel dihancurkan
import androidx.lifecycle.viewModelScope
// Mengimpor model data Hewan untuk daftar dan detail hewan ternak
import com.example.ternakku.data.model.Hewan
// Mengimpor model data HewanRequest untuk mengirim data tambah/edit hewan ke server
import com.example.ternakku.data.model.HewanRequest
// Mengimpor HewanRepository untuk memanggil operasi CRUD ke API backend
import com.example.ternakku.repository.HewanRepository
// Mengimpor MutableStateFlow untuk menyimpan state yang nilainya bisa diubah di dalam ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
// Mengimpor StateFlow untuk mengekspos state secara read-only ke UI
import kotlinx.coroutines.flow.StateFlow
// Mengimpor asStateFlow untuk mengubah MutableStateFlow menjadi StateFlow yang aman dari modifikasi luar
import kotlinx.coroutines.flow.asStateFlow
// Mengimpor fungsi update untuk memperbarui nilai MutableStateFlow secara aman (thread-safe)
import kotlinx.coroutines.flow.update
// Mengimpor launch untuk menjalankan blok kode asinkron (coroutine)
import kotlinx.coroutines.launch

// Data class untuk menampung seluruh state tampilan (UI) yang berhubungan dengan data hewan
data class HewanUiState(
    // Daftar seluruh hewan asli yang diambil dari server
    val hewanList: List<Hewan> = emptyList(),
    // Daftar hewan yang sudah disaring berdasarkan pencarian (searchQuery) dan filter status
    val filteredList: List<Hewan> = emptyList(),
    // Menyimpan satu objek hewan yang sedang dilihat detailnya atau sedang diedit (null jika tidak ada)
    val selectedHewan: Hewan? = null,
    // Menyimpan kata kunci pencarian yang diketik pengguna di HomeScreen
    val searchQuery: String = "",
    // Menyimpan filter status aktif ("semua", "tersedia", atau "terjual")
    val selectedStatusFilter: String = "semua",
    // Menandakan apakah proses pemuatan data (GET) sedang berlangsung
    val isLoading: Boolean = false,
    // Menandakan apakah proses pengiriman data (POST/PUT/DELETE) sedang berlangsung
    val isSubmitting: Boolean = false,
    // Menyimpan pesan error jika validasi atau request ke server gagal (null jika tidak ada error)
    val errorMessage: String? = null,
    // Menyimpan pesan sukses untuk ditampilkan di Toast (null jika belum ada)
    val successMessage: String? = null,
    // Penanda bahwa aksi tambah/edit/hapus berhasil agar UI menampilkan Toast dan kembali ke halaman sebelumnya
    val isActionSuccess: Boolean = false
)

// Mendefinisikan class HewanViewModel sebagai pengelola logika bisnis dan state CRUD hewan ternak
class HewanViewModel(
    // Menerima HewanRepository melalui constructor
    private val hewanRepository: HewanRepository
) : ViewModel() {

    // State internal yang dapat diubah di dalam HewanViewModel
    private val _uiState = MutableStateFlow(HewanUiState())
    // State publik (read-only) yang diamati oleh HomeScreen, DetailHewanScreen, dan FormHewanScreen
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    // Fungsi untuk mengambil seluruh daftar hewan dari server (GET /hewan)
    fun loadAllHewan() {
        viewModelScope.launch {
            // Mengaktifkan indikator loading dan membersihkan pesan error sebelumnya
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            // Memanggil fungsi getAllHewan() dari repository
            val result = hewanRepository.getAllHewan()
            // Menangani hasil Result (sukses atau gagal)
            result.fold(
                // Jika berhasil: matikan loading, simpan daftar asli, lalu terapkan filter & pencarian yang sedang aktif
                onSuccess = { list ->
                    _uiState.update { current ->
                        current.copy(
                            isLoading = false,
                            hewanList = list,
                            filteredList = applyFilter(
                                list = list,
                                query = current.searchQuery,
                                statusFilter = current.selectedStatusFilter
                            )
                        )
                    }
                },
                // Jika gagal: matikan loading dan simpan pesan error
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal memuat daftar hewan"
                        )
                    }
                }
            )
        }
    }

    // Fungsi untuk mengambil detail satu hewan berdasarkan ID dari server (GET /hewan/{id})
    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            // Mengaktifkan indikator loading dan membersihkan pesan error sebelumnya
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            // Memanggil fungsi getHewanById() dari repository
            val result = hewanRepository.getHewanById(id)
            // Menangani hasil Result
            result.fold(
                // Jika berhasil: matikan loading dan simpan objek hewan ke selectedHewan
                onSuccess = { hewan ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedHewan = hewan
                        )
                    }
                },
                // Jika gagal: matikan loading dan simpan pesan error
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal memuat detail hewan"
                        )
                    }
                }
            )
        }
    }

    // Fungsi yang dipanggil setiap kali pengguna mengetik di kolom pencarian HomeScreen
    fun onSearchQueryChange(query: String) {
        // Memperbarui searchQuery dan langsung menyaring ulang filteredList secara real-time
        _uiState.update { current ->
            current.copy(
                searchQuery = query,
                filteredList = applyFilter(
                    list = current.hewanList,
                    query = query,
                    statusFilter = current.selectedStatusFilter
                )
            )
        }
    }

    // Fungsi yang dipanggil saat pengguna memilih tombol filter status ("semua", "tersedia", "terjual")
    fun onStatusFilterChange(status: String) {
        // Memperbarui selectedStatusFilter dan langsung menyaring ulang filteredList
        _uiState.update { current ->
            current.copy(
                selectedStatusFilter = status,
                filteredList = applyFilter(
                    list = current.hewanList,
                    query = current.searchQuery,
                    statusFilter = status
                )
            )
        }
    }

    // Fungsi untuk memvalidasi input form dan menambahkan data hewan baru ke server (POST /hewan)
    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        // Membersihkan spasi berlebih pada input teks; jika tanggal kosong, ubah menjadi null
        val cleanNama = nama.trim()
        val cleanJenis = jenis.trim()
        val cleanTanggal = tanggalLahir.trim().ifBlank { null }
        // Mengonversi teks harga menjadi Integer (menghasilkan null jika bukan angka valid)
        val harga = hargaText.trim().toIntOrNull()

        // Validasi input sebelum dikirim ke server
        when {
            cleanNama.isEmpty() -> {
                _uiState.update { it.copy(errorMessage = "Nama hewan wajib diisi") }
                return
            }
            cleanJenis.isEmpty() -> {
                _uiState.update { it.copy(errorMessage = "Jenis hewan wajib diisi") }
                return
            }
            harga == null || harga <= 0 -> {
                _uiState.update { it.copy(errorMessage = "Harga harus berupa angka lebih dari 0") }
                return
            }
        }

        // Membungkus data yang sudah valid ke dalam objek HewanRequest
        val request = HewanRequest(
            nama = cleanNama,
            jenis = cleanJenis,
            tanggalLahir = cleanTanggal,
            harga = harga,
            status = status.lowercase()
        )

        // Menjalankan request tambah data secara asinkron
        viewModelScope.launch {
            // Mengaktifkan indikator isSubmitting dan mereset pesan/flag sebelumnya
            _uiState.update {
                it.copy(isSubmitting = true, errorMessage = null, successMessage = null, isActionSuccess = false)
            }
            // Memanggil fungsi createHewan() di repository
            val result = hewanRepository.createHewan(request)
            result.fold(
                // Jika berhasil: matikan isSubmitting, tandai isActionSuccess = true, lalu muat ulang daftar hewan
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isActionSuccess = true,
                            successMessage = "Data hewan berhasil ditambahkan"
                        )
                    }
                    loadAllHewan()
                },
                // Jika gagal: matikan isSubmitting dan tampilkan pesan error
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.message ?: "Gagal menambahkan data hewan"
                        )
                    }
                }
            )
        }
    }

    // Fungsi untuk memvalidasi input form dan memperbarui data hewan yang sudah ada (PUT /hewan/{id})
    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        // Membersihkan spasi berlebih dan mengonversi teks harga ke Integer
        val cleanNama = nama.trim()
        val cleanJenis = jenis.trim()
        val cleanTanggal = tanggalLahir.trim().ifBlank { null }
        val harga = hargaText.trim().toIntOrNull()

        // Validasi input wajib sebelum mengirim request update
        when {
            cleanNama.isEmpty() -> {
                _uiState.update { it.copy(errorMessage = "Nama hewan wajib diisi") }
                return
            }
            cleanJenis.isEmpty() -> {
                _uiState.update { it.copy(errorMessage = "Jenis hewan wajib diisi") }
                return
            }
            harga == null || harga <= 0 -> {
                _uiState.update { it.copy(errorMessage = "Harga harus berupa angka lebih dari 0") }
                return
            }
        }

        // Membungkus data baru ke dalam objek HewanRequest
        val request = HewanRequest(
            nama = cleanNama,
            jenis = cleanJenis,
            tanggalLahir = cleanTanggal,
            harga = harga,
            status = status.lowercase()
        )

        // Menjalankan request update secara asinkron
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, errorMessage = null, successMessage = null, isActionSuccess = false)
            }
            // Memanggil fungsi updateHewan() di repository dengan ID dan data baru
            val result = hewanRepository.updateHewan(id, request)
            result.fold(
                // Jika berhasil: perbarui selectedHewan, tandai sukses, lalu muat ulang daftar seluruh hewan
                onSuccess = { updated ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedHewan = updated,
                            isActionSuccess = true,
                            successMessage = "Data hewan berhasil diperbarui"
                        )
                    }
                    loadAllHewan()
                },
                // Jika gagal: matikan isSubmitting dan tampilkan pesan error
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.message ?: "Gagal memperbarui data hewan"
                        )
                    }
                }
            )
        }
    }

    // Fungsi untuk menghapus data hewan berdasarkan ID (DELETE /hewan/{id})
    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            // Mengaktifkan indikator isSubmitting dan mereset status aksi sebelumnya
            _uiState.update {
                it.copy(isSubmitting = true, errorMessage = null, successMessage = null, isActionSuccess = false)
            }
            // Memanggil fungsi deleteHewan() di repository
            val result = hewanRepository.deleteHewan(id)
            result.fold(
                // Jika berhasil: kosongkan selectedHewan, tandai isActionSuccess = true, lalu muat ulang daftar hewan
                onSuccess = { message ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedHewan = null,
                            isActionSuccess = true,
                            successMessage = message
                        )
                    }
                    loadAllHewan()
                },
                // Jika gagal: matikan isSubmitting dan tampilkan pesan error
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.message ?: "Gagal menghapus data hewan"
                        )
                    }
                }
            )
        }
    }

    // Fungsi untuk mengosongkan selectedHewan (dipanggil saat membuka FormHewanScreen mode Tambah)
    fun clearSelectedHewan() {
        _uiState.update { it.copy(selectedHewan = null) }
    }

    // Fungsi untuk mereset pesan error, pesan sukses, dan flag isActionSuccess setelah aksi selesai ditangani UI
    fun resetActionState() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                successMessage = null,
                isActionSuccess = false
            )
        }
    }

    // Fungsi bantu private untuk menyaring daftar hewan berdasarkan kata kunci pencarian dan filter status
    private fun applyFilter(
        list: List<Hewan>,
        query: String,
        statusFilter: String
    ): List<Hewan> {
        // Mengubah kata kunci pencarian menjadi huruf kecil dan menghapus spasi berlebih
        val q = query.trim().lowercase()
        // Mengembalikan daftar hewan yang cocok dengan filter status DAN kata kunci pencarian (nama atau jenis)
        return list.filter { hewan ->
            val matchStatus = statusFilter == "semua" ||
                    hewan.status.equals(statusFilter, ignoreCase = true)
            val matchQuery = q.isEmpty() ||
                    hewan.nama.lowercase().contains(q) ||
                    hewan.jenis.lowercase().contains(q)
            matchStatus && matchQuery
        }
    }
}

// Class Factory untuk membuat instance HewanViewModel karena membutuhkan parameter hewanRepository di constructor
class HewanViewModelFactory(
    private val hewanRepository: HewanRepository
) : ViewModelProvider.Factory {
    // Menekan peringatan compiler terkait unchecked cast saat mengembalikan tipe generik T
    @Suppress("UNCHECKED_CAST")
    // Fungsi bawaan ViewModelProvider.Factory untuk instansiasi ViewModel
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Mengecek apakah class yang diminta adalah HewanViewModel, lalu mengembalikan instance-nya
        if (modelClass.isAssignableFrom(HewanViewModel::class.java)) {
            return HewanViewModel(hewanRepository) as T
        }
        // Melempar exception jika class ViewModel yang diminta tidak dikenali
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}