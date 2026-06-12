package vn.edu.tdc.cinemasgv.Activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.tdc.cinemasgv.Adapters.AdapterDoiUuDaiVoucher
import vn.edu.tdc.cinemasgv.Models.PhanLoaiVoucher
import vn.edu.tdc.cinemasgv.Models.Voucher
import vn.edu.tdc.cinemasgv.databinding.ActivityChiTietDoiUuDaiBinding

class ChiTietDoiUuDaiActivity : AppCompatActivity() {
    private lateinit var binding: ActivityChiTietDoiUuDaiBinding
    lateinit var adapterVoucher: AdapterDoiUuDaiVoucher
    lateinit var listVoucher: ArrayList<Voucher>
    lateinit var fullListVoucher: ArrayList<Voucher>
    lateinit var db: FirebaseFirestore
    private lateinit var id: String
    private var phanLoaiVoucher: PhanLoaiVoucher? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChiTietDoiUuDaiBinding.inflate(layoutInflater)
        setContentView(binding.root)
        db = FirebaseFirestore.getInstance()
        id = intent.getStringExtra("id_phan_loai") ?: ""
        setConTrol()
    }

    fun setConTrol() {
        layTenPhanLoai()
        fullListVoucher = ArrayList<Voucher>()
        listVoucher = ArrayList<Voucher>()
        getDataFromFireBase()

    }

    fun setEvent() {

        binding.imgBack.setOnClickListener {
            finish()
        }

        adapterVoucher = AdapterDoiUuDaiVoucher(this, listVoucher)
        binding.rcVoucher.adapter = adapterVoucher

        if (id != "") {
            val filteredList = fullListVoucher.filter { it.idphanLoai == id }
            listVoucher = ArrayList(filteredList)
            adapterVoucher.updateData(listVoucher)
        }

        binding.rcVoucher.layoutManager = LinearLayoutManager(this)

        adapterVoucher.setEventClick { voucher ->
            val intent = Intent(this, ChiTietSanPhamActivity::class.java)
            intent.putExtra("id_voucher", voucher.idVoucher)
            startActivity(intent)
        }
        phanLoaiVoucher?.let{
            binding.tvChiTietDoiUuDaiToorbal.text = it.tenPhanLoai
        }
    }
    fun getDataFromFireBase() { //Lấy dữ liệu từ FireStore
        db.collection("Vouchers")
            .get()
            .addOnSuccessListener { result ->
                fullListVoucher.clear()
                for (doc in result) {
                    val voucher = doc.toObject(Voucher::class.java)
                    fullListVoucher.add(voucher)
                }
                setEvent()
            }
    }
    private fun layTenPhanLoai() {
        db.collection("ClassificationVouchers")
            .document(id)
            .get()
            .addOnSuccessListener { document ->
                if (!document.exists()) {
                    Toast.makeText(this, "Voucher không tồn tại!", Toast.LENGTH_SHORT).show()
                } else {
                    phanLoaiVoucher = document.toObject(PhanLoaiVoucher::class.java)
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi kết nối hệ thống!", Toast.LENGTH_SHORT).show()
            }
    }
}