package vn.edu.tdc.cinemasgv.Adapters

import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import vn.edu.tdc.cinemasgv.Activities.SeatSelection
import vn.edu.tdc.cinemasgv.Models.CumRap
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemLichChieuLayoutBinding

class LichChieuAdapter(
    private val ds: List<CumRap>
) : RecyclerView.Adapter<LichChieuAdapter.ViewHolder>() {

    inner class ViewHolder(
        val binding: ItemLichChieuLayoutBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemLichChieuLayoutBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = ds.size

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val cumRap = ds[position]

        holder.binding.txtCumRap.text =
            cumRap.tenCumRap.ifBlank {
                "Không rõ cụm rạp"
            }

        holder.binding.txtInfo.text =
            "Số suất: ${cumRap.dsLichChieu.size}"

        holder.binding.layoutTime.removeAllViews()

        cumRap.dsLichChieu
            .sortedBy {
                it.gioBatDau
            }
            .forEach { lich ->

                val tvTime = TextView(holder.itemView.context).apply {
                    text = lich.gioBatDau.ifBlank {
                        "--:--"
                    }

                    textSize = 15f

                    setTextColor(
                        Color.parseColor("#D32F2F")
                    )

                    setBackgroundResource(
                        R.drawable.bg_time
                    )

                    setPadding(
                        32,
                        16,
                        32,
                        16
                    )

                    isClickable = true
                    isFocusable = true

                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        marginEnd = 12
                        bottomMargin = 8
                    }

                    setOnClickListener {
                        val intent = Intent(
                            holder.itemView.context,
                            SeatSelection::class.java
                        )

                        intent.putExtra("lichChieuId", lich.id)
                        intent.putExtra("maLichChieu", lich.id)

                        intent.putExtra("maPhim", lich.maPhim)
                        intent.putExtra("tenPhim", lich.tenPhim)
                        intent.putExtra("hinhAnhPhim", lich.hinhAnhPhim)

                        intent.putExtra("maCumRap", lich.maCumRap)
                        intent.putExtra("tenCumRap", lich.tenCumRap)
                        intent.putExtra("diaChiCumRap", lich.diaChiCumRap)

                        intent.putExtra("maPhong", lich.maPhong)
                        intent.putExtra("tenPhong", lich.tenPhong)

                        intent.putExtra("ngayChieu", lich.ngayChieu)
                        intent.putExtra("gioBatDau", lich.gioBatDau)
                        intent.putExtra("gioKetThuc", lich.gioKetThuc)

                        holder.itemView.context.startActivity(intent)
                    }
                }

                holder.binding.layoutTime.addView(tvTime)
            }
    }
}