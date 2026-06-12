package vn.edu.tdc.cinemasgv.Adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import vn.edu.tdc.cinemasgv.Models.SanPham
import vn.edu.tdc.cinemasgv.Models.Voucher
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemSanPhamBinding
import vn.edu.tdc.cinemasgv.databinding.ItemVoucherBinding

class AdapterQuanLiVoucher(
    private var list: List<Voucher>,
    private val onItemClick: (Voucher) -> Unit
) : RecyclerView.Adapter<AdapterQuanLiVoucher.VoucherViewHolder>() {

    inner class VoucherViewHolder(val binding: ItemVoucherBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VoucherViewHolder {
        val binding = ItemVoucherBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VoucherViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VoucherViewHolder, position: Int) {
        val voucher = list[position]
        holder.binding.txtItemTenVoucher.text = voucher.tenVoucher
        holder.binding.txtItemDiem.text = "${voucher.diemChi} đ"

        if (voucher.anhVoucher.isNotEmpty()) {
            Glide.with(holder.itemView.context).load(voucher.anhVoucher).placeholder(R.drawable.man).into(holder.binding.imgItemVoucher)
        } else {
            holder.binding.imgItemVoucher.setImageResource(R.drawable.man)
        }

        // Click vào item để đổ ngược dữ liệu lên Form hỗ trợ Sửa/Xóa
        holder.itemView.setOnClickListener { onItemClick(voucher) }
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<Voucher>) {
        this.list = newList
        notifyDataSetChanged()
    }
}