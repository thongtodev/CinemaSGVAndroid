package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import vn.edu.tdc.cinemasgv.Models.Banner_DoiTac
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemDoitacTrangchuBinding

class AdapterTrangChu_DoiTac(val context: Context, val list: ArrayList<Banner_DoiTac>) :
    RecyclerView.Adapter<AdapterTrangChu_DoiTac.MyHolder>() {
    inner class MyHolder(val binding: ItemDoitacTrangchuBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var pos: Int = 0
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): MyHolder {
        val binding = ItemDoitacTrangchuBinding.inflate(LayoutInflater.from(context), parent, false)
        return MyHolder(binding)
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        holder.pos = position
        val dsDoiTac = list.get(position)
        Glide.with(holder.itemView.context)
            .load(dsDoiTac.hinhAnh)
            .placeholder(R.drawable.doitac1)
            .error(R.drawable.doitac1)
            .into(holder.binding.ivAnhPhim)
    }

    override fun getItemCount(): Int {
        return list.size
    }
}