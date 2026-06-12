package vn.edu.tdc.cinemasgv.Activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.signature.ObjectKey
import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.tdc.cinemasgv.Activities.ChiTIetVoucherActivity
import vn.edu.tdc.cinemasgv.Activities.ChiTietDoiUuDaiActivity
import vn.edu.tdc.cinemasgv.Adapters.AdapterDoiUuDaiLoaiVoucher
import vn.edu.tdc.cinemasgv.Adapters.AdapterDoiUuDaiVoucher
import vn.edu.tdc.cinemasgv.Models.PhanLoaiVoucher
import vn.edu.tdc.cinemasgv.Models.TaiKhoan
import vn.edu.tdc.cinemasgv.Models.Voucher
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ActivityDoiUuDaiBinding

class DoiUuDaiActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDoiUuDaiBinding
    private lateinit var adapterLoaiVoucher: AdapterDoiUuDaiLoaiVoucher
    private var listLoaiVoucher = ArrayList<PhanLoaiVoucher>()
    private lateinit var adapterVoucher: AdapterDoiUuDaiVoucher
    private lateinit var db: FirebaseFirestore
    private var listVoucher = ArrayList<Voucher>()
    private lateinit var TK: TaiKhoan
    private var sdt = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDoiUuDaiBinding.inflate(layoutInflater)
        setContentView(binding.root)
        db = FirebaseFirestore.getInstance()
        val pref = getSharedPreferences("USER", MODE_PRIVATE)
        sdt = pref.getString("PHONE", "") ?: ""
        setConTrol()
        checkUserExist()
    }

    fun setConTrol() {
        // Setup RecyclerView Lựa chọn
        adapterLoaiVoucher = AdapterDoiUuDaiLoaiVoucher(this, listLoaiVoucher)
        binding.rcLuachon.adapter = adapterLoaiVoucher
        binding.rcLuachon.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        // Setup RecyclerView Voucher
        adapterVoucher = AdapterDoiUuDaiVoucher(this, listVoucher)
        binding.rcVoucher.adapter = adapterVoucher
        binding.rcVoucher.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
    }

    fun setEvent() {
        binding.imgBack.setOnClickListener {
            finish()
        }
        binding.tvDoiUuDaiDiem.text = TK.diem.toString()
        Glide.with(this)
            .load(TK.hinhAnh)
            .placeholder(R.drawable.man)
            .error(R.drawable.man)
            .signature(ObjectKey(System.currentTimeMillis().toString()))
            .into(binding.imgAvatar)
        // Cập nhật background toolbar
        binding.lvToolbar.setBackgroundResource(R.drawable.img_thuong_hieu)
        adapterLoaiVoucher.setEventClick { phanloaivoucher ->
            val intent = Intent(this, ChiTietDoiUuDaiActivity::class.java)
            intent.putExtra("id_phan_loai", phanloaivoucher.idPhanLoai)
            startActivity(intent)
        }
        adapterVoucher.setEventClick { voucher ->
            val intent = Intent(this, ChiTIetVoucherActivity::class.java)
            intent.putExtra("id_voucher", voucher.idVoucher)
            startActivity(intent)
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
                    val taikhoan = document.toObject(TaiKhoan::class.java)
                    if (taikhoan != null) {
                        TK = taikhoan
                    }
                    getDataFromFireBase("Vouchers", listVoucher, Voucher::class.java)
                    getDataFromFireBase(
                        "ClassificationVouchers",
                        listLoaiVoucher,
                        PhanLoaiVoucher::class.java
                    )
                    setEvent()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi kết nối hệ thống!", Toast.LENGTH_SHORT).show()
                finish()
            }

    }

    fun <T> getDataFromFireBase(tenBang: String, list: ArrayList<T>, activity: Class<T>) {
        db.collection(tenBang)
            .get()
            .addOnSuccessListener { result ->
                list.clear()
                for (doc in result) {
                    val item = doc.toObject(activity)
                    list.add(item)
                }
                adapterVoucher.notifyDataSetChanged()
                adapterLoaiVoucher.notifyDataSetChanged()
            }
    }
}
