package vn.edu.tdc.cinemasgv.Activities

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import vn.edu.tdc.cinemasgv.API.CityAPI
import vn.edu.tdc.cinemasgv.Models.District
import vn.edu.tdc.cinemasgv.API.DistrictList
import vn.edu.tdc.cinemasgv.API.DistrictsAPI
import vn.edu.tdc.cinemasgv.Models.City
import vn.edu.tdc.cinemasgv.Models.TaiKhoan
import vn.edu.tdc.cinemasgv.Models.Voucher
import vn.edu.tdc.cinemasgv.databinding.ActivityDangKyBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DangKyActivity : AppCompatActivity() {
    lateinit var binding: ActivityDangKyBinding
    lateinit var db: FirebaseFirestore
    private var dsQuan = ArrayList<District>()
    private lateinit var districtsAPI: DistrictsAPI
    private lateinit var cityAPI: CityAPI
    lateinit var tk: TaiKhoan
    lateinit var dsTaiKhoan: ArrayList<TaiKhoan>
    override fun onCreate(savedInstanceState: Bundle?) {
        binding = ActivityDangKyBinding.inflate(layoutInflater)
        db = FirebaseFirestore.getInstance()
        dsTaiKhoan = ArrayList<TaiKhoan>()
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setEvent()
    }

    fun setEvent() {
        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        getCities { list ->
            setDataToSpinner(this, binding.spKhuVuc, list)
        }
        var check: Boolean
        binding.btnDangKy.setOnClickListener {
            check = dsTaiKhoan.none { it.sdt == binding.edtSDT.text.toString() }
            if(check
                && binding.edtHoTen.text.isNotEmpty()
                && binding.edtSDT.text.isNotEmpty()
                && binding.edtEmail.text.isNotEmpty()
                && binding.edtMatKhau.text.isNotEmpty()
                && binding.edtXacMinhMatKhau.text.isNotEmpty())
            {
                val hoTen = binding.edtHoTen.text.toString()
                val sdt = binding.edtSDT.text.toString()
                val matKhau = binding.edtMatKhau.text.toString()
                val xacMinhMatKhau = binding.edtXacMinhMatKhau.text.toString()
                val email = binding.edtEmail.text.toString()
                val hinhAnh = "https://firebasestorage.googleapis.com/v0/b/cinemasgv.firebasestorage.app/o/Account%2F0123456789.jpg?alt=media&token=633c1917-474d-480a-b097-84b89d70eb34"
                val ngaySinh = binding.tvNgaySinh.text.toString()
                val gioiTinh = if (binding.rdoNam.isChecked) "Nam" else "Nữ"
                val khuVuc = binding.spKhuVuc.selectedItem.toString()
                val quan = binding.spQuan.selectedItem.toString()
                val quyen = false
                val trangThai = true
                val ngayTao = formatter.format(Date(System.currentTimeMillis()))
                val ngayDangNhap = 0L
                val maThe = "${ngaySinh.split("/").joinToString("")}${sdt}"
                val diem = 0
                val tongChi = 0
                val hangThanhVien = ""
                val tongVe = 0
                val listVoucher = ArrayList<Voucher>()
                if (matKhau == xacMinhMatKhau) {
                    tk = TaiKhoan(
                        hoTen,
                        sdt,
                        matKhau,
                        email,
                        hinhAnh,
                        ngaySinh,
                        gioiTinh,
                        khuVuc,
                        quan,
                        quyen,
                        trangThai,
                        ngayTao,
                        ngayDangNhap,
                        maThe,
                        diem,
                        tongChi,
                        hangThanhVien,
                        tongVe,
                        listVoucher
                    )
                }
                uploadDataOnFireBase(tk)
                lamMoi()
                Toast.makeText(this, "Đăng ký thành công!!!", Toast.LENGTH_LONG).show()
                chuyenTrang(LoginActivity::class.java)
            } else
            {
                Toast.makeText(this, "Đăng ký thất bại!!!", Toast.LENGTH_LONG).show()
            }
        }
        binding.btnBack.setOnClickListener {
            finish()
        }
        binding.tvNgaySinh.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                this, { _, y, m, d ->
                    // %02d nghĩa là: số nguyên, độ dài 2 chữ số, nếu thiếu thì bù số 0 ở trước
                    val formattedDate = String.format("%02d/%02d/%04d", d, m + 1, y)
                    binding.tvNgaySinh.text = formattedDate
                    updateButtonState()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
        binding.spKhuVuc.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                adapterView: AdapterView<*>?,
                view: View?,
                position: Int,
                longPosition: Long
            ) {
                val city = adapterView?.selectedItem as City
                val code = city.province_code.toInt()
                getDistricts(code,2,dsQuan)
            }
            override fun onNothingSelected(p0: android.widget.AdapterView<*>?) {}
        }
    }

    fun setDataToSpinner(context: Context, spinner: Spinner, list: List<*>) {
        val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, list)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    fun uploadDataOnFireBase(tk: TaiKhoan) { //Đưa dữ liệu lên FireStore
        db.collection("Accounts")
            .document(tk.sdt)
            .set(tk)
            .addOnSuccessListener {
                dsTaiKhoan.add(tk)
                Toast.makeText(this, "Đăng ký thành công!!!", Toast.LENGTH_LONG).show()
            }
    }

    fun updateButtonState() {
        val chonNgay = binding.tvNgaySinh.text.toString().trim()
        val isValid = chonNgay.isNotEmpty() && chonNgay != "Chọn ngày"
        binding.btnDangKy.isEnabled = isValid
    }
    fun chuyenTrang(activity: Class<*>){
        val intent = Intent(this, activity)
        startActivity(intent)
    }
    fun lamMoi(){
        binding.edtHoTen.text.clear()
        binding.edtSDT.text.clear()
        binding.edtEmail.text.clear()
        binding.edtMatKhau.text.clear()
        binding.edtXacMinhMatKhau.text.clear()
        binding.rdoNam.isChecked = true
        binding.tvNgaySinh.text = "Chọn ngày"
        binding.spKhuVuc.setSelection(0)
        binding.spQuan.setSelection(0)
    }
    //Định nghĩa phương thức đọc dữ liệu từ Webservice
    private fun getDistricts(code: Int, kv: Int, list: ArrayList<District>){
        //Bước 1: Xóa dữ liệu cũ
        list.clear()
        //Bước 2: Xây dựng đối tượng Retrofit
        val retrofit = Retrofit.Builder()
            .baseUrl(DistrictsAPI.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        //Bước 3: Xây dựng đối tượng WeatherAPI
        districtsAPI = retrofit.create(DistrictsAPI::class.java)
        //Bước 4: Đọc dữ liệu và xử lý kết quả trả về
        var call = districtsAPI.getDistrictFromWebservice(code, kv)
        //Đưa vào hàng đợi
        call.enqueue(object : Callback<DistrictList> {
            override fun onResponse(
                call: Call<DistrictList>,
                result: Response<DistrictList>
            ) {
                //Đọc dữ liệu trả về từ Webservice
                if(result.isSuccessful){
                    //Lấy dữ liệu trả về từ Webservice
                    val districtList = result.body()
                    districtList?.list?.let { list.addAll(it) }
                    setDataToSpinner(this@DangKyActivity, binding.spQuan, list)
                }
            }
            override fun onFailure(
                call: Call<DistrictList?>?,
                result: Throwable?
            ) {
                Toast.makeText(this@DangKyActivity, "Thành công!!!", Toast.LENGTH_LONG).show()
            }
        })
    }

    //lấy danh sách city
    private fun getCities(callback: (ArrayList<City>) -> Unit) {
        val retrofit = Retrofit.Builder()
            .baseUrl(CityAPI.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        cityAPI = retrofit.create(CityAPI::class.java)
        val call = cityAPI.getCitiesFromWebservice()
        call.enqueue(object : Callback<ArrayList<City>> {
            override fun onResponse(
                call: Call<ArrayList<City>>,
                response: Response<ArrayList<City>>
            ) {
                if (response.isSuccessful) {
                    val list = response.body() ?: ArrayList()
                    callback(list)
                }
            }
            override fun onFailure(
                call: Call<ArrayList<City>>,
                t: Throwable
            ) {
                Toast.makeText(
                    this@DangKyActivity,
                    t.message,
                    Toast.LENGTH_LONG
                ).show()

                callback(ArrayList())
            }
        })
    }
}