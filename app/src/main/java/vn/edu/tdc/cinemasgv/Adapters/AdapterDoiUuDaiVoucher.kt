package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.signature.ObjectKey
import vn.edu.tdc.cinemasgv.Models.Voucher
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemDoiUuDaiSgvVoucherBinding

class AdapterDoiUuDaiVoucher (private val context: Context, private var list: ArrayList<Voucher>) :
    RecyclerView.Adapter<AdapterDoiUuDaiVoucher.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding =
            ItemDoiUuDaiSgvVoucherBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }
    private var onItemClick: ((Voucher) -> Unit)? = null

    fun setEventClick(listener: (Voucher) -> Unit) {
        onItemClick = listener
    }
    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val voucher = list[position]
        Glide.with(context)
            .load(voucher.anhVoucher)
            .placeholder(R.drawable.man)
            .error(R.drawable.man)
            .signature(ObjectKey(System.currentTimeMillis().toString()))
            .into(holder.binding.imgDoiUuDaiVoucher)
        holder.binding.tvDoiUuDaiVoucherThuonghieu.text = voucher.thuonghieu
        holder.binding.tvDoiUuDaiVoucherTen.text = voucher.tenVoucher
        holder.binding.tvDoiUuDaiVoucherDiem.text = voucher.diemChi.toString()
        holder.itemView.setOnClickListener {
            onItemClick?.invoke(voucher)
        }
    }


    override fun getItemCount(): Int {
        return list.size
    }
    fun updateData(newList: ArrayList<Voucher>) {
        this.list = newList
        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: ItemDoiUuDaiSgvVoucherBinding) :
        RecyclerView.ViewHolder(binding.root)
}
