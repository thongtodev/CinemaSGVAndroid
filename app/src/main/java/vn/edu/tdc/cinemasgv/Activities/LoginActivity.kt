package vn.edu.tdc.cinemasgv.Activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import vn.edu.tdc.cinemasgv.Models.TaiKhoan
import vn.edu.tdc.cinemasgv.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {
    lateinit var binding: ActivityLoginBinding
    lateinit var db: FirebaseFirestore
    lateinit var dsTaiKhoan: ArrayList<TaiKhoan>
    override fun onCreate(savedInstanceState: Bundle?) {
        binding = ActivityLoginBinding.inflate(layoutInflater)
        db = FirebaseFirestore.getInstance()
        dsTaiKhoan = ArrayList<TaiKhoan>()
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        getDataFromFireBase()
    }
    fun setEvent(){
        binding.btnBack.setOnClickListener {
            finish()
        }
        binding.btnDangKy.setOnClickListener {
            chuyenTrang(DangKyActivity::class.java)
        }
        binding.btnQuenMatKhau.setOnClickListener {
            chuyenTrang(QuenMatKhauActivity::class.java)
        }
        binding.btnDangNhap.setOnClickListener {
            val sdt = binding.edtTK.text.toString()
            val matKhau = binding.edtMK.text.toString()
            val user = dsTaiKhoan.find { it.sdt == sdt && it.matKhau == matKhau }
            if(user != null)
            {
                val pref = getSharedPreferences("USER", MODE_PRIVATE)
                pref.edit()
                    .putString("PHONE", user.sdt)
                    .putString("NAME", user.hoTen)
                    .putString("EMAIL", user.email)
                    .putBoolean("ROLE", user.quyen)
                    .putString("IMG", user.hinhAnh)
                    .putInt("TONGCHI", user.tongChi)
                    .putInt("DIEM", user.diem)
                    .apply()
                Toast.makeText(this, "Đăng nhập thành công!!!", Toast.LENGTH_LONG).show()
                if(user.quyen)
                {
                    chuyenTrang(AdminActivity::class.java)
                } else{
                    chuyenTrang(TrangChuActivity::class.java)
                }
                finish()
            }
            else
            {
                Toast.makeText(this, "Đăng nhập thất bại!!!", Toast.LENGTH_LONG).show()
            }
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
                setEvent()
            }
    }
    fun chuyenTrang(activity: Class<*>){
        val intent = Intent(this, activity)
        startActivity(intent)
    }
}