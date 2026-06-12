package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import vn.edu.tdc.cinemasgv.Models.UuDai
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemUudaiTrangchuBinding

class AdapterTrangChu_UuDai(val context: Context, val list: ArrayList<UuDai>) :
    RecyclerView.Adapter<AdapterTrangChu_UuDai.MyHolder>() {
    inner class MyHolder(val binding: ItemUudaiTrangchuBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var pos: Int = 0
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): MyHolder {
        val binding = ItemUudaiTrangchuBinding.inflate(LayoutInflater.from(context), parent, false)
        return MyHolder(binding)
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        holder.pos = position
        val dsDoiTac = list.get(position)
        Glide.with(holder.itemView.context)
            .load(dsDoiTac.hinhAnh) // đây là URL
            .placeholder(R.drawable.doitac1) // ảnh tạm (nếu có)
            .error(R.drawable.doitac1) // ảnh lỗi (nếu có)
            .into(holder.binding.ivUuDai)
        holder.binding.tvTieuDe.text = dsDoiTac.tieuDe
    }

    override fun getItemCount(): Int {
        return list.size
    }
}
