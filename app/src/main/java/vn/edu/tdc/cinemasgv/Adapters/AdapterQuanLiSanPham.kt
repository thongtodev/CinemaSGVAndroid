package vn.edu.tdc.cinemasgv.Adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import vn.edu.tdc.cinemasgv.Models.SanPham
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemSanPhamBinding

class AdapterQuanLiSanPham(
    private var list: List<SanPham>,
    private val onItemClick: (SanPham) -> Unit
) : RecyclerView.Adapter<AdapterQuanLiSanPham.SanPhamViewHolder>() {

    inner class SanPhamViewHolder(val binding: ItemSanPhamBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SanPhamViewHolder {
        val binding = ItemSanPhamBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SanPhamViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SanPhamViewHolder, position: Int) {
        val sp = list[position]
        holder.binding.txtItemTenSP.text = sp.tenSP
        holder.binding.txtItemGiaSP.text = "${sp.gia} đ"

        if (sp.anhSP.isNotEmpty()) {
            Glide.with(holder.itemView.context).load(sp.anhSP).placeholder(R.drawable.man).into(holder.binding.imgItemSanPham)
        } else {
            holder.binding.imgItemSanPham.setImageResource(R.drawable.man)
        }

        // Click vào item để đổ ngược dữ liệu lên Form hỗ trợ Sửa/Xóa
        holder.itemView.setOnClickListener { onItemClick(sp) }
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<SanPham>) {
        this.list = newList
        notifyDataSetChanged()
    }
}