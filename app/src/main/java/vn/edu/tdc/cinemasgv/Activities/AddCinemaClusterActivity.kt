package vn.edu.tdc.cinemasgv.Activities

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.Timestamp
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import vn.edu.tdc.cinemasgv.API.DanhSachQuan
import vn.edu.tdc.cinemasgv.API.QuanAPI
import vn.edu.tdc.cinemasgv.Models.District2
import vn.edu.tdc.cinemasgv.databinding.AddCinemaClusterLayoutBinding
import java.util.UUID
import vn.edu.tdc.cinemasgv.R

class AddCinemaClusterActivity : AppCompatActivity() {

    private lateinit var binding: AddCinemaClusterLayoutBinding
    private lateinit var quanAPI: QuanAPI

    private val db = Firebase.firestore
    private val storage = Firebase.storage

    private val dsThanhPho = listOf("Hà Nội", "Hồ Chí Minh", "Đà Nẵng")
    private val dsQuan = arrayListOf<District2>()

    private var cinemaClusterId: String = ""
    private var isEditMode: Boolean = false

    private var selectedImageUri: Uri? = null
    private var oldImageUrl: String = ""

    private var selectedCityCode: Int = 79
    private var selectedCityName: String = "Hồ Chí Minh"

    private var selectedDistrictCode: Int? = null
    private var selectedDistrictName: String = ""

    private var oldSoPhong: Int = 0
    private var oldTrangThai: String = "Đang hoạt động"

    private var pendingDistrictCode: Int? = null

    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                selectedImageUri = uri

                binding.imgCover.visibility = View.VISIBLE
                binding.layoutImageHint.visibility = View.GONE

                Glide.with(this)
                    .load(uri)
                    .into(binding.imgCover)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = AddCinemaClusterLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        cinemaClusterId = intent.getStringExtra("cinemaClusterId") ?: ""
        isEditMode = cinemaClusterId.isNotEmpty()

        setupRetrofit()
        setupClickListeners()
        setupCitySpinner()
        setupDistrictSpinner()

