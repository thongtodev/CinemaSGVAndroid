package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemCuaHangLuuNiemBinding

class AdapterLuuNiem(private val context: Context, private val list: List<String>) : RecyclerView.Adapter<AdapterLuuNiem.LuuNiemHolder>() {

    private var onClickItem: onClickListenerTinTuc? = null

    fun setOnClickListenerTinTuc(onClickItem: onClickListenerTinTuc) {
        this.onClickItem = onClickItem
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LuuNiemHolder {
        val binding = ItemCuaHangLuuNiemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LuuNiemHolder(binding)
    }

    override fun onBindViewHolder(holder: LuuNiemHolder, position: Int) {
        val imgUrl = list[position]
        Glide.with(context)
            .load(imgUrl)
            .placeholder(R.drawable.sgv_item)
            .error(R.drawable.sgv_item)
            .into(holder.binding.imgItem)
    }

    override fun getItemCount(): Int = list.size

    interface onClickListenerTinTuc {
        fun onClickImage(view: View, position: Int)
    }

    // Cập nhật lại Inner Class gọn gàng và chính xác hơn
    inner class LuuNiemHolder(val binding: ItemCuaHangLuuNiemBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.imgItem.setOnClickListener { view ->
                // Dùng thuộc tính có sẵn này
                val position = adapterPosition

                if (position != RecyclerView.NO_POSITION) {
                    onClickItem?.onClickImage(view, position)
                }
            }
        }
    }
}