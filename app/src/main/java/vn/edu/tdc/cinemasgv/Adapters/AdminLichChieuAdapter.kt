package vn.edu.tdc.cinemasgv.Adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import vn.edu.tdc.cinemasgv.Models.LichChieu
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemLichChieuBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdminLichChieuAdapter(
    private val onEditClick: (LichChieu) -> Unit,
    private val onDeleteClick: (LichChieu) -> Unit
) : RecyclerView.Adapter<AdminLichChieuAdapter.VH>() {

    private val items = mutableListOf<LichChieu>()

    fun submitList(newItems: List<LichChieu>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    class VH(
        val binding: ItemLichChieuBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): VH {
        val binding = ItemLichChieuBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val lich = items[position]

        holder.binding.tvTenPhim.text = lich.tenPhim
        holder.binding.tvPhong.text =
            "${lich.tenPhong} • ${lich.thoiLuong} phút"

        holder.binding.tvGioBatDau.text = lich.gioBatDau
        holder.binding.tvGioKetThuc.text = lich.gioKetThuc

        val status = tinhTrangThaiHienThi(lich)

        holder.binding.tvStatus.text = status

        when (status) {
            "ĐANG CHIẾU" -> {
                holder.binding.tvStatus.setBackgroundColor(Color.parseColor("#6B1E1E"))
            }

            "SẮP CHIẾU" -> {
                holder.binding.tvStatus.setBackgroundColor(Color.parseColor("#5A4A12"))
            }

            else -> {
                holder.binding.tvStatus.setBackgroundColor(Color.parseColor("#343434"))
            }
        }

        if (lich.hinhAnhPhim.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(lich.hinhAnhPhim)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(holder.binding.imgMovie)
        } else {
            holder.binding.imgMovie.setImageResource(R.drawable.ic_launcher_background)
        }

        holder.binding.btnEdit.setOnClickListener {
            onEditClick(lich)
        }

        holder.binding.btnDelete.setOnClickListener {
            onDeleteClick(lich)
        }
    }

    override fun getItemCount(): Int = items.size

    private fun tinhTrangThaiHienThi(lich: LichChieu): String {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            .format(Date())

        if (lich.ngayChieu > today) return "SẮP CHIẾU"
        if (lich.ngayChieu < today) return "ĐÃ CHIẾU"

        val nowTime = SimpleDateFormat("HH:mm", Locale.getDefault())
            .format(Date())

        val now = timeToMinutes(nowTime)
        val start = timeToMinutes(lich.gioBatDau)
        val end = timeToMinutes(lich.gioKetThuc)

        return when {
            now in start..end -> "ĐANG CHIẾU"
            now < start -> "SẮP CHIẾU"
            else -> "ĐÃ CHIẾU"
        }
    }

    private fun timeToMinutes(time: String): Int {
        val parts = time.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return h * 60 + m
    }
}