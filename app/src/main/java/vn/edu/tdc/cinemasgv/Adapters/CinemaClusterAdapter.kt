package vn.edu.tdc.cinemasgv.Adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import vn.edu.tdc.cinemasgv.Models.CinemaCluster
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemCinemaClusterBinding

class CinemaClusterAdapter(
    private val onManageRoomClick: (CinemaCluster) -> Unit,
    private val onEditClick: (CinemaCluster) -> Unit,
    private val onDeleteClick: (CinemaCluster) -> Unit,
    private val onStatusClick: (CinemaCluster) -> Unit
) : RecyclerView.Adapter<CinemaClusterAdapter.VH>() {

    private val items = mutableListOf<CinemaCluster>()

    fun submitList(newItems: List<CinemaCluster>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    class VH(
        val binding: ItemCinemaClusterBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): VH {
        val binding = ItemCinemaClusterBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return VH(binding)
    }

    override fun onBindViewHolder(
        holder: VH,
        position: Int
    ) {
        val cinema = items[position]

        holder.binding.tvCinemaName.text = cinema.tenCumRap
        holder.binding.tvAddress.text = cinema.diaChi

        holder.binding.tvDistrict.text =
            "Khu vực: ${cinema.tenQuan}, ${cinema.tenKhuVuc}"

        holder.binding.tvHotline.text =
            "Hotline: ${cinema.hotline}"

        holder.binding.tvRoomCount.text =
            "${cinema.soPhong} phòng chiếu"

        holder.binding.tvStatus.text =
            when (cinema.trangThai) {
                "Đang hoạt động" -> "● Hoạt động"
                "Bảo trì" -> "⚠ Bảo trì"
                "Ngừng hoạt động" -> "■ Ngừng hoạt động"
                "Đã ẩn" -> "Ẩn"
                else -> cinema.trangThai
            }

        holder.binding.tvStatus.setOnClickListener {
            onStatusClick(cinema)
        }

        if (cinema.hinhAnh.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(cinema.hinhAnh)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(holder.binding.imgCumRap)
        } else {
            holder.binding.imgCumRap.setImageResource(R.drawable.ic_launcher_background)
        }

        holder.binding.btnManageRoom.setOnClickListener {
            onManageRoomClick(cinema)
        }

        holder.binding.btnEdit.setOnClickListener {
            onEditClick(cinema)
        }

        holder.binding.btnDelete.setOnClickListener {
            onDeleteClick(cinema)
        }

        val canManage = cinema.trangThai == "Đang hoạt động"
        holder.binding.btnManageRoom.isEnabled = canManage
        holder.binding.btnManageRoom.alpha = if (canManage) 1f else 0.5f
    }

    override fun getItemCount(): Int = items.size
}