package vn.edu.tdc.cinemasgv.Activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.google.firebase.Timestamp
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions
import vn.edu.tdc.cinemasgv.Adapters.AdminSeatAdapter
import vn.edu.tdc.cinemasgv.databinding.AdminRoomMapLayoutBinding

import vn.edu.tdc.cinemasgv.Models.Seat
import android.os.Handler
import android.os.Looper
import android.util.Log
class AdminRoomMap : AppCompatActivity() {

    private lateinit var binding: AdminRoomMapLayoutBinding
    private lateinit var adapter: AdminSeatAdapter

    private val db by lazy { Firebase.firestore }
    private val seatList = mutableListOf<Seat>()

    private var currentRows = 0
    private var currentCols = 0
    private var cinemaClusterId: String = ""
    private var cinemaClusterName: String = ""
    private var editingRoomId: String = ""
    private var isEditRoom: Boolean = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = AdminRoomMapLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        cinemaClusterId = intent.getStringExtra("cinemaClusterId") ?: ""
        cinemaClusterName = intent.getStringExtra("cinemaClusterName") ?: ""
        editingRoomId = intent.getStringExtra("roomId") ?: ""
        isEditRoom = intent.getBooleanExtra("isEditRoom", false)

        if (cinemaClusterId.isEmpty()) {
            Toast.makeText(
                this,
                "Không tìm thấy cụm rạp",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        setupRecyclerView()
        setupClickListeners()

        if (editingRoomId.isNotEmpty()) {
            binding.edtRoomName.setText(editingRoomId)
        }

        if (isEditRoom) {
            binding.edtRoomName.isEnabled = false
            binding.btnSaveMap.text = "CẬP NHẬT PHÒNG"

            loadRoomForEdit(editingRoomId)
        } else {
            binding.edtRoomName.isEnabled = true
            binding.btnSaveMap.text = "LƯU SƠ ĐỒ"
            updatePreviewInfo()
        }
    }

    private fun setupRecyclerView() {
        adapter = AdminSeatAdapter(seatList) { position ->
            handleSeatClick(position)
        }

        binding.rvAdminSeats.adapter = adapter
        binding.rvAdminSeats.setHasFixedSize(false)
        binding.rvAdminSeats.isNestedScrollingEnabled = false
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnGenerate.setOnClickListener {
            val rows = binding.edtRows.text.toString().toIntOrNull() ?: 0
            val cols = binding.edtCols.text.toString().toIntOrNull() ?: 0

            if (rows !in 1..26) {
                showToast("Số hàng phải từ 1 đến 26")
                return@setOnClickListener
            }

            if (cols !in 2..20) {
                showToast("Số cột nên từ 2 đến 20")
                return@setOnClickListener
            }

            currentRows = rows
            currentCols = cols

            generateGrid(rows, cols)
            setupLayoutManager(cols)
            updatePreviewInfo()
        }

        binding.btnSaveMap.setOnClickListener {
            val roomName = binding.edtRoomName.text.toString().trim()
            val cols = binding.edtCols.text.toString().toIntOrNull() ?: 0

            if (roomName.isEmpty()) {
                showToast("Vui lòng nhập mã phòng")
                return@setOnClickListener
            }

            if (seatList.isEmpty()) {
                showToast("Vui lòng tạo sơ đồ trước khi lưu")
                return@setOnClickListener
            }

            if (cols <= 0) {
                showToast("Số cột không hợp lệ")
                return@setOnClickListener
            }

            saveToFirebase(roomName, cols)
        }
    }

    private fun generateGrid(rows: Int, cols: Int) {
        seatList.clear()

        for (rowIndex in 0 until rows) {
            val rowName = ('A'.code + rowIndex).toChar().toString()

            for (colIndex in 1..cols) {
                val seatId = "$rowName$colIndex"

                seatList.add(
                    Seat(
                        id = seatId,
                        type = Seat.TYPE_NORMAL
                    )
                )
            }
        }

        adapter.notifyDataSetChanged()
    }

    private fun setupLayoutManager(cols: Int) {
        val layoutManager = GridLayoutManager(this, cols)

        layoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                return when (seatList.getOrNull(position)?.type) {
                    Seat.TYPE_COUPLE -> 2
                    else -> 1
                }
            }
        }

