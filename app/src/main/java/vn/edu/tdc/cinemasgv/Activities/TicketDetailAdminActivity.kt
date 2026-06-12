package vn.edu.tdc.cinemasgv.Activities

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import vn.edu.tdc.cinemasgv.Models.Ticket
import vn.edu.tdc.cinemasgv.Models.TicketStatus
import vn.edu.tdc.cinemasgv.databinding.TicketDetailAdminLayoutBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import com.bumptech.glide.Glide
import vn.edu.tdc.cinemasgv.R
import android.util.Log
import com.google.firebase.storage.ktx.storage
class TicketDetailAdminActivity : AppCompatActivity() {

    private lateinit var binding: TicketDetailAdminLayoutBinding

    private val db = Firebase.firestore

    private var ticketId = ""
    private var currentTicket: Ticket? = null
    private var currentDoc: DocumentSnapshot? = null

    private var isUpdating = false

    private val statusList = TicketStatus.ADMIN_STATUS_LIST

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = TicketDetailAdminLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ticketId = intent.getStringExtra("ticketId") ?: ""

        if (ticketId.isBlank()) {
            showToast("Không tìm thấy mã vé")
            finish()
            return
        }

        setupToolbar()
        setupStatusSpinner()
        setupButtons()
        loadTicket()
    }

    private fun setupToolbar() {
        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun setupStatusSpinner() {
        val adapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            statusList
        ) {
            override fun getView(
                position: Int,
                convertView: View?,
                parent: android.view.ViewGroup
            ): View {
                val view = super.getView(position, convertView, parent) as TextView
                view.setTextColor(Color.WHITE)
                view.textSize = 14f
                view.setPadding(16, 0, 16, 0)
                return view
            }

            override fun getDropDownView(
                position: Int,
                convertView: View?,
                parent: android.view.ViewGroup
            ): View {
                val view = super.getDropDownView(position, convertView, parent) as TextView
                view.setTextColor(Color.BLACK)
                view.textSize = 14f
                view.setPadding(20, 18, 20, 18)
                return view
            }
        }

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        binding.spinnerStatus.adapter = adapter
    }

    private fun setupButtons() {
        binding.btnUpdate.setOnClickListener {
            if (isUpdating) {
                return@setOnClickListener
            }

            updateSelectedStatus()
        }
    }

    private fun loadTicket() {
        db.collection("Tickets")
            .document(ticketId)
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    showToast("Vé không tồn tại")
                    finish()
                    return@addOnSuccessListener
                }

                currentDoc = doc
                currentTicket = docToTicket(doc)

                bindTicketToView(
                    ticket = currentTicket!!,
                    doc = doc
                )
            }
            .addOnFailureListener {
                showToast("Lỗi tải vé: ${it.message}")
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

    private fun bindTicketToView(
        ticket: Ticket,
        doc: DocumentSnapshot
    ) {
        binding.tvTitle.text = "Chi tiết vé #${ticket.id}"
        binding.tvTicketCode.text = "#${ticket.id}"

        binding.tvMovieName.text =
            ticket.tenPhim.ifBlank {
                "Không rõ tên phim"
            }
        if (ticket.hinhAnhPhim.isNotBlank()) {
            Glide.with(this)
                .load(ticket.hinhAnhPhim)
                .placeholder(R.drawable.bg_movie_placeholder)
                .error(R.drawable.bg_movie_placeholder)
                .into(binding.ivMoviePoster)
        } else {
            binding.ivMoviePoster.setImageResource(R.drawable.bg_movie_placeholder)
        }
        binding.tvMovieMeta.text =
            "Suất chiếu ${ticket.gioBatDau.ifBlank { "--:--" }} • ${ticket.ngayChieu.ifBlank { "--/--/----" }}"

        binding.tvCinema.text =
            "Cụm rạp\n${ticket.tenCumRap.ifBlank { "Không rõ cụm rạp" }}"

        binding.tvRoom.text =
            "Phòng chiếu\n${ticket.tenPhong.ifBlank { ticket.maPhong.ifBlank { "Không rõ phòng" } }}"

        binding.tvShowtime.text =
            "Suất chiếu\n${ticket.gioBatDau.ifBlank { "--:--" }} • ${ticket.ngayChieu.ifBlank { "--/--/----" }}"

        binding.tvSeats.text =
            if (ticket.danhSachGhe.isEmpty()) {
                "Số ghế\nChưa có"
            } else {
                "Số ghế\n${ticket.danhSachGhe.joinToString("   ")}"
            }

        binding.tvCustomerName.text =
            "Họ và tên\n${ticket.hoTen.ifBlank { "Không rõ khách hàng" }}"

        binding.tvPhone.text =
            "Số điện thoại\n${ticket.sdt.ifBlank { "Không có" }}"

        binding.tvEmail.text =
            "Email liên hệ\n${ticket.email.ifBlank { "Không có" }}"

        val seatCount = ticket.danhSachGhe.size

        binding.tvTicketPrice.text =
            "Tiền vé ($seatCount ghế)     ${formatMoney(ticket.tongTien)}"

        binding.tvTotalPrice.text =
            "Tổng cộng     ${formatMoney(ticket.tongTien)}"

        val paymentMethod = doc.getString("phuongThucThanhToan")
            ?: doc.getString("paymentMethod")
            ?: "Chưa có"

        binding.tvPaymentMethod.text =
            "Phương thức thanh toán\n$paymentMethod"

        binding.tvTransactionTime.text =
            "Thời gian giao dịch\n${formatTimestamp(ticket.ngayDat)}"

        bindStatusSpinner(ticket.trangThaiVe)
        bindHistory(doc)
    }

    private fun bindStatusSpinner(status: String) {
        val normalized = TicketStatus.normalize(status)
        val index = statusList.indexOf(normalized)

        binding.spinnerStatus.setSelection(
            if (index >= 0) {
                index
            } else {
                0
            }
        )
    }

    private fun bindHistory(doc: DocumentSnapshot) {
        val raw = doc.get("lichSuThayDoi")

        val histories = raw as? List<Map<String, Any>>

        if (histories.isNullOrEmpty()) {
            val status = TicketStatus.normalize(
                doc.getString("trangThaiVe")
            )

            binding.tvHistory.text =
                "◉ Trạng thái hiện tại: $status\nBởi hệ thống - ${formatTimestamp(doc.getTimestamp("ngayCapNhat"))}"

            return
        }

        val text = histories.reversed().joinToString("\n\n") { item ->
            val status = item["trangThai"]?.toString() ?: "Không rõ"
            val user = item["nguoiCapNhat"]?.toString() ?: "Bởi hệ thống"
            val note = item["ghiChu"]?.toString() ?: ""
            val time = item["thoiGian"] as? Timestamp

            val noteText =
                if (note.isBlank()) {
                    ""
                } else {
                    "\n$note"
                }

            "◉ Trạng thái đổi thành $status\n$user - ${formatTimestamp(time)}$noteText"
        }

        binding.tvHistory.text = text
    }

    private fun updateSelectedStatus() {
        if (isUpdating) {
            return
        }

        val ticket = currentTicket ?: return

        val newStatus = binding.spinnerStatus.selectedItem?.toString()
            ?: return

        val oldStatus = TicketStatus.normalize(ticket.trangThaiVe)

        if (newStatus == oldStatus) {
            showToast("Trạng thái chưa thay đổi")
            return
        }

        setUpdating(true)

        when {
            newStatus == TicketStatus.DA_HUY -> {
                updateStatusAndReleaseSeats(
                    ticket = ticket,
                    newStatus = newStatus
                )
            }

            oldStatus == TicketStatus.DA_HUY -> {
                updateStatusAndBookSeatsAgain(
                    ticket = ticket,
                    newStatus = newStatus
                )
            }

            else -> {
                updateTicketStatusOnly(
                    ticket = ticket,
                    newStatus = newStatus
                )
            }
        }
    }

    private fun updateTicketStatusOnly(
        ticket: Ticket,
        newStatus: String
    ) {
        val ticketRef = db.collection("Tickets")
            .document(ticket.id)

        db.runTransaction { tx ->
            val ticketSnap = tx.get(ticketRef)

            val latestStatus = TicketStatus.normalize(
                ticketSnap.getString("trangThaiVe")
            )

            if (latestStatus == newStatus) {
                return@runTransaction false
            }

            val now = Timestamp.now()

            val data = mutableMapOf<String, Any>(
                "trangThaiVe" to newStatus,
                "ngayCapNhat" to now,
                "lichSuThayDoi" to FieldValue.arrayUnion(
                    buildHistoryItem(
                        status = newStatus,
                        time = now
                    )
                )
            )

            if (newStatus == TicketStatus.DA_SU_DUNG) {
                data["checkedInAt"] = now
            }

            tx.update(
                ticketRef,
                data
            )

            true
        }.addOnSuccessListener { changed ->
            if (changed) {
                finishAfterUpdate("Đã cập nhật trạng thái")
            } else {
                finishAfterUpdate("Trạng thái đã được cập nhật trước đó")
            }
        }.addOnFailureListener {
            handleUpdateError("Lỗi cập nhật: ${it.message}")
        }
    }

    private fun updateStatusAndReleaseSeats(
        ticket: Ticket,
        newStatus: String
    ) {
        val ticketRef = db.collection("Tickets")
            .document(ticket.id)

        val showtimeDocId = ticket.showtimeId.ifBlank {
            ticket.maLichChieu
        }

        if (showtimeDocId.isBlank()) {
            updateTicketStatusOnly(
                ticket = ticket,
                newStatus = newStatus
            )
            return
        }

        val showtimeRef = db.collection("Showtimes")
            .document(showtimeDocId)

        db.runTransaction { tx ->
            val ticketSnap = tx.get(ticketRef)

            val latestStatus = TicketStatus.normalize(
                ticketSnap.getString("trangThaiVe")
            )

            if (latestStatus == newStatus) {
                return@runTransaction false
            }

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

            val now = Timestamp.now()

            tx.update(
                ticketRef,
                mapOf(
                    "trangThaiVe" to newStatus,
                    "canceledAt" to now,
                    "ngayCapNhat" to now,
                    "lichSuThayDoi" to FieldValue.arrayUnion(
                        buildHistoryItem(
                            status = newStatus,
                            time = now
                        )
                    )
                )
            )

            true
        }.addOnSuccessListener { changed ->
            if (changed) {
                finishAfterUpdate("Đã hủy vé và mở lại ghế")
            } else {
                finishAfterUpdate("Vé đã được hủy trước đó")
            }
        }.addOnFailureListener {
            handleUpdateError("Lỗi hủy vé: ${it.message}")
        }
    }

    private fun updateStatusAndBookSeatsAgain(
        ticket: Ticket,
        newStatus: String
    ) {
        val ticketRef = db.collection("Tickets")
            .document(ticket.id)

        val showtimeDocId = ticket.showtimeId.ifBlank {
            ticket.maLichChieu
        }

        if (showtimeDocId.isBlank()) {
            updateTicketStatusOnly(
                ticket = ticket,
                newStatus = newStatus
            )
            return
        }

        val showtimeRef = db.collection("Showtimes")
            .document(showtimeDocId)

        db.runTransaction { tx ->
            val ticketSnap = tx.get(ticketRef)

            val latestStatus = TicketStatus.normalize(
                ticketSnap.getString("trangThaiVe")
            )

            if (latestStatus == newStatus) {
                return@runTransaction false
            }

            val showtimeSnap = tx.get(showtimeRef)

            val bookedSeats =
                if (showtimeSnap.exists()) {
                    showtimeSnap.get("bookedSeats") as? List<String>
                        ?: emptyList()
                } else {
                    emptyList()
                }

            val duplicatedSeat = ticket.danhSachGhe.firstOrNull { seatId ->
                bookedSeats.contains(seatId)
            }

            if (duplicatedSeat != null) {
                throw Exception("Ghế $duplicatedSeat đã được người khác đặt")
            }

            val newBookedSeats = bookedSeats.toMutableSet()
            newBookedSeats.addAll(ticket.danhSachGhe)

            tx.set(
                showtimeRef,
                mapOf(
                    "lichChieuId" to ticket.maLichChieu,
                    "bookedSeats" to newBookedSeats.toList()
                ),
                SetOptions.merge()
            )

            val now = Timestamp.now()

            val data = mutableMapOf<String, Any>(
                "trangThaiVe" to newStatus,
                "ngayCapNhat" to now,
                "lichSuThayDoi" to FieldValue.arrayUnion(
                    buildHistoryItem(
                        status = newStatus,
                        time = now
                    )
                )
            )

            if (newStatus == TicketStatus.DA_SU_DUNG) {
                data["checkedInAt"] = now
            }

            tx.update(
                ticketRef,
                data
            )

            true
        }.addOnSuccessListener { changed ->
            if (changed) {
                finishAfterUpdate("Đã cập nhật trạng thái và khóa lại ghế")
            } else {
                finishAfterUpdate("Trạng thái đã được cập nhật trước đó")
            }
        }.addOnFailureListener {
            handleUpdateError("Lỗi cập nhật: ${it.message}")
        }
    }

    private fun buildHistoryItem(
        status: String,
        time: Timestamp
    ): Map<String, Any> {
        return mapOf(
            "trangThai" to status,
            "thoiGian" to time,
            "nguoiCapNhat" to "Bởi hệ thống",
            "ghiChu" to "Cập nhật từ màn chi tiết vé admin"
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

    private fun formatMoney(value: Double): String {
        val formatter = NumberFormat.getNumberInstance(
            Locale("vi", "VN")
        )

        return "${formatter.format(value)}đ"
    }

    private fun formatTimestamp(timestamp: Timestamp?): String {
        if (timestamp == null) {
            return "--/--/---- --:--"
        }

        val format = SimpleDateFormat(
            "dd/MM/yyyy - HH:mm:ss",
            Locale("vi", "VN")
        )

        return format.format(timestamp.toDate())
    }

    private fun setUpdating(value: Boolean) {
        isUpdating = value

        binding.btnUpdate.isEnabled = !value

        binding.btnUpdate.alpha =
            if (value) {
                0.5f
            } else {
                1f
            }

        binding.btnUpdate.text =
            if (value) {
                "ĐANG CẬP NHẬT..."
            } else {
                "▣  CẬP NHẬT"
            }
    }

    private fun finishAfterUpdate(message: String) {
        showToast(message)
        setResult(RESULT_OK)
        finish()
    }

    private fun handleUpdateError(message: String) {
        showToast(message)
        setUpdating(false)
    }

    private fun showToast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}