package vn.edu.tdc.cinemasgv.Adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import vn.edu.tdc.cinemasgv.Models.PhanLoaiVoucher
import vn.edu.tdc.cinemasgv.Models.SanPham
import vn.edu.tdc.cinemasgv.Models.Voucher
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemPhanloaiVoucherBinding
import vn.edu.tdc.cinemasgv.databinding.ItemSanPhamBinding
import vn.edu.tdc.cinemasgv.databinding.ItemVoucherBinding

class AdapterQuanLiPhanLoaiVoucher(
    private var list: List<PhanLoaiVoucher>,
    private val onItemClick: (PhanLoaiVoucher) -> Unit
) : RecyclerView.Adapter<AdapterQuanLiPhanLoaiVoucher.PhanLoaiVoucherViewHolder>() {

    inner class PhanLoaiVoucherViewHolder(val binding: ItemPhanloaiVoucherBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhanLoaiVoucherViewHolder {
        val binding = ItemPhanloaiVoucherBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PhanLoaiVoucherViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PhanLoaiVoucherViewHolder, position: Int) {
        val plvoucher = list[position]
        holder.binding.txtItemTenVoucher.text = plvoucher.tenPhanLoai
        if (plvoucher.anhPhanLoai.isNotEmpty()) {
            Glide.with(holder.itemView.context).load(plvoucher.anhPhanLoai).placeholder(R.drawable.man).into(holder.binding.imgItemVoucher)
        } else {
            holder.binding.imgItemVoucher.setImageResource(R.drawable.man)
        }

        // Click vào item để đổ ngược dữ liệu lên Form hỗ trợ Sửa/Xóa
        holder.itemView.setOnClickListener { onItemClick(plvoucher) }
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<PhanLoaiVoucher>) {
        this.list = newList
        notifyDataSetChanged()
    }
}