package vn.edu.tdc.cinemasgv.Adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import vn.edu.tdc.cinemasgv.Models.Seat
import vn.edu.tdc.cinemasgv.R

class AdminSeatAdapter(
    private val seats: MutableList<Seat>,
    private val onSeatClick: (Int) -> Unit
) : RecyclerView.Adapter<AdminSeatAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val card: MaterialCardView = v.findViewById(R.id.cardSeat)
        val tv: TextView = v.findViewById(R.id.tvSeatName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_seat, parent, false)

        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val seat = seats[position]
        val ctx = holder.itemView.context

        holder.card.alpha = 1f
        holder.card.strokeWidth = dp(holder.itemView, 1)
        holder.tv.textSize = 9f
        holder.tv.text = seat.id

        when (seat.type) {
            Seat.Companion.TYPE_EMPTY -> {
                holder.card.setCardBackgroundColor(
                    ContextCompat.getColor(ctx, R.color.admin_seat_empty)
                )

                holder.card.strokeColor =
                    ContextCompat.getColor(ctx, R.color.admin_seat_empty)

                holder.tv.setTextColor(
                    ContextCompat.getColor(ctx, R.color.admin_seat_empty_text)
                )
            }

            Seat.Companion.TYPE_NORMAL -> {
                holder.card.setCardBackgroundColor(
                    ContextCompat.getColor(ctx, R.color.admin_seat_normal)
                )

                holder.card.strokeColor =
                    ContextCompat.getColor(ctx, R.color.admin_seat_normal)

                holder.tv.setTextColor(
                    ContextCompat.getColor(ctx, R.color.admin_seat_normal_text)
                )
            }

            Seat.Companion.TYPE_VIP -> {
                holder.card.setCardBackgroundColor(
                    ContextCompat.getColor(ctx, R.color.admin_seat_vip)
                )

                holder.card.strokeWidth = dp(holder.itemView, 2)

                holder.card.strokeColor =
                    ContextCompat.getColor(ctx, R.color.admin_seat_vip_stroke)

                holder.tv.text = "★\n${seat.id}"

                holder.tv.setTextColor(
                    ContextCompat.getColor(ctx, R.color.admin_seat_vip_text)
                )
            }

            Seat.Companion.TYPE_COUPLE -> {
                holder.card.setCardBackgroundColor(
                    ContextCompat.getColor(ctx, R.color.admin_seat_couple)
                )

                holder.card.strokeColor =
                    ContextCompat.getColor(ctx, R.color.admin_seat_couple)

                holder.tv.textSize = 10f

                holder.tv.setTextColor(
                    ContextCompat.getColor(ctx, R.color.admin_seat_couple_text)
                )
            }
        }

        holder.itemView.setOnClickListener {
            val adapterPosition = holder.adapterPosition

            if (adapterPosition != RecyclerView.NO_POSITION) {
                onSeatClick(adapterPosition)
            }
        }
    }

    override fun getItemCount(): Int = seats.size

    private fun dp(view: View, value: Int): Int {
        return (value * view.resources.displayMetrics.density).toInt()
    }


}