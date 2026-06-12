package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.signature.ObjectKey
import vn.edu.tdc.cinemasgv.Models.PhanLoaiVoucher
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemDoiUuDaiSgvLuachonBinding

class AdapterDoiUuDaiLoaiVoucher (private val context: Context, private var list: ArrayList<PhanLoaiVoucher>) :
    RecyclerView.Adapter<AdapterDoiUuDaiLoaiVoucher.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding =
            ItemDoiUuDaiSgvLuachonBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }
    private var onItemClick: ((PhanLoaiVoucher) -> Unit)? = null

    fun setEventClick(listener: (PhanLoaiVoucher) -> Unit) {
        onItemClick = listener
    }
    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val phanLoai = list[position]
        Glide.with(context)
            .load(phanLoai.anhPhanLoai)
            .placeholder(R.drawable.man)
            .error(R.drawable.man)
            .signature(ObjectKey(System.currentTimeMillis().toString()))
            .into(holder.binding.imgDoiUuDaiLuachon)
        holder.binding.tvDoiUuDaiLuachon.text = phanLoai.tenPhanLoai
        holder.itemView.setOnClickListener {
            onItemClick?.invoke(phanLoai)
        }
    }


    override fun getItemCount(): Int {
        return list.size
    }
    fun updateData(newList: ArrayList<PhanLoaiVoucher>) {
        this.list = newList
        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: ItemDoiUuDaiSgvLuachonBinding) :
        RecyclerView.ViewHolder(binding.root)
}
