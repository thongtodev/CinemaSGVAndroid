package vn.edu.tdc.cinemasgv.Activities

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import vn.edu.tdc.cinemasgv.Adapters.TicketManagementAdapter
import vn.edu.tdc.cinemasgv.Models.Ticket
import vn.edu.tdc.cinemasgv.Models.TicketStatus
import vn.edu.tdc.cinemasgv.databinding.TicketManagementLayoutBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TicketManagementActivity : AppCompatActivity() {

    private lateinit var binding: TicketManagementLayoutBinding

    private val db = Firebase.firestore
    private val allTickets = mutableListOf<Ticket>()

    private lateinit var adapter: TicketManagementAdapter

    private var currentFilter = TicketStatus.ALL
    private var currentKeyword = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = TicketManagementLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        adapter = TicketManagementAdapter(
            onItemClick = { ticket ->
                val intent = Intent(
                    this,
                    TicketDetailAdminActivity::class.java
                )

                intent.putExtra("ticketId", ticket.id)

                startActivity(intent)
            },
            onMoreClick = { ticket, anchor ->
                showTicketMenu(ticket, anchor)
            }
        )

        binding.rvTickets.layoutManager = LinearLayoutManager(this)
        binding.rvTickets.adapter = adapter

        setupSearch()
        setupFilters()
        listenTickets()
    }

    private fun setupSearch() {
        binding.edtSearch.addTextChangedListener {
            currentKeyword = it?.toString()?.trim() ?: ""
            applyFilter()
        }
    }

    private fun setupFilters() {
        binding.tvFilterAll.setOnClickListener {
            setFilter(TicketStatus.ALL)
        }

        binding.tvFilterUnused.setOnClickListener {
            setFilter(TicketStatus.CHUA_SU_DUNG)
        }

        binding.tvFilterUsed.setOnClickListener {
            setFilter(TicketStatus.DA_SU_DUNG)
        }

        binding.tvFilterCanceled.setOnClickListener {
            setFilter(TicketStatus.DA_HUY)
        }

        binding.tvFilterExpired.setOnClickListener {
            setFilter(TicketStatus.HET_HAN)
        }

        updateFilterUI()
    }

    private fun setFilter(status: String) {
        currentFilter = status
        updateFilterUI()
        applyFilter()
    }

    private fun updateFilterUI() {
        setFilterStyle(
            binding.tvFilterAll,
            currentFilter == TicketStatus.ALL
        )

        setFilterStyle(
            binding.tvFilterUnused,
            currentFilter == TicketStatus.CHUA_SU_DUNG
        )

        setFilterStyle(
            binding.tvFilterUsed,
            currentFilter == TicketStatus.DA_SU_DUNG
        )

        setFilterStyle(
            binding.tvFilterCanceled,
            currentFilter == TicketStatus.DA_HUY
        )

        setFilterStyle(
            binding.tvFilterExpired,
            currentFilter == TicketStatus.HET_HAN
        )
    }

    private fun listenTickets() {
        db.collection("Tickets")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    showToast("Lỗi tải vé: ${error.message}")
                    return@addSnapshotListener
                }

                allTickets.clear()

                snapshot?.documents?.forEach { doc ->
                    val ticket = docToTicket(doc)

                    val oldStatus = TicketStatus.normalize(ticket.trangThaiVe)
                    val realStatus = calculateTicketStatus(ticket)

                    autoUpdateExpiredStatus(
                        ticketId = ticket.id,
                        oldStatus = oldStatus,
                        realStatus = realStatus
                    )

                    ticket.trangThaiVe = realStatus

                    allTickets.add(ticket)
                }

                allTickets.sortByDescending {
                    it.ngayDat?.toDate()?.time ?: 0L
                }

                applyFilter()
            }
    }

    private fun docToTicket(doc: DocumentSnapshot): Ticket {
        return Ticket(
            id = doc.getString("id") ?: doc.id,

            sdt = doc.getString("sdt") ?: "",
            hoTen = doc.getString("hoTen") ?: "",
            email = doc.getString("email") ?: "",

            maLichChieu = doc.getString("maLichChieu")
                ?: doc.getString("lichChieuId")
                ?: "",

            showtimeId = doc.getString("showtimeId") ?: "",

            maPhim = doc.getString("maPhim") ?: "",
            tenPhim = doc.getString("tenPhim") ?: "",
            hinhAnhPhim = doc.getString("hinhAnhPhim") ?: "",

            maCumRap = doc.getString("maCumRap") ?: "",
            tenCumRap = doc.getString("tenCumRap") ?: "",
            diaChiCumRap = doc.getString("diaChiCumRap") ?: "",

            maPhong = doc.getString("maPhong") ?: "",
            tenPhong = doc.getString("tenPhong") ?: "",

            ngayChieu = doc.getString("ngayChieu") ?: "",
            gioBatDau = doc.getString("gioBatDau") ?: "",
            gioKetThuc = doc.getString("gioKetThuc") ?: "",

            danhSachGhe = readSeatList(doc),

            tongTien = readDouble(doc, "tongTien"),

            trangThaiVe = TicketStatus.normalize(
                doc.getString("trangThaiVe")
            ),

            ngayDat = doc.getTimestamp("ngayDat"),
            ngayCapNhat = doc.getTimestamp("ngayCapNhat"),
            checkedInAt = doc.getTimestamp("checkedInAt"),
            canceledAt = doc.getTimestamp("canceledAt")
        )
    }

    private fun readSeatList(doc: DocumentSnapshot): List<String> {
        val raw = doc.get("danhSachGhe")

        if (raw is List<*>) {
            return raw.mapNotNull {
                it?.toString()
            }.filter {
                it.isNotBlank()
            }.distinct()
        }

        return emptyList()
    }

    private fun readDouble(
        doc: DocumentSnapshot,
        field: String
    ): Double {
        val value = doc.get(field)

        return when (value) {
            is Double -> value
            is Long -> value.toDouble()
            is Int -> value.toDouble()
            is Float -> value.toDouble()
            is String -> value.toDoubleOrNull() ?: 0.0
            else -> 0.0
        }
    }

    private fun calculateTicketStatus(ticket: Ticket): String {
        val currentStatus = TicketStatus.normalize(ticket.trangThaiVe)

        if (currentStatus == TicketStatus.DA_SU_DUNG) {
            return TicketStatus.DA_SU_DUNG
        }

        if (currentStatus == TicketStatus.DA_HUY) {
            return TicketStatus.DA_HUY
        }

        if (isTicketExpired(ticket)) {
            return TicketStatus.HET_HAN
        }

        return TicketStatus.CHUA_SU_DUNG
    }

    private fun isTicketExpired(ticket: Ticket): Boolean {
        if (ticket.ngayChieu.isBlank()) {
            return false
        }

        if (ticket.gioKetThuc.isBlank()) {
            return false
        }

        val endDate = parseDateTime(
            ticket.ngayChieu,
            ticket.gioKetThuc
        ) ?: return false

        return Date().after(endDate)
    }

    private fun parseDateTime(
        date: String,
        time: String
    ): Date? {
        val raw = "$date $time"

        val formats = listOf(
            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("vi", "VN")),
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale("vi", "VN")),
            SimpleDateFormat("dd-MM-yyyy HH:mm", Locale("vi", "VN"))
        )

        formats.forEach { format ->
            try {
                format.isLenient = false
                return format.parse(raw)
            } catch (_: Exception) {
            }
        }

        return null
    }

    private fun autoUpdateExpiredStatus(
        ticketId: String,
        oldStatus: String,
        realStatus: String
    ) {
        if (ticketId.isBlank()) {
            return
        }

        val canExpire =
            oldStatus != TicketStatus.DA_SU_DUNG &&
                    oldStatus != TicketStatus.DA_HUY &&
                    oldStatus != TicketStatus.HET_HAN

        if (realStatus == TicketStatus.HET_HAN && canExpire) {
            db.collection("Tickets")
                .document(ticketId)
                .update(
                    mapOf(
                        "trangThaiVe" to TicketStatus.HET_HAN,
                        "ngayCapNhat" to Timestamp.now()
                    )
                )
        }
    }

    private fun applyFilter() {
        val keyword = currentKeyword.lowercase(Locale.getDefault())

        val filtered = allTickets.filter { ticket ->
            val statusOk =
                currentFilter == TicketStatus.ALL ||
                        ticket.trangThaiVe == currentFilter

            val searchOk =
                keyword.isBlank() ||
                        ticket.id.lowercase(Locale.getDefault()).contains(keyword) ||
                        ticket.hoTen.lowercase(Locale.getDefault()).contains(keyword) ||
                        ticket.sdt.lowercase(Locale.getDefault()).contains(keyword) ||
                        ticket.tenPhim.lowercase(Locale.getDefault()).contains(keyword)

            statusOk && searchOk
        }

        adapter.submitList(filtered)

        binding.tvEmpty.visibility =
            if (filtered.isEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }
    }

    private fun showTicketMenu(
        ticket: Ticket,
        anchor: View
    ) {
        val popup = PopupMenu(this, anchor)

        when (TicketStatus.normalize(ticket.trangThaiVe)) {
            TicketStatus.CHUA_SU_DUNG -> {
                popup.menu.add("Xác nhận đã sử dụng")
                popup.menu.add("Hủy vé")
            }

            TicketStatus.DA_SU_DUNG -> {
                popup.menu.add("Đổi về chưa sử dụng")
            }

            TicketStatus.HET_HAN -> {
                popup.menu.add("Hủy vé")
            }

            TicketStatus.DA_HUY -> {
                popup.menu.add("Đổi về chưa sử dụng")
            }
        }

        popup.setOnMenuItemClickListener { item ->
            when (item.title.toString()) {
                "Xác nhận đã sử dụng" -> {
                    updateTicketStatus(
                        ticket,
                        TicketStatus.DA_SU_DUNG
                    )
                    true
                }

                "Hủy vé" -> {
                    cancelTicket(ticket)
                    true
                }

                "Đổi về chưa sử dụng" -> {
                    updateTicketStatus(
                        ticket,
                        TicketStatus.CHUA_SU_DUNG
                    )
                    true
                }

                else -> false
            }
        }

        popup.show()
    }

    private fun updateTicketStatus(
        ticket: Ticket,
        newStatus: String
    ) {
        if (ticket.id.isBlank()) {
            showToast("Không tìm thấy mã vé")
            return
        }

        val data = hashMapOf<String, Any>(
            "trangThaiVe" to newStatus,
            "ngayCapNhat" to Timestamp.now()
        )

        if (newStatus == TicketStatus.DA_SU_DUNG) {
            data["checkedInAt"] = Timestamp.now()
        }

        db.collection("Tickets")
            .document(ticket.id)
            .update(data)
            .addOnSuccessListener {
                showToast("Đã cập nhật trạng thái vé")
            }
            .addOnFailureListener {
                showToast("Lỗi cập nhật vé: ${it.message}")
            }
    }

    private fun cancelTicket(ticket: Ticket) {
        if (ticket.id.isBlank()) {
            showToast("Không tìm thấy mã vé")
            return
        }

        val showtimeDocId = ticket.showtimeId.ifBlank {
            ticket.maLichChieu
        }

        if (showtimeDocId.isBlank()) {
            updateTicketStatus(ticket, TicketStatus.DA_HUY)
            return
        }

        val ticketRef = db.collection("Tickets")
            .document(ticket.id)

        val showtimeRef = db.collection("Showtimes")
            .document(showtimeDocId)

        db.runTransaction { tx ->
            val showtimeSnap = tx.get(showtimeRef)

            if (showtimeSnap.exists()) {
                val bookedSeats =
                    showtimeSnap.get("bookedSeats") as? List<String>
                        ?: emptyList()

                val newBookedSeats = bookedSeats.filterNot { seatId ->
                    ticket.danhSachGhe.contains(seatId)
                }

                tx.set(
                    showtimeRef,
                    mapOf(
                        "bookedSeats" to newBookedSeats
                    ),
                    SetOptions.merge()
                )
            }

            tx.update(
                ticketRef,
                mapOf(
                    "trangThaiVe" to TicketStatus.DA_HUY,
                    "canceledAt" to Timestamp.now(),
                    "ngayCapNhat" to Timestamp.now()
                )
            )
        }.addOnSuccessListener {
            showToast("Đã hủy vé")
        }.addOnFailureListener {
            showToast("Lỗi hủy vé: ${it.message}")
        }
    }

    private fun setFilterStyle(
        view: TextView,
        selected: Boolean
    ) {
        val bg = GradientDrawable()
        bg.cornerRadius = dp(22).toFloat()

        if (selected) {
            bg.setColor(Color.parseColor("#B31318"))
            bg.setStroke(dp(1), Color.parseColor("#E53935"))
            view.setTextColor(Color.WHITE)
        } else {
            bg.setColor(Color.parseColor("#2B2B2B"))
            bg.setStroke(dp(1), Color.parseColor("#454545"))
            view.setTextColor(Color.parseColor("#AFAFAF"))
        }

        view.background = bg
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun showToast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}