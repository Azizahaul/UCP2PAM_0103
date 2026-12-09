// Menentukan lokasi package (folder) tempat file model data hewan ini disimpan
package com.example.ternakku.data.model

// Mengimpor anotasi SerializedName dari library Gson untuk mencocokkan nama key JSON dari/ke server dengan properti Kotlin
import com.google.gson.annotations.SerializedName

// Model data utama untuk merepresentasikan satu objek hewan ternak yang diterima dari database/server
data class Hewan(
    // Menyimpan ID unik hewan (angka bulat) dari key JSON "id"
    @SerializedName("id") val id: Int,
    // Menyimpan nama hewan dari key JSON "nama"
    @SerializedName("nama") val nama: String,
    // Menyimpan jenis hewan (misalnya: Sapi, Kambing, Domba, Ayam) dari key JSON "jenis"
    @SerializedName("jenis") val jenis: String,
    // Menyimpan tanggal lahir hewan dari key JSON "tanggal_lahir" (bersifat opsional/nullable, default-nya null jika kosong)
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    // Menyimpan harga jual hewan (angka bulat) dari key JSON "harga"
    @SerializedName("harga") val harga: Int,
    // Menyimpan status ketersediaan hewan dari key JSON "status" (nilai bawaan/default adalah "tersedia")
    @SerializedName("status") val status: String = "tersedia",
    // Menyimpan waktu kapan data hewan pertama kali dibuat di database (opsional/nullable)
    @SerializedName("createdAt") val createdAt: String? = null,
    // Menyimpan waktu kapan data hewan terakhir kali diperbarui di database (opsional/nullable)
    @SerializedName("updatedAt") val updatedAt: String? = null
)

// Model data (body JSON) yang dikirim ke server saat menambah (POST) atau mengubah (PUT) data hewan
data class HewanRequest(
    // Menyimpan nama hewan yang akan dikirim ke key JSON "nama"
    @SerializedName("nama") val nama: String,
    // Menyimpan jenis hewan yang akan dikirim ke key JSON "jenis"
    @SerializedName("jenis") val jenis: String,
    // Menyimpan tanggal lahir hewan untuk key JSON "tanggal_lahir" (opsional/nullable, default null)
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    // Menyimpan harga hewan yang akan dikirim ke key JSON "harga"
    @SerializedName("harga") val harga: Int,
    // Menyimpan status hewan yang akan dikirim ke key JSON "status" (default "tersedia")
    @SerializedName("status") val status: String = "tersedia"
)

// Model data untuk menampung respons server saat mengambil daftar seluruh hewan (GET /hewan)
data class HewanListResponse(
    // Menyimpan status keberhasilan request dari server (true jika berhasil, false jika gagal)
    @SerializedName("success") val success: Boolean,
    // Menyimpan pesan informasi dari server terkait hasil request
    @SerializedName("message") val message: String,
    // Menyimpan daftar (List) objek Hewan dari key JSON "data" (default-nya daftar kosong/emptyList() agar aman dari null)
    @SerializedName("data") val data: List<Hewan> = emptyList()
)

// Model data untuk menampung respons server saat mengambil detail satu hewan (GET /hewan/:id), tambah, atau edit hewan
data class HewanDetailResponse(
    // Menyimpan status keberhasilan request (true/false)
    @SerializedName("success") val success: Boolean,
    // Menyimpan pesan informasi dari server
    @SerializedName("message") val message: String,
    // Menyimpan satu objek detail Hewan dari key JSON "data" (opsional/nullable, default null jika data tidak ditemukan)
    @SerializedName("data") val data: Hewan? = null
)

// Model data untuk menampung respons server setelah menghapus data hewan (DELETE /hewan/:id)
data class DeleteResponse(
    // Menyimpan status keberhasilan proses penghapusan (true/false)
    @SerializedName("success") val success: Boolean,
    // Menyimpan pesan konfirmasi penghapusan dari server
    @SerializedName("message") val message: String
)