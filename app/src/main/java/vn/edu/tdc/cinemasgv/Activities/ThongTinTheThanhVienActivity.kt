package vn.edu.tdc.cinemasgv.Activities

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.tdc.cinemasgv.Adapters.AdapterCardAccount
import vn.edu.tdc.cinemasgv.Models.TaiKhoan
import vn.edu.tdc.cinemasgv.databinding.ActivityThongTinTheThanhVienBinding

class ThongTinTheThanhVienActivity : AppCompatActivity() {
    private lateinit var binding: ActivityThongTinTheThanhVienBinding
    private lateinit var db: FirebaseFirestore
    private var sdt = ""
    private lateinit var adapterCard: AdapterCardAccount
    private var listCard = ArrayList<String>()
    private var tkUser: TaiKhoan? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityThongTinTheThanhVienBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        db = FirebaseFirestore.getInstance()
        val pref = getSharedPreferences("USER", MODE_PRIVATE)
        sdt = pref.getString("PHONE", "") ?: ""
        setControl()
        setEvent()
        checkUserExist()
    }
    private fun setControl(){
        adapterCard = AdapterCardAccount(this, listCard)
        binding.rcThethanhvienThe.adapter = adapterCard
        binding.rcThethanhvienThe.layoutManager = LinearLayoutManager(this)
    }
    private fun setEvent() {
        binding.btnBack.setOnClickListener {
            finish()
        }
        binding.btnThethanhvienDangky.setOnClickListener {
            if(binding.edtThethanhvienMathe.text.isNullOrEmpty()){
                Toast.makeText(this, "Vui lòng nhập mã thẻ!", Toast.LENGTH_SHORT).show()
            }
            else{
                updateCard(binding.edtThethanhvienMathe.text.toString())
            }
        }
    }
    private fun updateCard(maThe: String) {
        val userRef = db.collection("Accounts").document(sdt)
        var ma = if(tkUser?.maThe.isNullOrEmpty()) maThe else tkUser?.maThe + "," + maThe
        userRef.update("maThe", ma).addOnSuccessListener {
            Toast.makeText(this, "Cập nhật mã thẻ thành công!", Toast.LENGTH_SHORT).show()
            listCard.add(maThe)
            tkUser?.maThe = ma
            binding.edtThethanhvienMathe.text?.clear()
            adapterCard.notifyDataSetChanged()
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
                    var listma = tkUser?.maThe?.split(",")
                    if(!listma.isNullOrEmpty()){
                        listCard.clear()
                        listCard.addAll(listma)
                        adapterCard.notifyDataSetChanged()
                    }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi kết nối hệ thống!", Toast.LENGTH_SHORT).show()
                finish()
            }
    }
}
