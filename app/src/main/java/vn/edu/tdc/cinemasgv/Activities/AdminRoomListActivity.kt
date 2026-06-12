package vn.edu.tdc.cinemasgv.Activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import vn.edu.tdc.cinemasgv.Adapters.PhongChieuAdapter
import vn.edu.tdc.cinemasgv.Models.PhongChieu
import vn.edu.tdc.cinemasgv.databinding.AdminRoomListLayoutBinding
import android.app.AlertDialog
import com.google.firebase.Timestamp
class AdminRoomListActivity : AppCompatActivity() {

    private lateinit var binding: AdminRoomListLayoutBinding
    private lateinit var adapter: PhongChieuAdapter

    private val db = Firebase.firestore
    private val roomList = mutableListOf<PhongChieu>()

    private var cinemaClusterId: String = ""
    private var cinemaClusterName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = AdminRoomListLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        cinemaClusterId = intent.getStringExtra("cinemaClusterId") ?: ""
        cinemaClusterName = intent.getStringExtra("cinemaClusterName") ?: ""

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
        listenRooms()
    }

    private fun setupRecyclerView() {
        adapter = PhongChieuAdapter(
            onDetailClick = { phong ->
                openRoomMap(
                    roomId = phong.maPhong,
                    isEdit = true
                )
            },
            onEditClick = { phong ->
                openRoomMap(
                    roomId = phong.maPhong,
                    isEdit = true
                )
            },
            onStatusClick = { phong ->
                showChangeRoomStatusDialog(phong)
            }
        )

        binding.rvPhongChieu.layoutManager = LinearLayoutManager(this)
        binding.rvPhongChieu.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.fabAddRoom.setOnClickListener {
            val nextRoomCode = createNextRoomCode()

            openRoomMap(
                roomId = nextRoomCode,
                isEdit = false
            )
        }
    }

    private fun listenRooms() {
        db.collection("Rooms")
            .whereEqualTo("maCumRap", cinemaClusterId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    Toast.makeText(
                        this,
                        "Lỗi tải phòng: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@addSnapshotListener
                }

                roomList.clear()

                snapshot?.documents?.forEach { doc ->
                    val room = doc.toObject(PhongChieu::class.java)

                    if (room != null) {
                        roomList.add(
                            room.copy(id = doc.id)
                        )
                    }
                }

                roomList.sortBy { it.maPhong }

                updateStatistics()
                adapter.submitList(roomList)

                binding.tvEmpty.visibility =
                    if (roomList.isEmpty()) View.VISIBLE else View.GONE
            }
    }

    private fun updateStatistics() {
        val visibleRooms = roomList.filter {
            it.trangThai != "Đã ẩn"
        }

        val total = visibleRooms.size

        val active = visibleRooms.count {
            it.trangThai == "Đang hoạt động"
        }

        binding.tvTongPhong.text = total.toString()
        binding.tvDangHoatDong.text = active.toString()
    }

    private fun createNextRoomCode(): String {
        val usedNumbers = roomList.mapNotNull { room ->
            room.maPhong
                .removePrefix("RAP_")
                .toIntOrNull()
        }

        var nextNumber = 1

        while (usedNumbers.contains(nextNumber)) {
            nextNumber++
        }

        return "RAP_${String.format("%02d", nextNumber)}"
    }

    private fun openRoomMap(
        roomId: String,
        isEdit: Boolean
    ) {
        val intent = Intent(this, AdminRoomMap::class.java)

        intent.putExtra("cinemaClusterId", cinemaClusterId)
        intent.putExtra("cinemaClusterName", cinemaClusterName)
        intent.putExtra("roomId", roomId)
        intent.putExtra("isEditRoom", isEdit)

        startActivity(intent)
    }

    private fun showChangeRoomStatusDialog(phong: PhongChieu) {
        val statuses = arrayOf(
            "Đang hoạt động",
            "Bảo trì",
            "Ngừng hoạt động",
            "Đã ẩn"
        )

        val checkedIndex = statuses.indexOf(phong.trangThai)
            .takeIf { it >= 0 } ?: 0

        AlertDialog.Builder(this)
            .setTitle("Đổi trạng thái ${phong.tenPhong.ifEmpty { phong.maPhong }}")
            .setSingleChoiceItems(
                statuses,
                checkedIndex
            ) { dialog, which ->

                val newStatus = statuses[which]

                if (newStatus == phong.trangThai) {
                    dialog.dismiss()
                    return@setSingleChoiceItems
                }

                updateRoomStatus(
                    phong = phong,
                    newStatus = newStatus
                )

                dialog.dismiss()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun updateRoomStatus(
        phong: PhongChieu,
        newStatus: String
    ) {
        val roomDocId = if (phong.id.isNotEmpty()) {
            phong.id
        } else {
            "${cinemaClusterId}_${phong.maPhong}"
        }

        db.collection("Rooms")
            .document(roomDocId)
            .update(
                mapOf(
                    "trangThai" to newStatus,
                    "ngayCapNhat" to Timestamp.now()
                )
            )
            .addOnSuccessListener {
                showToast("Đã đổi trạng thái thành $newStatus")
            }
            .addOnFailureListener {
                showToast("Lỗi đổi trạng thái: ${it.message}")
            }
    }

    private fun showToast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}