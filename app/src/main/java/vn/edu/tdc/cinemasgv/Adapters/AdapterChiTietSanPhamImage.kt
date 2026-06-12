package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import vn.edu.tdc.cinemasgv.databinding.ItemChitietSanphamImageBinding

class AdapterChiTietSanPhamImage (private val context: Context, private val list: List<Int>) :
    RecyclerView.Adapter<AdapterChiTietSanPhamImage.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding =
            ItemChitietSanphamImageBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        holder.binding.imgItemChitietSanpham.setImageResource(list[position])
    }

    override fun getItemCount(): Int {
        return list.size
    }

    inner class ViewHolder(val binding: ItemChitietSanphamImageBinding) :
        RecyclerView.ViewHolder(binding.root)
}