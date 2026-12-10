package com.nawfal.mnr_martabak.Pinjaman

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.nawfal.mnr_martabak.R
import com.nawfal.mnr_martabak.Riwayat.formatRupiah
import com.nawfal.mnr_martabak.data.api.SupabaseApiClient
import com.nawfal.mnr_martabak.data.model.PinjamanModel
import com.nawfal.mnr_martabak.databinding.ActivityPengajuanPinjamanBinding
import com.nawfal.mnr_martabak.databinding.DialogPinjamanBinding
import kotlinx.coroutines.launch
import retrofit2.Response

// Pertemuan 13: CRUD tabel mobile.pinjaman di Supabase.
// Dibuat sebagai layar terpisah supaya halaman Jadwal Angsuran (Pertemuan 11) tetap utuh.
class PengajuanPinjamanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPengajuanPinjamanBinding
    private lateinit var adapter: PinjamanAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPengajuanPinjamanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.crud_pinjaman_judul_layar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        adapter = PinjamanAdapter(
            onEdit = { tampilkanForm(it) },
            onHapus = { konfirmasiHapus(it) }
        )
        binding.rvPinjaman.layoutManager = LinearLayoutManager(this)
        binding.rvPinjaman.adapter = adapter
        binding.fabTambah.setOnClickListener { tampilkanForm(null) }

        muatData()
    }

    // ===== R = READ: ambil semua data pinjaman (GET /pinjaman) =====
    private fun muatData() {
        binding.progress.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val data = SupabaseApiClient.apiService.getPinjaman()
                adapter.setData(data)
                binding.txtKosong.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE
                binding.txtTotal.text = formatRupiah(data.sumOf { it.jumlah })
                binding.txtJumlahData.text = getString(R.string.crud_jumlah_data, data.size)
            } catch (e: Exception) {
                toast(R.string.crud_pinjaman_gagal_muat)
            } finally {
                binding.progress.visibility = View.GONE
            }
        }
    }

    // ===== C = CREATE: tambah data (POST /pinjaman) =====
    private fun tambahData(data: PinjamanModel) =
        jalankan(R.string.crud_pinjaman_sukses_tambah) {
            SupabaseApiClient.apiService.tambahPinjaman(data)
        }

    // ===== U = UPDATE: ubah data (PATCH /pinjaman?id=eq.{id}) =====
    private fun ubahData(id: Long, data: PinjamanModel) =
        jalankan(R.string.crud_pinjaman_sukses_ubah) {
            SupabaseApiClient.apiService.ubahPinjaman("eq.$id", data)
        }

    // ===== D = DELETE: hapus data (DELETE /pinjaman?id=eq.{id}) =====
    private fun hapusData(id: Long) =
        jalankan(R.string.crud_pinjaman_sukses_hapus) {
            SupabaseApiClient.apiService.hapusPinjaman("eq.$id")
        }

    // Dipakai bersama oleh Create, Update, Delete: kirim, cek hasil, lalu muat ulang daftar
    private fun jalankan(@StringRes pesanSukses: Int, aksi: suspend () -> Response<Unit>) {
        lifecycleScope.launch {
            try {
                val response = aksi()
                if (response.isSuccessful) {
                    toast(pesanSukses)
                    muatData()
                } else {
                    toast(R.string.crud_gagal_kode, response.code())
                }
            } catch (e: Exception) {
                toast(R.string.crud_gagal_koneksi)
            }
        }
    }

    // Form pop-up: item = null berarti Tambah, item berisi data berarti Ubah
    private fun tampilkanForm(item: PinjamanModel?) {
        val form = DialogPinjamanBinding.inflate(layoutInflater)
        val daftarStatus = resources.getStringArray(R.array.crud_status_pinjaman)

        if (item != null) {
            form.inputNama.setText(item.namaAnggota)
            form.inputJumlah.setText(item.jumlah.toString())
            form.inputTenor.setText(item.tenorBulan.toString())
            form.inputKeperluan.setText(item.keperluan)
            form.spinnerStatus.setSelection(daftarStatus.indexOf(item.status).coerceAtLeast(0))
        }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(if (item == null) R.string.crud_pinjaman_judul_tambah else R.string.crud_pinjaman_judul_ubah)
            .setView(form.root)
            .setNegativeButton(R.string.crud_batal, null)
            .setPositiveButton(R.string.crud_simpan, null)
            .create()

        // Tombol Simpan diatur manual supaya dialog tidak tertutup saat isian belum valid
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val nama = form.inputNama.text.toString().trim()
                val jumlah = form.inputJumlah.text.toString().toLongOrNull()
                val tenor = form.inputTenor.text.toString().toIntOrNull()
                if (nama.isEmpty() || jumlah == null || jumlah <= 0 || tenor == null || tenor <= 0) {
                    toast(R.string.crud_pinjaman_tidak_valid)
                    return@setOnClickListener
                }

                val data = PinjamanModel(
                    namaAnggota = nama,
                    jumlah = jumlah,
                    tenorBulan = tenor,
                    keperluan = form.inputKeperluan.text.toString().trim(),
                    status = form.spinnerStatus.selectedItem.toString()
                )
                val id = item?.id
                if (id == null) tambahData(data) else ubahData(id, data)
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun konfirmasiHapus(item: PinjamanModel) {
        val id = item.id ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.crud_hapus_judul)
            .setMessage(getString(R.string.crud_pinjaman_hapus_pesan, item.namaAnggota))
            .setNegativeButton(R.string.crud_batal, null)
            .setPositiveButton(R.string.crud_hapus) { _, _ -> hapusData(id) }
            .show()
    }

    private fun toast(@StringRes pesan: Int, vararg args: Any) {
        Toast.makeText(this, getString(pesan, *args), Toast.LENGTH_SHORT).show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
