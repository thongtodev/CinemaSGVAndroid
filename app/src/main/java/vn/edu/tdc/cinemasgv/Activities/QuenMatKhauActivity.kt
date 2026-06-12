package vn.edu.tdc.cinemasgv.Activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.tdc.cinemasgv.Models.TaiKhoan
import vn.edu.tdc.cinemasgv.databinding.ActivityQuenMatKhauBinding

class QuenMatKhauActivity : AppCompatActivity() {
    lateinit var binding: ActivityQuenMatKhauBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var dsTaiKhoan : ArrayList<TaiKhoan>
    private var tempSDT: String = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuenMatKhauBinding.inflate(layoutInflater)
        dsTaiKhoan = ArrayList<TaiKhoan>()
        db = FirebaseFirestore.getInstance()
        setContentView(binding.root)
        getDataFromFireBase()
    }
    fun setEvent(){
        binding.btnBack.setOnClickListener {
            finish()
        }
        binding.btnKiemTra.setOnClickListener {
            val sdt = binding.edtTK.text.toString()
            val hoTen = binding.edtHoTen.text.toString()
            val matKhau = binding.edtMK.text.toString()
            val xacNhanMatKhau = binding.edtXNMK.text.toString()

            // BƯỚC 1: Kiểm tra Số điện thoại
            if (binding.edtTK.visibility == View.VISIBLE) {
                if (sdt.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập SDT", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val user = dsTaiKhoan.find { it.sdt == sdt }
                if (user != null) {
                    tempSDT = sdt
                    binding.edtTK.visibility = View.GONE
                    binding.edtHoTen.visibility = View.VISIBLE
                    return@setOnClickListener // Dừng lại để người dùng nhập tên
                } else {
                    Toast.makeText(this, "Tài khoản không tồn tại!!!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            // BƯỚC 2: Kiểm tra Họ tên
            if (binding.edtHoTen.visibility == View.VISIBLE) {
                val user = dsTaiKhoan.find { it.sdt == tempSDT }
                if (hoTen.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập họ tên", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (hoTen.lowercase() == user?.hoTen?.lowercase()) {
                    binding.edtHoTen.visibility = View.GONE
                    binding.edtMK.visibility = View.VISIBLE
                    binding.edtXNMK.visibility = View.VISIBLE
                    binding.btnKiemTra.text = "Thay đổi mật khẩu"
                    return@setOnClickListener // Dừng lại để người dùng nhập mật khẩu mới
                } else {
                    Toast.makeText(this, "Họ và tên không đúng!!!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            // BƯỚC 3: Thực hiện đổi mật khẩu
            if (binding.edtMK.visibility == View.VISIBLE) {
                if (matKhau.isEmpty() || xacNhanMatKhau.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập đầy đủ mật khẩu", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (matKhau == xacNhanMatKhau) {
                    val user = dsTaiKhoan.find { it.sdt == tempSDT }
                    if (user != null) {
                        // Cập nhật lên Firebase
//                        db.collection("Accounts")
//                            .document(user.sdt)
//                            .update("matKhau",matKhau) // Sử dụng object user đã cập nhật pass
//                            .addOnSuccessListener {
//                                Toast.makeText(this, "Đổi mật khẩu thành công!!!", Toast.LENGTH_SHORT).show()
//                                startActivity(Intent(this@QuenMatKhauActivity, LoginActivity::class.java))
//                            }
//                            .addOnFailureListener {
//                                Toast.makeText(this, "Lỗi kết nối Firebase!", Toast.LENGTH_SHORT).show()
//                            }
//                        Toast.makeText(this, "${user.matKhau}", Toast.LENGTH_SHORT).show()
                        val userRef = db.collection("Accounts").document(tempSDT)
                        userRef.update("matKhau", matKhau)
                            .addOnSuccessListener {
                                Toast.makeText(this, "Cập nhật mật khẩu thành công!", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this@QuenMatKhauActivity, LoginActivity::class.java))
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                    }
                } else {
                    Toast.makeText(this, "Mật khẩu không khớp!!!", Toast.LENGTH_SHORT).show()
                }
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
}