package com.nawfal.mnr_martabak.data.model

import com.google.gson.annotations.SerializedName

data class PinjamanModel(
    val id: Long? = null,
    @SerializedName("nama_anggota") val namaAnggota: String,
    val jumlah: Long,
    @SerializedName("tenor_bulan") val tenorBulan: Int,
    val keperluan: String,
    val status: String,
    @SerializedName("created_at") val createdAt: String? = null
)