        binding.rvAdminSeats.layoutManager = layoutManager
    }

    private fun handleSeatClick(position: Int) {
        if (position !in seatList.indices) return

        val seat = seatList[position]

        when (seat.type) {
            Seat.TYPE_EMPTY -> {
                seatList[position] = seat.copy(type = Seat.TYPE_NORMAL)
            }

            Seat.TYPE_NORMAL -> {
                seatList[position] = seat.copy(type = Seat.TYPE_VIP)
            }

            Seat.TYPE_VIP -> {
                convertSeatToCouple(position)
            }

            Seat.TYPE_COUPLE -> {
                convertCoupleToEmpty(position)
            }
        }

        adapter.notifyDataSetChanged()
        updatePreviewInfo()
    }

    private fun convertSeatToCouple(position: Int) {
        if (currentCols <= 0) return

        val currentColumnIndex = getColumnIndexOfPosition(position)

        if (currentColumnIndex >= currentCols - 1) {
            showToast("Ghế đôi cần 2 ô liên tiếp, không thể đặt ở cuối hàng")
            return
        }

        val nextPosition = position + 1

        if (nextPosition !in seatList.indices) {
            showToast("Không đủ vị trí để tạo ghế đôi")
            return
        }

        val currentSeat = seatList[position]
        val nextSeat = seatList[nextPosition]

        if (nextSeat.type == Seat.TYPE_COUPLE) {
            showToast("Không thể ghép vào một ghế đôi khác")
            return
        }

        val firstId = getFirstSeatId(currentSeat.id)
        val secondId = getFirstSeatId(nextSeat.id)
        val coupleId = "$firstId-$secondId"

        seatList[position] = currentSeat.copy(
            id = coupleId,
            type = Seat.TYPE_COUPLE
        )

        seatList.removeAt(nextPosition)
    }

    private fun convertCoupleToEmpty(position: Int) {
        val coupleSeat = seatList[position]
        val ids = coupleSeat.id.split("-")

        val firstId = ids.getOrNull(0) ?: coupleSeat.id
        val secondId = ids.getOrNull(1) ?: createNextSeatId(firstId)

        seatList[position] = coupleSeat.copy(
            id = firstId,
            type = Seat.TYPE_EMPTY
        )

        seatList.add(
            position + 1,
            Seat(
                id = secondId,
                type = Seat.TYPE_EMPTY
            )
        )
    }

    private fun getColumnIndexOfPosition(position: Int): Int {
        var column = 0

        for (i in 0 until position) {
            val span = when (seatList[i].type) {
                Seat.TYPE_COUPLE -> 2
                else -> 1
            }

            column += span

            if (column >= currentCols) {
                column = 0
            }
        }

        return column
    }

    private fun getFirstSeatId(id: String): String {
        return id.split("-").firstOrNull() ?: id
    }

    private fun createNextSeatId(id: String): String {
        val row = id.takeWhile { it.isLetter() }
        val number = id.dropWhile { it.isLetter() }.toIntOrNull() ?: 1

        return "$row${number + 1}"
    }

    private fun saveToFirebase(roomId: String, cols: Int) {
        binding.btnSaveMap.isEnabled = false
        binding.btnSaveMap.text =
            if (isEditRoom) {
                "ĐANG CẬP NHẬT..."
            } else {
                "ĐANG LƯU..."
            }

        if (cinemaClusterId.isEmpty()) {
            showToast("Không tìm thấy cụm rạp")
            resetSaveButton()
            return
        }

        if (roomId.isEmpty()) {
            showToast("Vui lòng nhập mã phòng")
            resetSaveButton()
            return
        }

        if (seatList.isEmpty()) {
            showToast("Vui lòng tạo sơ đồ ghế trước")
            resetSaveButton()
            return
        }

        val mapConfig = seatList.map { seat ->
            mapOf(
                "id" to seat.id,
                "type" to seat.type
            )
        }

        val soGhe = seatList.sumOf { seat ->
            when (seat.type) {
                Seat.TYPE_EMPTY -> 0
                Seat.TYPE_COUPLE -> 2
                else -> 1
            }
        }

        val clusterRef = db.collection("CinemaClusters")
            .document(cinemaClusterId)

        val roomDocId = getRoomDocumentId(roomId)

        val roomRef = db.collection("Rooms")
            .document(roomDocId)

        val roomData = hashMapOf(
            "maCumRap" to cinemaClusterId,
            "tenCumRap" to cinemaClusterName,

            "maPhong" to roomId,
            "tenPhong" to roomId,

            "soHang" to currentRows,
            "soCot" to cols,
            "soGhe" to soGhe,

            "trangThai" to "Đang hoạt động",

            "mapConfig" to mapConfig,

            "ngayCapNhat" to Timestamp.now()
        )

        db.runTransaction { tx ->

            val oldRoom = tx.get(roomRef)

            tx.set(
                roomRef,
                roomData,
                SetOptions.merge()
            )

            // Chỉ tăng số phòng nếu là phòng mới
            if (!oldRoom.exists()) {
                roomData["ngayTao"] = Timestamp.now()

                tx.update(
                    clusterRef,
                    "soPhong",
                    FieldValue.increment(1)
                )
            }

        }.addOnSuccessListener {
            showToast(
                if (isEditRoom) {
                    "Cập nhật phòng thành công"
                } else {
                    "Thêm phòng thành công"
                }
            )

            resetSaveButton()
            finish()

        }.addOnFailureListener {
            showToast("Lỗi lưu phòng: ${it.message}")
            resetSaveButton()
        }
    }

    private fun updatePreviewInfo() {
        if (seatList.isEmpty()) {
            binding.tvPreviewInfo.text = "Chưa tạo sơ đồ"
            return
        }

        val normalCount = seatList.count { it.type == Seat.TYPE_NORMAL }
        val vipCount = seatList.count { it.type == Seat.TYPE_VIP }
        val coupleCount = seatList.count { it.type == Seat.TYPE_COUPLE }
        val emptyCount = seatList.count { it.type == Seat.TYPE_EMPTY }

        binding.tvPreviewInfo.text =
            "Thường: $normalCount  |  VIP: $vipCount  |  Ghế đôi: $coupleCount  |  Trống: $emptyCount"
    }

    private fun resetSaveButton() {
        binding.btnSaveMap.isEnabled = true

        binding.btnSaveMap.text =
            if (isEditRoom) {
                "CẬP NHẬT PHÒNG"
            } else {
                "LƯU SƠ ĐỒ"
            }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun loadRoomForEdit(roomId: String) {
        db.collection("Rooms")
            .document(getRoomDocumentId(roomId))
            .get()
            .addOnSuccessListener { doc ->

                if (!doc.exists()) {
                    showToast("Không tìm thấy phòng chiếu")
                    return@addOnSuccessListener
                }

                val soHang = doc.getLong("soHang")?.toInt() ?: 0
                val soCot = doc.getLong("soCot")?.toInt() ?: 0

                val mapConfig =
                    doc.get("mapConfig") as? List<Map<String, Any>>
                        ?: emptyList()

                currentRows = soHang
                currentCols = soCot

                binding.edtRows.setText(soHang.toString())
                binding.edtCols.setText(soCot.toString())

                seatList.clear()

                mapConfig.forEach { item ->
                    val id = item["id"].toString()

                    val type = when (val rawType = item["type"]) {
                        is Long -> rawType.toInt()
                        is Int -> rawType
                        is Double -> rawType.toInt()
                        else -> Seat.TYPE_NORMAL
                    }

                    seatList.add(
                        Seat(
                            id = id,
                            type = type
                        )
                    )
                }

                setupLayoutManager(soCot)
                adapter.notifyDataSetChanged()
                updatePreviewInfo()
            }
            .addOnFailureListener {
                showToast("Lỗi tải phòng: ${it.message}")
            }
    }

    private fun getRoomDocumentId(roomId: String): String {
        return "${cinemaClusterId}_${roomId}"
    }
}