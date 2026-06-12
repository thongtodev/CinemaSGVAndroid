package vn.edu.tdc.cinemasgv.Activities

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import vn.edu.tdc.cinemasgv.API.DistrictList
import vn.edu.tdc.cinemasgv.API.DistrictsAPI
import vn.edu.tdc.cinemasgv.Adapters.AdapterThongTinTKQuan
import vn.edu.tdc.cinemasgv.Adapters.AdapterThongTinTKTinhThanh
import vn.edu.tdc.cinemasgv.Models.District
import vn.edu.tdc.cinemasgv.Models.TaiKhoan
import vn.edu.tdc.cinemasgv.databinding.ActivityThongTinTaiKhoanBinding
import vn.edu.tdc.cinemasgv.databinding.LayoutSgvStoreChonrapTinhThanhBinding

class ThongTinTaiKhoanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityThongTinTaiKhoanBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var districtsAPI: DistrictsAPI
    private var tkUser: TaiKhoan? = null
    private var sdt = ""
    private var dsQuan = ArrayList<District>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityThongTinTaiKhoanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        db = FirebaseFirestore.getInstance()
        val pref = getSharedPreferences("USER", MODE_PRIVATE)
        sdt = pref.getString("PHONE", "") ?: ""
        checkUserExist()
        setControl()
        setEvent()
    }
    private fun setControl(){
        val listGioiTinh = listOf("Nam", "Nữ", "Khác")
        binding.spGioiTinh.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, listGioiTinh)
        binding.spGioiTinh.setSelection(0)
    }
    private fun setEvent() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        // Khi nhấn vào ô Khu vực
        binding.edtThongtintaikhoanKhuvuc.setOnClickListener {
            showDialogTinhThanh()
        }

        // Khi nhấn vào ô Quận huyện
        binding.edtThongtintaikhoanQuan.setOnClickListener {
            if (dsQuan.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn Khu vực trước!", Toast.LENGTH_SHORT).show()
            } else {
                showDialogQuan()
            }
        }

        binding.btnUpdate.setOnClickListener {
            if(checkInputValid()){

            }
            else{
                Toast.makeText(this, "Có thông tin đang trống", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
        }
    }
    private fun setValue() {
        tkUser?.let {
            binding.edtThongtintaikhoanHoten.setText(it.hoTen)
            binding.edtThongtintaikhoanSdt.setText(it.sdt)
            binding.edtThongtintaikhoanEmail.setText(it.email)
            binding.edtThongtintaikhoanNgaysinh.setText(it.ngaySinh)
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
                    tkUser = document.toObject(TaiKhoan::class.java)
                    setValue()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi kết nối hệ thống!", Toast.LENGTH_SHORT).show()
                finish()
            }
    }
    private fun checkInputValid(): Boolean {
        // Lấy chuỗi văn bản người dùng đã chọn/nhập và xóa khoảng trắng thừa
        val khuVuc = binding.edtThongtintaikhoanKhuvuc.text.toString().trim()
        val quanHuyen = binding.edtThongtintaikhoanQuan.text.toString().trim()
        val hoTen = binding.edtThongtintaikhoanHoten.text.toString().trim()
        val email = binding.edtThongtintaikhoanEmail.text.toString().trim()

        // 1. Kiểm tra Họ tên
        if (hoTen.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập Họ tên!", Toast.LENGTH_SHORT).show()
            binding.edtThongtintaikhoanHoten.requestFocus() // Trỏ con trỏ vào ô này
            return false
        }

        // 2. Kiểm tra Email
        if (email.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập Email!", Toast.LENGTH_SHORT).show()
            binding.edtThongtintaikhoanEmail.requestFocus()
            return false
        }

        // 3. Kiểm tra Tỉnh/Thành phố (Khu vực)
        if (khuVuc.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn Khu vực (Tỉnh/Thành)!", Toast.LENGTH_SHORT).show()
            return false
        }

        // 4. Kiểm tra Quận/Huyện
        if (quanHuyen.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn Quận/Huyện!", Toast.LENGTH_SHORT).show()
            return false
        }

        // Nếu vượt qua tất cả các kiểm tra trên thì trả về true
        return true
    }
    private fun showDialogTinhThanh() {
        val dialog = Dialog(this)
        val bindingTinhThanh = LayoutSgvStoreChonrapTinhThanhBinding.inflate(layoutInflater)
        dialog.setContentView(bindingTinhThanh.root)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val listTinh = listOf("Hà Nội", "Hồ Chí Minh", "Đà Nẵng")
        val currentSelected = binding.edtThongtintaikhoanKhuvuc.text.toString()

        val adapter = AdapterThongTinTKTinhThanh(this, listTinh, currentSelected) { city ->
            binding.edtThongtintaikhoanKhuvuc.setText(city)
            binding.edtThongtintaikhoanQuan.setText("") // Reset quận khi đổi tỉnh

            // 👉 Thêm logic When theo yêu cầu của bạn
            when (city) {
                "Hà Nội" -> getDistricts(1, 2, dsQuan)
                "Hồ Chí Minh" -> getDistricts(79, 2, dsQuan)
                else -> getDistricts(48, 2, dsQuan)
            }

            dialog.dismiss()
        }

        bindingTinhThanh.rcTinhThanh.adapter = adapter
        bindingTinhThanh.rcTinhThanh.layoutManager = LinearLayoutManager(this)

        dialog.show()
        dialog.window?.apply {
            val width = (resources.displayMetrics.widthPixels * 0.90).toInt()
            setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.CENTER)
        }
    }

    private fun showDialogQuan() {
        val dialog = Dialog(this)
        val bindingTinhThanh = LayoutSgvStoreChonrapTinhThanhBinding.inflate(layoutInflater)
        dialog.setContentView(bindingTinhThanh.root)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        // Tiêu đề dialog
        bindingTinhThanh.root.findViewById<android.widget.TextView>(vn.edu.tdc.cinemasgv.R.id.tv_tinh_thanh)?.text = "Chọn Quận/Huyện"

        val currentSelected = binding.edtThongtintaikhoanQuan.text.toString()

        // Sử dụng dsQuan đã được load từ API
        val adapter = AdapterThongTinTKQuan(this, dsQuan, currentSelected) { quanDaChon ->
            binding.edtThongtintaikhoanQuan.setText(quanDaChon)
            dialog.dismiss()
        }

        bindingTinhThanh.rcTinhThanh.adapter = adapter
        bindingTinhThanh.rcTinhThanh.layoutManager = LinearLayoutManager(this)

        dialog.show()
        dialog.window?.apply {
            val width = (resources.displayMetrics.widthPixels * 0.90).toInt()
            setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.CENTER)
        }
    }

    private fun getDistricts(code: Int, kv: Int, list: ArrayList<District>) {
        list.clear()

        val retrofit = Retrofit.Builder()
            .baseUrl(DistrictsAPI.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        districtsAPI = retrofit.create(DistrictsAPI::class.java)

        districtsAPI.getDistrictFromWebservice(code, kv).enqueue(object : Callback<DistrictList> {
            override fun onResponse(call: Call<DistrictList>, response: Response<DistrictList>) {
                if (response.isSuccessful) {
                    val districtList = response.body()
                    districtList?.list?.let {
                        list.addAll(it)
                        Toast.makeText(this@ThongTinTaiKhoanActivity, "Đã tải danh sách Quận/Huyện", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<DistrictList>, t: Throwable) {
                Toast.makeText(this@ThongTinTaiKhoanActivity, "Lỗi tải dữ liệu: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}