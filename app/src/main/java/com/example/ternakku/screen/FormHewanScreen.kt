// Menentukan lokasi package (folder) tempat file Form Hewan (Tambah & Edit) ini disimpan
package com.example.ternakku.screen

// Mengimpor DatePickerDialog bawaan Android untuk memilih tanggal lahir dari kalender
import android.app.DatePickerDialog
// Mengimpor Toast untuk notifikasi singkat setelah berhasil simpan/edit
import android.widget.Toast
// Mengimpor komponen layout, gambar, modifier, dan bentuk dari Jetpack Compose
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
// Mengimpor ikon panah kembali, hapus (Clear), dan kalender (DateRange)
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
// Mengimpor komponen UI Material 3 (Button, Card, FilterChip, OutlinedTextField, TopAppBar, dll)
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
// Mengimpor fungsi runtime Compose untuk manajemen state dan efek samping
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
// Mengimpor utilitas UI, warna, konteks, resource, tipografi, dan opsi keyboard
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
// Mengimpor resource drawable, warna tema, dan HewanViewModel
import com.example.ternakku.R
import com.example.ternakku.ui.theme.CardWhite
import com.example.ternakku.ui.theme.WarmOrange
import com.example.ternakku.viewmodel.HewanViewModel
// Mengimpor Calendar dan Locale untuk memformat tanggal dari DatePickerDialog
import java.util.Calendar
import java.util.Locale

