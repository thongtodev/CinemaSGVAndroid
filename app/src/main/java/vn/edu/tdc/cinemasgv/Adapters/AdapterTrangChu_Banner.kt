package com.example.cinemasgv.Adapters
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import vn.edu.tdc.cinemasgv.Models.Banner_DoiTac
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemBannerTrangchuBinding

class AdapterTrangChu_Banner(val context: Context, val list: ArrayList<Banner_DoiTac>) :
    RecyclerView.Adapter<AdapterTrangChu_Banner.MyHolder>() {
    inner class MyHolder(val binding: ItemBannerTrangchuBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var pos: Int = 0
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): MyHolder {
        val binding = ItemBannerTrangchuBinding.inflate(LayoutInflater.from(context), parent, false)
        return MyHolder(binding)
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        holder.pos = position
        val dsBanner = list.get(position)
        Glide.with(holder.itemView.context)
            .load(dsBanner.hinhAnh) // đây là URL
            .placeholder(R.drawable.member79) // ảnh tạm (nếu có)
            .error(R.drawable.member79) // ảnh lỗi (nếu có)
            .into(holder.binding.ivBanner)
    }

    override fun getItemCount(): Int {
        return list.size
    }
}