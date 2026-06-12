package vn.edu.tdc.cinemasgv.Adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import vn.edu.tdc.cinemasgv.Models.ChiTietSanPham
import vn.edu.tdc.cinemasgv.databinding.ItemDialogCheckboxBinding

class AdapterDialogChiTiet(
    private val list: List<ChiTietSanPham>,
    private val initialSelectedIds: List<String> // Nhận vào danh sách đã chọn cũ để giữ trạng thái
) : RecyclerView.Adapter<AdapterDialogChiTiet.ViewHolder>() {

    // Tập hợp HashSet lưu vết các mã chi tiết đang được tích chọn (Real-time)
    val selectedMaSP = HashSet<String>(initialSelectedIds)

    inner class ViewHolder(val binding: ItemDialogCheckboxBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDialogCheckboxBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val ct = list[position]
        holder.binding.cbDialogChiTiet.text = ct.tenSP

        // Ép trạng thái checkbox: Nếu mã này nằm trong list đã chọn trước đó thì tích TRUE
        holder.binding.cbDialogChiTiet.setOnCheckedChangeListener(null)
        holder.binding.cbDialogChiTiet.isChecked = selectedMaSP.contains(ct.maChiTietSP)

        // Bắt sự kiện check/uncheck của người dùng
        holder.binding.cbDialogChiTiet.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                selectedMaSP.add(ct.maChiTietSP)
            } else {
                selectedMaSP.remove(ct.maChiTietSP)
            }
        }
    }

    override fun getItemCount(): Int = list.size
}