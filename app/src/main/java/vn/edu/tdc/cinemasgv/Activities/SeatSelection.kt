package vn.edu.tdc.cinemasgv.Activities

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import vn.edu.tdc.cinemasgv.Adapters.SeatAdapter
import vn.edu.tdc.cinemasgv.Models.Seat
import vn.edu.tdc.cinemasgv.databinding.SeatSelectionLayoutBinding
import java.text.NumberFormat
import java.util.Date
import java.util.Locale
import vn.edu.tdc.cinemasgv.Models.TicketStatus
class SeatSelection : AppCompatActivity() {

    private lateinit var binding: SeatSelectionLayoutBinding

    private val db = Firebase.firestore
    private val seatList = mutableListOf<Seat>()

    private lateinit var adapter: SeatAdapter

    private var lichChieuId = ""
    private var currentShowtimeId = ""

    private var roomDocId = ""
    private var maPhong = ""
    private var tenPhong = ""
    private var maCumRap = ""
    private var tenCumRap = ""
    private var tenKhuVuc = ""
    private var tenQuan = ""

    private var maPhim = ""
    private var tenPhim = ""
    private var ngayChieu = ""
    private var gioBatDau = ""
    private var gioKetThuc = ""

    private var currentTotalPrice = 0
    private var countDownTimer: CountDownTimer? = null

    private var sdt: String = ""
    private var hinhAnhPhim = ""
    private var diaChiCumRap = ""

    private var hoTen = ""
    private var email = ""
    companion object {
        const val HOLD_MINUTES = 5

        const val PRICE_NORMAL = 85000
        const val PRICE_VIP = 105000
        const val PRICE_COUPLE = 150000
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = SeatSelectionLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        // --- THAY THẾ ĐOẠN ĐỌC USER TRONG onCreate() THÀNH ĐOẠN NÀY ---
        val prefs = getSharedPreferences("USER", MODE_PRIVATE)

// Lấy từ Intent trước (nếu có), nếu không thì lấy thẳng từ SharedPreferences
        sdt = intent.getStringExtra("PHONE") ?: prefs.getString("PHONE", "") ?: ""
        hoTen = intent.getStringExtra("NAME") ?: prefs.getString("NAME", "") ?: ""
        email = intent.getStringExtra("EMAIL") ?: prefs.getString("EMAIL", "") ?: ""
// ---------------------------------------------------------------------
// -------------------------------------


        lichChieuId = intent.getStringExtra("lichChieuId") ?: ""
        currentShowtimeId = lichChieuId

        if (lichChieuId.isEmpty()) {
            showToast("Không tìm thấy lịch chiếu")
            finish()
            return
        }

        adapter = SeatAdapter(seatList) { seat ->
            handleSeatClick(seat)
        }

        binding.rvSeats.adapter = adapter

        setupClickListeners()
        updatePrice()
        loadLichChieu()
    }

    private fun setupClickListeners() {
        binding.btnBook.setOnClickListener {

            val selectedSeats = seatList.filter {
                (it.isSelected || it.heldByMe) && !it.isBooked
            }

            if (selectedSeats.isEmpty()) {
                showToast("Vui lòng chọn ghế")
                return@setOnClickListener
            }

            // Chỉ kiểm tra đăng nhập khi bấm MUA VÉ
            if (sdt.isBlank()) {
                showToast("Vui lòng đăng nhập để đặt vé")
                return@setOnClickListener
            }

            val ids = selectedSeats.map { it.id }

            processBooking(ids)
        }
    }

    private fun loadLichChieu() {
        db.collection("LichChieu")
            .document(lichChieuId)
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    showToast("Lịch chiếu không tồn tại")
                    finish()
                    return@addOnSuccessListener
                }

                maPhim = doc.getString("maPhim") ?: ""
                tenPhim = doc.getString("tenPhim")
                    ?: doc.getString("movieName")
                            ?: ""
                hinhAnhPhim = doc.getString("hinhAnhPhim") ?: ""

