package com.nawfal.mnr_martabak

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.nawfal.mnr_martabak.data.api.SupabaseApiClient
import com.nawfal.mnr_martabak.data.model.UserModel
import com.nawfal.mnr_martabak.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch
import java.security.MessageDigest

// Quiz Soal 2 + Pertemuan 13: halaman Registrasi, data juga di-INSERT ke tabel users (Supabase)
class RegisterActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_EMAIL = "extra_email"
    }

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Email otomatis terisi dari halaman Gmail dan tidak bisa diubah (enabled=false di XML)
        val email = intent.getStringExtra(EXTRA_EMAIL).orEmpty()
        binding.inputEmail.setText(email)

        binding.btnRegistrasi.setOnClickListener {
            val nama = binding.inputNama.text.toString().trim()
            val username = binding.inputUsername.text.toString().trim()
            val password = binding.inputPassword.text.toString().trim()

            val pesanError = when {
                nama.isEmpty() || email.isEmpty() || username.isEmpty() || password.isEmpty() ->
                    getString(R.string.semua_wajib_diisi)
                password.length < 6 -> getString(R.string.password_min_6)
                username.contains(" ") -> getString(R.string.username_tanpa_spasi)
                else -> null
            }

            if (pesanError != null) {
                tampilkanDialog(pesanError)
                return@setOnClickListener
            }

            kirimKeSupabase(nama, email, username, password)
        }
    }

    // C = CREATE: INSERT ke tabel users lewat REST API (POST)
    private fun kirimKeSupabase(nama: String, email: String, username: String, password: String) {
        binding.btnRegistrasi.isEnabled = false
        lifecycleScope.launch {
            try {
                val user = UserModel(
                    namaLengkap = nama,
                    email = email,
                    username = username,
                    password = hashPassword(password)
                )
                val response = SupabaseApiClient.apiService.registerUser(user)
                when {
                    response.isSuccessful -> simpanLokalLaluLanjut(nama, email, username, password)
                    response.code() == 409 -> tampilkanDialog(getString(R.string.username_sudah_dipakai))
                    else -> tampilkanDialog(getString(R.string.registrasi_gagal_kode, response.code()))
                }
            } catch (e: Exception) {
                tampilkanDialog(getString(R.string.gagal_koneksi))
            } finally {
                binding.btnRegistrasi.isEnabled = true
            }
        }
    }

    // Bagian lama Pertemuan 8: simpan ke SharedPreferences lalu buka halaman sukses
    private fun simpanLokalLaluLanjut(nama: String, email: String, username: String, password: String) {
        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putString("reg_nama", nama)
        editor.putString("reg_email", email)
        editor.putString("reg_username", username)
        editor.putString("reg_password", password)
        editor.apply()

        val intent = Intent(this, RegisterSuccessActivity::class.java)
        intent.putExtra(RegisterSuccessActivity.EXTRA_NAMA, nama)
        intent.putExtra(RegisterSuccessActivity.EXTRA_USERNAME, username)
        startActivity(intent)
        finish()
    }

    private fun tampilkanDialog(pesan: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.registrasi_gagal))
            .setMessage(pesan)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    // Password diubah jadi kode acak SHA-256 (hash) sebelum dikirim ke database
    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}