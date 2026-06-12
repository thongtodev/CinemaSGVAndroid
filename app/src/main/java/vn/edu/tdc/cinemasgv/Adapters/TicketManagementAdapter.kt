package vn.edu.tdc.cinemasgv.Adapters

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import vn.edu.tdc.cinemasgv.Models.Ticket
import vn.edu.tdc.cinemasgv.Models.TicketStatus
import vn.edu.tdc.cinemasgv.databinding.ItemTicketManagementBinding
import java.text.NumberFormat
import java.util.Locale

class TicketManagementAdapter(
    private val onItemClick: (Ticket) -> Unit,
    private val onMoreClick: (Ticket, View) -> Unit
) : RecyclerView.Adapter<TicketManagementAdapter.TicketViewHolder>() {

    private val tickets = mutableListOf<Ticket>()

    fun submitList(newList: List<Ticket>) {
        tickets.clear()
        tickets.addAll(newList)
        notifyDataSetChanged()
    }

    inner class TicketViewHolder(
        val binding: ItemTicketManagementBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TicketViewHolder {
        val binding = ItemTicketManagementBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return TicketViewHolder(binding)
    }

    override fun getItemCount(): Int = tickets.size

    override fun onBindViewHolder(
        holder: TicketViewHolder,
        position: Int
    ) {
        val ticket = tickets[position]
        val b = holder.binding

        b.tvTicketId.text = ticket.id.ifBlank {
            "Không rõ"
        }
        b.root.setOnClickListener {
            onItemClick(ticket)
        }
        b.tvMovieName.text =
            "Phim\n${ticket.tenPhim.ifBlank { "Không rõ tên phim" }}"

        b.tvCustomerName.text =
            "Khách hàng\n${ticket.hoTen.ifBlank { "Không rõ khách hàng" }}"

        b.tvPhone.text =
            "SĐT: ${ticket.sdt.ifBlank { "Không có" }}"

        b.tvShowtime.text =
            "Suất chiếu\n${ticket.gioBatDau} • ${ticket.ngayChieu}"

        b.tvSeats.text =
            if (ticket.danhSachGhe.isEmpty()) {
                "Ghế: Chưa có"
            } else {
                "Ghế: ${ticket.danhSachGhe.joinToString(", ")}"
            }

        b.tvCinema.text =
            "Rạp: ${ticket.tenCumRap.ifBlank { "Không rõ" }} - ${ticket.tenPhong.ifBlank { "Không rõ phòng" }}"

        val formatter = NumberFormat.getNumberInstance(
            Locale("vi", "VN")
        )

        b.tvTotalPrice.text =
            "${formatter.format(ticket.tongTien)}đ"

        b.tvStatus.text =
            ticket.trangThaiVe.uppercase(Locale.getDefault())

        setStatusStyle(
            b.tvStatus,
            ticket.trangThaiVe
        )

        b.btnMore.setOnClickListener {
            onMoreClick(ticket, it)
        }
    }

    private fun setStatusStyle(
        view: TextView,
        status: String
    ) {
        val bg = GradientDrawable()
        bg.cornerRadius = 22f

        when (TicketStatus.normalize(status)) {
            TicketStatus.CHUA_SU_DUNG -> {
                bg.setColor(Color.parseColor("#1E5631"))
                bg.setStroke(2, Color.parseColor("#37B864"))
                view.setTextColor(Color.parseColor("#7CFF9B"))
            }

            TicketStatus.DA_SU_DUNG -> {
                bg.setColor(Color.parseColor("#263238"))
                bg.setStroke(2, Color.parseColor("#607D8B"))
                view.setTextColor(Color.parseColor("#B0BEC5"))
            }

            TicketStatus.DA_HUY -> {
                bg.setColor(Color.parseColor("#4A2424"))
                bg.setStroke(2, Color.parseColor("#A94B4B"))
                view.setTextColor(Color.parseColor("#EF9A9A"))
            }

            TicketStatus.HET_HAN -> {
                bg.setColor(Color.parseColor("#5A2424"))
                bg.setStroke(2, Color.parseColor("#D35A5A"))
                view.setTextColor(Color.parseColor("#FFCDD2"))
            }

            else -> {
                bg.setColor(Color.parseColor("#333333"))
                bg.setStroke(2, Color.parseColor("#666666"))
                view.setTextColor(Color.WHITE)
            }
        }

        view.background = bg
    }
}