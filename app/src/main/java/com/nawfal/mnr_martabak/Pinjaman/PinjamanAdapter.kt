package com.nawfal.mnr_martabak.Pinjaman

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.nawfal.mnr_martabak.R
import com.nawfal.mnr_martabak.Riwayat.formatRupiah
import com.nawfal.mnr_martabak.data.model.PinjamanModel
import com.nawfal.mnr_martabak.databinding.ItemPinjamanBinding

// Adapter: menghubungkan daftar data pinjaman (hasil READ) ke tampilan baris item_pinjaman.xml
class PinjamanAdapter(
    private val onEdit: (PinjamanModel) -> Unit,
    private val onHapus: (PinjamanModel) -> Unit
) : RecyclerView.Adapter<PinjamanAdapter.PinjamanViewHolder>() {

    private var daftar: List<PinjamanModel> = emptyList()

    class PinjamanViewHolder(val binding: ItemPinjamanBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PinjamanViewHolder {
        val binding = ItemPinjamanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PinjamanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PinjamanViewHolder, position: Int) {
        val item = daftar[position]
        with(holder.binding) {
            val warna = when (item.status) {
                "Disetujui" -> R.color.siksp_hijau_muda
                "Ditolak" -> R.color.siksp_merah
                "Lunas" -> R.color.siksp_teks_abu
                else -> R.color.siksp_kuning // Diajukan
            }
            txtStatus.text = item.status
            txtStatus.setTextColor(ContextCompat.getColor(root.context, warna))
            txtNama.text = item.namaAnggota
            txtKeterangan.text = item.keperluan.ifEmpty { "-" }
            txtJumlah.text = formatRupiah(item.jumlah)
            txtTenor.text = root.context.getString(R.string.crud_pinjaman_tenor, item.tenorBulan)
            btnEdit.setOnClickListener { onEdit(item) }
            btnHapus.setOnClickListener { onHapus(item) }
        }
    }

    override fun getItemCount(): Int = daftar.size

    fun setData(dataBaru: List<PinjamanModel>) {
        daftar = dataBaru
        notifyDataSetChanged()
    }
}
