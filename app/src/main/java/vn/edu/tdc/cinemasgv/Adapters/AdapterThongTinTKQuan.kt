package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import vn.edu.tdc.cinemasgv.Models.District
import vn.edu.tdc.cinemasgv.databinding.ItemChonrapBinding

class AdapterThongTinTKQuan(
    private val context: Context,
    private val list: ArrayList<District>,
    private var selectedName: String,
    private val onSelected: (String) -> Unit
) : RecyclerView.Adapter<AdapterThongTinTKQuan.ViewHolder>() {

    private var selectedPosition = list.indexOfFirst { it.name == selectedName }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemChonrapBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.tvTenItem.text = item.name
        holder.binding.rbChon.isChecked = (position == selectedPosition)

        holder.itemView.setOnClickListener {
            val previous = selectedPosition
            selectedPosition = holder.adapterPosition
            
            if (previous != -1) {
                notifyItemChanged(previous)
            }
            notifyItemChanged(selectedPosition)

            onSelected(item.name)
        }
    }

    override fun getItemCount(): Int = list.size

    inner class ViewHolder(val binding: ItemChonrapBinding) : RecyclerView.ViewHolder(binding.root)
}
