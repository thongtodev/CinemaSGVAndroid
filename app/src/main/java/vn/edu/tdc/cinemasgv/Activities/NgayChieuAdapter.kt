package vn.edu.tdc.cinemasgv.Activities

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import vn.edu.tdc.cinemasgv.Models.NgayChieu
import vn.edu.tdc.cinemasgv.databinding.ItemNgayChieuBinding

class NgayChieuAdapter(
    private val ds: List<NgayChieu>, private val onClick: (NgayChieu) -> Unit) : RecyclerView.Adapter<NgayChieuAdapter.ViewHolder>() {

    inner class ViewHolder(
        val binding: ItemNgayChieuBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val binding = ItemNgayChieuBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )

        return ViewHolder(binding)
    }

    override fun getItemCount() = ds.size

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        val item = ds[position]
        holder.binding.txtNgay.text =
            item.ngay.takeLast(2)

        if(item.duocChon){
            holder.binding.txtNgay.setTextColor(
                Color.RED
            )

        }else{
            holder.binding.txtNgay.setTextColor(
                Color.BLACK
            )
        }

        holder.itemView.setOnClickListener {

            onClick(item)
        }
    }
}