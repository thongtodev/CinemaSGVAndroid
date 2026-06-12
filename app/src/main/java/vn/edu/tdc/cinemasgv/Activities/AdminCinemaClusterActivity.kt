package vn.edu.tdc.cinemasgv.Activities

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.Timestamp
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.firestore.SetOptions
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import vn.edu.tdc.cinemasgv.API.DanhSachQuan
import vn.edu.tdc.cinemasgv.API.QuanAPI
import vn.edu.tdc.cinemasgv.Models.CinemaCluster
import vn.edu.tdc.cinemasgv.Models.District2
import vn.edu.tdc.cinemasgv.Adapters.CinemaClusterAdapter
import vn.edu.tdc.cinemasgv.databinding.AdminCinemaClusterLayoutBinding
import vn.edu.tdc.cinemasgv.R

class AdminCinemaClusterActivity : AppCompatActivity() {

    private lateinit var binding: AdminCinemaClusterLayoutBinding
    private lateinit var cinemaAdapter: CinemaClusterAdapter
    private lateinit var quanAPI: QuanAPI

    private val db = Firebase.firestore

    private val dsThanhPho = listOf("Hà Nội", "Hồ Chí Minh", "Đà Nẵng")
    private val dsQuan = arrayListOf<District2>()

    private val allCinemaClusters = mutableListOf<CinemaCluster>()

