package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import vn.edu.tdc.cinemasgv.Models.Phim
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemPhimTrangchuBinding

class AdapterTrangChu_Menu(val context: Context, val list: ArrayList<Phim>) :
    RecyclerView.Adapter<AdapterTrangChu_Menu.MyHolder>() {
    private var onClickItem: onClickListenerPhim? = null
    fun setOnClickListenerPhim(onClickItem: onClickListenerPhim) {
        this.onClickItem = onClickItem
    }

    inner class MyHolder(val binding: ItemPhimTrangchuBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var pos: Int = 0
        val onClick = View.OnClickListener { view: View? ->
            when {
                view?.id == R.id.ivAnhPhim -> {
                    onClickItem?.onCLickImage(view, pos)
                } else ->{
                    onClickItem?.onClickDatVe(binding.root, pos)
                }
            }
        }
        init {
                binding.ivAnhPhim.setOnClickListener(onClick)
                binding.btnDatVe.setOnClickListener(onClick)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): MyHolder {
        val binding = ItemPhimTrangchuBinding.inflate(LayoutInflater.from(context), parent, false)
        return MyHolder(binding)
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        holder.pos = position
        val dsPhim = list.get(position)
        holder.binding.ivAnhPhim.setImageResource(R.drawable.p1)
        holder.binding.tvTenPhim.text = dsPhim.tenPhim
        holder.binding.tvNgayKhoiChieu.text = dsPhim.ngayKhoiChieu
        holder.binding.tvTuoi.text = "18T"
    }

    override fun getItemCount(): Int {
        return list.size
    }

    interface onClickListenerPhim {
        fun onCLickImage(view: View, position: Int)
        fun onClickDatVe(view: View, position: Int)
    }
}
