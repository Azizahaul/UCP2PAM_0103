// Menentukan lokasi package (folder) tempat file halaman Utama (HomeScreen) ini disimpan
package com.example.ternakku.screen

// Mengimpor komponen layout, gambar, daftar gulir (LazyColumn), dan bentuk dari Jetpack Compose
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
// Mengimpor ikon Material (Add, Close, Person, Refresh, Search)
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
// Mengimpor komponen UI Material 3 (AlertDialog, Button, Card, FAB, OutlinedTextField, Scaffold, dll)
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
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
// Mengimpor utilitas UI, warna, resource, tipografi, dan satuan ukuran
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
// Mengimpor resource drawable, model Hewan, warna tema, serta AuthViewModel & HewanViewModel
import com.example.ternakku.R
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.theme.DangerRed
import com.example.ternakku.ui.theme.DangerRedSoft
import com.example.ternakku.ui.theme.FarmGreen
import com.example.ternakku.ui.theme.FarmGreenDark
import com.example.ternakku.ui.theme.FarmGreenSoft
import com.example.ternakku.ui.theme.TextDark
import com.example.ternakku.ui.theme.TextMuted
import com.example.ternakku.ui.theme.WarmOrange
import com.example.ternakku.ui.theme.WarmOrangeLight
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel
// Mengimpor NumberFormat dan Locale untuk memformat angka harga menjadi Rupiah (Rp 18.500.000)
import java.text.NumberFormat
import java.util.Locale

// Fungsi Composable untuk halaman Utama (Dashboard & Katalog Ternak)
@Composable
fun HomeScreen(
    // ViewModel autentikasi untuk membaca username dan memproses logout
    authViewModel: AuthViewModel,
    // ViewModel hewan untuk memuat, mencari, dan memfilter daftar ternak
    hewanViewModel: HewanViewModel,
    // Callback saat kartu hewan diklik (mengirim ID hewan ke halaman Detail)
    onHewanClick: (Int) -> Unit,
    // Callback saat tombol tambah (+) diklik
    onAddClick: () -> Unit,
    // Callback saat pengguna berhasil logout
    onLogout: () -> Unit
) {
    // Memantau state daftar hewan, pencarian, filter, dan loading dari HewanViewModel
    val uiState by hewanViewModel.uiState.collectAsState()
    // Memantau username pengguna yang sedang login dari AuthViewModel
    val username by authViewModel.username.collectAsState()
    // State lokal untuk menampilkan/menyembunyikan dialog konfirmasi logout
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Menghitung total seluruh hewan ternak
    val totalTernak = uiState.hewanList.size
    // Menghitung jumlah hewan ternak yang berstatus "tersedia"
    val totalTersedia = uiState.hewanList.count { it.status.equals("tersedia", ignoreCase = true) }

    // Memuat ulang seluruh data hewan dari server setiap kali HomeScreen ditampilkan
    LaunchedEffect(Unit) {
        hewanViewModel.loadAllHewan()
    }

    // Menampilkan dialog konfirmasi keluar akun jika showLogoutDialog bernilai true
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Konfirmasi Keluar", fontWeight = FontWeight.Bold) },
            text = { Text("Apakah Anda yakin ingin keluar dari akun ini?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        authViewModel.logout()
                        onLogout()
                    }
                ) {
                    Text("Keluar", color = DangerRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal", color = TextMuted)
                }
            }
        )
    }

    // Box utama untuk menumpuk background bg_home di belakang Scaffold
    Box(modifier = Modifier.fillMaxSize()) {
        // Background khusus HomeScreen
        Image(
            painter = painterResource(id = R.drawable.bg_home),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Scaffold transparan dengan FloatingActionButton (+) di kanan bawah
        Scaffold(
            containerColor = Color.Transparent,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = onAddClick,
                    containerColor = WarmOrange,
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah Hewan"
                    )
                }
            }
        ) { innerPadding ->
            // Column utama penyusun seluruh konten halaman Home
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                // Bagian Header: salam pengguna, tombol refresh, tombol keluar, dan kartu ringkasan
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Sisi kiri header: ikon profil bulat & sapaan username
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.9f)),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Profil",
                                        tint = WarmOrange
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "Halo, Selamat Datang",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextDark.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = username.ifBlank { "Peternak" },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            }
                        }

                        // Sisi kanan header: tombol Refresh data dan tombol Keluar (Logout)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.9f)),
                                modifier = Modifier.size(40.dp)
                            ) {
                                IconButton(onClick = { hewanViewModel.loadAllHewan() }) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Muat ulang",
                                        tint = TextDark,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White.copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.9f)),
                                modifier = Modifier
                                    .height(40.dp)
                                    .clickable { showLogoutDialog = true }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = "Keluar",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DangerRed
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // 2 Kartu Ringkasan Semi-Transparan (Glass) untuk Total Ternak & Siap Jual
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SummaryStatCard(
                            title = "Total Ternak",
                            value = "$totalTernak Ekor",
                            badgeColor = FarmGreenSoft,
                            dotColor = FarmGreen,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatCard(
                            title = "Siap Jual",
                            value = "$totalTersedia Tersedia",
                            badgeColor = WarmOrangeLight,
                            dotColor = WarmOrange,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Kolom Pencarian Semi-Transparan untuk mencari nama atau jenis hewan
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { hewanViewModel.onSearchQueryChange(it) },
                    placeholder = { Text("Cari nama atau jenis hewan...", color = TextMuted) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Cari",
                            tint = TextMuted
                        )
                    },
                    trailingIcon = {
                        // Tampilkan tombol silang untuk menghapus teks pencarian jika sedang tidak kosong
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { hewanViewModel.onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Hapus pencarian",
                                    tint = TextMuted
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.85f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.72f),
                        focusedBorderColor = WarmOrange,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.9f),
                        focusedTextColor = TextDark,
                        unfocusedTextColor = TextDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Filter Pill Semi-Transparan (Semua, Tersedia, Terjual)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    val filterOptions = listOf(
                        "semua" to "Semua",
                        "tersedia" to "Tersedia",
                        "terjual" to "Terjual"
                    )
                    filterOptions.forEach { (key, label) ->
                        val isSelected = uiState.selectedStatusFilter == key
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) WarmOrange else Color.White.copy(alpha = 0.72f),
                            border = if (isSelected) null else BorderStroke(1.dp, Color.White.copy(alpha = 0.9f)),
                            modifier = Modifier.clickable { hewanViewModel.onStatusFilterChange(key) }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TextDark.copy(alpha = 0.75f),
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Judul bagian daftar katalog
                Text(
                    text = "Katalog Ternak",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Percabangan tampilan daftar: Loading, Error, Kosong, atau LazyColumn daftar hewan
                when {
                    uiState.isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = WarmOrange)
                        }
                    }

                    uiState.errorMessage != null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = uiState.errorMessage ?: "Terjadi kesalahan",
                                    color = DangerRed,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { hewanViewModel.loadAllHewan() },
                                    colors = ButtonDefaults.buttonColors(containerColor = WarmOrange),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text("Coba Lagi")
                                }
                            }
                        }
                    }

                    uiState.filteredList.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White.copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.9f))
                            ) {
                                Text(
                                    text = if (uiState.hewanList.isEmpty()) {
                                        "Belum ada data hewan. Tekan tombol + untuk menambah."
                                    } else {
                                        "Data hewan tidak ditemukan."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextDark.copy(alpha = 0.75f),
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                                )
                            }
                        }
                    }

                    else -> {
                        // Daftar gulir vertikal (LazyColumn) untuk merender kartu setiap hewan secara efisien
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 20.dp,
                                end = 20.dp,
                                top = 4.dp,
                                bottom = 88.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                items = uiState.filteredList,
                                key = { it.id }
                            ) { hewan ->
                                HewanItemCard(
                                    hewan = hewan,
                                    onClick = { onHewanClick(hewan.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Komponen kartu ringkasan statistik (Total Ternak / Siap Jual) bergaya semi-transparan
@Composable
private fun SummaryStatCard(
    title: String,
    value: String,
    badgeColor: Color,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.75f)
        ),
        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.9f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            // Ikon indikator lingkaran berwarna
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.9f))
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Teks judul dan angka statistik
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextDark.copy(alpha = 0.65f)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            }
        }
    }
}

