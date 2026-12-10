package com.nawfal.mnr_martabak.data.api

import com.nawfal.mnr_martabak.data.model.PinjamanModel
import com.nawfal.mnr_martabak.data.model.SimpananModel
import com.nawfal.mnr_martabak.data.model.UserModel
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseApiService {

    // ===== USERS (Register) =====
    @Headers("Content-Profile: mobile")
    @POST("users")
    suspend fun registerUser(@Body user: UserModel): Response<Unit>

    // ===== SIMPANAN =====
    @Headers("Accept-Profile: mobile")
    @GET("simpanan?order=id.desc")
    suspend fun getSimpanan(): List<SimpananModel>

    @Headers("Content-Profile: mobile")
    @POST("simpanan")
    suspend fun tambahSimpanan(@Body data: SimpananModel): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("simpanan")
    suspend fun ubahSimpanan(@Query("id") id: String, @Body data: SimpananModel): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("simpanan")
    suspend fun hapusSimpanan(@Query("id") id: String): Response<Unit>

    // ===== PINJAMAN =====
    @Headers("Accept-Profile: mobile")
    @GET("pinjaman?order=id.desc")
    suspend fun getPinjaman(): List<PinjamanModel>

    @Headers("Content-Profile: mobile")
    @POST("pinjaman")
    suspend fun tambahPinjaman(@Body data: PinjamanModel): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("pinjaman")
    suspend fun ubahPinjaman(@Query("id") id: String, @Body data: PinjamanModel): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("pinjaman")
    suspend fun hapusPinjaman(@Query("id") id: String): Response<Unit>
}