    private var selectedCityCode: Int = 79
    private var selectedCityName: String = "Hồ Chí Minh"
    private var selectedDistrictCode: Int? = null
    private var selectedDistrictName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = AdminCinemaClusterLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRetrofit()
        setupRecyclerView()
        setupCitySpinner()
        setupDistrictSpinnerListener()
        setupClickListeners()
        loadCinemaClustersFromFirebase()
    }

    private fun setupRetrofit() {
        val retrofit = Retrofit.Builder()
            .baseUrl(QuanAPI.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        quanAPI = retrofit.create(QuanAPI::class.java)
    }

    private fun setupRecyclerView() {
        cinemaAdapter = CinemaClusterAdapter(
            onManageRoomClick = { cinema ->
                if (cinema.trangThai != "Đang hoạt động") {
                    showToast("Cụm rạp này không ở trạng thái hoạt động")
                    return@CinemaClusterAdapter
                }

                val intent = Intent(this, AdminRoomListActivity::class.java)
                intent.putExtra("cinemaClusterId", cinema.id)
                intent.putExtra("cinemaClusterName", cinema.tenCumRap)
                startActivity(intent)
            },
            onEditClick = { cinema ->
                val intent = Intent(this, AddCinemaClusterActivity::class.java)
                intent.putExtra("cinemaClusterId", cinema.id)
                startActivity(intent)
            },
            onDeleteClick = { cinema ->
                confirmDeleteCinema(cinema)
            },
            onStatusClick = { cinema ->
                showChangeClusterStatusDialog(cinema)
            }
        )

        binding.rvCinemaClusters.layoutManager = LinearLayoutManager(this)
        binding.rvCinemaClusters.adapter = cinemaAdapter
    }

    private fun setupCitySpinner() {
        binding.spThanhPho.adapter =
            createCustomSpinnerAdapter(dsThanhPho)

        binding.spThanhPho.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    adapterView: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    longPosition: Long
                ) {
                    val city = adapterView?.selectedItem.toString()
                    selectedCityName = city

                    when (city) {
                        "Hà Nội" -> {
                            selectedCityCode = 1
                            getDistricts(1, 2, dsQuan)
                        }

                        "Hồ Chí Minh" -> {
                            selectedCityCode = 79
                            getDistricts(79, 2, dsQuan)
                        }

                        "Đà Nẵng" -> {
                            selectedCityCode = 48
                            getDistricts(48, 2, dsQuan)
                        }
                    }

                    selectedDistrictCode = null
                    selectedDistrictName = ""
                    filterCinemaClusters()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        val hcmIndex = dsThanhPho.indexOf("Hồ Chí Minh")

        if (hcmIndex != -1) {
            binding.spThanhPho.setSelection(hcmIndex)
        }
    }

    private fun setupDistrictSpinnerListener() {
        binding.spQuan.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    adapterView: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    longPosition: Long
                ) {
                    if (dsQuan.isEmpty()) return

                    val district = dsQuan[position]

                    if (district.code == -1) {
                        selectedDistrictCode = null
                        selectedDistrictName = ""
                    } else {
                        selectedDistrictCode = district.code
                        selectedDistrictName = district.name
                    }

                    filterCinemaClusters()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.fabAddCluster.setOnClickListener {
            val intent = Intent(this, AddCinemaClusterActivity::class.java)
            startActivity(intent)
        }

    }

    private fun getDistricts(
        code: Int,
        kv: Int,
        list: ArrayList<District2>
    ) {
        list.clear()

        val call = quanAPI.getDistrictFromWebservice(code, kv)

        call.enqueue(object : Callback<DanhSachQuan> {

            override fun onResponse(
                call: Call<DanhSachQuan>,
                result: Response<DanhSachQuan>
            ) {
                if (result.isSuccessful) {
                    val DanhSachQuan = result.body()

                    list.clear()

                    list.add(
                        District2(
                            name = "Tất cả Quận",
                            code = -1,
                            provinceCode = code
                        )
                    )

                    DanhSachQuan?.list?.let {
                        list.addAll(it)
                    }

                    setDataToSpinner(binding.spQuan, list)

                    binding.spQuan.setSelection(0)

                    selectedDistrictCode = null
                    selectedDistrictName = ""

                    filterCinemaClusters()

                } else {
                    Toast.makeText(
                        this@AdminCinemaClusterActivity,
                        "Lỗi tải quận: ${result.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(
                call: Call<DanhSachQuan>,
                result: Throwable
            ) {
                Toast.makeText(
                    this@AdminCinemaClusterActivity,
                    "Không gọi được API quận: ${result.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    private fun setDataToSpinner(
        spinner: Spinner,
        list: ArrayList<District2>
    ) {
        spinner.adapter = createCustomSpinnerAdapter(list)
    }

    private fun loadCinemaClustersFromFirebase() {
        db.collection("CinemaClusters")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    Toast.makeText(
                        this,
                        "Lỗi tải cụm rạp: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@addSnapshotListener
                }

                allCinemaClusters.clear()

                snapshot?.documents?.forEach { doc ->
                    val cinema = doc.toObject(CinemaCluster::class.java)

                    if (cinema != null) {
                        allCinemaClusters.add(
                            cinema.copy(id = doc.id)
                        )
                    }
                }

                filterCinemaClusters()
            }
    }

    private fun filterCinemaClusters() {
        val filteredList = allCinemaClusters.filter { cinema ->

            val matchCity =
                cinema.maKhuVuc == selectedCityCode

            val matchDistrict =
                selectedDistrictCode == null ||
                        cinema.maQuan == selectedDistrictCode

            matchCity && matchDistrict
        }

        binding.tvEmpty.visibility =
            if (filteredList.isEmpty()) View.VISIBLE else View.GONE

        cinemaAdapter.submitList(filteredList)
    }
    private fun showClusterDialog(cinema: CinemaCluster?) {
        val isEdit = cinema != null

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(48, 24, 48, 0)

        val edtTenCumRap = createEditText("Tên cụm rạp")
        val edtDiaChi = createEditText("Địa chỉ")
        val edtHinhAnh = createEditText("Link hình ảnh")
        val edtHotline = createEditText("Hotline")

        if (isEdit && cinema != null) {
            edtTenCumRap.setText(cinema.tenCumRap)
            edtDiaChi.setText(cinema.diaChi)
            edtHinhAnh.setText(cinema.hinhAnh)
            edtHotline.setText(cinema.hotline)
        }

        layout.addView(edtTenCumRap)
        layout.addView(edtDiaChi)
        layout.addView(edtHinhAnh)
        layout.addView(edtHotline)

        AlertDialog.Builder(this)
            .setTitle(if (isEdit) "Sửa cụm rạp" else "Thêm cụm rạp")
            .setView(layout)
            .setPositiveButton(if (isEdit) "Cập nhật" else "Thêm") { _, _ ->

                val tenCumRap = edtTenCumRap.text.toString().trim()
                val diaChi = edtDiaChi.text.toString().trim()
                val hinhAnh = edtHinhAnh.text.toString().trim()
                val hotline = edtHotline.text.toString().trim()

                if (tenCumRap.isEmpty()) {
                    showToast("Vui lòng nhập tên cụm rạp")
                    return@setPositiveButton
                }

                if (diaChi.isEmpty()) {
                    showToast("Vui lòng nhập địa chỉ")
                    return@setPositiveButton
                }

                if (hotline.isEmpty()) {
                    showToast("Vui lòng nhập hotline")
                    return@setPositiveButton
                }

                if (!isEdit && selectedDistrictCode == null) {
                    showToast("Vui lòng chọn quận cụ thể trước khi thêm")
                    return@setPositiveButton
                }

                val maKhuVucToSave = if (isEdit && cinema != null) {
                    cinema.maKhuVuc
                } else {
                    selectedCityCode
                }

                val tenKhuVucToSave = if (isEdit && cinema != null) {
                    cinema.tenKhuVuc
                } else {
                    selectedCityName
                }

                val maQuanToSave = if (isEdit && cinema != null) {
                    cinema.maQuan
                } else {
                    selectedDistrictCode ?: -1
                }

                val tenQuanToSave = if (isEdit && cinema != null) {
                    cinema.tenQuan
                } else {
                    selectedDistrictName
                }

                val soPhongCu = cinema?.soPhong ?: 0

                saveCinemaCluster(
                    cinemaId = cinema?.id,
                    tenCumRap = tenCumRap,
                    diaChi = diaChi,
                    hinhAnh = hinhAnh,
                    hotline = hotline,
                    maKhuVuc = maKhuVucToSave,
                    tenKhuVuc = tenKhuVucToSave,
                    maQuan = maQuanToSave,
                    tenQuan = tenQuanToSave,
                    soPhongCu = soPhongCu
                )
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun createEditText(hint: String): EditText {
        val edt = EditText(this)
        edt.hint = hint
        edt.textSize = 15f
        edt.setSingleLine(false)

        return edt
    }

    private fun saveCinemaCluster(
        cinemaId: String?,
        tenCumRap: String,
        diaChi: String,
        hinhAnh: String,
        hotline: String,
        maKhuVuc: Int,
        tenKhuVuc: String,
        maQuan: Int,
        tenQuan: String,
        soPhongCu: Int
    ) {
        val collection = db.collection("CinemaClusters")

        if (cinemaId.isNullOrEmpty()) {
            val data = hashMapOf(
                "tenCumRap" to tenCumRap,
                "diaChi" to diaChi,

                "hinhAnh" to hinhAnh,
                "hotline" to hotline,

                "maKhuVuc" to maKhuVuc,
                "tenKhuVuc" to tenKhuVuc,

                "maQuan" to maQuan,
                "tenQuan" to tenQuan,

                "soPhong" to 0,

                "trangThai" to "Đang hoạt động",
                "ngayCapNhat" to Timestamp.now()
            )

            collection.add(data)
                .addOnSuccessListener {
                    showToast("Thêm cụm rạp thành công")
                }
                .addOnFailureListener {
                    showToast("Lỗi thêm cụm rạp: ${it.message}")
                }

        } else {
            val data = hashMapOf(
                "tenCumRap" to tenCumRap,
                "diaChi" to diaChi,

                "hinhAnh" to hinhAnh,
                "hotline" to hotline,

                "maKhuVuc" to maKhuVuc,
                "tenKhuVuc" to tenKhuVuc,

                "maQuan" to maQuan,
                "tenQuan" to tenQuan,

                "soPhong" to soPhongCu,

                "trangThai" to "Đang hoạt động",
                "ngayCapNhat" to Timestamp.now()
            )

            collection.document(cinemaId)
                .set(data, SetOptions.merge())
                .addOnSuccessListener {
                    showToast("Cập nhật cụm rạp thành công")
                }
                .addOnFailureListener {
                    showToast("Lỗi cập nhật cụm rạp: ${it.message}")
                }
        }
    }

    private fun confirmDeleteCinema(cinema: CinemaCluster) {
        if (cinema.soPhong > 0) {
            showToast("Không thể xóa cụm rạp đang có phòng chiếu")
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Xóa cụm rạp")
            .setMessage("Bạn có chắc muốn xóa ${cinema.tenCumRap}?")
            .setPositiveButton("Xóa") { _, _ ->
                deleteCinema(cinema)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun deleteCinema(cinema: CinemaCluster) {
        if (cinema.id.isEmpty()) {
            showToast("Không tìm thấy ID cụm rạp")
            return
        }

        db.collection("CinemaClusters")
            .document(cinema.id)
            .delete()
            .addOnSuccessListener {
                showToast("Đã xóa cụm rạp")
            }
            .addOnFailureListener {
                showToast("Lỗi xóa: ${it.message}")
            }
    }

    private fun showToast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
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
    private data class KhuVucSeed(
        val maKhuVuc: Int,
        val tenKhuVuc: String
    )




    private fun showChangeClusterStatusDialog(cinema: CinemaCluster) {
        val statuses = arrayOf(
            "Đang hoạt động",
            "Bảo trì",
            "Ngừng hoạt động",
            "Đã ẩn"
        )

        val checkedIndex = statuses.indexOf(cinema.trangThai)
            .takeIf { it >= 0 } ?: 0

        AlertDialog.Builder(this)
            .setTitle("Đổi trạng thái ${cinema.tenCumRap}")
            .setSingleChoiceItems(
                statuses,
                checkedIndex
            ) { dialog, which ->

                val newStatus = statuses[which]

                if (newStatus == cinema.trangThai) {
                    dialog.dismiss()
                    return@setSingleChoiceItems
                }

                updateClusterStatus(
                    cinema = cinema,
                    newStatus = newStatus
                )

                dialog.dismiss()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun updateClusterStatus(
        cinema: CinemaCluster,
        newStatus: String
    ) {
        if (cinema.id.isEmpty()) {
            showToast("Không tìm thấy ID cụm rạp")
            return
        }

        db.collection("CinemaClusters")
            .document(cinema.id)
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
}