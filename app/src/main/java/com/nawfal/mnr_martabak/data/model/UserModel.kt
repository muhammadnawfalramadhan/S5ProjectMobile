package com.nawfal.mnr_martabak.data.model

import com.google.gson.annotations.SerializedName

data class UserModel(
    val id: Long? = null,
    @SerializedName("nama_lengkap") val namaLengkap: String,
    val email: String,
    val username: String,
    val password: String,
    @SerializedName("created_at") val createdAt: String? = null
)