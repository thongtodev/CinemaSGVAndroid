package vn.edu.tdc.cinemasgv.Activities

import android.app.AlertDialog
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
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import vn.edu.tdc.cinemasgv.API.CityAPI
import vn.edu.tdc.cinemasgv.Adapters.AdapterAdmin_Accounts
import vn.edu.tdc.cinemasgv.Models.District
import vn.edu.tdc.cinemasgv.API.DistrictList
import vn.edu.tdc.cinemasgv.API.DistrictsAPI
import vn.edu.tdc.cinemasgv.Models.City
import vn.edu.tdc.cinemasgv.Models.TaiKhoan
import vn.edu.tdc.cinemasgv.Models.Voucher
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ActivityAcountsBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AccountsActivity : AppCompatActivity() {
    lateinit var binding: ActivityAcountsBinding
    lateinit var adapter: AdapterAdmin_Accounts
    lateinit var db: FirebaseFirestore
    private var dsQuan = ArrayList<District>()
    private var dsKV = ArrayList<City>()
    private var dsTaiKhoan = ArrayList<TaiKhoan>()
    private lateinit var districtsAPI: DistrictsAPI
    private lateinit var cityAPI: CityAPI
    private var indexAccount = -1
    private var isLoadingForm = false
    private var quyen: Boolean = false
    private var sdt: String = ""
    private var hoTen: String = ""
    private var img: String = ""
    private var tongChi = ""
    private var diem = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        binding = ActivityAcountsBinding.inflate(layoutInflater)
        adapter = AdapterAdmin_Accounts(this, dsTaiKhoan)
        db = FirebaseFirestore.getInstance()
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setEvent()
        getDataFromFireBase()
        binding.edtMatKhau.isEnabled = false
    }

    fun setEvent() {
        getCities { list ->
            dsKV.addAll(list)
            setDataToSpinner(this, binding.spKhuVuc, list)
        }
        loadDataRecycerView(binding.rvDanhSach, adapter)
        binding.btnThem.setOnClickListener {
            themTaiKhoan()
        }
        binding.btnSua.setOnClickListener {
            if (indexAccount == -1) return@setOnClickListener
            val account = dsTaiKhoan[indexAccount]
            suaTaiKhoan(account)
        }
        binding.btnLamMoi.setOnClickListener {
            lamMoi()
        }
        binding.btnBack.setOnClickListener {
            startActivity(Intent(this, AdminActivity::class.java))
        }
        binding.tvNgaySinh.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                this, { _, y, m, d ->
                    binding.tvNgaySinh.text = "$d/${m + 1}/$y"
                    updateButtonState()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
        binding.spKhuVuc.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    adapterView: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    longPosition: Long
                ) {
                    // Nếu đang load form thì bỏ qua
                    if (isLoadingForm) return
                    val city = adapterView?.selectedItem as City
                    val code = city.province_code.toInt()
                    getDistricts(code, 2, dsQuan) {}
                }
                override fun onNothingSelected(p0: AdapterView<*>?) {}
            }
        binding.btnTim.setOnClickListener {
            val noiDungTim = binding.edtTim.text.toString().trim().lowercase()
            if (noiDungTim.isEmpty())  {
                adapter = AdapterAdmin_Accounts(this, dsTaiKhoan)
                loadDataRecycerView(binding.rvDanhSach, adapter)
            } else{
                val newList = dsTaiKhoan.filter {
                    it.sdt.lowercase().contains(noiDungTim) ||
                            it.hoTen.lowercase().contains(noiDungTim)||
                            it.email.lowercase().contains(noiDungTim)}
                adapter = AdapterAdmin_Accounts(this, newList as ArrayList<TaiKhoan>)
                loadDataRecycerView(binding.rvDanhSach, adapter)
            }
        }
        adapter.setOnClickListenerAccount(object : AdapterAdmin_Accounts.onClickListenerAccount {
            override fun onCLickEditAccount(view: View, position: Int) {
                loadDataOnForm(position)
                indexAccount = position
                binding.edtSDT.isEnabled = false
            }

            override fun onCLickDeleteAccount(view: View, position: Int) {
                xoaTaiKhoan(position)
            }
        })
    }
    fun loadDataRecycerView(rv: RecyclerView, adapter: RecyclerView.Adapter<*>) {
        val layout = GridLayoutManager(this, 1)
        layout.orientation = LinearLayoutManager.VERTICAL
        rv.layoutManager = layout
        rv.adapter = adapter
        adapter.notifyDataSetChanged()
    }
    fun setDataToSpinner(context: Context, spinner: Spinner, list: List<*>) {
        val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, list)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    fun updateButtonState() {
        val chonNgay = binding.tvNgaySinh.text.toString().trim()
        val isValid = chonNgay.isNotEmpty() && chonNgay != "Chọn ngày"
        binding.btnThem.isEnabled = isValid
    }

    override fun onResume() {
        super.onResume()
        val pref = getSharedPreferences("USER", MODE_PRIVATE)
        quyen = pref.getBoolean("ROLE", false)
        sdt = pref.getString("PHONE", "") ?: ""
        img = pref.getString("IMG", "") ?: ""
        hoTen = pref.getString("NAME", "UNKNOWN") ?: ""
        tongChi = pref.getInt("TONGCHI", 0).toString()
        diem = pref.getInt("DIEM", 0).toString()
    }

    fun loadDataOnForm(positon: Int) {
        isLoadingForm = true
        val account = dsTaiKhoan[positon]
        binding.edtHoTen.setText(account.hoTen)
        binding.edtSDT.setText(account.sdt)
        binding.edtEmail.setText(account.email)
        binding.edtMatKhau.setText(account.matKhau)
        binding.tvNgaySinh.text = account.ngaySinh
        if (account.quyen) binding.rdoAdmin.isChecked =
            true else binding.rdoUser.isChecked = true
        if (account.trangThai) binding.rdoHoatDong.isChecked =
            true else binding.rdoNgungHoatDong.isChecked = true
        if (account.gioiTinh == "Nam") binding.rdoNam.isChecked =
            true else binding.rdoNu.isChecked = true

        // Tìm khu vực
        val indexKhuVuc = dsKV.indexOfFirst {
            it.name == account.khuVuc
        }

        if (indexKhuVuc >= 0) {

            // Set khu vực
            binding.spKhuVuc.setSelection(indexKhuVuc)

            val city = dsKV[indexKhuVuc]

            // Load quận
            getDistricts(
                city.province_code.toInt(),
                2,
                dsQuan
            ) {

                // Sau khi load quận xong
                val indexQuan = dsQuan.indexOfFirst {
                    it.name == account.quan
                }

                if (indexQuan >= 0) {
                    binding.spQuan.setSelection(indexQuan)
                }

                isLoadingForm = false
            }
        }
        else{
            isLoadingForm = false
        }
    }

    fun xoaTaiKhoan(position: Int) {
        val taiKhoanXoa = dsTaiKhoan[position]
        // Kiểm tra tài khoản chính
        if (sdt == taiKhoanXoa.sdt) {
            Toast.makeText(this,"Không thể xóa tài khoản chính!!!",Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this@AccountsActivity)
            .setTitle("Xác nhận")
            .setMessage("Bạn có muốn xóa tài khoản này không?")
            .setPositiveButton("Có") { dialog, which ->
                db.collection("Accounts")
                    .document(taiKhoanXoa.sdt)
                    .delete()
                    .addOnSuccessListener {
                        dsTaiKhoan.removeAt(position)
                        adapter.notifyItemRemoved(position)
                        adapter.notifyItemRangeChanged(
                            position,
                            dsTaiKhoan.size
                        )
                        Toast.makeText(this,"Xóa thành công!!!",Toast.LENGTH_SHORT ).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Lỗi xóa dữ liệu!!!", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Không", null)
            .show()
    }

    fun themTaiKhoan() {
        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val check = dsTaiKhoan.none { it.sdt == binding.edtSDT.text.toString() }
        if (check
            && binding.edtHoTen.text.isNotEmpty()
            && binding.edtSDT.text.isNotEmpty()
            && binding.edtEmail.text.isNotEmpty()
            && binding.edtMatKhau.text.isNotEmpty()
        ) {
            val hoTen = binding.edtHoTen.text.toString()
            val sdt = binding.edtSDT.text.toString()
            val matKhau = binding.edtMatKhau.text.toString()
            val email = binding.edtEmail.text.toString()
            val hinhAnh = ""
            val ngaySinh = binding.tvNgaySinh.text.toString()
            val gioiTinh = if (binding.rdoNam.isChecked) "Nam" else "Nữ"
            val khuVuc = binding.spKhuVuc.selectedItem.toString()
            val quan = binding.spQuan.selectedItem.toString()
            val quyen = binding.rdoAdmin.isChecked == true
            val trangThai = binding.rdoHoatDong.isChecked == true
            val ngayTao = formatter.format(Date(System.currentTimeMillis()))
            val ngayDangNhap = 0L
            val maThe = "${ngaySinh.split("/").joinToString("")}${sdt}"
            val diem = 0
            val tongChi = 0
            val hangThanhVien = ""
            val tongVe = 0
            val listVoucher = ArrayList<Voucher>()
            val tk = TaiKhoan(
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
            uploadDataOnFireBase(tk)
            lamMoi()
        } else {
            Toast.makeText(this, "Thêm thất bại, Tài khoản đã tồn tại!!!", Toast.LENGTH_LONG).show()
        }
    }

    fun suaTaiKhoan(account: TaiKhoan) {
        val accountNew = TaiKhoan(
            binding.edtHoTen.text.toString().trim(),
            account.sdt,
            binding.edtMatKhau.text.toString().trim(),
            binding.edtEmail.text.toString().trim(),
            "",
            binding.tvNgaySinh.text.toString(),
            if (binding.rdoNam.isChecked) "Nam" else "Nữ",
            binding.spKhuVuc.selectedItem.toString(),
            binding.spQuan.selectedItem.toString(),
            binding.rdoAdmin.isChecked == true,
            binding.rdoHoatDong.isChecked == true,
            account.ngayTao,
            account.ngayDangNhap,
            account.maThe,
            account.diem,
            account.tongChi
        )
        uploadDataOnFireBase(accountNew)
    }

    fun lamMoi() {
        binding.edtHoTen.text.clear()
        binding.edtSDT.text.clear()
        binding.edtEmail.text.clear()
        binding.edtMatKhau.text.clear()
        binding.rdoNam.isChecked
        binding.tvNgaySinh.text = "Chọn ngày"
        binding.spKhuVuc.setSelection(0)
        binding.edtSDT.isEnabled = true
        binding.spQuan.setSelection(0)
    }

    fun uploadDataOnFireBase(tk: TaiKhoan) { //Đưa dữ liệu lên FireStore
        db.collection("Accounts")
            .document(tk.sdt)
            .set(tk)
            .addOnSuccessListener {
                getDataFromFireBase()
                dsTaiKhoan.add(tk)
                Toast.makeText(this, "Thành công!!!", Toast.LENGTH_LONG).show()
            }
    }

    fun getDataFromFireBase() { //Lấy dữ liệu từ FireStore
        db.collection("Accounts")
            .get()
            .addOnSuccessListener { result ->
                dsTaiKhoan.clear()
                for (doc in result) {
                    val taiKhoan = doc.toObject(TaiKhoan::class.java)
                    dsTaiKhoan.add(taiKhoan)
                }
                adapter.notifyDataSetChanged()
            }
    }

    //Định nghĩa phương thức đọc dữ liệu từ Webservice
    private fun getDistricts(
        code: Int,
        kv: Int,
        list: ArrayList<District>,
        callback: () -> Unit
    ) {
        list.clear()
        val retrofit = Retrofit.Builder()
            .baseUrl(DistrictsAPI.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        districtsAPI = retrofit.create(DistrictsAPI::class.java)
        val call = districtsAPI.getDistrictFromWebservice(code, kv)
        call.enqueue(object : Callback<DistrictList> {
            override fun onResponse(
                call: Call<DistrictList>,
                result: Response<DistrictList>
            ) {
                if (result.isSuccessful) {
                    val districtList = result.body()
                    districtList?.list?.let {list.addAll(it)}
                    setDataToSpinner( this@AccountsActivity,binding.spQuan,list)
                    callback()
                }
            }

            override fun onFailure(
                call: Call<DistrictList?>?,
                result: Throwable?
            ) {

                Toast.makeText(
                    this@AccountsActivity,
                    "Không thành công!!!",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }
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
                    this@AccountsActivity,
                    t.message,
                    Toast.LENGTH_LONG
                ).show()

                callback(ArrayList())
            }
        })
    }
}