// Komponen kartu untuk menampilkan satu item hewan di dalam daftar katalog
@Composable
private fun HewanItemCard(
    hewan: Hewan,
    onClick: () -> Unit
) {
    val isTersedia = hewan.status.equals("tersedia", ignoreCase = true)
    // Mengambil gambar hewan otomatis berdasarkan jenisnya
    val imageRes = getHewanImageRes(hewan.jenis)

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.75f)
        ),
        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.9f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Menampilkan gambar hewan jika ada di drawable, atau kotak huruf inisial jika tidak ada
                if (imageRes != null) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = hewan.jenis,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                } else {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isTersedia) FarmGreenSoft.copy(alpha = 0.9f)
                                else WarmOrangeLight.copy(alpha = 0.9f)
                            )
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

                // Menampilkan nama, jenis, dan harga hewan
                Column {
                    Text(
                        text = hewan.nama,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = hewan.jenis,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextDark.copy(alpha = 0.65f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatRupiah(hewan.harga),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = WarmOrange
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Badge status Tersedia / Terjual di sebelah kanan kartu
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isTersedia) FarmGreenSoft.copy(alpha = 0.92f) else DangerRedSoft.copy(alpha = 0.92f)
            ) {
                Text(
                    text = if (isTersedia) "Tersedia" else "Terjual",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isTersedia) FarmGreenDark else DangerRed,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

// Fungsi bantu untuk memetakan nama jenis hewan ke file gambar di res/drawable secara otomatis
fun getHewanImageRes(jenis: String): Int? {
    return when (jenis.trim().lowercase()) {
        "sapi" -> R.drawable.img_sapi
        "kambing" -> R.drawable.img_kambing
        "domba" -> R.drawable.img_domba
        "ayam" -> R.drawable.img_ayam
        else -> null
    }
}

// Fungsi bantu untuk memformat angka integer menjadi format mata uang Rupiah Indonesia (contoh: "Rp 18.500.000")
fun formatRupiah(nominal: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    return "Rp ${formatter.format(nominal)}"
}