// Mengizinkan penggunaan API Material 3 yang masih bertanda eksperimental (seperti TopAppBar)
@OptIn(ExperimentalMaterial3Api::class)
// Fungsi Composable untuk halaman Form Tambah Hewan (hewanId == null) dan Edit Hewan (hewanId != null)
@Composable
fun FormHewanScreen(
    // ID hewan (null jika mode tambah baru, berisi angka ID jika mode edit)
    hewanId: Int? = null,
    // ViewModel untuk memproses createHewan / updateHewan
    hewanViewModel: HewanViewModel,
    // Callback untuk kembali ke halaman sebelumnya
    onNavigateBack: () -> Unit
) {
    // Menentukan apakah halaman sedang dalam mode Edit (true) atau Tambah (false)
    val isEditMode = hewanId != null
    // Memantau uiState dari HewanViewModel
    val uiState by hewanViewModel.uiState.collectAsState()
    // Mengambil Context Android untuk DatePickerDialog dan Toast
    val context = LocalContext.current

    // State lokal untuk menampung input teks setiap kolom form
    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    // Penanda agar data lama pada mode Edit hanya diisikan satu kali ke form
    var isFormPopulated by remember { mutableStateOf(false) }

    // Dijalankan saat halaman dibuka: reset status aksi, lalu muat data hewan jika mode Edit, atau bersihkan jika mode Tambah
    LaunchedEffect(hewanId) {
        hewanViewModel.resetActionState()
        if (hewanId != null) {
            isFormPopulated = false
            hewanViewModel.loadHewanById(hewanId)
        } else {
            hewanViewModel.clearSelectedHewan()
        }
    }

    // Dijalankan saat data selectedHewan selesai dimuat pada mode Edit: isi semua kolom form dengan data lama
    LaunchedEffect(uiState.selectedHewan, hewanId) {
        val selected = uiState.selectedHewan
        if (isEditMode && selected != null && selected.id == hewanId && !isFormPopulated) {
            nama = selected.nama
            jenis = selected.jenis
            tanggalLahir = selected.tanggalLahir?.take(10) ?: ""
            harga = selected.harga.toString()
            status = selected.status.lowercase()
            isFormPopulated = true
        }
    }

    // Dijalankan saat proses simpan/edit berhasil: tampilkan Toast, reset state, lalu kembali ke halaman sebelumnya
    LaunchedEffect(uiState.isActionSuccess) {
        if (uiState.isActionSuccess) {
            Toast.makeText(
                context,
                uiState.successMessage ?: if (isEditMode) "Data hewan diperbarui" else "Data hewan ditambahkan",
                Toast.LENGTH_SHORT
            ).show()
            hewanViewModel.resetActionState()
            onNavigateBack()
        }
    }

    // Mengambil tanggal hari ini sebagai default kalender
    val calendar = Calendar.getInstance()
    // Membuat dialog pemilih tanggal (DatePickerDialog) yang memformat hasil pilihan menjadi YYYY-MM-DD
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                tanggalLahir = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    // Memilih gambar latar belakang sesuai mode (bg_detail_edit untuk Edit, bg_tambah untuk Tambah)
    val backgroundRes = if (isEditMode) {
        R.drawable.bg_detail_edit
    } else {
        R.drawable.bg_tambah
    }

    // Konfigurasi warna seragam untuk semua kolom input OutlinedTextField
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = CardWhite,
        unfocusedContainerColor = CardWhite,
        focusedBorderColor = WarmOrange,
        unfocusedBorderColor = Color(0xFFE2E8F0)
    )

    // Box utama untuk menumpuk gambar background, overlay putih transparan, dan konten Scaffold
    Box(modifier = Modifier.fillMaxSize()) {
        // Menampilkan gambar latar belakang
        Image(
            painter = painterResource(id = backgroundRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Lapisan overlay putih 45% agar teks dan kolom form tetap mudah dibaca
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = 0.45f))
        )

        // Scaffold dengan TopAppBar transparan
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    ),
                    // Judul berubah otomatis antara "Edit Data Hewan" dan "Tambah Hewan Baru"
                    title = {
                        Text(
                            text = if (isEditMode) "Edit Data Hewan" else "Tambah Hewan Baru",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    // Tombol panah kembali di kiri atas
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Kembali"
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            // Jika mode Edit sedang memuat data lama, tampilkan loading indicator
            if (isEditMode && uiState.isLoading && !isFormPopulated) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                // Konten form yang dapat di-scroll secara vertikal
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    // Menampilkan kartu pesan error jika validasi atau request API gagal
                    if (uiState.errorMessage != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = uiState.errorMessage ?: "",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Kolom input Nama Hewan
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama Hewan *") },
                        placeholder = { Text("Contoh: Sapi Limosin Jantan") },
                        singleLine = true,
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Kolom input Jenis Hewan
                    OutlinedTextField(
                        value = jenis,
                        onValueChange = { jenis = it },
                        label = { Text("Jenis Hewan *") },
                        placeholder = { Text("Contoh: Sapi, Kambing, Domba, Ayam") },
                        singleLine = true,
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Baris pilihan cepat (FilterChip) untuk mengisi jenis hewan dengan sekali klik
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("Sapi", "Kambing", "Domba", "Ayam").forEach { pilihanJenis ->
                            FilterChip(
                                selected = jenis.equals(pilihanJenis, ignoreCase = true),
                                onClick = { jenis = pilihanJenis },
                                label = { Text(pilihanJenis) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Kolom input Tanggal Lahir (opsional) dengan tombol hapus dan ikon kalender
                    OutlinedTextField(
                        value = tanggalLahir,
                        onValueChange = { tanggalLahir = it },
                        label = { Text("Tanggal Lahir (Opsional)") },
                        placeholder = { Text("YYYY-MM-DD") },
                        supportingText = { Text("Tekan ikon kalender untuk memilih tanggal") },
                        singleLine = true,
                        colors = fieldColors,
                        trailingIcon = {
                            Row {
                                // Tampilkan tombol silang (Clear) jika tanggal sudah terisi
                                if (tanggalLahir.isNotEmpty()) {
                                    IconButton(onClick = { tanggalLahir = "" }) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Hapus tanggal"
                                        )
                                    }
                                }
                                // Tombol ikon kalender untuk membuka DatePickerDialog
                                IconButton(onClick = { datePickerDialog.show() }) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = "Pilih tanggal"
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { datePickerDialog.show() }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Kolom input Harga yang hanya menerima karakter angka (.filter { it.isDigit() })
                    OutlinedTextField(
                        value = harga,
                        onValueChange = { input ->
                            harga = input.filter { it.isDigit() }
                        },
                        label = { Text("Harga (Rp) *") },
                        placeholder = { Text("Contoh: 18500000") },
                        prefix = { Text("Rp ") },
                        singleLine = true,
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Judul bagian pilihan Status Ketersediaan
                    Text(
                        text = "Status Ketersediaan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Baris FilterChip untuk memilih status "Tersedia" atau "Terjual"
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(
                            "tersedia" to "Tersedia",
                            "terjual" to "Terjual"
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = status.equals(key, ignoreCase = true),
                                onClick = { status = key },
                                label = { Text(label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Tombol Simpan untuk mengirim data ke ViewModel (updateHewan jika Edit, createHewan jika Tambah)
                    Button(
                        onClick = {
                            if (isEditMode && hewanId != null) {
                                hewanViewModel.updateHewan(
                                    id = hewanId,
                                    nama = nama,
                                    jenis = jenis,
                                    tanggalLahir = tanggalLahir,
                                    hargaText = harga,
                                    status = status
                                )
                            } else {
                                hewanViewModel.createHewan(
                                    nama = nama,
                                    jenis = jenis,
                                    tanggalLahir = tanggalLahir,
                                    hargaText = harga,
                                    status = status
                                )
                            }
                        },
                        // Menonaktifkan tombol saat sedang mengirim data ke server agar tidak dobel klik
                        enabled = !uiState.isSubmitting,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        // Tampilkan loading berputar saat proses submit berlangsung, atau teks tombol jika tidak
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Text(
                                text = if (isEditMode) "Simpan Perubahan" else "Simpan Data Hewan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}