                diaChiCumRap = doc.getString("diaChiCumRap") ?: ""
                maCumRap = doc.getString("maCumRap") ?: ""
                tenCumRap = doc.getString("tenCumRap")
                    ?: doc.getString("cinemaName")
                            ?: ""

                tenKhuVuc = doc.getString("tenKhuVuc") ?: ""
                tenQuan = doc.getString("tenQuan") ?: ""

                maPhong = doc.getString("maPhong") ?: ""
                tenPhong = doc.getString("tenPhong")
                    ?: doc.getString("roomName")
                            ?: maPhong

                ngayChieu = doc.getString("ngayChieu") ?: ""
                gioBatDau = doc.getString("gioBatDau") ?: ""
                gioKetThuc = doc.getString("gioKetThuc") ?: ""

                roomDocId = doc.getString("roomId")
                    ?: doc.getString("phongId")
                            ?: buildRoomDocId()

                currentShowtimeId = doc.getString("showtimeId") ?: lichChieuId

                updateHeaderInfo()
                fetchRoomData()
            }
            .addOnFailureListener {
                showToast("Lỗi tải lịch chiếu: ${it.message}")
            }
    }

    private fun buildRoomDocId(): String {
        return if (maCumRap.isNotEmpty() && maPhong.isNotEmpty()) {
            "${maCumRap}_${maPhong}"
        } else {
            maPhong
        }
    }

    private fun updateHeaderInfo() {
        binding.tvMovieName.text =
            if (tenPhim.isNotEmpty()) {
                tenPhim
            } else {
                "Tên phim"
            }

        val locationText = listOf(
            tenKhuVuc,
            tenQuan
        ).filter { it.isNotEmpty() }
            .joinToString(" - ")

        val cinemaText = if (locationText.isNotEmpty()) {
            "$tenCumRap • $locationText"
        } else {
            tenCumRap
        }

        binding.tvShowtimeInfo.text = listOf(
            cinemaText,
            tenPhong,
            buildShowTimeText()
        ).filter { it.isNotEmpty() }
            .joinToString(" • ")
    }

    private fun fetchRoomData() {
        if (roomDocId.isNotEmpty()) {
            db.collection("Rooms")
                .document(roomDocId)
                .get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        bindRoomData(doc)
                    } else {
                        queryRoomByMaPhong()
                    }
                }
                .addOnFailureListener {
                    queryRoomByMaPhong()
                }
        } else {
            queryRoomByMaPhong()
        }
    }

    private fun queryRoomByMaPhong() {
        if (maPhong.isEmpty()) {
            showToast("Không tìm thấy mã phòng")
            return
        }

        db.collection("Rooms")
            .whereEqualTo("maPhong", maPhong)
            .get()
            .addOnSuccessListener { snapshot ->
                val roomDoc = snapshot.documents.firstOrNull { doc ->
                    maCumRap.isEmpty() || doc.getString("maCumRap") == maCumRap
                } ?: snapshot.documents.firstOrNull()

                if (roomDoc == null) {
                    showToast("Không tìm thấy phòng chiếu")
                    return@addOnSuccessListener
                }

                bindRoomData(roomDoc)
            }
            .addOnFailureListener {
                showToast("Lỗi tải phòng chiếu: ${it.message}")
            }
    }

    private fun bindRoomData(doc: DocumentSnapshot) {
        val cols = readInt(
            doc,
            "soCot",
            "columns",
            "cols"
        ).takeIf { it > 0 } ?: 10

        @Suppress("UNCHECKED_CAST")
        val config = doc.get("mapConfig") as? List<Map<String, Any>>
            ?: run {
                showToast("Phòng chưa có sơ đồ ghế")
                return
            }

        val layoutManager = GridLayoutManager(
            this,
            cols
        )

        layoutManager.spanSizeLookup =
            object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int {
                    return when (seatList.getOrNull(position)?.type) {
                        Seat.TYPE_COUPLE -> 2
                        else -> 1
                    }
                }
            }

        binding.rvSeats.layoutManager = layoutManager
        setupSeatRecyclerWidth(cols)

        listenSeatState(config)
    }

    private fun listenSeatState(config: List<Map<String, Any>>) {
        db.collection("Showtimes")
            .document(currentShowtimeId)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    showToast("Lỗi tải trạng thái ghế")
                    return@addSnapshotListener
                }

                val bookedFromShowtime =
                    snap?.get("bookedSeats") as? List<String> ?: emptyList()

                val heldSeats =
                    snap?.get("heldSeats") as? Map<String, Any> ?: emptyMap()

                loadBookedSeatsFromTickets { bookedFromTickets ->
                    val bookedSet = mutableSetOf<String>()
                    bookedSet.addAll(bookedFromShowtime)
                    bookedSet.addAll(bookedFromTickets)
                    val localSelectedIds = seatList
                        .filter { it.isSelected }
                        .map { it.id }
                        .toSet()
                    seatList.clear()

                    config.forEach { item ->
                        val id = item["id"]?.toString() ?: ""

                        if (id.isEmpty()) {
                            return@forEach
                        }

                        val type = parseSeatType(item["type"])

                        val holdData = heldSeats[id] as? Map<*, *>

                        var isHeld = false
                        var heldByMe = false

                        if (holdData != null) {
                            val expires = holdData["expiresAt"] as? Timestamp
                            val holder = holdData["userId"]?.toString() ?: ""

                            if (expires != null && expires.toDate().after(Date())) {
                                isHeld = true
                                heldByMe = holder == sdt
                            }
                        }

                        seatList.add(
                            Seat(
                                id = id,
                                type = type,
                                isSelected = localSelectedIds.contains(id) &&
                                        !bookedSet.contains(id) &&
                                        !(isHeld && !heldByMe),
                                isBooked = bookedSet.contains(id),
                                isHeld = isHeld,
                                heldByMe = heldByMe
                            )
                        )
                    }

                    adapter.notifyDataSetChanged()
                    updatePrice()
                    checkMyHeldSeats()
                }
            }
    }

    private fun handleSeatClick(seat: Seat) {
        if (seat.isBooked) return

        if (seat.type == Seat.TYPE_EMPTY) return

        if (seat.isHeld && !seat.heldByMe) {
            showToast("Ghế đang được giữ")
            return
        }

        // Nếu là ghế mình đã giữ từ trước thì cho bỏ giữ
        if (seat.heldByMe) {
            if (sdt.isNotBlank()) {
                releaseSeat(seat.id)
            }
            return
        }

        // Chỉ chọn tạm để xem giá, chưa cần đăng nhập
        seat.isSelected = !seat.isSelected

        val index = seatList.indexOfFirst { it.id == seat.id }

        if (index != -1) {
            adapter.notifyItemChanged(index)
        } else {
            adapter.notifyDataSetChanged()
        }

        updatePrice()
    }

    private fun holdSeat(seatId: String) {
        val ref = db.collection("Showtimes")
            .document(currentShowtimeId)

        db.runTransaction { tx ->
            val snap = tx.get(ref)

            val booked =
                snap.get("bookedSeats") as? List<String> ?: emptyList()

            val held =
                snap.get("heldSeats") as? Map<String, Any> ?: emptyMap()

            if (booked.contains(seatId)) {
                throw Exception("Ghế đã được đặt")
            }

            val currentHold = held[seatId] as? Map<*, *>

            if (currentHold != null) {
                val expires = currentHold["expiresAt"] as? Timestamp
                val holder = currentHold["userId"]?.toString() ?: ""

                if (expires != null && expires.toDate().after(Date())) {
                    if (holder != sdt) {
                        throw Exception("Ghế đang được giữ")
                    }
                }
            }

            val expireTime = Timestamp(
                Date(System.currentTimeMillis() + HOLD_MINUTES * 60 * 1000)
            )

            val newHeld = held.toMutableMap()

            newHeld[seatId] = mapOf(
                "userId" to sdt,
                "expiresAt" to expireTime
            )

            tx.set(
                ref,
                mapOf(
                    "lichChieuId" to lichChieuId,
                    "bookedSeats" to booked,
                    "heldSeats" to newHeld
                ),
                SetOptions.merge()
            )

        }.addOnSuccessListener {
            showToast("Đã giữ ghế 5 phút")
        }.addOnFailureListener {
            showToast(it.message ?: "Không thể giữ ghế")
        }
    }

    private fun releaseSeat(seatId: String) {
        val ref = db.collection("Showtimes")
            .document(currentShowtimeId)

        db.runTransaction { tx ->
            val snap = tx.get(ref)

            val held =
                (snap.get("heldSeats") as? Map<String, Any>)
                    ?.toMutableMap()
                    ?: mutableMapOf()

            val currentHold = held[seatId] as? Map<*, *>
            val holder = currentHold?.get("userId")?.toString() ?: ""

            if (holder == sdt) {
                held.remove(seatId)
            }

            tx.set(
                ref,
                mapOf("heldSeats" to held),
                SetOptions.merge()
            )

        }.addOnSuccessListener {
            checkMyHeldSeats()
        }
    }

    private fun processBooking(selectedIds: List<String>) {
        binding.btnBook.isEnabled = true
        binding.btnBook.text = "MUA VÉ"

        // Gom toàn bộ thông tin chuẩn theo Firestore của bạn để gửi đi
        val intent = Intent(this, ThanhToan::class.java).apply {
            putExtra("sdt", sdt)
            putExtra("hoTen", hoTen)
            putExtra("email", email) // Truyền thêm email sang
            putExtra("lichChieuId", lichChieuId)
            putExtra("currentShowtimeId", currentShowtimeId)
            putExtra("maPhim", maPhim)
            putExtra("tenPhim", tenPhim)
            putExtra("hinhAnhPhim", hinhAnhPhim)
            putExtra("maCumRap", maCumRap)
            putExtra("tenCumRap", tenCumRap)
            putExtra("diaChiCumRap", diaChiCumRap)
            putExtra("maPhong", maPhong)
            putExtra("tenPhong", tenPhong)
            putExtra("ngayChieu", ngayChieu) // Định dạng yyyy-MM-dd giống trong ảnh
            putExtra("gioBatDau", gioBatDau)
            putExtra("gioKetThuc", gioKetThuc)
            // Trong intent apply của SeatSelection.kt
            putExtra("tongTien", currentTotalPrice.toDouble()) // Truyền dạng Double // Số tiền dạng Int
            putStringArrayListExtra("danhSachGhe", ArrayList(selectedIds))
        }
        startActivity(intent)
    }

    private fun runBookingTransaction(selectedIds: List<String>) {
        val ref = db.collection("Showtimes")
            .document(currentShowtimeId)

        db.runTransaction { tx ->
            val snap = tx.get(ref)

            val booked =
                snap.get("bookedSeats") as? List<String> ?: emptyList()

            val held =
                (snap.get("heldSeats") as? Map<String, Any>)
                    ?.toMutableMap()
                    ?: mutableMapOf()

            if (selectedIds.any { booked.contains(it) }) {
                throw Exception("Có ghế đã được mua")
            }

            selectedIds.forEach { seatId ->
                val holdData = held[seatId] as? Map<*, *>

                if (holdData != null) {
                    val holder = holdData["userId"]?.toString() ?: ""
                    val expires = holdData["expiresAt"] as? Timestamp

                    val stillHeld =
                        expires != null && expires.toDate().after(Date())

                    if (stillHeld && holder != sdt) {
                        throw Exception("Ghế $seatId đang được người khác giữ")
                    }
                }
            }

            val newBooked = booked.toMutableSet()
            newBooked.addAll(selectedIds)

            selectedIds.forEach { seatId ->
                held.remove(seatId)
            }

            tx.set(
                ref,
                mapOf(
                    "lichChieuId" to lichChieuId,
                    "bookedSeats" to newBooked.toList(),
                    "heldSeats" to held
                ),
                SetOptions.merge()
            )

        }.addOnSuccessListener {
            createTicket(selectedIds)
        }.addOnFailureListener {
            showToast(it.message ?: "Không thể mua vé")

            binding.btnBook.isEnabled = true
            binding.btnBook.text = "MUA VÉ"
        }
    }

    private fun createTicket(selectedIds: List<String>) {
        val ticketId = db.collection("Tickets")
            .document()
            .id

        val ticketData = hashMapOf(
            "id" to ticketId,

            // Người đặt vé
            "sdt" to sdt,
            "hoTen" to hoTen,
            "email" to email,

            // Lịch chiếu
            "maLichChieu" to lichChieuId,
            "showtimeId" to currentShowtimeId,

            // Phim
            "maPhim" to maPhim,
            "tenPhim" to tenPhim,
            "hinhAnhPhim" to hinhAnhPhim,

            // Cụm rạp
            "maCumRap" to maCumRap,
            "tenCumRap" to tenCumRap,
            "diaChiCumRap" to diaChiCumRap,

            // Phòng chiếu
            "maPhong" to maPhong,
            "tenPhong" to tenPhong,

            // Thời gian chiếu
            "ngayChieu" to ngayChieu,
            "gioBatDau" to gioBatDau,
            "gioKetThuc" to gioKetThuc,

            // Ghế
            "danhSachGhe" to selectedIds,

            // Tiền vé
            "tongTien" to currentTotalPrice.toDouble(),

            // Trạng thái
            "trangThaiVe" to TicketStatus.CHUA_SU_DUNG,

            "ngayDat" to Timestamp.now(),
            "ngayCapNhat" to Timestamp.now()
        )

        db.collection("Tickets")
            .document(ticketId)
            .set(ticketData)
            .addOnSuccessListener {
                showToast("Đặt vé thành công")

                stopHoldTimer()

                binding.btnBook.isEnabled = true
                binding.btnBook.text = "MUA VÉ"

                finish()
            }
            .addOnFailureListener {
                showToast("Lỗi tạo vé: ${it.message}")

                binding.btnBook.isEnabled = true
                binding.btnBook.text = "MUA VÉ"
            }
    }

    private fun loadBookedSeatsFromTickets(callback: (Set<String>) -> Unit) {
        val result = mutableSetOf<String>()
        var finished = 0

        fun done() {
            finished++

            if (finished == 2) {
                callback(result)
            }
        }

        db.collection("Tickets")
            .whereEqualTo("maLichChieu", lichChieuId)
            .get()
            .addOnSuccessListener { snapshot ->
                snapshot.documents.forEach { doc ->
                    val status = TicketStatus.normalize(
                        doc.getString("trangThaiVe")
                    )

                    if (status != TicketStatus.DA_HUY) {
                        result.addAll(readSeatIdsFromTicket(doc))
                    }
                }

                done()
            }
            .addOnFailureListener {
                done()
            }

        db.collection("Ve")
            .whereEqualTo("lichChieuId", lichChieuId)
            .get()
            .addOnSuccessListener { snapshot ->
                snapshot.documents.forEach { doc ->
                    result.addAll(readSeatIdsFromTicket(doc))
                }

                done()
            }
            .addOnFailureListener {
                done()
            }
    }

    private fun readSeatIdsFromTicket(doc: DocumentSnapshot): List<String> {
        val raw = doc.get("danhSachGhe")

        if (raw is List<*>) {
            return raw.mapNotNull {
                it?.toString()
            }.filter {
                it.isNotEmpty()
            }.distinct()
        }

        return emptyList()
    }

    private fun startHoldTimer() {
        binding.layoutTimer.visibility = View.VISIBLE

        countDownTimer?.cancel()

        countDownTimer = object : CountDownTimer(
            HOLD_MINUTES * 60 * 1000L,
            1000
        ) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = (millisUntilFinished / 1000) / 60
                val seconds = (millisUntilFinished / 1000) % 60

                binding.tvTimer.text = String.format(
                    "%02d:%02d",
                    minutes,
                    seconds
                )
            }

            override fun onFinish() {
                stopHoldTimer()
                releaseAllMySeats()

                showToast("Hết thời gian giữ ghế")
            }
        }.start()
    }

    private fun stopHoldTimer() {
        countDownTimer?.cancel()
        binding.layoutTimer.visibility = View.GONE
    }

    private fun checkMyHeldSeats() {
        val hasSeat = seatList.any {
            it.heldByMe
        }

        if (hasSeat) {
            if (binding.layoutTimer.visibility != View.VISIBLE) {
                startHoldTimer()
            }
        } else {
            stopHoldTimer()
        }
    }

    private fun releaseAllMySeats() {
        val mySeats = seatList.filter {
            it.heldByMe
        }

        mySeats.forEach {
            releaseSeat(it.id)
        }
    }

    private fun updatePrice() {
        val selectedSeats = seatList.filter {
            (it.isSelected || it.heldByMe) && !it.isBooked
        }

        currentTotalPrice = selectedSeats.sumOf { seat ->
            when (seat.type) {
                Seat.TYPE_VIP -> PRICE_VIP
                Seat.TYPE_COUPLE -> PRICE_COUPLE
                else -> PRICE_NORMAL
            }
        }

        val formatter = NumberFormat.getNumberInstance(
            Locale("vi", "VN")
        )

        binding.tvTotalPrice.text =
            "${formatter.format(currentTotalPrice)} đ"

        binding.tvSelectedSeats.text =
            if (selectedSeats.isEmpty()) {
                "Ghế: Chưa chọn"
            } else {
                "Ghế: ${selectedSeats.joinToString(", ") { it.id }}"
            }

        binding.btnBook.isEnabled = selectedSeats.isNotEmpty()
        binding.btnBook.alpha =
            if (selectedSeats.isNotEmpty()) {
                1f
            } else {
                0.5f
            }
    }

    private fun setupSeatRecyclerWidth(cols: Int) {
        val seatCellSize = dp(50)

        val params = binding.rvSeats.layoutParams
        params.width = cols * seatCellSize
        params.height = ViewGroup.LayoutParams.MATCH_PARENT

        binding.rvSeats.layoutParams = params
    }

    private fun parseSeatType(value: Any?): Int {
        return when (value) {
            is Long -> value.toInt()
            is Int -> value
            is Double -> value.toInt()
            is Float -> value.toInt()
            is String -> {
                when (value.uppercase(Locale.getDefault())) {
                    "EMPTY", "TYPE_EMPTY", "TRỐNG", "0" -> Seat.TYPE_EMPTY
                    "VIP", "TYPE_VIP", "2" -> Seat.TYPE_VIP
                    "COUPLE", "TYPE_COUPLE", "ĐÔI", "3" -> Seat.TYPE_COUPLE
                    else -> Seat.TYPE_NORMAL
                }
            }

            else -> Seat.TYPE_NORMAL
        }
    }

    private fun readInt(
        doc: DocumentSnapshot,
        vararg fields: String
    ): Int {
        fields.forEach { field ->
            val value = doc.get(field)

            when (value) {
                is Long -> return value.toInt()
                is Int -> return value
                is Double -> return value.toInt()
                is Float -> return value.toInt()
                is String -> value.toIntOrNull()?.let {
                    return it
                }
            }
        }

        return 0
    }

    private fun buildShowTimeText(): String {
        val dateText =
            if (ngayChieu.isNotEmpty()) {
                ngayChieu
            } else {
                "--/--/----"
            }

        val startText =
            if (gioBatDau.isNotEmpty()) {
                gioBatDau
            } else {
                "--:--"
            }

        return "$dateText $startText"
    }

    private fun showToast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}