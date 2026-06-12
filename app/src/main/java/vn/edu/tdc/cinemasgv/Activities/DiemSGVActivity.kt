package vn.edu.tdc.cinemasgv.Activities

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.tdc.cinemasgv.Models.TaiKhoan
import vn.edu.tdc.cinemasgv.databinding.ActivityDiemSgvactivityBinding

class DiemSGVActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDiemSgvactivityBinding
    private lateinit var db: FirebaseFirestore
    private var sdt = ""
    private var tkUser: TaiKhoan? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDiemSgvactivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        db = FirebaseFirestore.getInstance()
        val pref = getSharedPreferences("USER", MODE_PRIVATE)
        sdt = pref.getString("PHONE", "") ?: ""
        checkUserExist()
    }

    private fun setEvent() {
        if (tkUser != null) {
            binding.tvDiemsgvDiem.text = tkUser!!.diem.toString()
        }
        binding.btnBack.setOnClickListener {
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
                    tkUser = document.toObject(TaiKhoan::class.java)
                    setEvent()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi kết nối hệ thống!", Toast.LENGTH_SHORT).show()
                finish()
            }
    }
}
