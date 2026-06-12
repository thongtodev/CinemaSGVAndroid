package vn.edu.tdc.cinemasgv.Activities

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import vn.edu.tdc.cinemasgv.Adapters.TicketAdapter
import vn.edu.tdc.cinemasgv.Models.Ticket
import vn.edu.tdc.cinemasgv.Models.TicketStatus
import vn.edu.tdc.cinemasgv.databinding.ActivityTicketLayoutBinding
import vn.edu.tdc.cinemasgv.databinding.MyTicketLayoutBinding

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MyTicketActivity : AppCompatActivity() {

    private lateinit var binding: MyTicketLayoutBinding

    private lateinit var db : FirebaseFirestore
    private val allTickets = mutableListOf<Ticket>()

    private lateinit var adapter: TicketAdapter

    private var sdt = ""
    private var currentTab = TAB_ALL

    companion object {
        private const val TAB_ALL = "Tất cả vé"
        private const val TAB_UPCOMING = "Sắp xem"
        private const val TAB_WATCHED = "Đã xem"
        private const val TAB_CANCELED = "Đã hủy"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = FirebaseFirestore.getInstance()
        binding = MyTicketLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences("USER", MODE_PRIVATE)
        sdt = prefs.getString("PHONE", "") ?: ""

        binding.btnBack.setOnClickListener {
            startActivity(Intent(this, TrangChuActivity::class.java))
        }

        adapter = TicketAdapter { ticket ->
            val intent = Intent(
                this,
                TicketDetailActivity::class.java
            )

            intent.putExtra("ticketId", ticket.id)
            startActivity(intent)
        }

        binding.rvTickets.layoutManager = LinearLayoutManager(this)
        binding.rvTickets.adapter = adapter

        setupTabs()
        listenMyTickets()
    }

    private fun setupTabs() {
        binding.tvTabAll.setOnClickListener {
            setTab(TAB_ALL)
        }

        binding.tvTabUpcoming.setOnClickListener {
            setTab(TAB_UPCOMING)
        }

        binding.tvTabWatched.setOnClickListener {
            setTab(TAB_WATCHED)
        }

        binding.tvTabCanceled.setOnClickListener {
            setTab(TAB_CANCELED)
        }

        updateTabUI()
    }

    private fun setTab(tab: String) {
        currentTab = tab
        updateTabUI()
        applyFilter()
    }

    private fun updateTabUI() {
        setTabStyle(binding.tvTabAll, currentTab == TAB_ALL)
        setTabStyle(binding.tvTabUpcoming, currentTab == TAB_UPCOMING)
        setTabStyle(binding.tvTabWatched, currentTab == TAB_WATCHED)
        setTabStyle(binding.tvTabCanceled, currentTab == TAB_CANCELED)
    }

    private fun listenMyTickets() {
        if (sdt.isBlank()) {
            showToast("Vui lòng đăng nhập để xem vé")
            binding.tvEmpty.visibility = View.VISIBLE
            binding.tvEmpty.text = "Vui lòng đăng nhập để xem vé"
            return
        }

        db.collection("Tickets")
            .whereEqualTo("sdt", sdt)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    showToast("Lỗi tải vé: ${error.message}")
                    return@addSnapshotListener
                }

                allTickets.clear()

                snapshot?.documents?.forEach { doc ->
                    val ticket = docToTicket(doc)

                    val realStatus = calculateTicketStatus(ticket)
                    val oldStatus = TicketStatus.normalize(ticket.trangThaiVe)

                    ticket.trangThaiVe = realStatus

                    if (
                        realStatus == TicketStatus.HET_HAN &&
                        oldStatus == TicketStatus.CHUA_SU_DUNG
                    ) {
                        autoUpdateExpiredTicket(ticket.id)
                    }

                    allTickets.add(ticket)
                }

                allTickets.sortByDescending {
                    getShowtimeMillis(it)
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
        val status = TicketStatus.normalize(ticket.trangThaiVe)

        if (status == TicketStatus.DA_HUY) {
            return TicketStatus.DA_HUY
        }

        if (status == TicketStatus.DA_SU_DUNG) {
            return TicketStatus.DA_SU_DUNG
        }

        if (status == TicketStatus.HET_HAN) {
            return TicketStatus.HET_HAN
        }

        if (isTicketExpired(ticket)) {
            return TicketStatus.HET_HAN
        }

        return TicketStatus.CHUA_SU_DUNG
    }

    private fun isTicketExpired(ticket: Ticket): Boolean {
        if (ticket.ngayChieu.isBlank() || ticket.gioKetThuc.isBlank()) {
            return false
        }

        val endDate = parseDateTime(
            ticket.ngayChieu,
            ticket.gioKetThuc
        ) ?: return false

        return Date().after(endDate)
    }

    private fun getShowtimeMillis(ticket: Ticket): Long {
        val date = parseDateTime(
            ticket.ngayChieu,
            ticket.gioBatDau.ifBlank {
                ticket.gioKetThuc
            }
        )

        return date?.time ?: ticket.ngayDat?.toDate()?.time ?: 0L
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

    private fun autoUpdateExpiredTicket(ticketId: String) {
        if (ticketId.isBlank()) {
            return
        }

        db.collection("Tickets")
            .document(ticketId)
            .update(
                mapOf(
                    "trangThaiVe" to TicketStatus.HET_HAN,
                    "ngayCapNhat" to Timestamp.now()
                )
            )
    }

    private fun applyFilter() {
        val filtered = allTickets.filter { ticket ->
            when (currentTab) {
                TAB_UPCOMING -> {
                    ticket.trangThaiVe == TicketStatus.CHUA_SU_DUNG
                }

                TAB_WATCHED -> {
                    ticket.trangThaiVe == TicketStatus.DA_SU_DUNG ||
                            ticket.trangThaiVe == TicketStatus.HET_HAN
                }

                TAB_CANCELED -> {
                    ticket.trangThaiVe == TicketStatus.DA_HUY
                }

                else -> true
            }
        }

        adapter.submitList(filtered)

        binding.tvEmpty.visibility =
            if (filtered.isEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }

        binding.tvEmpty.text =
            when (currentTab) {
                TAB_UPCOMING -> "Bạn chưa có vé sắp xem"
                TAB_WATCHED -> "Bạn chưa có vé đã xem"
                TAB_CANCELED -> "Bạn chưa có vé đã hủy"
                else -> "Bạn chưa có vé nào"
            }
    }

    private fun setTabStyle(
        view: TextView,
        selected: Boolean
    ) {
        val bg = GradientDrawable()
        bg.cornerRadius = dp(20).toFloat()

        if (selected) {
            bg.setColor(Color.parseColor("#B31318"))
            bg.setStroke(dp(1), Color.parseColor("#E53935"))
            view.setTextColor(Color.WHITE)
        } else {
            bg.setColor(Color.parseColor("#2A2A2A"))
            bg.setStroke(dp(1), Color.parseColor("#444444"))
            view.setTextColor(Color.parseColor("#BDBDBD"))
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