package vn.edu.tdc.cinemasgv.Activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.tdc.cinemasgv.Activities.ThongTinTheThanhVienActivity
import vn.edu.tdc.cinemasgv.Models.TaiKhoan
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ActivityThanhVienSgvactivityBinding

class ThanhVienSGVActivity : AppCompatActivity() {
    private lateinit var binding: ActivityThanhVienSgvactivityBinding
    private var tkUser: TaiKhoan? = null
    var quyen: Boolean = false
    var sdt: String = ""
    var hoTen: String = ""
    var img: String = ""
    private lateinit var listTK: ArrayList<TaiKhoan>
    lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityThanhVienSgvactivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        listTK = ArrayList<TaiKhoan>()
        db = FirebaseFirestore.getInstance()
        val pref = getSharedPreferences("USER", MODE_PRIVATE)
        sdt = pref.getString("PHONE", "") ?: ""
        img = pref.getString("IMG", "") ?: ""
        hoTen = pref.getString("NAME", "") ?: ""
        checkUserExist()
    }
    fun setEvent() {
        if (!sdt.isEmpty()) {
            Glide.with(this)
                .load(img) // đây là URL
                .placeholder(R.drawable.person) // ảnh tạm (nếu có)
                .error(R.drawable.person) // ảnh lỗi (nếu có)
                .into(binding.imgThanhVien)
            binding.imgBack.setOnClickListener {
                finish()
            }
            binding.thanhvienSgvMathe.text = tkUser!!.maThe
            binding.thanhvienSgvTen.text = tkUser!!.hoTen
            binding.thanhviensgvDiemthuong.text = tkUser!!.diem.toString()
            binding.thanhviensgvTongchitieu.text = String.format("%,dđ", tkUser!!.tongChi)
            binding.lvThanhviensgvDiemSgv.setOnClickListener {
                val intent = Intent(this, DiemSGVActivity::class.java)
                startActivity(intent)
            }

            binding.lvThanhviensgvThongtintk.setOnClickListener {
                val intent = Intent(this, ThongTinTaiKhoanActivity::class.java)
                startActivity(intent)
            }

            binding.lvThanhviencsgvThaydoiMk.setOnClickListener {
                val intent = Intent(this, ThongTinThayDoiMatKhauActivity::class.java)
                startActivity(intent)
            }

            binding.lvThanhviensgvTheTv.setOnClickListener {
                val intent = Intent(this, ThongTinTheThanhVienActivity::class.java)
                startActivity(intent)
            }

            binding.lvThanhviensgvVoucher.setOnClickListener {
                val intent = Intent(this, DoiUuDaiActivity::class.java)
                startActivity(intent)
            }
        }
    }
    private fun checkUserExist() {
        db.collection("Accounts")
            .document(sdt)
            .addSnapshotListener { document, error ->
                if (error != null) {
                    Toast.makeText(this, "Lỗi kết nối hệ thống!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                if(document != null && document.exists()){
                    tkUser = document.toObject(TaiKhoan::class.java)
                    setEvent()
                }

            }
    }
}
