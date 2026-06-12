package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemSgvStoreNgayBinding

class AdapterSGVStoreChonRap(private val context: Context, private var list: List<String>) :
    RecyclerView.Adapter<AdapterSGVStoreChonRap.ViewHolder>() {

    private var onItemClick: eventClick? = null
    private var selectedPosition = 0

    fun setEventClick(onItemClick: eventClick) {
        this.onItemClick = onItemClick
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSgvStoreNgayBinding.inflate(LayoutInflater.from(context), parent, false)
        val layoutParams = binding.root.layoutParams
        layoutParams.width = parent.measuredWidth / 7
        binding.root.layoutParams = layoutParams
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val dateParts = list[position].split(", ")
        
        if (position == 0) {
            holder.binding.itemSgvStoreNgayTvThu.text = "Hôm Nay"
        } else {
            holder.binding.itemSgvStoreNgayTvThu.text = dateParts[0]
        }
        holder.binding.itemSgvStoreNgayTvNgay.text = dateParts[1].split("/")[0]

        val colorActive = Color.parseColor("#F56754")
        val colorInactive = Color.parseColor("#877878")

        if (position == 0) {
            holder.binding.itemSgvStoreNgayTvThu.setTextColor(colorActive)
        } else {
            holder.binding.itemSgvStoreNgayTvThu.setTextColor(colorInactive)
        }

        if (selectedPosition == position) {
            holder.binding.itemSgvStoreNgayTvNgay.background = ContextCompat.getDrawable(context, R.drawable.bg_item_cgv_store_ngay)
            holder.binding.itemSgvStoreNgayTvNgay.setTextColor(Color.WHITE)
        } else {
            holder.binding.itemSgvStoreNgayTvNgay.background = null
            holder.binding.itemSgvStoreNgayTvNgay.setTextColor(colorInactive)
        }

        holder.itemView.setOnClickListener {
            val previousSelected = selectedPosition
            selectedPosition = holder.adapterPosition
            notifyItemChanged(previousSelected)
            notifyItemChanged(selectedPosition)
            onItemClick?.ItemClick(it, position)
        }
    }

    override fun getItemCount(): Int = list.size

    inner class ViewHolder(val binding: ItemSgvStoreNgayBinding) :
        RecyclerView.ViewHolder(binding.root)

    interface eventClick {
        fun ItemClick(view: View, pos: Int)
    }
}
