package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import vn.edu.tdc.cinemasgv.R
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import vn.edu.tdc.cinemasgv.databinding.ItemQuaLuuNiemBinding

class AdapterInfoFilm(private val context: Context, private val list: List<String>) : RecyclerView.Adapter<AdapterInfoFilm.InfoFilmHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        position: Int
    ): InfoFilmHolder {
        val binding = ItemQuaLuuNiemBinding.inflate(LayoutInflater.from(context), parent,false)
        return InfoFilmHolder(binding)
    }

    private var onClickItem: onClickListenerTinTuc? = null

    fun setOnClickListenerTinTuc(onClickItem: onClickListenerTinTuc) {
        this.onClickItem = onClickItem
    }

    override fun onBindViewHolder(
        holder: InfoFilmHolder,
        position: Int
    ) {
        val img = list[position]

        Glide.with(context)
            .load(img)
            .placeholder(R.drawable.sgv_item) // Ảnh hiện trong lúc chờ tải
            .into(holder.binding.imgItem)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    inner class InfoFilmHolder(val binding: ItemQuaLuuNiemBinding) : RecyclerView.ViewHolder(binding.root) {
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

    interface onClickListenerTinTuc {
        fun onClickImage(view: View, position: Int)
    }
}