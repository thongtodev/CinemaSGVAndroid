package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import vn.edu.tdc.cinemasgv.Models.Phim
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemPhimTrangchuBinding
import java.text.SimpleDateFormat
import java.util.Locale

class AdapterTrangChu_Phim(val context: Context, val list: ArrayList<Phim>) :
    RecyclerView.Adapter<AdapterTrangChu_Phim.MyHolder>() {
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
        Glide.with(holder.itemView.context)
            .load(dsPhim.hinhAnh) // đây là URL
            .placeholder(R.drawable.p01) // ảnh tạm (nếu có)
            .error(R.drawable.p01) // ảnh lỗi (nếu có)
            .into(holder.binding.ivAnhPhim)

        holder.binding.tvTenPhim.text = dsPhim.tenPhim

        // Hiển thị ngày chiếu hoặc thông báo nếu ngày bị trống
        if (dsPhim.ngayKhoiChieu.isNullOrEmpty()) {
            holder.binding.tvNgayKhoiChieu.text = "Chưa rõ ngày"
        } else {
            holder.binding.tvNgayKhoiChieu.text = dsPhim.ngayKhoiChieu
        }

        holder.binding.tvTuoi.text = if (dsPhim.doTuoi == 0) "Mọi lứa tuổi" else "${dsPhim.doTuoi}T"

        // XỬ LÝ AN TOÀN: Lấy timestamp đã được phòng chống crash
        val thoiGianKhoiChieu = toTimestamp(dsPhim.ngayKhoiChieu)

        if (thoiGianKhoiChieu == 0L) {
            // Nếu phim bị lỗi ngày, mặc định ẩn nút đặt vé (hoặc hiện tùy bạn)
            holder.binding.btnDatVe.visibility = View.GONE
        } else {
            // Nếu ngày hợp lệ, check bình thường: chưa chiếu thì ẩn nút Đặt vé
            holder.binding.btnDatVe.visibility = if (thoiGianKhoiChieu > System.currentTimeMillis()) View.GONE else View.VISIBLE
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    interface onClickListenerPhim {
        fun onCLickImage(view: View, position: Int)
        fun onClickDatVe(view: View, position: Int)
    }

    // HÀM TO_TIMESTAMP AN TOÀN CHỐNG CRASH
    fun toTimestamp(dateStr: String?): Long {
        if (dateStr.isNullOrEmpty()) {
            return 0L
        }
        return try {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val date = sdf.parse(dateStr)
            date?.time ?: 0L
        } catch (e: Exception) {
            e.printStackTrace()
            0L
        }
    }
}