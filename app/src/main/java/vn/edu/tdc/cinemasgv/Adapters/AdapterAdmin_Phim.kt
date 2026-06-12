package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import vn.edu.tdc.cinemasgv.Models.Phim
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemPhimAdminBinding

class AdapterAdmin_Phim(val context: Context, val dsPhim: ArrayList<Phim>): RecyclerView.Adapter<AdapterAdmin_Phim.MyHolder>() {
    private var onClickItem: onClickListenerPhim? = null
    fun setOnClickListenerPhim(onClickItem: onClickListenerPhim) {
        this.onClickItem = onClickItem
    }
    override fun onCreateViewHolder(parent: ViewGroup, position: Int): MyHolder {
        val binding = ItemPhimAdminBinding.inflate(LayoutInflater.from(context),parent,false)
        return MyHolder(binding)
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        holder.pos = position
        val phim = dsPhim.get(position)
        Glide.with(holder.itemView.context)
            .load(phim.hinhAnh) // đây là URL
            .placeholder(R.drawable.p01) // ảnh tạm (nếu có)
            .error(R.drawable.p01) // ảnh lỗi (nếu có)
            .into(holder.binding.ivAnhPhim)
        holder.binding.tvTenPhim.text = phim.tenPhim
        holder.binding.tvTheLoai.text = phim.theLoai.joinToString(", ")
        holder.binding.tvNgayChieu.text = phim.ngayKhoiChieu
        holder.binding.tvThoiLuong.text = phim.thoiLuong.toString() + " phút"
        holder.binding.tvDienVien.text = phim.dienVien.joinToString(", ")
    }

    override fun getItemCount(): Int {
        return dsPhim.size
    }

    inner class MyHolder(val binding: ItemPhimAdminBinding): RecyclerView.ViewHolder(binding.root){
        var pos: Int = 0
        val onClick = View.OnClickListener { view: View? ->
            when {
                view?.id == R.id.ivAnhPhim -> {
                    onClickItem?.onCLickImage(view, pos)
                } else ->{
                onClickItem?.onClickButtonNext(binding.root, pos)
            }
            }
        }
        init {
            binding.ivAnhPhim.setOnClickListener(onClick)
            binding.btnNext.setOnClickListener(onClick)
        }
    }
    interface onClickListenerPhim {
        fun onCLickImage(view: View, position: Int)
        fun onClickButtonNext(view: View, position: Int)
    }

}