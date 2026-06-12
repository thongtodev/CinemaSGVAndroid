package vn.edu.tdc.cinemasgv.Activities

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.method.TimeKeyListener
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import vn.edu.tdc.cinemasgv.Models.TaiKhoan
import vn.edu.tdc.cinemasgv.Models.Ticket
import vn.edu.tdc.cinemasgv.Models.TicketStatus
import vn.edu.tdc.cinemasgv.Models.Voucher
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.TicketDetailLayoutBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

class TicketDetailActivity : AppCompatActivity() {

    private lateinit var binding: TicketDetailLayoutBinding

    private val db = Firebase.firestore

    private var ticketId = ""
    private var currentTicket: Ticket? = null
    private var isCanceling = false
    private var tongTien = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = TicketDetailLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ticketId = intent.getStringExtra("ticketId") ?: ""

        if (ticketId.isBlank()) {
            showToast("Không tìm thấy mã vé")
            finish()
            return
        }

        binding.btnBack.setOnClickListener {
            startActivity(Intent(this, TrangChuActivity::class.java))
        }

        binding.btnCancelTicket.setOnClickListener {
            val ticket = currentTicket ?: return@setOnClickListener

            if (isCanceling) {
                return@setOnClickListener
            }

            confirmCancelTicket(ticket)
        }

        loadTicket()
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

                val ticket = docToTicket(doc)

                currentTicket = ticket

                bindTicket(ticket)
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

    private fun bindTicket(ticket: Ticket) {
        binding.tvMovieName.text =
            ticket.tenPhim.ifBlank {
                "Không rõ tên phim"
            }

        binding.tvCinemaRoom.text =
            "${ticket.tenCumRap.ifBlank { "Không rõ rạp" }} - ${ticket.tenPhong.ifBlank { ticket.maPhong }}"

        binding.tvCinemaAddress.text =
            ticket.diaChiCumRap.ifBlank {
                "Chưa có địa chỉ"
            }

        binding.tvDate.text =
            ticket.ngayChieu.ifBlank {
                "--/--/----"
            }

        binding.tvStartTime.text =
            ticket.gioBatDau.ifBlank {
                "--:--"
            }

        binding.tvEndTime.text =
            ticket.gioKetThuc.ifBlank {
                "--:--"
            }

        binding.tvSeats.text =
            if (ticket.danhSachGhe.isEmpty()) {
                "Chưa có"
            } else {
                ticket.danhSachGhe.joinToString(", ")
            }

        binding.tvTicketCode.text =
            "MÃ VÉ: ${ticket.id}"

        val status = TicketStatus.normalize(ticket.trangThaiVe)

        binding.tvStatus.text =
            status.uppercase(Locale.getDefault())

        val formatter = NumberFormat.getNumberInstance(
            Locale("vi", "VN")
        )

        binding.tvTotalPrice.text =
            "${formatter.format(ticket.tongTien)}đ"

        binding.tvCustomer.text =
            ticket.hoTen.ifBlank {
                "Không rõ khách hàng"
            }

        binding.tvPhone.text =
            ticket.sdt.ifBlank {
                "Không có"
            }

        binding.tvEmail.text =
            ticket.email.ifBlank {
                "Không có"
            }

        binding.tvBookedTime.text =
            formatTimestamp(ticket.ngayDat)

        if (ticket.hinhAnhPhim.isNotBlank()) {
            Glide.with(this)
                .load(ticket.hinhAnhPhim)
                .placeholder(R.drawable.bg_movie_placeholder)
                .error(R.drawable.bg_movie_placeholder)
                .centerCrop()
                .into(binding.ivPoster)
        } else {
            binding.ivPoster.setImageResource(R.drawable.bg_movie_placeholder)
        }

        updateCancelButton(status)
    }

    private fun updateCancelButton(status: String) {
        val canCancel =
            status != "Đã hủy" &&
                    status != "Đã sử dụng"

        binding.btnCancelTicket.visibility =
            if (canCancel) {
                View.VISIBLE
            } else {
                View.GONE
            }

        binding.btnCancelTicket.isEnabled = canCancel
    }

    private fun confirmCancelTicket(ticket: Ticket) {
        AlertDialog.Builder(this)
            .setTitle("Hủy vé")
            .setMessage("Bạn có chắc muốn hủy vé này không?")
            .setPositiveButton("Hủy vé") { _, _ ->
                cancelTicket(ticket)
            }
            .setNegativeButton("Không", null)
            .show()
    }

