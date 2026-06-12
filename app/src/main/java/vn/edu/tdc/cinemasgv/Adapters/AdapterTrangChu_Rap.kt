package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import vn.edu.tdc.cinemasgv.Models.CinemaCluster
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemRapTrangchuBinding

class AdapterTrangChu_Rap(val context: Context, val list: ArrayList<CinemaCluster>) :
    RecyclerView.Adapter<AdapterTrangChu_Rap.MyHolder>() {
    private var onClickItem: onClickListenerPhim? = null
    fun setOnClickListenerPhim(onClickItem: onClickListenerPhim) {
        this.onClickItem = onClickItem
    }

    inner class MyHolder(val binding: ItemRapTrangchuBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var pos: Int = 0
        val onClick = View.OnClickListener { view: View? ->
            when {
                view?.id == R.id.ivAnhPhim -> {
                    onClickItem?.onCLickImage(view, pos)
                } else ->{
                    onClickItem?.onClickXemLich(binding.root, pos)
                }
            }
        }
        init {
                binding.ivAnhRap.setOnClickListener(onClick)
                binding.btnXemLich.setOnClickListener(onClick)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): MyHolder {
        val binding = ItemRapTrangchuBinding.inflate(LayoutInflater.from(context), parent, false)
        return MyHolder(binding)
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        holder.pos = position
        val dsRap = list.get(position)
        holder.binding.tvAddress.text = dsRap.diaChi
        holder.binding.tvPhone.text = dsRap.hotline
        Glide.with(holder.itemView.context)
            .load(dsRap.hinhAnh) // đây là URL
            .placeholder(R.drawable.doitac1) // ảnh tạm (nếu có)
            .error(R.drawable.doitac1) // ảnh lỗi (nếu có)
            .into(holder.binding.ivAnhRap)

    }

    override fun getItemCount(): Int {
        return list.size
    }

    interface onClickListenerPhim {
        fun onCLickImage(view: View, position: Int)
        fun onClickXemLich(view: View, position: Int)
    }
}
