package vn.edu.tdc.cinemasgv.Activities

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.signature.ObjectKey
import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.tdc.cinemasgv.Adapters.AdapterDoiUuDaiVoucher
import vn.edu.tdc.cinemasgv.Models.TaiKhoan
import vn.edu.tdc.cinemasgv.Models.Voucher
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ActivityChiTietVoucherBinding

class ChiTIetVoucherActivity : AppCompatActivity() {
    lateinit var binding: ActivityChiTietVoucherBinding
    lateinit var adapterVoucher: AdapterDoiUuDaiVoucher
    lateinit var listVoucher: ArrayList<Voucher>
    lateinit var db: FirebaseFirestore
    var voucher: Voucher? = null
    private lateinit var id: String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityChiTietVoucherBinding.inflate(layoutInflater)
        setContentView(binding.root)
        db = FirebaseFirestore.getInstance()
        id = intent.getStringExtra("id_voucher") ?: ""
        setConTrol()
        setEvent()
    }
    fun setConTrol() {
        listVoucher = ArrayList<Voucher>()
        getDataFromFireBase()
        checkVoucherExist()
    }
    fun setEvent() {

        binding.imgBack.setOnClickListener {
            finish()
        }

        voucher?.let{
            binding.tvVoucherTenvoucher.text = it.tenVoucher
            Glide.with(this)
                .load(it.anhVoucher)
                .placeholder(R.drawable.man)
                .error(R.drawable.man)
                .signature(ObjectKey(System.currentTimeMillis().toString()))
                .into(binding.imgVoucherAnh)
            binding.tvVoucherDiem.text = it.diemChi.toString()
            binding.tvVoucherHandoi.text = getString(R.string.voucher_handoi, it.hanBatDau, it.hanKetThuc)
            binding.tvVoucherMota.text = it.moTa
            binding.tvVoucherGiatri.text = getString(R.string.voucher_gia_tri, it.giaTriThucTe, it.diemChi.toString())
            binding.tvVoucherHuongdan.text = "- " + it.huongDanDoi.joinToString("\n- ")
            binding.tvVoucherDieukhoan.text = "- " + it.dieuKienApDung.joinToString("\n- ")
            binding.tvVoucherCuahang.text = "- " + it.heThongApDung.joinToString("\n- ")
        }
    }
    private fun checkVoucherExist() {
        db.collection("Vouchers")
            .document(id)
            .get()
            .addOnSuccessListener { document ->
                if (!document.exists()) {
                    Toast.makeText(this, "Voucher không tồn tại!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    voucher = document.toObject(Voucher::class.java)
                    setEvent()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi kết nối hệ thống!", Toast.LENGTH_SHORT).show()
                finish()
            }
    }
    fun getDataFromFireBase() { //Lấy dữ liệu từ FireStore
        db.collection("Voucher")
            .get()
            .addOnSuccessListener { result ->
                listVoucher.clear()
                for (doc in result) {
                    val voucher = doc.toObject(Voucher::class.java)
                    listVoucher.add(voucher)
                }
            }
    }
}