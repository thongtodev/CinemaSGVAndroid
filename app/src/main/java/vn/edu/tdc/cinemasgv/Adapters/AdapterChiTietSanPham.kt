package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import vn.edu.tdc.cinemasgv.Models.ChiTietSanPham
import vn.edu.tdc.cinemasgv.databinding.ItemChitietSanphamThongtinsanphamBinding

class AdapterChiTietSanPham (private val context: Context, private var list: List<ChiTietSanPham>) :
    RecyclerView.Adapter<AdapterChiTietSanPham.ViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemChitietSanphamThongtinsanphamBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.tvChitietSanphamTenchitietsanpham.text = item.tenSP
        holder.binding.tvChitietSanphamDungtichchitietsanpham.text = item.dungtichkichthuoc
        holder.binding.tvChitietSanphamChatlieuchitietsanpham.text = item.chatlieu
        if (item.chuy != null){
            holder.binding.tvChitietSanphamChuychitietsanpham.text = item.chuy
        }

    }

    override fun getItemCount(): Int = list.size

    inner class ViewHolder(val binding: ItemChitietSanphamThongtinsanphamBinding) :
        RecyclerView.ViewHolder(binding.root)
}
