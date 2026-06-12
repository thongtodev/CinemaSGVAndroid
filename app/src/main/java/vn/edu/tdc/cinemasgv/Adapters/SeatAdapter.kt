package vn.edu.tdc.cinemasgv.Adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import vn.edu.tdc.cinemasgv.Models.Seat
import vn.edu.tdc.cinemasgv.R

class SeatAdapter(
    private val seats: MutableList<Seat>,
    private val onSeatClick: (Seat) -> Unit
) : RecyclerView.Adapter<SeatAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val card: MaterialCardView = v.findViewById(R.id.cardSeat)
        val tv: TextView = v.findViewById(R.id.tvSeatName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_seat, parent, false)

        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val seat = seats[position]
        val ctx = holder.itemView.context

        // Reset trạng thái do RecyclerView tái sử dụng item
        holder.itemView.visibility = View.VISIBLE
        holder.itemView.isEnabled = true
        holder.itemView.setOnClickListener(null)

        holder.card.strokeWidth = dp(holder.itemView, 1)
        holder.card.strokeColor = Color.TRANSPARENT
        holder.card.alpha = 1f
        holder.tv.text = seat.id
        holder.tv.textSize = 13f

        // Ô trống dùng để căn layout
        if (seat.type == Seat.Companion.TYPE_EMPTY) {
            holder.itemView.visibility = View.INVISIBLE
            holder.itemView.isEnabled = false
            return
        }

        when {
            // Ghế đã bán
            seat.isBooked -> {
                holder.card.setCardBackgroundColor(
                    ContextCompat.getColor(ctx, R.color.seat_booked)
                )
                holder.card.strokeColor = ContextCompat.getColor(ctx, R.color.seat_booked_stroke)
                holder.tv.text = "×"
                holder.tv.setTextColor(ContextCompat.getColor(ctx, R.color.seat_booked_text))
                holder.card.alpha = 0.75f
            }

            // Ghế mình đang chọn / đang giữ
            seat.heldByMe || seat.isSelected -> {
                holder.card.setCardBackgroundColor(
                    ContextCompat.getColor(
                        ctx,
                        R.color.seat_selected
                    )
                )

                holder.tv.setTextColor(Color.BLACK)

                holder.card.strokeWidth = dp(holder.itemView, 2)
                holder.card.strokeColor = ContextCompat.getColor(ctx, R.color.seat_selected_stroke)
                holder.tv.text = seat.id

            }

            // Ghế người khác đang giữ
            seat.isHeld -> {
                holder.card.setCardBackgroundColor(
                    ContextCompat.getColor(ctx, R.color.seat_hold)
                )
                holder.card.strokeColor = ContextCompat.getColor(ctx, R.color.seat_hold_stroke)
                holder.tv.text = "⏳"
                holder.tv.setTextColor(Color.WHITE)
            }

            // Ghế đôi
            seat.type == Seat.Companion.TYPE_COUPLE -> {
                holder.card.setCardBackgroundColor(
                    ContextCompat.getColor(ctx, R.color.seat_couple)
                )
                holder.card.strokeWidth = dp(holder.itemView, 2)
                holder.card.strokeColor = ContextCompat.getColor(ctx, R.color.seat_couple_stroke)
                holder.tv.text = "♡ ${seat.id}"
                holder.tv.setTextColor(ContextCompat.getColor(ctx, R.color.seat_couple_text))
                holder.tv.textSize = 12f
            }

            // Ghế VIP
            seat.type == Seat.Companion.TYPE_VIP -> {
                holder.card.setCardBackgroundColor(
                    ContextCompat.getColor(ctx, R.color.seat_vip)
                )
                holder.card.strokeWidth = dp(holder.itemView, 2)
                holder.card.strokeColor = ContextCompat.getColor(ctx, R.color.seat_vip_stroke)
                holder.tv.text = "★"
                holder.tv.setTextColor(ContextCompat.getColor(ctx, R.color.seat_vip_text))
            }

            // Ghế thường
            else -> {
                holder.card.setCardBackgroundColor(
                    ContextCompat.getColor(ctx, R.color.seat_available)
                )
                holder.card.strokeColor = ContextCompat.getColor(ctx, R.color.seat_available_stroke)
                holder.tv.text = seat.id
                holder.tv.setTextColor(ContextCompat.getColor(ctx, R.color.seat_available_text))
            }
        }

        holder.itemView.setOnClickListener {
            if (seat.isBooked) return@setOnClickListener
            if (seat.isHeld && !seat.heldByMe) return@setOnClickListener

            onSeatClick(seat)
        }
    }

    override fun getItemCount(): Int = seats.size

    private fun dp(view: View, value: Int): Int {
        return (value * view.resources.displayMetrics.density).toInt()
    }
}