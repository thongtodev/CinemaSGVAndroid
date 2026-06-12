package com.example.sixcinema.Adapters
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import vn.edu.tdc.cinemasgv.Models.Phim
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemBannerTrangchuBinding

class AdapterTrangChu_Panner(val context: Context, val list: ArrayList<Phim>) :
    RecyclerView.Adapter<AdapterTrangChu_Panner.MyHolder>() {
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
        holder.binding.ivBanner.setImageResource(R.drawable.phimong)
    }

    override fun getItemCount(): Int {
        return list.size
    }
}