package vn.edu.tdc.cinemasgv.Activities

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import vn.edu.tdc.cinemasgv.Adapters.AdminLichChieuAdapter
import vn.edu.tdc.cinemasgv.Adapters.LichChieuAdapter
import vn.edu.tdc.cinemasgv.Models.LichChieu
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.AdminLichChieuLayoutBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
class AdminLichChieuActivity : AppCompatActivity() {

    private lateinit var binding: AdminLichChieuLayoutBinding
    private lateinit var adapter: AdminLichChieuAdapter

    private val db = Firebase.firestore

    private val movieOptions = mutableListOf<MovieOption>()

    private val allClusterOptions = mutableListOf<CumRapOption>()
    private val cityOptions = mutableListOf<KhuVucOption>()
    private val districtOptions = mutableListOf<QuanOption>()
    private val clusterOptions = mutableListOf<CumRapOption>()
    private val roomOptions = mutableListOf<PhongOption>()

    private val allSchedules = mutableListOf<LichChieu>()

    private var selectedMovieId: String? = null
    private var selectedCityName: String? = null
    private var selectedDistrictName: String? = null
    private var selectedClusterId: String? = null
    private var selectedRoomId: String? = null

    private var selectedDate: String = todayString()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = AdminLichChieuLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupClickListeners()

        loadMovies()
        loadClusters()
        listenSchedules()

