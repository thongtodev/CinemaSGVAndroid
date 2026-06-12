package vn.edu.tdc.cinemasgv.Adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import vn.edu.tdc.cinemasgv.Models.PhongChieu
import vn.edu.tdc.cinemasgv.databinding.ItemPhongChieuBinding

class PhongChieuAdapter(
    private val onDetailClick: (PhongChieu) -> Unit,
    private val onEditClick: (PhongChieu) -> Unit,
    private val onStatusClick: (PhongChieu) -> Unit
) : RecyclerView.Adapter<PhongChieuAdapter.VH>() {

    private val items = mutableListOf<PhongChieu>()

    fun submitList(newItems: List<PhongChieu>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    class VH(
        val binding: ItemPhongChieuBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): VH {
        val binding = ItemPhongChieuBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val phong = items[position]

        holder.binding.tvTenPhong.text = phong.tenPhong.ifEmpty { phong.maPhong }
        holder.binding.tvSucChua.text = "Capacity: ${phong.soGhe} ghế"

        bindTrangThai(holder, phong)

        holder.binding.btnDetail.setOnClickListener {
            onDetailClick(phong)
        }

        holder.binding.btnEdit.setOnClickListener {
            if (phong.trangThai == "Đã ẩn") {
                return@setOnClickListener
            }

            onEditClick(phong)
        }

        holder.binding.tvTrangThai.setOnClickListener {
            onStatusClick(phong)
        }
    }

    private fun bindTrangThai(
        holder: VH,
        phong: PhongChieu
    ) {
        when (phong.trangThai) {
            "Đang hoạt động" -> {
                holder.binding.tvTrangThai.text = "● ĐANG HOẠT ĐỘNG"
                holder.binding.tvTrangThai.setBackgroundColor(Color.parseColor("#B00000"))

                holder.binding.btnEdit.isEnabled = true
                holder.binding.btnEdit.alpha = 1f
                holder.binding.btnEdit.text = "Chỉnh sửa"
            }

            "Bảo trì" -> {
                holder.binding.tvTrangThai.text = "⚠ BẢO TRÌ"
                holder.binding.tvTrangThai.setBackgroundColor(Color.parseColor("#6A5200"))

                holder.binding.btnEdit.isEnabled = true
                holder.binding.btnEdit.alpha = 1f
                holder.binding.btnEdit.text = "Chỉnh sửa"
            }

            "Ngừng hoạt động" -> {
                holder.binding.tvTrangThai.text = "■ NGỪNG HOẠT ĐỘNG"
                holder.binding.tvTrangThai.setBackgroundColor(Color.parseColor("#4A4A4A"))

                holder.binding.btnEdit.isEnabled = false
                holder.binding.btnEdit.alpha = 0.5f
                holder.binding.btnEdit.text = "Khóa"
            }

            "Đã ẩn" -> {
                holder.binding.tvTrangThai.text = "ẨN"
                holder.binding.tvTrangThai.setBackgroundColor(Color.parseColor("#2A2A2A"))

                holder.binding.btnEdit.isEnabled = false
                holder.binding.btnEdit.alpha = 0.5f
                holder.binding.btnEdit.text = "Khóa"
            }

            else -> {
                holder.binding.tvTrangThai.text = phong.trangThai
                holder.binding.tvTrangThai.setBackgroundColor(Color.parseColor("#3A3A3A"))
            }
        }
    }

    override fun getItemCount(): Int = items.size
}