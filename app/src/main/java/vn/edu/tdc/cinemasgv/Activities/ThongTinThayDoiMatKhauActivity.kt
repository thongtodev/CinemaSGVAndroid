package vn.edu.tdc.cinemasgv.Activities

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.tdc.cinemasgv.Models.TaiKhoan
import vn.edu.tdc.cinemasgv.databinding.ActivityThongTinThayDoiMatKhauBinding

class ThongTinThayDoiMatKhauActivity : AppCompatActivity() {
    private lateinit var binding: ActivityThongTinThayDoiMatKhauBinding
    private lateinit var db: FirebaseFirestore
    private var sdt = ""
    private var oldPass = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        db = FirebaseFirestore.getInstance()
        binding = ActivityThongTinThayDoiMatKhauBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val pref = getSharedPreferences("USER", MODE_PRIVATE)
        sdt = pref.getString("PHONE", "") ?: ""
        checkUserExist()
        setEvent()
    }

    private fun setEvent() {
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        binding.btnChangePassword.setOnClickListener {
            val currentPass = binding.edtCurrentPassword.text.toString()
            val newPass = binding.edtNewPassword.text.toString()
            val confirmPass = binding.edtConfirmPassword.text.toString()
            
            if (currentPass != oldPass) {
                Toast.makeText(this, "Mật khẩu cũ không khớp!", Toast.LENGTH_SHORT).show()
                binding.edtCurrentPassword.error = "Mật khẩu cũ không đúng"
                binding.edtCurrentPassword.requestFocus()
            } else if (newPass != confirmPass) {
                Toast.makeText(this, "Mật khẩu xác nhận không khớp!", Toast.LENGTH_SHORT).show()
                binding.edtConfirmPassword.error = "Mật khẩu xác nhận không khớp"
                binding.edtConfirmPassword.requestFocus()
            } else {
                updatePassword(newPass)
            }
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
                    oldPass = document.toObject(TaiKhoan::class.java)?.matKhau ?: ""
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi kết nối hệ thống!", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    private fun updatePassword(newPass: String) {
        val userRef = db.collection("Accounts").document(sdt)
        userRef.update("matKhau", newPass)
            .addOnSuccessListener {
                Toast.makeText(this, "Cập nhật mật khẩu thành công!", Toast.LENGTH_SHORT).show()
                binding.edtNewPassword.text?.clear()
                binding.edtCurrentPassword.text?.clear()
                binding.edtConfirmPassword.text?.clear()
                oldPass = newPass
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
