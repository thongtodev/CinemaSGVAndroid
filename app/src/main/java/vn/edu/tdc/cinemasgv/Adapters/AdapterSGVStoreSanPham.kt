package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.signature.ObjectKey
import vn.edu.tdc.cinemasgv.Models.SanPham
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemSgvStoreVatphamBinding

class AdapterSGVStoreSanPham (private val context: Context, private var list: ArrayList<SanPham>) :
    RecyclerView.Adapter<AdapterSGVStoreSanPham.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding =
            ItemSgvStoreVatphamBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }
    private var onItemClick: ((SanPham) -> Unit)? = null

    fun setEventClick(listener: (SanPham) -> Unit) {
        onItemClick = listener
    }
    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val sanpham = list[position]
        Glide.with(context)
            .load(sanpham.anhSP)
            .placeholder(R.drawable.man)
            .error(R.drawable.man)
            .signature(ObjectKey(System.currentTimeMillis().toString()))
            .into(holder.binding.imgSgvStoreSanpham)
        holder.binding.tbSgvStoreTensanpham.text = sanpham.tenSP
        holder.binding.tbSgvStoreGiasanpham.text = String.format("%,d đ", sanpham.gia)
        holder.itemView.setOnClickListener {
            onItemClick?.invoke(sanpham)
        }
    }


    override fun getItemCount(): Int {
        return list.size
    }
    fun updateData(newList: ArrayList<SanPham>) {
        this.list = newList
        notifyDataSetChanged() 
    }

    inner class ViewHolder(val binding: ItemSgvStoreVatphamBinding) :
        RecyclerView.ViewHolder(binding.root)
}
