package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

data class Hewan(
    @SerializedName("id") val id: Int,
    @SerializedName("nama") val nama: String,
    @SerializedName("jenis") val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    @SerializedName("harga") val harga: Int,
    @SerializedName("status") val status: String = "tersedia",
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null
)

data class HewanRequest(
    @SerializedName("nama") val nama: String,
    @SerializedName("jenis") val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    @SerializedName("harga") val harga: Int,
    @SerializedName("status") val status: String = "tersedia"
)

data class HewanListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("com/example/ternakku/local/data") val data: List<Hewan> = emptyList()
)

data class HewanDetailResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("com/example/ternakku/local/data") val data: Hewan? = null
)

data class DeleteResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String
)