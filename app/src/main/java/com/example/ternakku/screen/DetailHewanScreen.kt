// Menentukan lokasi package (folder) tempat file tampilan Detail Hewan ini disimpan
package com.example.ternakku.screen

// Mengimpor Toast untuk menampilkan pesan notifikasi singkat di bagian bawah layar
import android.widget.Toast
// Mengimpor BorderStroke untuk memberikan garis tepi pada komponen Surface/Card
import androidx.compose.foundation.BorderStroke
// Mengimpor Image untuk menampilkan gambar dari resource drawable
import androidx.compose.foundation.Image
// Mengimpor modifier background untuk memberi warna latar belakang pada komponen
import androidx.compose.foundation.background
// Mengimpor Arrangement untuk mengatur jarak/perataan antar komponen di dalam Row/Column
import androidx.compose.foundation.layout.Arrangement
// Mengimpor Box sebagai wadah layout yang memungkinkan penumpukan elemen (background & konten)
import androidx.compose.foundation.layout.Box
// Mengimpor Column untuk menyusun elemen UI secara vertikal (atas ke bawah)
import androidx.compose.foundation.layout.Column
// Mengimpor Row untuk menyusun elemen UI secara horizontal (kiri ke kanan)
import androidx.compose.foundation.layout.Row
// Mengimpor Spacer untuk memberi jarak kosong antar komponen
import androidx.compose.foundation.layout.Spacer
// Mengimpor fillMaxSize agar komponen memenuhi seluruh lebar dan tinggi layar
import androidx.compose.foundation.layout.fillMaxSize
// Mengimpor fillMaxWidth agar komponen memenuhi seluruh lebar layar
import androidx.compose.foundation.layout.fillMaxWidth
// Mengimpor height untuk mengatur tinggi komponen
import androidx.compose.foundation.layout.height
// Mengimpor padding untuk mengatur jarak dalam komponen
import androidx.compose.foundation.layout.padding
// Mengimpor size untuk mengatur lebar dan tinggi komponen secara bersamaan
import androidx.compose.foundation.layout.size
// Mengimpor statusBarsPadding agar konten tidak tertutup oleh status bar HP
import androidx.compose.foundation.layout.statusBarsPadding
// Mengimpor width untuk mengatur lebar komponen
import androidx.compose.foundation.layout.width
// Mengimpor rememberScrollState untuk menyimpan posisi scroll layar
import androidx.compose.foundation.rememberScrollState
// Mengimpor CircleShape untuk membentuk komponen menjadi lingkaran penuh
import androidx.compose.foundation.shape.CircleShape
// Mengimpor RoundedCornerShape untuk membentuk sudut komponen menjadi melengkung
import androidx.compose.foundation.shape.RoundedCornerShape
// Mengimpor verticalScroll agar konten Column bisa digulir ke atas/bawah
import androidx.compose.foundation.verticalScroll
// Mengimpor kumpulan ikon bawaan Material Design
import androidx.compose.material.icons.Icons
// Mengimpor ikon panah kembali (ArrowBack) yang otomatis menyesuaikan arah baca
import androidx.compose.material.icons.automirrored.filled.ArrowBack
// Mengimpor ikon tempat sampah (Delete)
import androidx.compose.material.icons.filled.Delete
// Mengimpor ikon pensil (Edit)
import androidx.compose.material.icons.filled.Edit
// Mengimpor AlertDialog untuk menampilkan jendela pop-up konfirmasi hapus
import androidx.compose.material3.AlertDialog
// Mengimpor Button utama Material 3
import androidx.compose.material3.Button
// Mengimpor ButtonDefaults untuk mengatur warna tombol
import androidx.compose.material3.ButtonDefaults
// Mengimpor Card untuk membuat wadah berbentuk kartu
import androidx.compose.material3.Card
// Mengimpor CardDefaults untuk mengatur warna dan elevasi Card
import androidx.compose.material3.CardDefaults
// Mengimpor CircularProgressIndicator untuk animasi loading berputar
import androidx.compose.material3.CircularProgressIndicator
// Mengimpor HorizontalDivider untuk membuat garis pemisah horizontal
import androidx.compose.material3.HorizontalDivider
// Mengimpor komponen Icon untuk menampilkan ikon vektor
import androidx.compose.material3.Icon
// Mengimpor IconButton untuk tombol berbentuk ikon yang bisa diklik
import androidx.compose.material3.IconButton
// Mengimpor MaterialTheme untuk mengakses tipografi dan warna tema aplikasi
import androidx.compose.material3.MaterialTheme
// Mengimpor OutlinedButton untuk tombol dengan garis tepi (dipakai untuk tombol Hapus)
import androidx.compose.material3.OutlinedButton
// Mengimpor Scaffold sebagai kerangka dasar halaman Material 3
import androidx.compose.material3.Scaffold
// Mengimpor Surface sebagai wadah permukaan dengan bentuk dan warna tertentu
import androidx.compose.material3.Surface
// Mengimpor Text untuk menampilkan tulisan di layar
import androidx.compose.material3.Text
// Mengimpor TextButton untuk tombol teks di dalam dialog konfirmasi
import androidx.compose.material3.TextButton
// Mengimpor anotasi @Composable
import androidx.compose.runtime.Composable
// Mengimpor LaunchedEffect untuk menjalankan efek samping (seperti load data/toast) saat state berubah
import androidx.compose.runtime.LaunchedEffect
// Mengimpor collectAsState untuk membaca StateFlow dari ViewModel sebagai State Compose
import androidx.compose.runtime.collectAsState
// Mengimpor getValue untuk membaca nilai state dengan kata kunci 'by'
import androidx.compose.runtime.getValue
// Mengimpor mutableStateOf untuk membuat state lokal yang bisa berubah
import androidx.compose.runtime.mutableStateOf
// Mengimpor remember agar state lokal tidak hilang saat UI digambar ulang (recomposition)
import androidx.compose.runtime.remember
// Mengimpor setValue untuk mengubah nilai state dengan kata kunci 'by'
import androidx.compose.runtime.setValue
// Mengimpor Alignment untuk mengatur perataan elemen di dalam Box/Row/Column
import androidx.compose.ui.Alignment
// Mengimpor Modifier untuk mengatur gaya, ukuran, dan perilaku komponen UI
import androidx.compose.ui.Modifier
// Mengimpor clip untuk memotong bentuk komponen (misalnya sudut gambar)
import androidx.compose.ui.draw.clip
// Mengimpor Color untuk mendefinisikan warna
import androidx.compose.ui.graphics.Color
// Mengimpor ContentScale untuk mengatur cara gambar menyesuaikan ukuran wadahnya (misalnya Crop)
import androidx.compose.ui.layout.ContentScale
// Mengimpor LocalContext untuk mendapatkan Context Android saat ini (untuk Toast)
import androidx.compose.ui.platform.LocalContext
// Mengimpor painterResource untuk memuat gambar dari folder res/drawable
import androidx.compose.ui.res.painterResource
// Mengimpor FontWeight untuk mengatur ketebalan huruf (Bold, SemiBold, dll)
import androidx.compose.ui.text.font.FontWeight
// Mengimpor satuan dp (density-independent pixels) untuk ukuran layout
import androidx.compose.ui.unit.dp
// Mengimpor class R untuk mengakses resource drawable proyek
import com.example.ternakku.R
// Mengimpor palet warna kustom dari tema aplikasi TernakKU
import com.example.ternakku.ui.theme.CardWhite
import com.example.ternakku.ui.theme.DangerRed
import com.example.ternakku.ui.theme.DangerRedSoft
import com.example.ternakku.ui.theme.FarmGreenDark
import com.example.ternakku.ui.theme.FarmGreenSoft
import com.example.ternakku.ui.theme.SoftBackground
import com.example.ternakku.ui.theme.TextDark
import com.example.ternakku.ui.theme.TextMuted
import com.example.ternakku.ui.theme.WarmOrange
import com.example.ternakku.ui.theme.WarmOrangeLight
// Mengimpor HewanViewModel untuk mengambil detail dan menghapus data hewan
import com.example.ternakku.viewmodel.HewanViewModel

