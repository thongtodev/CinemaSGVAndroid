package vn.edu.tdc.cinemasgv.Activities

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.LichChieuFormLayoutBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class LichChieuFormActivity : AppCompatActivity() {

    private lateinit var binding: LichChieuFormLayoutBinding

    private val db = Firebase.firestore

    private val movieOptions = mutableListOf<MovieOption>()

    private val allClusterOptions = mutableListOf<CumRapOption>()
    private val cityOptions = mutableListOf<KhuVucOption>()
    private val districtOptions = mutableListOf<QuanOption>()
    private val clusterOptions = mutableListOf<CumRapOption>()
    private val roomOptions = mutableListOf<PhongOption>()

    private var selectedMovie: MovieOption? = null
    private var selectedCity: KhuVucOption? = null
    private var selectedDistrict: QuanOption? = null
    private var selectedCluster: CumRapOption? = null
    private var selectedRoom: PhongOption? = null

    private var lichChieuId: String = ""
    private var isEditMode = false

    private var selectedDate: String = todayString()
    private var selectedStartTime: String = "09:00"

    private var pendingMovieId: String = ""
    private var pendingClusterId: String = ""
    private var pendingRoomId: String = ""

    private var isApplyingPendingLocation = false

    companion object {
        private const val DEFAULT_TICKET_PRICE = 85000.0
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = LichChieuFormLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lichChieuId = intent.getStringExtra("lichChieuId") ?: ""
        isEditMode = lichChieuId.isNotEmpty()

        binding.tvTitle.text =
            if (isEditMode) "Sửa Lịch Chiếu" else "Thêm Lịch Chiếu"

        binding.btnSaveSchedule.text =
            if (isEditMode) "Cập Nhật Lịch Chiếu" else "Lưu Lịch Chiếu"

        setupClickListeners()

        updateTimeViews()
        updateMoviePreview()
        resetRoomSpinner()

        loadMovies()
        loadClusters()

        if (isEditMode) {
            loadScheduleForEdit()
        }
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.tvNgayChieu.setOnClickListener {
            showDatePicker { date ->
                selectedDate = date
                updateTimeViews()
            }
        }

        binding.tvGioBatDau.setOnClickListener {
            showTimePicker { time ->
                selectedStartTime = time
                updateTimeViews()
            }
        }

        binding.btnSaveSchedule.setOnClickListener {
            validateAndSave()
        }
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
                        tenPhim = "Chọn phim",
                        hinhAnh = "",
                        thoiLuong = 0,
                        isPlaceholder = true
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
                            val movie = movieOptions.getOrNull(position)

                            selectedMovie =
                                if (movie == null || movie.isPlaceholder) {
                                    null
                                } else {
                                    movie
                                }

                            updateMoviePreview()
                            updateTimeViews()
                        }

                        override fun onNothingSelected(parent: AdapterView<*>?) {}
                    }

                selectPendingMovieIfReady()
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
                    val maCumRap = readFirstString(
                        doc,
                        "maCumRap",
                        "id"
                    ).ifEmpty {
                        doc.id
                    }

                    val tenCumRap = readFirstString(
                        doc,
                        "tenCumRap",
                        "name",
                        "tenRap"
                    )

                    val tenKhuVuc = readFirstString(
                        doc,
                        "tenKhuVuc",
                        "thanhPho",
                        "tenThanhPho",
                        "khuVuc",
                        "city"
                    )

                    val tenQuan = readFirstString(
                        doc,
                        "tenQuan",
                        "quanHuyen",
                        "tenQuanHuyen",
                        "quan",
                        "district"
                    )

                    if (maCumRap.isNotEmpty() && tenCumRap.isNotEmpty()) {
                        allClusterOptions.add(
                            CumRapOption(
                                id = maCumRap,
                                tenCumRap = tenCumRap,
                                diaChi = readFirstString(
                                    doc,
                                    "diaChi",
                                    "address"
                                ),
                                tenKhuVuc = tenKhuVuc,
                                tenQuan = tenQuan,
                                trangThai = readFirstString(
                                    doc,
                                    "trangThai",
                                    "status"
                                ).ifEmpty {
                                    "Đang hoạt động"
                                }
                            )
                        )
                    }
                }

                setupCitySpinner()
                applyPendingLocationSelectionIfReady()
            }
            .addOnFailureListener {
                showToast("Lỗi tải cụm rạp: ${it.message}")
            }
    }

    private fun setupCitySpinner() {
        cityOptions.clear()

        cityOptions.add(
            KhuVucOption(
                tenKhuVuc = "",
                isAll = true
            )
        )

        val cities = allClusterOptions
            .map { it.tenKhuVuc }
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
                    if (isApplyingPendingLocation) return

                    val city = cityOptions.getOrNull(position)

                    selectedCity =
                        if (city == null || city.isAll) {
                            null
                        } else {
                            city
                        }

                    selectedDistrict = null

                    setupDistrictSpinner(
                        shouldFilterClusters = true
                    )
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        binding.spThanhPho.setSelection(0, false)

        setupDistrictSpinner(
            shouldFilterClusters = true
        )
    }

    private fun setupDistrictSpinner(
        shouldFilterClusters: Boolean
    ) {
        districtOptions.clear()

        districtOptions.add(
            QuanOption(
                tenQuan = "",
                isAll = true
            )
        )

        val districts = allClusterOptions
            .filter { cluster ->
                selectedCity == null ||
                        cluster.tenKhuVuc == selectedCity?.tenKhuVuc
            }
            .map { it.tenQuan }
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
                    if (isApplyingPendingLocation) return

                    val district = districtOptions.getOrNull(position)

                    selectedDistrict =
                        if (district == null || district.isAll) {
                            null
                        } else {
                            district
                        }

                    filterClustersByLocation(
                        autoSelectPendingCluster = false
                    )
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        binding.spQuan.setSelection(0, false)

        if (shouldFilterClusters) {
            filterClustersByLocation(
                autoSelectPendingCluster = false
            )
        }
    }

    private fun filterClustersByLocation(
        autoSelectPendingCluster: Boolean
    ) {
        clusterOptions.clear()

        clusterOptions.add(
            CumRapOption(
                id = "",
                tenCumRap = "Chọn cụm rạp",
                diaChi = "",
                tenKhuVuc = "",
                tenQuan = "",
                trangThai = "",
                isPlaceholder = true
            )
        )

        val filteredClusters = allClusterOptions
            .filter { cluster ->
                val matchCity =
                    selectedCity == null ||
                            cluster.tenKhuVuc == selectedCity?.tenKhuVuc

                val matchDistrict =
                    selectedDistrict == null ||
                            cluster.tenQuan == selectedDistrict?.tenQuan

                val canUseCluster =
                    isActiveClusterStatus(cluster.trangThai) ||
                            cluster.id == pendingClusterId

                matchCity && matchDistrict && canUseCluster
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
                    if (isApplyingPendingLocation) return

                    val cluster = clusterOptions.getOrNull(position)

                    selectedCluster =
                        if (cluster == null || cluster.isPlaceholder) {
                            null
                        } else {
                            cluster
                        }

                    selectedRoom = null

                    binding.tvDiaChi.text =
                        if (selectedCluster == null) {
                            "Địa chỉ: ..."
                        } else {
                            "Địa chỉ: ${selectedCluster?.diaChi ?: ""}"
                        }

                    if (selectedCluster == null) {
                        resetRoomSpinner()
                    } else {
                        loadRooms(
                            maCumRap = selectedCluster!!.id,
                            autoSelectPendingRoom = false
                        )
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        if (autoSelectPendingCluster && pendingClusterId.isNotEmpty()) {
            val index = clusterOptions.indexOfFirst {
                it.id == pendingClusterId
            }

            if (index != -1) {
                val cluster = clusterOptions[index]

                selectedCluster = cluster

                binding.spCumRap.setSelection(index, false)
                binding.tvDiaChi.text = "Địa chỉ: ${cluster.diaChi}"

                loadRooms(
                    maCumRap = cluster.id,
                    autoSelectPendingRoom = true
                )

                return
            }
        }

        binding.spCumRap.setSelection(0, false)
        resetRoomSpinner()
    }

    private fun loadRooms(
        maCumRap: String,
        autoSelectPendingRoom: Boolean
    ) {
        roomOptions.clear()

        roomOptions.add(
            PhongOption(
                roomDocId = "",
                maPhong = "",
                tenPhong = "Chọn phòng chiếu",
                trangThai = "",
                isPlaceholder = true
            )
        )

        db.collection("Rooms")
            .whereEqualTo("maCumRap", maCumRap)
            .get()
            .addOnSuccessListener { snapshot ->

                snapshot.documents.forEach { doc ->
                    val maPhong = readFirstString(
                        doc,
                        "maPhong",
                        "id"
                    )

                    val tenPhong = readFirstString(
                        doc,
                        "tenPhong",
                        "name"
                    ).ifEmpty {
                        maPhong
                    }

                    val trangThai = readFirstString(
                        doc,
                        "trangThai",
                        "status"
                    ).ifEmpty {
                        "Đang hoạt động"
                    }

                    val canUseRoom =
                        isActiveRoomStatus(trangThai) ||
                                maPhong == pendingRoomId

                    if (maPhong.isNotEmpty() && canUseRoom) {
                        roomOptions.add(
                            PhongOption(
                                roomDocId = doc.id,
                                maPhong = maPhong,
                                tenPhong = tenPhong,
                                trangThai = trangThai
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

                binding.spPhong.onItemSelectedListener =
                    object : AdapterView.OnItemSelectedListener {
                        override fun onItemSelected(
                            parent: AdapterView<*>?,
                            view: View?,
                            position: Int,
                            id: Long
                        ) {
                            if (isApplyingPendingLocation) return

                            val room = roomOptions.getOrNull(position)

                            selectedRoom =
                                if (room == null || room.isPlaceholder) {
                                    null
                                } else {
                                    room
                                }
                        }

                        override fun onNothingSelected(parent: AdapterView<*>?) {}
                    }

                if (autoSelectPendingRoom) {
                    selectPendingRoomIfReady()
                } else {
                    binding.spPhong.setSelection(0, false)
                    selectedRoom = null
                }
            }
            .addOnFailureListener {
                showToast("Lỗi tải phòng: ${it.message}")
            }
    }

    private fun resetRoomSpinner() {
        roomOptions.clear()

        roomOptions.add(
            PhongOption(
                roomDocId = "",
                maPhong = "",
                tenPhong = "Chọn phòng chiếu",
                trangThai = "",
                isPlaceholder = true
            )
        )

        binding.spPhong.adapter =
            createCustomSpinnerAdapter(roomOptions)

        selectedRoom = null
    }

    private fun loadScheduleForEdit() {
        db.collection("LichChieu")
            .document(lichChieuId)
            .get()
            .addOnSuccessListener { doc ->

                if (!doc.exists()) {
                    showToast("Không tìm thấy lịch chiếu")
                    finish()
                    return@addOnSuccessListener
                }

                pendingMovieId = doc.getString("maPhim") ?: ""
                pendingClusterId = doc.getString("maCumRap") ?: ""
                pendingRoomId = doc.getString("maPhong") ?: ""

                selectedDate = doc.getString("ngayChieu") ?: todayString()
                selectedStartTime = doc.getString("gioBatDau") ?: "09:00"

                updateTimeViews()

                selectPendingMovieIfReady()
                applyPendingLocationSelectionIfReady()
            }
            .addOnFailureListener {
                showToast("Lỗi tải lịch chiếu: ${it.message}")
            }
    }

    private fun applyPendingLocationSelectionIfReady() {
        if (pendingClusterId.isEmpty()) return
        if (allClusterOptions.isEmpty()) return
        if (cityOptions.isEmpty()) return

        val targetCluster = allClusterOptions.firstOrNull {
            it.id == pendingClusterId
        }

        if (targetCluster == null) {
            showToast("Không tìm thấy cụm rạp cũ")
            return
        }

        val cityIndex = cityOptions.indexOfFirst {
            !it.isAll && it.tenKhuVuc == targetCluster.tenKhuVuc
        }

        if (cityIndex == -1) {
            showToast("Không tìm thấy thành phố của cụm rạp cũ")
            return
        }

        isApplyingPendingLocation = true

        selectedCity = cityOptions[cityIndex]
        binding.spThanhPho.setSelection(cityIndex, false)

        setupDistrictSpinner(
            shouldFilterClusters = false
        )

        val districtIndex = districtOptions.indexOfFirst {
            !it.isAll && it.tenQuan == targetCluster.tenQuan
        }

        if (districtIndex != -1) {
            selectedDistrict = districtOptions[districtIndex]
            binding.spQuan.setSelection(districtIndex, false)
        } else {
            selectedDistrict = null
            binding.spQuan.setSelection(0, false)
        }

        filterClustersByLocation(
            autoSelectPendingCluster = false
        )

        val clusterIndex = clusterOptions.indexOfFirst {
            it.id == targetCluster.id
        }

        if (clusterIndex != -1) {
            selectedCluster = clusterOptions[clusterIndex]
            binding.spCumRap.setSelection(clusterIndex, false)
            binding.tvDiaChi.text = "Địa chỉ: ${targetCluster.diaChi}"

            loadRooms(
                maCumRap = targetCluster.id,
                autoSelectPendingRoom = true
            )
        } else {
            selectedCluster = null
            binding.spCumRap.setSelection(0, false)
            resetRoomSpinner()
            showToast("Không tìm thấy cụm rạp cũ trong danh sách lọc")
        }

        binding.root.post {
            isApplyingPendingLocation = false
        }
    }

    private fun selectPendingMovieIfReady() {
        if (movieOptions.isEmpty()) return

        if (pendingMovieId.isEmpty()) {
            binding.spPhim.setSelection(0, false)
            return
        }

        val index = movieOptions.indexOfFirst {
            it.maPhim == pendingMovieId
        }

        if (index != -1) {
            binding.spPhim.setSelection(index, false)
        } else {
            showToast("Phim cũ không còn hoạt động")
            binding.spPhim.setSelection(0, false)
        }
    }

    private fun selectPendingRoomIfReady() {
        if (roomOptions.isEmpty()) return

        if (pendingRoomId.isEmpty()) {
            binding.spPhong.setSelection(0, false)
            selectedRoom = null
            return
        }

        val index = roomOptions.indexOfFirst {
            it.maPhong == pendingRoomId
        }

        if (index != -1) {
            selectedRoom = roomOptions[index]
            binding.spPhong.setSelection(index, false)
            pendingRoomId = ""
        } else {
            showToast("Phòng cũ không còn hoạt động")
            binding.spPhong.setSelection(0, false)
            selectedRoom = null
        }
    }

    private fun validateAndSave() {
        val movie = selectedMovie
        val cluster = selectedCluster
        val room = selectedRoom

        if (movie == null) {
            showToast("Vui lòng chọn phim")
            return
        }

        if (cluster == null) {
            showToast("Vui lòng chọn cụm rạp")
            return
        }

        if (room == null) {
            showToast("Vui lòng chọn phòng chiếu")
            return
        }

        val endTime = congPhut(
            selectedStartTime,
            movie.thoiLuong
        )

        kiemTraTrungLichVaLuu(
            movie = movie,
            cluster = cluster,
            room = room,
            ngayChieu = selectedDate,
            gioBatDau = selectedStartTime,
            gioKetThuc = endTime
        )
    }

    private fun kiemTraTrungLichVaLuu(
        movie: MovieOption,
        cluster: CumRapOption,
        room: PhongOption,
        ngayChieu: String,
        gioBatDau: String,
        gioKetThuc: String
    ) {
        db.collection("LichChieu")
            .whereEqualTo("maCumRap", cluster.id)
            .whereEqualTo("maPhong", room.maPhong)
            .whereEqualTo("ngayChieu", ngayChieu)
            .get()
            .addOnSuccessListener { snapshot ->

                val newStart = timeToMinutes(gioBatDau)
                val newEnd = timeToMinutes(gioKetThuc)

                val isConflict = snapshot.documents.any { doc ->

                    if (isEditMode && doc.id == lichChieuId) {
                        return@any false
                    }

                    val oldStart = timeToMinutes(
                        doc.getString("gioBatDau") ?: "00:00"
                    )

                    val oldEnd = timeToMinutes(
                        doc.getString("gioKetThuc") ?: "00:00"
                    )

                    newStart < oldEnd && newEnd > oldStart
                }

                if (isConflict) {
                    showToast("Phòng này đã có lịch chiếu trùng giờ")
                    return@addOnSuccessListener
                }

                saveSchedule(
                    movie = movie,
                    cluster = cluster,
                    room = room,
                    ngayChieu = ngayChieu,
                    gioBatDau = gioBatDau,
                    gioKetThuc = gioKetThuc
                )
            }
            .addOnFailureListener {
                showToast("Lỗi kiểm tra lịch: ${it.message}")
            }
    }

    private fun saveSchedule(
        movie: MovieOption,
        cluster: CumRapOption,
        room: PhongOption,
        ngayChieu: String,
        gioBatDau: String,
        gioKetThuc: String
    ) {
        binding.btnSaveSchedule.isEnabled = false
        binding.btnSaveSchedule.text = "Đang lưu..."

        val docRef =
            if (isEditMode) {
                db.collection("LichChieu")
                    .document(lichChieuId)
            } else {
                db.collection("LichChieu")
                    .document()
            }

        val roomDocId =
            room.roomDocId.ifEmpty {
                "${cluster.id}_${room.maPhong}"
            }

        val data = mutableMapOf<String, Any>(
            "id" to docRef.id,

            "maPhim" to movie.maPhim,
            "tenPhim" to movie.tenPhim,
            "hinhAnhPhim" to movie.hinhAnh,
            "thoiLuong" to movie.thoiLuong,

            "maCumRap" to cluster.id,
            "tenCumRap" to cluster.tenCumRap,
            "diaChiCumRap" to cluster.diaChi,
            "tenKhuVuc" to cluster.tenKhuVuc,
            "tenQuan" to cluster.tenQuan,

            "maPhong" to room.maPhong,
            "tenPhong" to room.tenPhong,
            "roomId" to roomDocId,

            "ngayChieu" to ngayChieu,
            "gioBatDau" to gioBatDau,
            "gioKetThuc" to gioKetThuc,

            "giaVe" to DEFAULT_TICKET_PRICE,
            "doanhThu" to 0.0,

            "trangThai" to "Đang mở",

            "ngayCapNhat" to Timestamp.now()
        )

        if (!isEditMode) {
            data["ngayTao"] = Timestamp.now()
        }

        docRef.set(
            data,
            SetOptions.merge()
        ).addOnSuccessListener {
            showToast(
                if (isEditMode) {
                    "Cập nhật lịch chiếu thành công"
                } else {
                    "Thêm lịch chiếu thành công"
                }
            )

            finish()
        }.addOnFailureListener {
            binding.btnSaveSchedule.isEnabled = true

            binding.btnSaveSchedule.text =
                if (isEditMode) {
                    "Cập Nhật Lịch Chiếu"
                } else {
                    "Lưu Lịch Chiếu"
                }

            showToast("Lỗi lưu lịch chiếu: ${it.message}")
        }
    }

    private fun updateMoviePreview() {
        val movie = selectedMovie

        if (movie == null) {
            binding.tvSelectedMovieName.text = "Chưa chọn phim"
            binding.tvSelectedMovieDuration.text = "-- phút"
            binding.imgSelectedMovie.setImageResource(R.drawable.ic_launcher_background)
            return
        }

        binding.tvSelectedMovieName.text = movie.tenPhim
        binding.tvSelectedMovieDuration.text = "${movie.thoiLuong} phút"

        if (movie.hinhAnh.isNotEmpty()) {
            Glide.with(this)
                .load(movie.hinhAnh)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(binding.imgSelectedMovie)
        } else {
            binding.imgSelectedMovie.setImageResource(R.drawable.ic_launcher_background)
        }
    }

    private fun updateTimeViews() {
        val movie = selectedMovie

        binding.tvNgayChieu.text = selectedDate
        binding.tvGioBatDau.text = selectedStartTime

        binding.tvGioKetThuc.text =
            if (movie == null) {
                "--:--"
            } else {
                congPhut(
                    selectedStartTime,
                    movie.thoiLuong
                )
            }
    }

    private fun showDatePicker(
        onPicked: (String) -> Unit
    ) {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, year, month, day ->
                onPicked(
                    String.format(
                        "%04d-%02d-%02d",
                        year,
                        month + 1,
                        day
                    )
                )
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker(
        onPicked: (String) -> Unit
    ) {
        val calendar = Calendar.getInstance()

        TimePickerDialog(
            this,
            { _, hour, minute ->
                onPicked(
                    String.format(
                        "%02d:%02d",
                        hour,
                        minute
                    )
                )
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun congPhut(
        time: String,
        minutes: Int
    ): String {
        val total = timeToMinutes(time) + minutes
        val h = total / 60
        val m = total % 60

        return String.format(
            "%02d:%02d",
            h,
            m
        )
    }

    private fun timeToMinutes(time: String): Int {
        val parts = time.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0

        return h * 60 + m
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

    private fun readFirstString(
        doc: DocumentSnapshot,
        vararg fields: String
    ): String {
        fields.forEach { field ->
            val value = doc.getString(field)?.trim().orEmpty()

            if (value.isNotEmpty()) {
                return value
            }
        }

        return ""
    }

    private fun isActiveClusterStatus(status: String): Boolean {
        val value = status.trim().lowercase(Locale.getDefault())

        return value == "đang hoạt động" ||
                value == "hoạt động" ||
                value == "đang mở" ||
                value == "trống" ||
                value.isEmpty()
    }

    private fun isActiveRoomStatus(status: String): Boolean {
        val value = status.trim().lowercase(Locale.getDefault())

        return value == "đang hoạt động" ||
                value == "hoạt động" ||
                value == "đang mở" ||
                value == "trống" ||
                value.isEmpty()
    }

    private fun showToast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    private data class MovieOption(
        val maPhim: String = "",
        val tenPhim: String = "",
        val hinhAnh: String = "",
        val thoiLuong: Int = 0,
        val isPlaceholder: Boolean = false
    ) {
        override fun toString(): String {
            return tenPhim
        }
    }

    private data class CumRapOption(
        val id: String = "",
        val tenCumRap: String = "",
        val diaChi: String = "",
        val tenKhuVuc: String = "",
        val tenQuan: String = "",
        val trangThai: String = "",
        val isPlaceholder: Boolean = false
    ) {
        override fun toString(): String {
            return tenCumRap
        }
    }

    private data class KhuVucOption(
        val tenKhuVuc: String = "",
        val isAll: Boolean = false
    ) {
        override fun toString(): String {
            return if (isAll) {
                "Tất cả thành phố"
            } else {
                tenKhuVuc
            }
        }
    }

    private data class QuanOption(
        val tenQuan: String = "",
        val isAll: Boolean = false
    ) {
        override fun toString(): String {
            return if (isAll) {
                "Tất cả quận/huyện"
            } else {
                tenQuan
            }
        }
    }

    private data class PhongOption(
        val roomDocId: String = "",
        val maPhong: String = "",
        val tenPhong: String = "",
        val trangThai: String = "",
        val isPlaceholder: Boolean = false
    ) {
        override fun toString(): String {
            return tenPhong
        }
    }
}