    private fun cancelTicket(ticket: Ticket) {
        if (ticket.id.isBlank()) {
            showToast("Không tìm thấy mã vé")
            return
        }

        if (ticket.danhSachGhe.isEmpty()) {
            showToast("Vé chưa có danh sách ghế")
            return
        }

        setCanceling(true)

        val ticketRef = db.collection("Tickets")
            .document(ticket.id)

        val showtimeDocId = ticket.showtimeId.ifBlank {
            ticket.maLichChieu
        }

        if (showtimeDocId.isBlank()) {
            updateTicketCanceledOnly(ticket)
            return
        }

        val showtimeRef = db.collection("Showtimes")
            .document(showtimeDocId)

        db.runTransaction { tx ->
            val ticketSnap = tx.get(ticketRef)

            val latestStatus = TicketStatus.normalize(
                ticketSnap.getString("trangThaiVe")
            )

            if (latestStatus == "Đã hủy") {
                return@runTransaction false
            }

            if (latestStatus == "Đã sử dụng") {
                throw Exception("Vé đã sử dụng, không thể hủy")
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
                    "trangThaiVe" to "Đã hủy",
                    "canceledAt" to now,
                    "ngayCapNhat" to now,
                    "lichSuThayDoi" to FieldValue.arrayUnion(
                        buildHistoryItem(
                            status = "Đã hủy",
                            time = now
                        )
                    )
                )
            )

            true
        }.addOnSuccessListener { changed ->
            if (changed) {
                showToast("Đã hủy vé!")
                    createVoucher(ticket)
            } else {
                showToast("Vé đã được hủy trước đó")
            }
            loadTicket()
            setCanceling(false)
        }.addOnFailureListener {
            showToast("Lỗi hủy vé: ${it.message}")
            setCanceling(false)
        }
    }

    private fun updateTicketCanceledOnly(ticket: Ticket) {
        val ticketRef = db.collection("Tickets")
            .document(ticket.id)

        val now = Timestamp.now()

        ticketRef.update(
            mapOf(
                "trangThaiVe" to "Đã hủy",
                "canceledAt" to now,
                "ngayCapNhat" to now,
                "lichSuThayDoi" to FieldValue.arrayUnion(
                    buildHistoryItem(
                        status = "Đã hủy",
                        time = now
                    )
                )
            )
        ).addOnSuccessListener {
            showToast("Đã hủy vé")
            createVoucher(ticket)
            loadTicket()
            setCanceling(false)
        }.addOnFailureListener {
            showToast("Lỗi hủy vé: ${it.message}")
            setCanceling(false)
        }
    }

    private fun buildHistoryItem(
        status: String,
        time: Timestamp
    ): Map<String, Any> {
        return mapOf(
            "trangThai" to status,
            "thoiGian" to time,
            "nguoiCapNhat" to "Người dùng",
            "ghiChu" to "Người dùng hủy vé từ màn chi tiết vé"
        )
    }

    private fun setCanceling(value: Boolean) {
        isCanceling = value

        binding.btnCancelTicket.isEnabled = !value

        binding.btnCancelTicket.alpha =
            if (value) {
                0.5f
            } else {
                1f
            }

        binding.btnCancelTicket.text =
            if (value) {
                "ĐANG HỦY..."
            } else {
                "HỦY VÉ"
            }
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

    private fun showToast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun createVoucher(ticket: Ticket) {
        val docRef = db.collection("Vouchers").document("V${ticket.id}")
        val voucher = Voucher(
            idVoucher = "V${ticket.id}",
            giaTriThucTe = "${ticket.tongTien}",
            tenVoucher = "Voucher hoàn tiền hủy vé (Giá vé: ${ticket.tongTien.toInt()}đ)",
            idTk = listOf(ticket.sdt),
            anhVoucher = "https://firebasestorage.googleapis.com/v0/b/cinemasgv.firebasestorage.app/o/Voucher_Ticket%2Fticket_3824092.png?alt=media&token=e2e4fd17-07b8-409c-8302-36dff28c5095",
            idphanLoai = "PL004",
            moTa = "Voucher đền bù sao khi bạn hủy vé",
            diemChi = 0,
            heThongApDung = listOf("Áp dụng toàn bộ hệ thống"),
        )
        docRef.set(voucher).addOnSuccessListener {
            userVoucher(voucher)
        }
        db.collection("Accounts")
            .document(ticket.sdt)
            .get()
            .addOnSuccessListener { snapshot ->
                val user = snapshot.toObject(TaiKhoan::class.java)

                user?.let {
                    it.diem -= (ticket.tongTien / 1000).roundToInt()
                    if (it.diem < 0 ) it.diem = 0
                    db.collection("Accounts")
                        .document(it.sdt)
                        .set(it)
                }
            }
    }

    private fun userVoucher(voucher: Voucher) {
        var dbRef = db.collection("Accounts").document(voucher.idTk[0])
        dbRef.get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val user = document.toObject(TaiKhoan::class.java)!!
                    user.listVoucher.add(voucher)
                    dbRef.set(user)
                }
            }
    }
}