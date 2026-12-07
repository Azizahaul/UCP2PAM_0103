package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanUiState(
    val hewanList: List<Hewan> = emptyList(),
    val filteredList: List<Hewan> = emptyList(),
    val selectedHewan: Hewan? = null,
    val searchQuery: String = "",
    val selectedStatusFilter: String = "semua",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isActionSuccess: Boolean = false
)

class HewanViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    fun loadAllHewan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = hewanRepository.getAllHewan()
            result.fold(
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

    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = hewanRepository.getHewanById(id)
            result.fold(
                onSuccess = { hewan ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedHewan = hewan
                        )
                    }
                },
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

    fun onSearchQueryChange(query: String) {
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

    fun onStatusFilterChange(status: String) {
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

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val cleanNama = nama.trim()
        val cleanJenis = jenis.trim()
        val cleanTanggal = tanggalLahir.trim().ifBlank { null }
        val harga = hargaText.trim().toIntOrNull()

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

        val request = HewanRequest(
            nama = cleanNama,
            jenis = cleanJenis,
            tanggalLahir = cleanTanggal,
            harga = harga,
            status = status.lowercase()
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, errorMessage = null, successMessage = null, isActionSuccess = false)
            }
            val result = hewanRepository.createHewan(request)
            result.fold(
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

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val cleanNama = nama.trim()
        val cleanJenis = jenis.trim()
        val cleanTanggal = tanggalLahir.trim().ifBlank { null }
        val harga = hargaText.trim().toIntOrNull()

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

        val request = HewanRequest(
            nama = cleanNama,
            jenis = cleanJenis,
            tanggalLahir = cleanTanggal,
            harga = harga,
            status = status.lowercase()
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, errorMessage = null, successMessage = null, isActionSuccess = false)
            }
            val result = hewanRepository.updateHewan(id, request)
            result.fold(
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

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, errorMessage = null, successMessage = null, isActionSuccess = false)
            }
            val result = hewanRepository.deleteHewan(id)
            result.fold(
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

    fun clearSelectedHewan() {
        _uiState.update { it.copy(selectedHewan = null) }
    }

    fun resetActionState() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                successMessage = null,
                isActionSuccess = false
            )
        }
    }

    private fun applyFilter(
        list: List<Hewan>,
        query: String,
        statusFilter: String
    ): List<Hewan> {
        val q = query.trim().lowercase()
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

class HewanViewModelFactory(
    private val hewanRepository: HewanRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HewanViewModel::class.java)) {
            return HewanViewModel(hewanRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}