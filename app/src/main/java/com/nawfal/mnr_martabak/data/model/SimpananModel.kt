package com.nawfal.mnr_martabak.data.model

import com.google.gson.annotations.SerializedName

data class SimpananModel(
    val id: Long? = null,
    @SerializedName("nama_anggota") val namaAnggota: String,
    val jenis: String,
    val nominal: Long,
    val keterangan: String,
    @SerializedName("created_at") val createdAt: String? = null
)