        updateDateFilterText()
    }

    private fun setupRecyclerView() {
        adapter = AdminLichChieuAdapter(
            onEditClick = { lich ->
                openAddEditScheduleScreen(lich.id)
            },
            onDeleteClick = { lich ->
                confirmDeleteSchedule(lich)
            }
        )

        binding.rvLichChieu.layoutManager = LinearLayoutManager(this)
        binding.rvLichChieu.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.tvNgayFilter.setOnClickListener {
            showDatePicker { date ->
                selectedDate = date
                updateDateFilterText()
                filterSchedules()
            }
        }

        binding.fabAddSchedule.setOnClickListener {
            openAddEditScheduleScreen(null)
        }


    }

    private fun openAddEditScheduleScreen(lichChieuId: String?) {
        val intent = Intent(this, LichChieuFormActivity::class.java)

        if (!lichChieuId.isNullOrEmpty()) {
            intent.putExtra("lichChieuId", lichChieuId)
        }

        startActivity(intent)
    }

    private fun loadMovies() {
        db.collection("movies")
            .whereEqualTo("trangThai", true)
            .get()
            .addOnSuccessListener { snapshot ->

                movieOptions.clear()

                movieOptions.add(
                    MovieOption(
                        maPhim = "",
                        tenPhim = "Tất cả Phim",
                        hinhAnh = "",
                        thoiLuong = 0,
                        isAll = true
                    )
                )

                snapshot.documents.forEach { doc ->
                    val tenPhim = doc.getString("tenPhim") ?: ""

                    if (tenPhim.isNotEmpty()) {
                        movieOptions.add(
                            MovieOption(
                                maPhim = doc.getString("maPhim") ?: doc.id,
                                tenPhim = tenPhim,
                                hinhAnh = doc.getString("hinhAnh") ?: "",
                                thoiLuong = doc.getLong("thoiLuong")?.toInt() ?: 0
                            )
                        )
                    }
                }

                binding.spPhim.adapter =
                    createCustomSpinnerAdapter(movieOptions)

                binding.spPhim.onItemSelectedListener =
                    object : AdapterView.OnItemSelectedListener {

                        override fun onItemSelected(
                            parent: AdapterView<*>?,
                            view: View?,
                            position: Int,
                            id: Long
                        ) {
                            val item = movieOptions.getOrNull(position)

                            selectedMovieId =
                                if (item == null || item.isAll) {
                                    null
                                } else {
                                    item.maPhim
                                }

                            filterSchedules()
                        }

                        override fun onNothingSelected(parent: AdapterView<*>?) {}
                    }
            }
            .addOnFailureListener {
                showToast("Lỗi tải phim: ${it.message}")
            }
    }

    private fun loadClusters() {
        db.collection("CinemaClusters")
            .get()
            .addOnSuccessListener { snapshot ->

                allClusterOptions.clear()

                snapshot.documents.forEach { doc ->
                    val tenCumRap = doc.getString("tenCumRap") ?: ""

                    if (tenCumRap.isNotEmpty()) {
                        allClusterOptions.add(
                            CumRapOption(
                                id = doc.id,
                                tenCumRap = tenCumRap,
                                diaChi = doc.getString("diaChi") ?: "",
                                tenKhuVuc = doc.getString("tenKhuVuc") ?: "",
                                tenQuan = doc.getString("tenQuan") ?: "",
                                trangThai = doc.getString("trangThai") ?: ""
                            )
                        )
                    }
                }

                setupCityFilter()
            }
            .addOnFailureListener {
                showToast("Lỗi tải cụm rạp: ${it.message}")
            }
    }

    private fun setupCityFilter() {
        cityOptions.clear()

        cityOptions.add(
            KhuVucOption(
                tenKhuVuc = "",
                isAll = true
            )
        )

        val cities = allClusterOptions
            .map { it.tenKhuVuc.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()

        cities.forEach { city ->
            cityOptions.add(
                KhuVucOption(
                    tenKhuVuc = city,
                    isAll = false
                )
            )
        }

        binding.spThanhPho.adapter =
            createCustomSpinnerAdapter(cityOptions)

        binding.spThanhPho.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val item = cityOptions.getOrNull(position)

                    selectedCityName =
                        if (item == null || item.isAll) {
                            null
                        } else {
                            item.tenKhuVuc
                        }

                    selectedDistrictName = null
                    selectedClusterId = null
                    selectedRoomId = null

                    setupDistrictFilter()
                    filterSchedules()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        setupDistrictFilter()
    }

    private fun setupDistrictFilter() {
        districtOptions.clear()

        districtOptions.add(
            QuanOption(
                tenQuan = "",
                isAll = true
            )
        )

        val districts = allClusterOptions
            .filter { cluster ->
                selectedCityName == null ||
                        cluster.tenKhuVuc.trim() == selectedCityName?.trim()
            }
            .map { it.tenQuan.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()

        districts.forEach { district ->
            districtOptions.add(
                QuanOption(
                    tenQuan = district,
                    isAll = false
                )
            )
        }

        binding.spQuan.adapter =
            createCustomSpinnerAdapter(districtOptions)

        binding.spQuan.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val item = districtOptions.getOrNull(position)

                    selectedDistrictName =
                        if (item == null || item.isAll) {
                            null
                        } else {
                            item.tenQuan
                        }

                    selectedClusterId = null
                    selectedRoomId = null

                    setupClusterFilter()
                    filterSchedules()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        setupClusterFilter()
    }

    private fun setupClusterFilter() {
        clusterOptions.clear()

        clusterOptions.add(
            CumRapOption(
                id = "",
                tenCumRap = "Tất cả Cụm Rạp",
                diaChi = "",
                tenKhuVuc = "",
                tenQuan = "",
                trangThai = "",
                isAll = true
            )
        )

        val filteredClusters = allClusterOptions
            .filter { cluster ->
                val matchCity =
                    selectedCityName == null ||
                            cluster.tenKhuVuc.trim() == selectedCityName?.trim()

                val matchDistrict =
                    selectedDistrictName == null ||
                            cluster.tenQuan.trim() == selectedDistrictName?.trim()

                matchCity && matchDistrict
            }
            .sortedWith(
                compareBy<CumRapOption> { it.tenQuan }
                    .thenBy { it.tenCumRap }
            )

        clusterOptions.addAll(filteredClusters)

        binding.spCumRap.adapter =
            createCustomSpinnerAdapter(clusterOptions)

        binding.spCumRap.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val item = clusterOptions.getOrNull(position)

                    selectedClusterId =
                        if (item == null || item.isAll) {
                            null
                        } else {
                            item.id
                        }

                    selectedRoomId = null

                    loadRoomsForFilter(selectedClusterId)
                    filterSchedules()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        loadRoomsForFilter(null)
    }

    private fun loadRoomsForFilter(maCumRap: String?) {
        roomOptions.clear()

        roomOptions.add(
            PhongOption(
                maPhong = "",
                tenPhong = "Tất cả Phòng",
                isAll = true
            )
        )

        if (maCumRap.isNullOrEmpty()) {
            binding.spPhong.adapter =
                createCustomSpinnerAdapter(roomOptions)

            setupRoomFilterListener()
            return
        }

        db.collection("Rooms")
            .whereEqualTo("maCumRap", maCumRap)
            .get()
            .addOnSuccessListener { snapshot ->

                snapshot.documents.forEach { doc ->
                    val maPhong = doc.getString("maPhong") ?: ""
                    val tenPhong = doc.getString("tenPhong") ?: maPhong

                    if (maPhong.isNotEmpty()) {
                        roomOptions.add(
                            PhongOption(
                                maPhong = maPhong,
                                tenPhong = tenPhong,
                                isAll = false
                            )
                        )
                    }
                }

                val placeholder = roomOptions.first()

                val realRooms = roomOptions
                    .drop(1)
                    .sortedBy { it.maPhong }

                roomOptions.clear()
                roomOptions.add(placeholder)
                roomOptions.addAll(realRooms)

                binding.spPhong.adapter =
                    createCustomSpinnerAdapter(roomOptions)

                setupRoomFilterListener()
            }
            .addOnFailureListener {
                showToast("Lỗi tải phòng: ${it.message}")
            }
    }

    private fun setupRoomFilterListener() {
        binding.spPhong.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val item = roomOptions.getOrNull(position)

                    selectedRoomId =
                        if (item == null || item.isAll) {
                            null
                        } else {
                            item.maPhong
                        }

                    filterSchedules()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    private fun listenSchedules() {
        db.collection("LichChieu")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    showToast("Lỗi tải lịch chiếu: ${error.message}")
                    return@addSnapshotListener
                }

                allSchedules.clear()

                snapshot?.documents?.forEach { doc ->
                    val lich = doc.toObject(LichChieu::class.java)

                    if (lich != null) {
                        allSchedules.add(
                            lich.copy(id = doc.id)
                        )
                    }
                }

                filterSchedules()
            }
    }

    private fun filterSchedules() {
        val filtered = allSchedules
            .filter { lich ->

                val scheduleCity =
                    lich.tenKhuVuc.ifEmpty {
                        getClusterById(lich.maCumRap)?.tenKhuVuc ?: ""
                    }

                val scheduleDistrict =
                    lich.tenQuan.ifEmpty {
                        getClusterById(lich.maCumRap)?.tenQuan ?: ""
                    }

                val matchDate =
                    lich.ngayChieu == selectedDate

                val matchMovie =
                    selectedMovieId == null ||
                            lich.maPhim == selectedMovieId

                val matchCity =
                    selectedCityName == null ||
                            scheduleCity.trim() == selectedCityName?.trim()

                val matchDistrict =
                    selectedDistrictName == null ||
                            scheduleDistrict.trim() == selectedDistrictName?.trim()

                val matchCluster =
                    selectedClusterId == null ||
                            lich.maCumRap == selectedClusterId

                val matchRoom =
                    selectedRoomId == null ||
                            lich.maPhong == selectedRoomId

                matchDate &&
                        matchMovie &&
                        matchCity &&
                        matchDistrict &&
                        matchCluster &&
                        matchRoom
            }
            .sortedBy {
                it.gioBatDau
            }

        binding.tvEmpty.visibility =
            if (filtered.isEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }

        adapter.submitList(filtered)
    }

    private fun getClusterById(id: String): CumRapOption? {
        return allClusterOptions.firstOrNull {
            it.id == id
        }
    }

    private fun confirmDeleteSchedule(lich: LichChieu) {
        AlertDialog.Builder(this)
            .setTitle("Xóa lịch chiếu")
            .setMessage("Bạn có chắc muốn xóa lịch chiếu ${lich.tenPhim}?")
            .setPositiveButton("Xóa") { _, _ ->
                deleteSchedule(lich)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun deleteSchedule(lich: LichChieu) {
        if (lich.id.isEmpty()) {
            showToast("Không tìm thấy ID lịch chiếu")
            return
        }

        db.collection("LichChieu")
            .document(lich.id)
            .delete()
            .addOnSuccessListener {
                showToast("Đã xóa lịch chiếu")
            }
            .addOnFailureListener {
                showToast("Lỗi xóa lịch chiếu: ${it.message}")
            }
    }

    private fun showDatePicker(
        onPicked: (String) -> Unit
    ) {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, year, month, day ->

                val result = String.format(
                    "%04d-%02d-%02d",
                    year,
                    month + 1,
                    day
                )

                onPicked(result)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun updateDateFilterText() {
        binding.tvNgayFilter.text = "Ngày chiếu: $selectedDate"
    }

    private fun todayString(): String {
        return SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        ).format(Date())
    }

    private fun <T> createCustomSpinnerAdapter(
        list: List<T>
    ): ArrayAdapter<T> {
        val adapter = ArrayAdapter(
            this,
            R.layout.item_spinner_selected,
            list
        )

        adapter.setDropDownViewResource(
            R.layout.item_spinner_dropdown
        )

        return adapter
    }

    private fun showToast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    private data class MovieOption(
        val maPhim: String,
        val tenPhim: String,
        val hinhAnh: String,
        val thoiLuong: Int,
        val isAll: Boolean = false
    ) {
        override fun toString(): String {
            return tenPhim
        }
    }

    private data class KhuVucOption(
        val tenKhuVuc: String,
        val isAll: Boolean = false
    ) {
        override fun toString(): String {
            return if (isAll) {
                "Tất cả Khu Vực"
            } else {
                tenKhuVuc
            }
        }
    }

    private data class QuanOption(
        val tenQuan: String,
        val isAll: Boolean = false
    ) {
        override fun toString(): String {
            return if (isAll) {
                "Tất cả Quận/Huyện"
            } else {
                tenQuan
            }
        }
    }

    private data class CumRapOption(
        val id: String,
        val tenCumRap: String,
        val diaChi: String,
        val tenKhuVuc: String,
        val tenQuan: String,
        val trangThai: String,
        val isAll: Boolean = false
    ) {
        override fun toString(): String {
            return tenCumRap
        }
    }

    private data class PhongOption(
        val maPhong: String,
        val tenPhong: String,
        val isAll: Boolean = false
    ) {
        override fun toString(): String {
            return tenPhong
        }
    }
}