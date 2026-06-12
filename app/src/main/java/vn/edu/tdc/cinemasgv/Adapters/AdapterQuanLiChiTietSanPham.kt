package vn.edu.tdc.cinemasgv.Adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import vn.edu.tdc.cinemasgv.Models.ChiTietSanPham
import vn.edu.tdc.cinemasgv.Models.SanPham
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemChiTietSanPhamBinding
import vn.edu.tdc.cinemasgv.databinding.ItemSanPhamBinding

class AdapterQuanLiChiTietSanPham(
    private var list: List<ChiTietSanPham>,
    private val onItemClick: (ChiTietSanPham) -> Unit
) : RecyclerView.Adapter<AdapterQuanLiChiTietSanPham.ChiTietSanPhamViewHolder>() {

    inner class ChiTietSanPhamViewHolder(val binding: ItemChiTietSanPhamBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChiTietSanPhamViewHolder {
        val binding = ItemChiTietSanPhamBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ChiTietSanPhamViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChiTietSanPhamViewHolder, position: Int) {
        val ctsp = list[position]
        holder.binding.txtItemTenChiTietSP.text = ctsp.tenSP
        holder.binding.txtItemChatLieuSP.text = ctsp.chuy

        if (ctsp.anhSP.isNotEmpty()) {
            Glide.with(holder.itemView.context).load(ctsp.anhSP).placeholder(R.drawable.man).into(holder.binding.imgItemChiTietSanPham)
        } else {
            holder.binding.imgItemChiTietSanPham.setImageResource(R.drawable.man)
        }

        // Click vào item để đổ ngược dữ liệu lên Form hỗ trợ Sửa/Xóa
        holder.itemView.setOnClickListener { onItemClick(ctsp) }
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<ChiTietSanPham>) {
        this.list = newList
        notifyDataSetChanged()
    }
}