// Fungsi Composable untuk menampilkan halaman Detail Hewan
@Composable
fun DetailHewanScreen(
    // ID hewan yang dipilih dari halaman Home
    hewanId: Int,
    // ViewModel yang mengelola state dan aksi data hewan
    hewanViewModel: HewanViewModel,
    // Callback navigasi untuk kembali ke halaman sebelumnya
    onNavigateBack: () -> Unit,
    // Callback navigasi untuk berpindah ke halaman Edit dengan membawa ID hewan
    onEditClick: (Int) -> Unit
) {
    // Mengamati perubahan uiState dari HewanViewModel secara real-time
    val uiState by hewanViewModel.uiState.collectAsState()
    // Mengambil Context Android untuk menampilkan Toast
    val context = LocalContext.current
    // State lokal untuk mengontrol tampil/tidaknya dialog konfirmasi hapus
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Dijalankan otomatis saat halaman dibuka atau hewanId berubah: reset status aksi lalu muat detail hewan
    LaunchedEffect(hewanId) {
        hewanViewModel.resetActionState()
        hewanViewModel.loadHewanById(hewanId)
    }

    // Dijalankan otomatis ketika aksi (hapus) berhasil: tampilkan Toast, reset state, lalu kembali ke Home
    LaunchedEffect(uiState.isActionSuccess) {
        if (uiState.isActionSuccess) {
            Toast.makeText(
                context,
                uiState.successMessage ?: "Data hewan berhasil dihapus",
                Toast.LENGTH_SHORT
            ).show()
            hewanViewModel.resetActionState()
            onNavigateBack()
        }
    }

    // Mengambil objek hewan yang sedang dipilih dari uiState
    val hewan = uiState.selectedHewan

    // Menampilkan dialog konfirmasi jika showDeleteDialog bernilai true dan data hewan tidak null
    if (showDeleteDialog && hewan != null) {
        AlertDialog(
            // Menutup dialog jika pengguna menekan area luar dialog atau tombol Back
            onDismissRequest = { showDeleteDialog = false },
            // Judul dialog konfirmasi
            title = { Text("Hapus Data Hewan", fontWeight = FontWeight.Bold) },
            // Pesan peringatan yang menampilkan nama hewan yang akan dihapus
            text = {
                Text("Apakah Anda yakin ingin menghapus \"${hewan.nama}\" dari katalog? Tindakan ini tidak dapat dibatalkan.")
            },
            // Tombol konfirmasi "Hapus" yang memanggil fungsi deleteHewan di ViewModel
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        hewanViewModel.deleteHewan(hewan.id)
                    }
                ) {
                    Text("Hapus", color = DangerRed, fontWeight = FontWeight.Bold)
                }
            },
            // Tombol "Batal" untuk menutup dialog tanpa menghapus data
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal", color = TextMuted)
                }
            }
        )
    }

    // Kerangka halaman Scaffold dengan latar belakang transparan agar gambar background terlihat
    Scaffold(containerColor = Color.Transparent) { innerPadding ->
        // Box utama untuk menumpuk gambar background di belakang konten
        Box(modifier = Modifier.fillMaxSize()) {
            // Menampilkan gambar latar belakang bg_detail_edit memenuhi seluruh layar
            Image(
                painter = painterResource(id = R.drawable.bg_detail_edit),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Column utama untuk menyusun header dan isi halaman secara vertikal
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                // Baris header atas berisi tombol kembali dan judul halaman
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    // Tombol kembali berbentuk lingkaran semi-transparan (efek glass)
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, Color.White),
                        modifier = Modifier.size(42.dp)
                    ) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Kembali",
                                tint = TextDark
                            )
                        }
                    }

                    // Jarak horizontal antara tombol kembali dan judul
                    Spacer(modifier = Modifier.width(14.dp))

                    // Judul halaman "Detail Hewan"
                    Text(
                        text = "Detail Hewan",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                }

                // Percabangan tampilan berdasarkan kondisi state (Loading, Data Kosong, atau Data Tersedia)
                when {
                    // Jika sedang memuat data dari server, tampilkan indikator loading di tengah
                    uiState.isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = WarmOrange)
                        }
                    }

                    // Jika data hewan null (gagal dimuat atau tidak ditemukan), tampilkan pesan error dan tombol Muat Ulang
                    hewan == null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = uiState.errorMessage ?: "Data hewan tidak ditemukan",
                                    color = DangerRed,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { hewanViewModel.loadHewanById(hewanId) },
                                    colors = ButtonDefaults.buttonColors(containerColor = WarmOrange),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text("Muat Ulang")
                                }
                            }
                        }
                    }

                    // Jika data hewan berhasil dimuat, tampilkan detail lengkapnya
                    else -> {
                        // Mengecek apakah status hewan adalah "tersedia" (tidak peka huruf besar/kecil)
                        val isTersedia = hewan.status.equals("tersedia", ignoreCase = true)
                        // Mengambil resource gambar otomatis berdasarkan jenis hewan (Sapi, Kambing, Domba, Ayam)
                        val imageRes = getHewanImageRes(hewan.jenis)

                        // Konten detail yang bisa di-scroll secara vertikal
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))

                            // Jika ada pesan error (misalnya gagal hapus), tampilkan kartu peringatan merah
                            if (uiState.errorMessage != null) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = DangerRedSoft),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(
                                        text = uiState.errorMessage ?: "",
                                        color = DangerRed,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                            }

                            // Kartu utama detail hewan dengan efek putih semi-transparan (glassmorphism)
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White.copy(alpha = 0.82f)
                                ),
                                border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.95f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    // Baris atas kartu: gambar/inisial hewan, nama, ID, dan badge status
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            // Jika gambar jenis hewan tersedia di drawable, tampilkan Image
                                            if (imageRes != null) {
                                                Image(
                                                    painter = painterResource(id = imageRes),
                                                    contentDescription = hewan.jenis,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(58.dp)
                                                        .clip(RoundedCornerShape(16.dp))
                                                )
                                            } else {
                                                // Jika jenis hewan lain (tidak ada gambarnya), tampilkan kotak inisial huruf pertama
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .size(58.dp)
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(if (isTersedia) FarmGreenSoft else WarmOrangeLight)
                                                ) {
                                                    Text(
                                                        text = hewan.jenis.take(1).uppercase(),
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isTersedia) FarmGreenDark else WarmOrange
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.width(14.dp))

                                            // Menampilkan nama hewan dan ID hewan
                                            Column {
                                                Text(
                                                    text = hewan.nama,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextDark
                                                )
                                                Text(
                                                    text = "ID #${hewan.id}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = TextMuted
                                                )
                                            }
                                        }

                                        // Badge status ketersediaan (hijau untuk Tersedia, merah untuk Terjual)
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (isTersedia) FarmGreenSoft else DangerRedSoft
                                        ) {
                                            Text(
                                                text = if (isTersedia) "Tersedia" else "Terjual",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isTersedia) FarmGreenDark else DangerRed,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(18.dp))

                                    // Label dan nominal harga jual hewan dalam format Rupiah
                                    Text(
                                        text = "Harga Jual",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextMuted
                                    )
                                    Text(
                                        text = formatRupiah(hewan.harga),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = WarmOrange
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))
                                    // Garis pemisah horizontal
                                    HorizontalDivider(color = SoftBackground)
                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Menampilkan baris informasi Jenis Ternak
                                    DetailRowItem(label = "Jenis Ternak", value = hewan.jenis)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    // Menampilkan baris informasi Tanggal Lahir (ambil 10 karakter YYYY-MM-DD, atau teks default jika kosong)
                                    DetailRowItem(
                                        label = "Tanggal Lahir",
                                        value = hewan.tanggalLahir?.take(10)?.ifBlank { "Tidak dicantumkan" }
                                            ?: "Tidak dicantumkan"
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(22.dp))

                            // Baris tombol aksi di bagian bawah: Hapus (kiri) dan Edit Data (kanan)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // Tombol Hapus yang membuka dialog konfirmasi
                                OutlinedButton(
                                    onClick = { showDeleteDialog = true },
                                    enabled = !uiState.isSubmitting,
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = CardWhite.copy(alpha = 0.85f),
                                        contentColor = DangerRed
                                    ),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                ) {
                                    // Jika proses hapus sedang berjalan, tampilkan loading; jika tidak, tampilkan ikon & teks Hapus
                                    if (uiState.isSubmitting) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            color = DangerRed,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Hapus",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Hapus", fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                // Tombol Edit Data yang mengarahkan pengguna ke FormHewanScreen mode edit
                                Button(
                                    onClick = { onEditClick(hewan.id) },
                                    enabled = !uiState.isSubmitting,
                                    colors = ButtonDefaults.buttonColors(containerColor = WarmOrange),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Edit Data", fontWeight = FontWeight.SemiBold)
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }
        }
    }
}

// Komponen bantu private untuk menampilkan satu baris pasangan label (kiri) dan nilai (kanan)
@Composable
private fun DetailRowItem(label: String, value: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextDark
        )
    }
}