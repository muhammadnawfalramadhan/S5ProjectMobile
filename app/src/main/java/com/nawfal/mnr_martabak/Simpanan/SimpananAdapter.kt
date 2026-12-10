package com.nawfal.mnr_martabak.Simpanan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.nawfal.mnr_martabak.Riwayat.formatRupiah
import com.nawfal.mnr_martabak.data.model.SimpananModel
import com.nawfal.mnr_martabak.databinding.ItemSimpananBinding

// Adapter: menghubungkan daftar data simpanan (hasil READ) ke tampilan baris item_simpanan.xml
class SimpananAdapter(
    private val onEdit: (SimpananModel) -> Unit,
    private val onHapus: (SimpananModel) -> Unit
) : RecyclerView.Adapter<SimpananAdapter.SimpananViewHolder>() {

    private var daftar: List<SimpananModel> = emptyList()

    class SimpananViewHolder(val binding: ItemSimpananBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SimpananViewHolder {
        val binding = ItemSimpananBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SimpananViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SimpananViewHolder, position: Int) {
        val item = daftar[position]
        with(holder.binding) {
            txtJenis.text = item.jenis
            txtNama.text = item.namaAnggota
            txtKeterangan.text = item.keterangan.ifEmpty { "-" }
            txtNominal.text = formatRupiah(item.nominal)
            btnEdit.setOnClickListener { onEdit(item) }
            btnHapus.setOnClickListener { onHapus(item) }
        }
    }

    override fun getItemCount(): Int = daftar.size

    fun setData(dataBaru: List<SimpananModel>) {
        daftar = dataBaru
        notifyDataSetChanged()
    }
}
