package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import vn.edu.tdc.cinemasgv.Models.TinTuc
import vn.edu.tdc.cinemasgv.R

// Constructor chỉ giữ lại context và danh sách, loại bỏ listener khỏi tham trị đầu vào
class AdapterNews(
    private val context: Context,
    private val dsTinTuc: ArrayList<TinTuc>
) : RecyclerView.Adapter<AdapterNews.TinTucViewHolder>() {

    // 1. Khai báo biến listener bên trong thân Class (Giá trị mặc định là null)
    private var onItemClickListener: ((TinTuc) -> Unit)? = null

    // 2. Hàm setter dùng để Activity bên ngoài gọi cài đặt sự kiện click
    fun setOnItemClickListener(listener: (TinTuc) -> Unit) {
        this.onItemClickListener = listener
    }

    class TinTucViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgNews: ImageView = itemView.findViewById(R.id.imgNews)
        val tvBadge: TextView = itemView.findViewById(R.id.tvBadge)
        val tvMaTin: TextView = itemView.findViewById(R.id.tvMaTin)
        val tvTieuDe: TextView = itemView.findViewById(R.id.tvTieuDe)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TinTucViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_tin_tuc, parent, false)
        return TinTucViewHolder(view)
    }

    override fun onBindViewHolder(holder: TinTucViewHolder, position: Int) {
        val tinTuc = dsTinTuc[position]

        // Đổ dữ liệu text
        holder.tvMaTin.text = tinTuc.maTinTuc
        holder.tvTieuDe.text = tinTuc.tieuDe
        holder.tvDate.text = "${tinTuc.thoiGianBatDau} - ${tinTuc.thoiGianKetThuc}"
        holder.tvBadge.text = "TIN TỨC"

        // Tải hình ảnh bằng Glide
        if (tinTuc.hinhAnh.isNotEmpty()) {
            Glide.with(context)
                .load(tinTuc.hinhAnh)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.imgNews)
        }

        // 3. Thực thi click listener được khai báo trong class khi người dùng ấn vào item
        holder.itemView.setOnClickListener {
            onItemClickListener?.invoke(tinTuc)
        }
    }

    override fun getItemCount(): Int = dsTinTuc.size

}