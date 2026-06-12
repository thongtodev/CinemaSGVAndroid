package vn.edu.tdc.cinemasgv.Activities

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.icu.util.Calendar
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSnapHelper
import com.google.firebase.firestore.FirebaseFirestore
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import vn.edu.tdc.cinemasgv.API.DistrictsAPI1
import vn.edu.tdc.cinemasgv.API.DistrictList1
import vn.edu.tdc.cinemasgv.Adapters.AdapterSGVStoreChonRap
import vn.edu.tdc.cinemasgv.Adapters.AdapterSGVStoreChonRap_Rap
import vn.edu.tdc.cinemasgv.Adapters.AdapterSGVStoreChonRap_TinhThanh
import vn.edu.tdc.cinemasgv.Adapters.AdapterSGVStoreSanPham
import vn.edu.tdc.cinemasgv.Adapters.AdapterSGVStoreThuongHieu
import vn.edu.tdc.cinemasgv.Models.City
import vn.edu.tdc.cinemasgv.Models.District3
import vn.edu.tdc.cinemasgv.Models.CinemaCluster
import vn.edu.tdc.cinemasgv.Models.SanPham
import vn.edu.tdc.cinemasgv.Models.TaiKhoan
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ActivitySgvStoreBinding
import vn.edu.tdc.cinemasgv.databinding.ItemSgvStoreChonrapBinding
import vn.edu.tdc.cinemasgv.databinding.LayoutSgvStoreChonrapRapBinding
import vn.edu.tdc.cinemasgv.databinding.LayoutSgvStoreChonrapTinhThanhBinding
import vn.edu.tdc.cinemasgv.Widgets.SanPhamWidget
import java.text.SimpleDateFormat
import java.util.Locale

class SGVStoreActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySgvStoreBinding
    private lateinit var adapterTH: AdapterSGVStoreThuongHieu
    private lateinit var adapterSP: AdapterSGVStoreSanPham
    private lateinit var adapterNgay: AdapterSGVStoreChonRap

    private var fullListSP = ArrayList<SanPham>()       // Chứa toàn bộ SP từ hệ thống
    private var currentFilteredSP = ArrayList<SanPham>() // Chứa SP sau khi lọc theo Rạp cố định

    lateinit var db: FirebaseFirestore
    private lateinit var listDay: List<String>
    private var check = false
    private lateinit var TK: TaiKhoan
    private var sdt = ""

    // Biến quản lý địa điểm chọn rạp (Giữ trạng thái trên Activity)
    private var selectedCityCode: Int = -1
    private var selectedDistrictCode: Int = -1
    private var selectedRapId: String = ""

    // Lưu tên hiển thị hiện tại để giữ trạng thái khi mở lại Dialog
    private var currentCityName: String = ""
    private var currentDistrictName: String = ""
    private var currentRapName: String = ""
    private var currentSelectedDateText: String = ""

    private var listQuan = ArrayList<District3>()

    // Định nghĩa 3 Tỉnh/Thành phố cố định phù hợp mã code API
    private val listCitiesFixed = listOf(
        City(name = "Thành phố Hồ Chí Minh", province_code = "79"),
        City(name = "Hà Nội", province_code = "1"),
        City(name = "Đà Nẵng", province_code = "48")
    )

    // Lưu loại sản phẩm hiện tại đang được lọc trên MenuWidget (Mặc định trống tương ứng hiển thị ALL)
    private var currentSelectedCategory: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySgvStoreBinding.inflate(layoutInflater)
        db = FirebaseFirestore.getInstance()
        setContentView(binding.root)

        val pref = getSharedPreferences("USER", MODE_PRIVATE)
        sdt = pref.getString("PHONE", "") ?: ""
        checkUserExist()
    }

    fun setControl() {
        listDay = getNextSevenDays()
        currentSelectedDateText = thayDoiGiaoDienNgay(listDay[0])

        val listTH = listOf(
            R.drawable.img_thuong_hieu,
            R.drawable.img_thuong_hieu,
            R.drawable.img_thuong_hieu,
            R.drawable.img_thuong_hieu,
            R.drawable.img_thuong_hieu
        )
        adapterTH = AdapterSGVStoreThuongHieu(this, listTH)
        binding.rcSgvStoreThuongHieu.adapter = adapterTH
        binding.rcSgvStoreThuongHieu.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        val snapHelper = LinearSnapHelper()
        snapHelper.attachToRecyclerView(binding.rcSgvStoreThuongHieu)

        // Cấp phát adapter dựa trên danh sách đã lọc theo vị trí rạp hiện hành
        adapterSP = AdapterSGVStoreSanPham(this, currentFilteredSP)
        binding.rcSgvStoreSanPham.adapter = adapterSP
        binding.rcSgvStoreSanPham.layoutManager = GridLayoutManager(this, 2)
    }

    fun setEvent() {
        if (!check) showDialogChonRap()

        binding.lvChonDiaChi.setOnClickListener {
            showDialogChonRap()
        }

        adapterSP.setEventClick { sanPham ->
            val intent = Intent(this, ChiTietSanPhamActivity::class.java)
            intent.putExtra("PRODUCT_ID", sanPham.maSP)
            startActivity(intent)
        }

        // BẮT SỰ KIỆN MENU WIDGET (Đã đổi theo 4 tab mới: Special, Promotion, HotFood, Generic)
        binding.menuSanpham.setOnClickMyButton(object : SanPhamWidget.OnClickMyButton {
            override fun onClick(view: View, isPressed: Boolean) {
                when (view.id) {
                    R.id.btn_sgv_store_special -> currentSelectedCategory = "Special"
                    R.id.btn_sgv_store_promotion -> currentSelectedCategory = "Promotion"
                    R.id.btn_sgv_store_hotfood -> currentSelectedCategory = "HotFood"
                    R.id.btn_sgv_store_generic -> currentSelectedCategory = "Generic"
                }
                applyFilterLogic()
            }
        })

        binding.imgBack.setOnClickListener {
            finish()
        }
    }

    private fun showDialogChonRap() {
        val dialog = Dialog(this)
        // Đưa việc gán binding vào cục bộ để tránh lỗi phân mảnh View giữa các lần click
        val bindingChonRap = ItemSgvStoreChonrapBinding.inflate(layoutInflater)
        dialog.setContentView(bindingChonRap.root)

        dialog.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.BOTTOM)
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            attributes.windowAnimations = R.style.DialogBottom
        }

        // Khôi phục lại trạng thái text cũ đã chọn (nếu có) lên giao diện Dialog mới vừa mở
        bindingChonRap.tvSgvStoreKhuvuc.text = currentCityName
        bindingChonRap.tvSgvStoreQuan.text = currentDistrictName
        bindingChonRap.tvSgvStoreRap.text = currentRapName
        bindingChonRap.tvSgvStoreTvNgayHien.text = currentSelectedDateText

        // Cài đặt Adapter lịch ngày nhận rạp
        adapterNgay = AdapterSGVStoreChonRap(this, listDay)
        bindingChonRap.rcSgvStoreChonngay.isNestedScrollingEnabled = false
        bindingChonRap.rcSgvStoreChonngay.adapter = adapterNgay
        bindingChonRap.rcSgvStoreChonngay.layoutManager = GridLayoutManager(this, 7)

        adapterNgay.setEventClick(object : AdapterSGVStoreChonRap.eventClick {
            override fun ItemClick(view: View, pos: Int) {
                currentSelectedDateText = thayDoiGiaoDienNgay(listDay[pos])
                bindingChonRap.tvSgvStoreTvNgayHien.text = currentSelectedDateText
            }
        })

        // Click Chọn Khu vực / Tỉnh Thành
        bindingChonRap.lvSgvStoreTinhthanh.setOnClickListener {
            showDialogTinhThanh(bindingChonRap)
        }

        // Click Chọn Quận / Huyện
        bindingChonRap.lvSgvStoreQuan.setOnClickListener {
            val checkTinh = bindingChonRap.tvSgvStoreKhuvuc.text.toString().trim()
            if (selectedCityCode == -1 || checkTinh.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn Khu vực trước!", Toast.LENGTH_SHORT).show()
            } else {
                showDialogQuan(bindingChonRap)
            }
        }

        // Click Chọn Cụm Rạp
        bindingChonRap.lvSgvStoreRap.setOnClickListener {
            val checkQuan = bindingChonRap.tvSgvStoreQuan.text.toString().trim()
            if (selectedDistrictCode == -1 || checkQuan.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn Quận huyện trước!", Toast.LENGTH_SHORT).show()
            } else {
                showDialogRap(bindingChonRap)
            }
        }

        // Bấm nút Xác Nhận điều kiện lọc rạp
        bindingChonRap.btnSgvStoreXacnhan.setOnClickListener {
            val txtKhuVuc = bindingChonRap.tvSgvStoreKhuvuc.text.toString().trim()
            val txtQuan = bindingChonRap.tvSgvStoreQuan.text.toString().trim()
            val txtRap = bindingChonRap.tvSgvStoreRap.text.toString().trim()

            // Kiểm tra trực tiếp trên các View thực tế của Dialog hiện tại
            if (txtKhuVuc.isEmpty() || txtQuan.isEmpty() || txtRap.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn đầy đủ Khu vực, Quận và Rạp chiếu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Đồng bộ trạng thái Text lưu trữ lên Activity chính
            currentCityName = txtKhuVuc
            currentDistrictName = txtQuan
            currentRapName = txtRap

            check = true
            dialog.dismiss()

            // Đổ dữ liệu tổng quan lên màn hình chính Activity
            setRap(listOf(currentRapName, currentCityName, currentSelectedDateText))

            // Sau khi bấm xác nhận, mặc định reset widget về hiển thị "Toàn bộ" của rạp đó
            currentSelectedCategory = ""
            binding.menuSanpham.performOnClickSanPhamALl()
            applyFilterLogic()
        }

        dialog.setCancelable(check)
        dialog.setCanceledOnTouchOutside(check)
        dialog.show()
    }

    private fun showDialogTinhThanh(parentBinding: ItemSgvStoreChonrapBinding) {
        val dialog = Dialog(this)
        val bindingTinhThanh = LayoutSgvStoreChonrapTinhThanhBinding.inflate(layoutInflater)
        dialog.setContentView(bindingTinhThanh.root)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val listTinhNames = listCitiesFixed.map { it.name }
        val currentSelected = parentBinding.tvSgvStoreKhuvuc.text.toString()

        val adapter = AdapterSGVStoreChonRap_TinhThanh(this, listTinhNames, currentSelected) { tinhDaChon ->
            parentBinding.tvSgvStoreKhuvuc.text = tinhDaChon

            val matchedCity = listCitiesFixed.find { it.name == tinhDaChon }
            if (matchedCity != null) {
                selectedCityCode = matchedCity.province_code.toIntOrNull() ?: -1

                // Reset các trường dữ liệu và view cấp dưới một cách an toàn và đồng bộ
                parentBinding.tvSgvStoreQuan.text = ""
                parentBinding.tvSgvStoreRap.text = ""
                selectedDistrictCode = -1
                selectedRapId = ""
                listQuan.clear()

                // Đồng bộ tải dữ liệu quận huyện tương ứng ngầm từ API
                getDistrictsFromApi(selectedCityCode, 2)
            }
            dialog.dismiss()
        }

        bindingTinhThanh.rcTinhThanh.adapter = adapter
        bindingTinhThanh.rcTinhThanh.layoutManager = LinearLayoutManager(this)
        dialog.show()
        configCenterDialog(dialog)
    }

    private fun showDialogQuan(parentBinding: ItemSgvStoreChonrapBinding) {
        if (listQuan.isEmpty()) {
            Toast.makeText(this, "Danh sách quận huyện đang được tải hoặc trống, vui lòng thử lại!", Toast.LENGTH_SHORT).show()
            return
        }
        val dialog = Dialog(this)
        val bindingTinhThanh = LayoutSgvStoreChonrapTinhThanhBinding.inflate(layoutInflater)
        dialog.setContentView(bindingTinhThanh.root)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val listQuanNames = listQuan.map { it.name }
        val currentSelected = parentBinding.tvSgvStoreQuan.text.toString()

        val adapter = AdapterSGVStoreChonRap_TinhThanh(this, listQuanNames, currentSelected) { quanDaChon ->
            parentBinding.tvSgvStoreQuan.text = quanDaChon
            val matchedDistrict = listQuan.find { it.name == quanDaChon }
            if (matchedDistrict != null) {
                selectedDistrictCode = matchedDistrict.district_code

                // Dọn sạch text cụm rạp cũ khi thay đổi quận huyện mới
                parentBinding.tvSgvStoreRap.text = ""
                selectedRapId = ""
            }
            dialog.dismiss()
        }

        bindingTinhThanh.rcTinhThanh.adapter = adapter
        bindingTinhThanh.rcTinhThanh.layoutManager = LinearLayoutManager(this)
        dialog.show()
        configCenterDialog(dialog)
    }

    private fun showDialogRap(parentBinding: ItemSgvStoreChonrapBinding) {
        val dialog = Dialog(this)
        val bindingRap = LayoutSgvStoreChonrapRapBinding.inflate(layoutInflater)
        dialog.setContentView(bindingRap.root)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        // Thực hiện quét danh sách cụm rạp từ Firebase Firestore dựa trên mã Quận
        db.collection("CinemaClusters")
            .whereEqualTo("maQuan", selectedDistrictCode)
            .get()
            .addOnSuccessListener { result ->
                val listRapFromFirebase = ArrayList<CinemaCluster>()
                for (doc in result) {
                    val cluster = doc.toObject(CinemaCluster::class.java)
                    listRapFromFirebase.add(cluster)
                }

                if (listRapFromFirebase.isEmpty()) {
                    Toast.makeText(this, "Không tìm thấy cụm rạp nào ở khu vực này!", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                    return@addOnSuccessListener
                }

                val listRapNames = listRapFromFirebase.map { it.tenCumRap }
                val currentSelected = parentBinding.tvSgvStoreRap.text.toString()

                val adapter = AdapterSGVStoreChonRap_Rap(this, listRapNames, currentSelected) { rapDaChon ->
                    parentBinding.tvSgvStoreRap.text = rapDaChon

                    // Tìm vị trí tương ứng trong mảng danh sách để lấy ID chính xác tuyệt đối
                    val index = listRapNames.indexOf(rapDaChon)
                    if (index != -1) {
                        selectedRapId = listRapFromFirebase[index].id
                    } else {
                        val matchedCluster = listRapFromFirebase.find { it.tenCumRap.trim().lowercase() == rapDaChon.trim().lowercase() }
                        selectedRapId = matchedCluster?.id ?: ""
                    }
                    dialog.dismiss()
                }

                bindingRap.rcItemSgvStoreChonrap.adapter = adapter
                bindingRap.rcItemSgvStoreChonrap.layoutManager = LinearLayoutManager(this)
                dialog.show()
                configCenterDialog(dialog)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi kết nối máy chủ dữ liệu rạp!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
    }

    private fun getDistrictsFromApi(code: Int, depth: Int) {
        val retrofit = Retrofit.Builder()
            .baseUrl(DistrictsAPI1.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val districtsAPI = retrofit.create(DistrictsAPI1::class.java)
        val call = districtsAPI.getDistrictFromWebservice(code, depth)

        call.enqueue(object : Callback<DistrictList1> {
            override fun onResponse(call: Call<DistrictList1>, result: Response<DistrictList1>) {
                if (result.isSuccessful && result.body() != null) {
                    listQuan.clear()
                    result.body()?.list?.let { listQuan.addAll(it) }
                }
            }
            override fun onFailure(call: Call<DistrictList1>, result: Throwable) {
                Toast.makeText(this@SGVStoreActivity, "Lỗi nạp danh mục vùng miền!", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // Hàm thực thi logic lọc kết hợp: Lọc cứng theo idRap trước rồi lọc phân loại
    private fun applyFilterLogic() {
        // Bước 1: Lọc cứng theo Rạp đã chọn
        val filteredByCinema = fullListSP.filter { it.idRap == selectedRapId }

        // Bước 2: Phân tách dựa vào Widget Category (Nếu trống tức là hiển thị Toàn bộ sản phẩm của rạp đó)
        currentFilteredSP.clear()
        if (currentSelectedCategory.isEmpty()) {
            currentFilteredSP.addAll(filteredByCinema)
        } else {
            val categorisedList = filteredByCinema.filter { it.loaiSP.equals(currentSelectedCategory, ignoreCase = true) }
            currentFilteredSP.addAll(categorisedList)
        }

        // Cập nhật lên màn hình hiển thị chính
        adapterSP.updateData(currentFilteredSP)
    }

    private fun configCenterDialog(dialog: Dialog) {
        dialog.window?.apply {
            val width = (resources.displayMetrics.widthPixels * 0.90).toInt()
            setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.CENTER)
        }
    }

    fun calendarToDateString(calendar: Calendar): String {
        val formatter = SimpleDateFormat("EEEE, dd/MM/yyyy", Locale("vi", "VN"))
        return formatter.format(calendar.time)
    }

    fun thayDoiGiaoDienNgay(fulldate: String): String {
        val thuNgay = fulldate.split(", ")
        val date = thuNgay[1].split("/")
        return "${thuNgay[0]} ${date[0]} tháng ${date[1]}, ${date[2]}"
    }

    fun getNextSevenDays(): List<String> {
        val dateList = mutableListOf<String>()
        val formatter = SimpleDateFormat("EEEE, dd/MM/yyyy", Locale("vi", "VN"))
        for (i in 0..6) {
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, i)
            dateList.add(formatter.format(calendar.time))
        }
        return dateList
    }

    fun setRap(list: List<String>){
        binding.tvSgvStoreHienthi.text = "Rạp Nhận: ${list[0]}, ${list[1]}\nNgày Nhận: ${list[2]}"
    }

    fun getDataFromFireBase() {
        db.collection("Products")
            .get()
            .addOnSuccessListener { result ->
                fullListSP.clear()
                for (doc in result) {
                    val sanpham = doc.toObject(SanPham::class.java)
                    fullListSP.add(sanpham)
                }
                setControl()
                setEvent()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi kết nối dữ liệu hệ thống!", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    private fun checkUserExist() {
        db.collection("Accounts")
            .document(sdt)
            .get()
            .addOnSuccessListener { document ->
                if (!document.exists()) {
                    Toast.makeText(this, "Tài khoản không tồn tại!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    val taikhoan = document.toObject(TaiKhoan::class.java)
                    if(taikhoan != null) {
                        TK = taikhoan
                    }
                    getDataFromFireBase()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi kết nối hệ thống!", Toast.LENGTH_SHORT).show()
                finish()
            }
    }
}