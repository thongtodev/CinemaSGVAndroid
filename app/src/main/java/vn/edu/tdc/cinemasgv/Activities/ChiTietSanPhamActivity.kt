package vn.edu.tdc.cinemasgv.Activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.tdc.cinemasgv.Adapters.AdapterChiTietSanPham
import vn.edu.tdc.cinemasgv.Adapters.AdapterChiTietSanPhamImage
import vn.edu.tdc.cinemasgv.Models.ChiTietSanPham
import vn.edu.tdc.cinemasgv.Models.SanPham
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ActivityChiTietSanPhamBinding
class ChiTietSanPhamActivity : AppCompatActivity() {
    private lateinit var binding: ActivityChiTietSanPhamBinding
    private var productID: String = ""
    private lateinit var sp: SanPham
    private var sizeChitiet = 0
    private var countCheck = 0 // Biến đếm số lượng request đã chạy xong
    private var listChiTiet = listOf<ChiTietSanPham>()
    lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChiTietSanPhamBinding.inflate(layoutInflater)
        setContentView(binding.root)
        db = FirebaseFirestore.getInstance()

        binding.rcChitietSanpham.layoutManager = LinearLayoutManager(this)
        binding.rcChitietSanpham.adapter = AdapterChiTietSanPham(this, listChiTiet)

        val listHinhAnh = listOf(R.drawable.img_san_pham, R.drawable.img_san_pham, R.drawable.img_san_pham)
        binding.viewPagerImages.adapter = AdapterChiTietSanPhamImage(this, listHinhAnh)
        TabLayoutMediator(binding.tabIndicator, binding.viewPagerImages) { _, _ -> }.attach()

        val pid = intent.getStringExtra("PRODUCT_ID")
        if (pid != null) productID = pid

        checkProductExist()
    }

    private fun setEvent() {
        binding.imgBack.setOnClickListener {
            finish()
        }

        // Cập nhật dữ liệu text từ sản phẩm chính
        binding.tvChitietSanphamTen.text = sp.tenSP
        binding.tvChitietSanphamMota.text = sp.thanhPhanSP.joinToString(" + ")
        binding.tvChitietSanphamGia.text = String.format("%,d đ", sp.gia)
        binding.tvChitietSanphamThongtinchitiet.text = sp.thanhPhanSP.joinToString("\n")

        // Cập nhật lại dữ liệu mới cho RecyclerView chi tiết sản phẩm
        val adapterChiTiet = AdapterChiTietSanPham(this, listChiTiet)
        binding.rcChitietSanpham.adapter = adapterChiTiet
        binding.rcChitietSanpham.isNestedScrollingEnabled = false

        binding.btnChonMua.setOnClickListener {
            // Xử lý chọn mua
        }
    }

    private fun getChiTiet(maChiTiet: String) {
        db.collection("DetailsProduct")
            .document(maChiTiet)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val chiTietSanPham = document.toObject(ChiTietSanPham::class.java)
                    if (chiTietSanPham != null) {
                        listChiTiet = listChiTiet + chiTietSanPham
                    }
                }

                // Bất kể document có tồn tại hay không, xong việc thì tăng biến đếm
                countCheck++
                if (countCheck == sizeChitiet) {
                    setEvent()
                }
            }
            .addOnFailureListener {
                // Kể cả bị lỗi mạng, vẫn phải tính là xong 1 request để không bị kẹt giao diện
                countCheck++
                if (countCheck == sizeChitiet) {
                    setEvent()
                }
            }
    }

    private fun checkProductExist() {
        db.collection("Products")
            .document(productID)
            .get()
            .addOnSuccessListener { document ->
                if (!document.exists()) {
                    Toast.makeText(this, "Sản phẩm không tồn tại!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    val sanPhamLocal = document.toObject(SanPham::class.java)
                    if (sanPhamLocal != null) {
                        sp = sanPhamLocal

                        if (sp.chiTietSP.isNotEmpty()) {
                            listChiTiet = listOf()
                            sizeChitiet = sp.chiTietSP.size
                            countCheck = 0 // Reset lại biến đếm
                            for (chitietsp in sp.chiTietSP) {
                                getChiTiet(chitietsp)
                            }
                        } else {
                            setEvent()
                        }
                    }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi kết nối hệ thống!", Toast.LENGTH_SHORT).show()
                finish()
            }
    }
}