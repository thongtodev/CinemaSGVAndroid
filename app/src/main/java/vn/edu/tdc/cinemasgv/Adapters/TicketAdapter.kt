package vn.edu.tdc.cinemasgv.Adapters

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import vn.edu.tdc.cinemasgv.Models.Ticket
import vn.edu.tdc.cinemasgv.Models.TicketStatus
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemTicketBinding
import java.text.NumberFormat
import java.util.Locale

class TicketAdapter(
    private val onItemClick: (Ticket) -> Unit
) : RecyclerView.Adapter<TicketAdapter.MyTicketViewHolder>() {

    private val tickets = mutableListOf<Ticket>()

    fun submitList(newList: List<Ticket>) {
        tickets.clear()
        tickets.addAll(newList)
        notifyDataSetChanged()
    }

    inner class MyTicketViewHolder(
        val binding: ItemTicketBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MyTicketViewHolder {
        val binding = ItemTicketBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return MyTicketViewHolder(binding)
    }

    override fun getItemCount(): Int = tickets.size

    override fun onBindViewHolder(
        holder: MyTicketViewHolder,
        position: Int
    ) {
        val ticket = tickets[position]
        val b = holder.binding

        b.tvMovieName.text =
            ticket.tenPhim.ifBlank {
                "Không rõ tên phim"
            }

        b.tvCinemaRoom.text =
            "${ticket.tenCumRap.ifBlank { "Không rõ rạp" }} - ${ticket.tenPhong.ifBlank { ticket.maPhong }}"

        b.tvDate.text =
            ticket.ngayChieu.ifBlank {
                "--/--/----"
            }

        b.tvStartTime.text =
            ticket.gioBatDau.ifBlank {
                "--:--"
            }

        b.tvEndTime.text =
            ticket.gioKetThuc.ifBlank {
                "--:--"
            }

        b.tvSeats.text =
            if (ticket.danhSachGhe.isEmpty()) {
                "Chưa có"
            } else {
                ticket.danhSachGhe.joinToString(", ")
            }

        b.tvTicketCode.text =
            "MÃ VÉ: ${ticket.id}"

        b.tvStatus.text =
            TicketStatus.normalize(ticket.trangThaiVe)
                .uppercase(Locale.getDefault())

        setStatusStyle(
            b.tvStatus,
            ticket.trangThaiVe
        )

        val formatter = NumberFormat.getNumberInstance(
            Locale("vi", "VN")
        )

        b.tvTotalPrice.text =
            "${formatter.format(ticket.tongTien)}đ"

        if (ticket.hinhAnhPhim.isNotBlank()) {
            Glide.with(b.root.context)
                .load(ticket.hinhAnhPhim)
                .placeholder(R.drawable.bg_movie_placeholder)
                .error(R.drawable.bg_movie_placeholder)
                .centerCrop()
                .into(b.ivPoster)
        } else {
            b.ivPoster.setImageResource(R.drawable.bg_movie_placeholder)
        }

        b.root.setOnClickListener {
            onItemClick(ticket)
        }
    }

    private fun setStatusStyle(
        view: TextView,
        status: String
    ) {
        val bg = GradientDrawable()
        bg.cornerRadius = 40f
        bg.setStroke(2, Color.parseColor("#7A5555"))

        when (TicketStatus.normalize(status)) {
            TicketStatus.CHUA_SU_DUNG -> {
                bg.setColor(Color.parseColor("#3A3030"))
                view.setTextColor(Color.parseColor("#FFB6AD"))
            }

            TicketStatus.DA_SU_DUNG -> {
                bg.setColor(Color.parseColor("#263238"))
                view.setTextColor(Color.parseColor("#B0BEC5"))
            }

            TicketStatus.DA_HUY -> {
                bg.setColor(Color.parseColor("#4A2424"))
                view.setTextColor(Color.parseColor("#EF9A9A"))
            }

            TicketStatus.HET_HAN -> {
                bg.setColor(Color.parseColor("#3B2525"))
                view.setTextColor(Color.parseColor("#FFCDD2"))
            }
        }

        view.background = bg
    }
}