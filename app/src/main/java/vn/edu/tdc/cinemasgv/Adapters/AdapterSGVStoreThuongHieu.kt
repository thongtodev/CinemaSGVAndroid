package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import vn.edu.tdc.cinemasgv.databinding.ItemSgvStoreThuonghieuBinding

class AdapterSGVStoreThuongHieu(private val context: Context, private val list: List<Int>) :
    RecyclerView.Adapter<AdapterSGVStoreThuongHieu.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding =
            ItemSgvStoreThuonghieuBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        holder.pos = position
        holder.binding.imgSgvStoreThuonghieu.setImageResource(list[position])
    }


    override fun getItemCount(): Int {
        return list.count()
    }

    inner class ViewHolder(val binding: ItemSgvStoreThuonghieuBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var pos: Int = 0
    }
}