        if (isEditMode) {
            binding.tvTitle.text = "Sửa Cụm Rạp"
            binding.btnSaveCluster.text = "Cập Nhật Cụm Rạp  ▣"
            loadCinemaClusterForEdit()
        } else {
            binding.tvTitle.text = "Thêm Cụm Rạp"
            binding.btnSaveCluster.text = "Lưu Cụm Rạp  ▣"
        }
    }

    private fun setupRetrofit() {
        val retrofit = Retrofit.Builder()
            .baseUrl(QuanAPI.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        quanAPI = retrofit.create(QuanAPI::class.java)
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.layoutChooseImage.setOnClickListener {
            imagePicker.launch("image/*")
        }

        binding.btnSaveCluster.setOnClickListener {
            validateAndSave()
        }


    }

    private fun setupCitySpinner() {
        binding.spThanhPho.adapter =
            createCustomSpinnerAdapter(dsThanhPho)

        val hcmIndex = dsThanhPho.indexOf("Hồ Chí Minh")
        if (hcmIndex != -1) {
            binding.spThanhPho.setSelection(hcmIndex, false)
            selectedCityCode = 79
            selectedCityName = "Hồ Chí Minh"
            getDistricts(79, 2, dsQuan)
        }

        binding.spThanhPho.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    adapterView: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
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
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    private fun setupDistrictSpinner() {
        binding.spQuan.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    adapterView: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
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
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    private fun loadCinemaClusterForEdit() {
        db.collection("CinemaClusters")
            .document(cinemaClusterId)
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    showToast("Không tìm thấy cụm rạp")
                    finish()
                    return@addOnSuccessListener
                }

                val tenCumRap = doc.getString("tenCumRap") ?: ""
                val diaChi = doc.getString("diaChi") ?: ""
                val hinhAnh = doc.getString("hinhAnh") ?: ""
                val hotline = doc.getString("hotline") ?: ""

                val maKhuVuc = doc.getLong("maKhuVuc")?.toInt() ?: 79
                val tenKhuVuc = doc.getString("tenKhuVuc") ?: "Hồ Chí Minh"

                val maQuan = doc.getLong("maQuan")?.toInt() ?: -1
                val tenQuan = doc.getString("tenQuan") ?: ""

                oldSoPhong = doc.getLong("soPhong")?.toInt() ?: 0
                oldTrangThai = doc.getString("trangThai") ?: "Đang hoạt động"
                oldImageUrl = hinhAnh

                binding.edtTenCumRap.setText(tenCumRap)
                binding.edtDiaChi.setText(removeLocationFromAddress(diaChi, tenQuan, tenKhuVuc))
                binding.edtHotline.setText(hotline)

                if (hinhAnh.isNotEmpty()) {
                    binding.imgCover.visibility = View.VISIBLE
                    binding.layoutImageHint.visibility = View.GONE

                    Glide.with(this)
                        .load(hinhAnh)
                        .into(binding.imgCover)
                }

                selectedCityCode = maKhuVuc
                selectedCityName = tenKhuVuc
                selectedDistrictCode = maQuan
                selectedDistrictName = tenQuan
                pendingDistrictCode = maQuan

                val cityIndex = dsThanhPho.indexOf(tenKhuVuc)
                if (cityIndex != -1) {
                    binding.spThanhPho.setSelection(cityIndex)
                } else {
                    getDistricts(maKhuVuc, 2, dsQuan)
                }
            }
            .addOnFailureListener {
                showToast("Lỗi tải cụm rạp: ${it.message}")
            }
    }

    private fun getDistricts(
        code: Int,
        kv: Int,
        list: ArrayList<District2>
    ) {
        list.clear()

        quanAPI.getDistrictFromWebservice(code, kv)
            .enqueue(object : Callback<DanhSachQuan> {

                override fun onResponse(
                    call: Call<DanhSachQuan>,
                    response: Response<DanhSachQuan>
                ) {
                    if (response.isSuccessful) {
                        val body = response.body()

                        list.clear()

                        list.add(
                            District2(
                                "Chọn Quận/Huyện",
                                -1,
                                code
                            )
                        )

                        body?.list?.let {
                            list.addAll(it)
                        }

                        setDataToSpinner(binding.spQuan, list)

                        val districtCodeToSelect = pendingDistrictCode

                        if (districtCodeToSelect != null && districtCodeToSelect != -1) {
                            val index = list.indexOfFirst {
                                it.code == districtCodeToSelect
                            }

                            if (index != -1) {
                                binding.spQuan.setSelection(index)
                                selectedDistrictCode = list[index].code
                                selectedDistrictName = list[index].name
                            } else {
                                binding.spQuan.setSelection(0)
                                selectedDistrictCode = null
                                selectedDistrictName = ""
                            }

                            pendingDistrictCode = null

                        } else {
                            binding.spQuan.setSelection(0)
                            selectedDistrictCode = null
                            selectedDistrictName = ""
                        }

                    } else {
                        showToast("Lỗi tải quận: ${response.code()}")
                    }
                }

                override fun onFailure(
                    call: Call<DanhSachQuan>,
                    t: Throwable
                ) {
                    showToast("Không gọi được API quận: ${t.message}")
                }
            })
    }

    private fun setDataToSpinner(
        spinner: Spinner,
        list: ArrayList<District2>
    ) {
        spinner.adapter = createCustomSpinnerAdapter(list)
    }

    private fun validateAndSave() {
        val tenCumRap = binding.edtTenCumRap.text.toString().trim()
        val diaChiChiTiet = binding.edtDiaChi.text.toString().trim()
        val hotline = binding.edtHotline.text.toString().trim()

        if (!isEditMode && selectedImageUri == null) {
            showToast("Vui lòng chọn ảnh bìa cụm rạp")
            return
        }

        if (isEditMode && selectedImageUri == null && oldImageUrl.isEmpty()) {
            showToast("Vui lòng chọn ảnh bìa cụm rạp")
            return
        }

        if (tenCumRap.isEmpty()) {
            showToast("Vui lòng nhập tên cụm rạp")
            return
        }

        if (selectedDistrictCode == null) {
            showToast("Vui lòng chọn quận/huyện")
            return
        }

        if (diaChiChiTiet.isEmpty()) {
            showToast("Vui lòng nhập địa chỉ chi tiết")
            return
        }

        if (hotline.isEmpty()) {
            showToast("Vui lòng nhập hotline")
            return
        }

        if (selectedImageUri != null) {
            uploadImageAndSaveCluster(
                tenCumRap = tenCumRap,
                diaChiChiTiet = diaChiChiTiet,
                hotline = hotline
            )
        } else {
            saveClusterToFirestore(
                tenCumRap = tenCumRap,
                diaChiChiTiet = diaChiChiTiet,
                hotline = hotline,
                hinhAnh = oldImageUrl
            )
        }
    }

    private fun uploadImageAndSaveCluster(
        tenCumRap: String,
        diaChiChiTiet: String,
        hotline: String
    ) {
        val uri = selectedImageUri ?: return

        binding.btnSaveCluster.isEnabled = false
        binding.btnSaveCluster.text = "Đang lưu..."

        val imageName = "cum_rap/${UUID.randomUUID()}.jpg"
        val imageRef = storage.reference.child(imageName)

        imageRef.putFile(uri)
            .continueWithTask { task ->
                if (!task.isSuccessful) {
                    throw task.exception ?: Exception("Upload ảnh thất bại")
                }

                imageRef.downloadUrl
            }
            .addOnSuccessListener { downloadUri ->
                saveClusterToFirestore(
                    tenCumRap = tenCumRap,
                    diaChiChiTiet = diaChiChiTiet,
                    hotline = hotline,
                    hinhAnh = downloadUri.toString()
                )
            }
            .addOnFailureListener {
                resetSaveButton()
                showToast("Lỗi upload ảnh: ${it.message}")
            }
    }

    private fun saveClusterToFirestore(
        tenCumRap: String,
        diaChiChiTiet: String,
        hotline: String,
        hinhAnh: String
    ) {
        binding.btnSaveCluster.isEnabled = false
        binding.btnSaveCluster.text = "Đang lưu..."

        val diaChiDayDu =
            "$diaChiChiTiet, $selectedDistrictName, $selectedCityName"

        val data = hashMapOf(
            "tenCumRap" to tenCumRap,
            "diaChi" to diaChiDayDu,

            "hinhAnh" to hinhAnh,
            "hotline" to hotline,

            "maKhuVuc" to selectedCityCode,
            "tenKhuVuc" to selectedCityName,

            "maQuan" to (selectedDistrictCode ?: -1),
            "tenQuan" to selectedDistrictName,

            "soPhong" to oldSoPhong,

            "trangThai" to oldTrangThai,
            "ngayCapNhat" to Timestamp.now()
        )

        if (!isEditMode) {
            data["soPhong"] = 0
            data["trangThai"] = "Đang hoạt động"
            data["ngayTao"] = Timestamp.now()
        }

        val task = if (isEditMode) {
            db.collection("CinemaClusters")
                .document(cinemaClusterId)
                .set(data, SetOptions.merge())
        } else {
            db.collection("CinemaClusters")
                .add(data)
        }

        task.addOnSuccessListener {
            showToast(
                if (isEditMode) {
                    "Cập nhật cụm rạp thành công"
                } else {
                    "Thêm cụm rạp thành công"
                }
            )

            resetSaveButton()
            finish()
        }.addOnFailureListener {
            resetSaveButton()
            showToast("Lỗi lưu cụm rạp: ${it.message}")
        }
    }

    private fun removeLocationFromAddress(
        fullAddress: String,
        districtName: String,
        cityName: String
    ): String {
        var result = fullAddress

        if (districtName.isNotEmpty()) {
            result = result.replace(", $districtName", "")
        }

        if (cityName.isNotEmpty()) {
            result = result.replace(", $cityName", "")
        }

        return result.trim()
    }

    private fun resetSaveButton() {
        binding.btnSaveCluster.isEnabled = true
        binding.btnSaveCluster.text =
            if (isEditMode) {
                "Cập Nhật Cụm Rạp  ▣"
            } else {
                "Lưu Cụm Rạp  ▣"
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


}