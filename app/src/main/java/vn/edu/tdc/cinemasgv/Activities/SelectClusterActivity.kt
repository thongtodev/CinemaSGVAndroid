package vn.edu.tdc.cinemasgv.Activities

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import com.google.firebase.Timestamp
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.SelectClusterLayoutBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SelectClusterActivity : AppCompatActivity() {

    private lateinit var binding: SelectClusterLayoutBinding

    private val db = Firebase.firestore

    private var maPhim: String = ""
    private var tenPhim: String = ""

    private val allShowtimes = mutableListOf<UserShowtime>()
    private val clusterMap = linkedMapOf<String, UserCinemaGroup>()

    private val cityOptions = mutableListOf<String>()
    private val districtOptions = mutableListOf<String>()

    private var selectedCity: String? = null
    private var selectedDistrict: String? = null

    companion object {
        private const val ALL_CITY = "Tất cả thành phố"
        private const val ALL_DISTRICT = "Tất cả quận/huyện"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = SelectClusterLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        maPhim = intent.getStringExtra("maPhim") ?: ""
        tenPhim = intent.getStringExtra("tenPhim") ?: ""

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.tvTitle.text =
            if (tenPhim.isNotEmpty()) {
                "Chọn rạp - $tenPhim"
            } else {
                "Chọn rạp"
            }

        if (maPhim.isEmpty()) {
            showToast("Không tìm thấy mã phim")
            finish()
            return
        }

        setupEmptyFilters()
        loadCinemaByMovie()
    }

    private fun setupEmptyFilters() {
        cityOptions.clear()
        cityOptions.add(ALL_CITY)

        districtOptions.clear()
        districtOptions.add(ALL_DISTRICT)

        binding.spThanhPho.adapter = createSpinnerAdapter(cityOptions)
        binding.spQuan.adapter = createSpinnerAdapter(districtOptions)
    }

    private fun loadCinemaByMovie() {
        binding.tvEmpty.visibility = View.GONE
        binding.layoutClusters.removeAllViews()
        if(!maPhim.isEmpty()) {
            db.collection("LichChieu")
                .whereEqualTo("maPhim", maPhim)
                .get()
                .addOnSuccessListener { snapshot ->

                    allShowtimes.clear()
                    clusterMap.clear()

                    snapshot.documents.forEach { doc ->
                        val trangThai = doc.getString("trangThai") ?: "Đang mở"

                        if (!isOpenSchedule(trangThai)) {
                            return@forEach
                        }

                        val ngayChieu = doc.getString("ngayChieu") ?: ""
                        val gioBatDau = doc.getString("gioBatDau") ?: ""
                        val gioKetThuc = doc.getString("gioKetThuc") ?: ""

                        if (isScheduleFinished(ngayChieu, gioKetThuc)) {
                            updateScheduleToFinished(doc.id)
                            return@forEach
                        }

                        if (!isShowtimeAvailableForBooking(ngayChieu, gioBatDau)) {
                            return@forEach
                        }

                        val maCumRap = doc.getString("maCumRap") ?: ""
                        val tenCumRap = doc.getString("tenCumRap") ?: ""
                        val diaChiCumRap = doc.getString("diaChiCumRap") ?: ""
                        val tenKhuVuc = doc.getString("tenKhuVuc") ?: ""
                        val tenQuan = doc.getString("tenQuan") ?: ""

                        if (maCumRap.isEmpty() || tenCumRap.isEmpty()) {
                            return@forEach
                        }

                        allShowtimes.add(
                            UserShowtime(
                                lichChieuId = doc.id,
                                maCumRap = maCumRap,
                                tenCumRap = tenCumRap,
                                diaChiCumRap = diaChiCumRap,
                                tenKhuVuc = tenKhuVuc,
                                tenQuan = tenQuan,
                                ngayChieu = ngayChieu,
                                gioBatDau = gioBatDau,
                                gioKetThuc = gioKetThuc
                            )
                        )
                    }

                    setupCityFilter()
                    renderFilteredClusters()
                }
                .addOnFailureListener {
                    showToast("Lỗi tải cụm rạp: ${it.message}")
                }
        }


    }

    private fun setupCityFilter() {
        cityOptions.clear()
        cityOptions.add(ALL_CITY)

        val cities = allShowtimes
            .map { it.tenKhuVuc.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()

        cityOptions.addAll(cities)

        binding.spThanhPho.adapter = createSpinnerAdapter(cityOptions)

        binding.spThanhPho.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val value = cityOptions.getOrNull(position) ?: ALL_CITY

                    selectedCity =
                        if (value == ALL_CITY) {
                            null
                        } else {
                            value
                        }

                    selectedDistrict = null

                    setupDistrictFilter()
                    renderFilteredClusters()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        setupDistrictFilter()
    }

    private fun setupDistrictFilter() {
        districtOptions.clear()
        districtOptions.add(ALL_DISTRICT)

        val districts = allShowtimes
            .filter { showtime ->
                selectedCity == null ||
                        showtime.tenKhuVuc.trim() == selectedCity?.trim()
            }
            .map { it.tenQuan.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()

        districtOptions.addAll(districts)

        binding.spQuan.adapter = createSpinnerAdapter(districtOptions)

        binding.spQuan.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val value = districtOptions.getOrNull(position)
                        ?: ALL_DISTRICT

                    selectedDistrict =
                        if (value == ALL_DISTRICT) {
                            null
                        } else {
                            value
                        }

                    renderFilteredClusters()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        binding.spQuan.setSelection(0, false)
    }

    private fun renderFilteredClusters() {
        clusterMap.clear()

        val filtered = allShowtimes.filter { showtime ->
            val matchCity =
                selectedCity == null ||
                        showtime.tenKhuVuc.trim() == selectedCity?.trim()

            val matchDistrict =
                selectedDistrict == null ||
                        showtime.tenQuan.trim() == selectedDistrict?.trim()

            matchCity && matchDistrict
        }

        filtered.forEach { showtime ->
            clusterMap.getOrPut(showtime.maCumRap) {
                UserCinemaGroup(
                    maCumRap = showtime.maCumRap,
                    tenCumRap = showtime.tenCumRap,
                    diaChi = showtime.diaChiCumRap,
                    tenKhuVuc = showtime.tenKhuVuc,
                    tenQuan = showtime.tenQuan
                )
            }
        }

        if (clusterMap.isEmpty()) {
            binding.layoutClusters.removeAllViews()
            binding.tvEmpty.visibility = View.VISIBLE
            binding.tvEmpty.text = "Không có cụm rạp phù hợp"
            return
        }

        binding.tvEmpty.visibility = View.GONE
        renderClusters()
    }

    private fun renderClusters() {
        binding.layoutClusters.removeAllViews()

        clusterMap.values.forEach { group ->
            val card = MaterialCardView(this).apply {
                radius = dp(18).toFloat()
                cardElevation = dp(4).toFloat()
                strokeWidth = dp(1)
                setStrokeColor(getColor(R.color.admin_stroke))
                setCardBackgroundColor(getColor(R.color.admin_card))
                isClickable = true
                isFocusable = true

                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(0, 0, 0, dp(14))
                layoutParams = params

                setOnClickListener {
                    openLichChieu(group)
                }
            }

            val box = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(16), dp(16), dp(16), dp(16))
                setOnClickListener {
                    openLichChieu(group)
                }
            }

            val tvName = TextView(this).apply {
                text = group.tenCumRap
                setTextColor(getColor(R.color.admin_text_primary))
                textSize = 18f
                typeface = Typeface.DEFAULT_BOLD
            }

            val locationText = listOf(
                group.tenKhuVuc,
                group.tenQuan
            ).filter {
                it.isNotBlank()
            }.joinToString(" - ")

            val tvAddress = TextView(this).apply {
                text =
                    if (locationText.isNotBlank()) {
                        "$locationText\n${group.diaChi.ifEmpty { "Chưa có địa chỉ" }}"
                    } else {
                        group.diaChi.ifEmpty { "Chưa có địa chỉ" }
                    }

                setTextColor(getColor(R.color.admin_text_secondary))
                textSize = 13f
                setPadding(0, dp(6), 0, 0)
            }

            val tvHint = TextView(this).apply {
                text = "Bấm để xem lịch chiếu"
                setTextColor(getColor(R.color.admin_primary_soft))
                textSize = 13f
                typeface = Typeface.DEFAULT_BOLD
                setPadding(0, dp(14), 0, 0)
            }

            box.addView(tvName)
            box.addView(tvAddress)
            box.addView(tvHint)

            card.addView(box)
            binding.layoutClusters.addView(card)
        }
    }

    private fun openLichChieu(group: UserCinemaGroup) {
        val intent = Intent(this, LichChieuActivity::class.java)

        intent.putExtra("maPhim", maPhim)
        intent.putExtra("tenPhim", tenPhim)

        intent.putExtra("maCumRap", group.maCumRap)
        intent.putExtra("tenCumRap", group.tenCumRap)
        intent.putExtra("diaChiCumRap", group.diaChi)

        intent.putExtra("tenKhuVuc", group.tenKhuVuc)
        intent.putExtra("tenQuan", group.tenQuan)

        startActivity(intent)
    }

    private fun isOpenSchedule(status: String): Boolean {
        val value = status.trim().lowercase(Locale.getDefault())

        return value == "đang mở" ||
                value == "hoạt động" ||
                value == "đang hoạt động" ||
                value.isEmpty()
    }

    private fun isShowtimeAvailableForBooking(
        ngayChieu: String,
        gioBatDau: String
    ): Boolean {
        if (ngayChieu.isBlank() || gioBatDau.isBlank()) {
            return false
        }

        return try {
            val formatter = SimpleDateFormat(
                "yyyy-MM-dd HH:mm",
                Locale.getDefault()
            )

            val startDateTime = formatter.parse("$ngayChieu $gioBatDau")
                ?: return false

            startDateTime.after(Date())
        } catch (e: Exception) {
            false
        }
    }

    private fun isScheduleFinished(
        ngayChieu: String,
        gioKetThuc: String
    ): Boolean {
        if (ngayChieu.isBlank() || gioKetThuc.isBlank()) {
            return false
        }

        return try {
            val formatter = SimpleDateFormat(
                "yyyy-MM-dd HH:mm",
                Locale.getDefault()
            )

            val endDateTime = formatter.parse("$ngayChieu $gioKetThuc")
                ?: return false

            Date().after(endDateTime)
        } catch (e: Exception) {
            false
        }
    }

    private fun updateScheduleToFinished(lichChieuId: String) {
        if (lichChieuId.isBlank()) return

        db.collection("LichChieu")
            .document(lichChieuId)
            .update(
                mapOf(
                    "trangThai" to "Đã chiếu",
                    "ngayCapNhat" to Timestamp.now()
                )
            )
    }

    private fun createSpinnerAdapter(
        items: List<String>
    ): ArrayAdapter<String> {
        val adapter = ArrayAdapter(
            this,
            R.layout.item_spinner_selected,
            items
        )

        adapter.setDropDownViewResource(
            R.layout.item_spinner_dropdown
        )

        return adapter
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

    private data class UserCinemaGroup(
        val maCumRap: String,
        val tenCumRap: String,
        val diaChi: String,
        val tenKhuVuc: String,
        val tenQuan: String
    )

    private data class UserShowtime(
        val lichChieuId: String,
        val maCumRap: String,
        val tenCumRap: String,
        val diaChiCumRap: String,
        val tenKhuVuc: String,
        val tenQuan: String,
        val ngayChieu: String,
        val gioBatDau: String,
        val gioKetThuc: String
    )
}