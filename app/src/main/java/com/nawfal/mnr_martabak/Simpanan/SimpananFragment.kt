package com.nawfal.mnr_martabak.Simpanan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.nawfal.mnr_martabak.R
import com.nawfal.mnr_martabak.Riwayat.formatRupiah
import com.nawfal.mnr_martabak.data.api.SupabaseApiClient
import com.nawfal.mnr_martabak.data.model.SimpananModel
import com.nawfal.mnr_martabak.databinding.DialogSimpananBinding
import com.nawfal.mnr_martabak.databinding.FragmentSimpananBinding
import kotlinx.coroutines.launch
import retrofit2.Response

// Pertemuan 13: CRUD tabel mobile.simpanan di Supabase
class SimpananFragment : Fragment() {

    private var _binding: FragmentSimpananBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: SimpananAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSimpananBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val activity = requireActivity() as AppCompatActivity
        activity.setSupportActionBar(binding.toolbar)
        activity.supportActionBar?.title = getString(R.string.menu_simpanan)

        adapter = SimpananAdapter(
            onEdit = { tampilkanForm(it) },
            onHapus = { konfirmasiHapus(it) }
        )
        binding.rvSimpanan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSimpanan.adapter = adapter
        binding.fabTambah.setOnClickListener { tampilkanForm(null) }

        muatData()
    }

    // ===== R = READ: ambil semua data simpanan (GET /simpanan) =====
    private fun muatData() {
        binding.progress.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val data = SupabaseApiClient.apiService.getSimpanan()
                adapter.setData(data)
                binding.txtKosong.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE
                binding.txtTotal.text = formatRupiah(data.sumOf { it.nominal })
                binding.txtJumlahData.text = getString(R.string.crud_jumlah_data, data.size)
            } catch (e: Exception) {
                toast(R.string.crud_simpanan_gagal_muat)
            } finally {
                _binding?.progress?.visibility = View.GONE
            }
        }
    }

    // ===== C = CREATE: tambah data (POST /simpanan) =====
    private fun tambahData(data: SimpananModel) =
        jalankan(R.string.crud_simpanan_sukses_tambah) {
            SupabaseApiClient.apiService.tambahSimpanan(data)
        }

    // ===== U = UPDATE: ubah data (PATCH /simpanan?id=eq.{id}) =====
    private fun ubahData(id: Long, data: SimpananModel) =
        jalankan(R.string.crud_simpanan_sukses_ubah) {
            SupabaseApiClient.apiService.ubahSimpanan("eq.$id", data)
        }

    // ===== D = DELETE: hapus data (DELETE /simpanan?id=eq.{id}) =====
    private fun hapusData(id: Long) =
        jalankan(R.string.crud_simpanan_sukses_hapus) {
            SupabaseApiClient.apiService.hapusSimpanan("eq.$id")
        }

    // Dipakai bersama oleh Create, Update, Delete: kirim, cek hasil, lalu muat ulang daftar
    private fun jalankan(@StringRes pesanSukses: Int, aksi: suspend () -> Response<Unit>) {
        viewLifecycleOwner.lifecycleScope.launch {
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
    private fun tampilkanForm(item: SimpananModel?) {
        val form = DialogSimpananBinding.inflate(layoutInflater)
        val daftarJenis = resources.getStringArray(R.array.crud_jenis_simpanan)

        if (item != null) {
            form.inputNama.setText(item.namaAnggota)
            form.spinnerJenis.setSelection(daftarJenis.indexOf(item.jenis).coerceAtLeast(0))
            form.inputNominal.setText(item.nominal.toString())
            form.inputKeterangan.setText(item.keterangan)
        }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (item == null) R.string.crud_simpanan_judul_tambah else R.string.crud_simpanan_judul_ubah)
            .setView(form.root)
            .setNegativeButton(R.string.crud_batal, null)
            .setPositiveButton(R.string.crud_simpan, null)
            .create()

        // Tombol Simpan diatur manual supaya dialog tidak tertutup saat isian belum valid
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val nama = form.inputNama.text.toString().trim()
                val nominal = form.inputNominal.text.toString().toLongOrNull()
                if (nama.isEmpty() || nominal == null || nominal <= 0) {
                    toast(R.string.crud_simpanan_tidak_valid)
                    return@setOnClickListener
                }

                val data = SimpananModel(
                    namaAnggota = nama,
                    jenis = form.spinnerJenis.selectedItem.toString(),
                    nominal = nominal,
                    keterangan = form.inputKeterangan.text.toString().trim()
                )
                val id = item?.id
                if (id == null) tambahData(data) else ubahData(id, data)
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun konfirmasiHapus(item: SimpananModel) {
        val id = item.id ?: return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.crud_hapus_judul)
            .setMessage(getString(R.string.crud_simpanan_hapus_pesan, item.jenis, item.namaAnggota))
            .setNegativeButton(R.string.crud_batal, null)
            .setPositiveButton(R.string.crud_hapus) { _, _ -> hapusData(id) }
            .show()
    }

    private fun toast(@StringRes pesan: Int, vararg args: Any) {
        val ctx = context ?: return
        Toast.makeText(ctx, ctx.getString(pesan, *args), Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
