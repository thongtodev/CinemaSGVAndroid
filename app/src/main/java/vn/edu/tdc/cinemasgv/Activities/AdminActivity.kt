package vn.edu.tdc.cinemasgv.Activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.tdc.cinemasgv.Adapters.AdapterAdmin_Phim
import vn.edu.tdc.cinemasgv.Models.Phim
import vn.edu.tdc.cinemasgv.Models.PhongChieu
import vn.edu.tdc.cinemasgv.Models.Seat
import vn.edu.tdc.cinemasgv.Models.TaiKhoan
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ActivityAdminBinding
import vn.edu.tdc.cinemasgv.databinding.NavAdminBinding
import vn.edu.tdc.cinemasgv.databinding.NavHeaderBinding

class AdminActivity : AppCompatActivity() {
    lateinit var binding: ActivityAdminBinding
    lateinit var db: FirebaseFirestore
    var quyen: Boolean = false
    var sdt: String = ""
    var hoTen: String = ""
    var img: String = ""
    lateinit var adapter_phim: AdapterAdmin_Phim
    private val dsPhim = arrayListOf<Phim>()
    private var dsGhe: List<Seat> = listOf()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        db = FirebaseFirestore.getInstance()
        setContentView(binding.root)
        setEvent()
        demGheToanBoRoomsRealtime()
        doanhThuRealtime()
    }

    fun getCount(tenBang: String, callback: (Int) -> Unit) {
        db.collection(tenBang)
            .get()
            .addOnSuccessListener {
                callback(it.size())
            }
    }

    override fun onResume() {
        val pref = getSharedPreferences("USER", MODE_PRIVATE)
        super.onResume()
        quyen = pref.getBoolean("ROLE", false)
        sdt = pref.getString("PHONE", "") ?: ""
        img = pref.getString("IMG", "") ?: ""
        hoTen = pref.getString("NAME", "") ?: ""
        binding.ivUser.setImageResource(R.drawable.user_1)
        val us = hoTen.split(" ")
        binding.tvUser.text = "Xin chào Admin [${us[us.size - 1]}]"
        if (!sdt.isEmpty()) {
            Glide.with(this)
                .load(img) // đây là URL
                .placeholder(R.drawable.p01) // ảnh tạm (nếu có)
                .error(R.drawable.p01) // ảnh lỗi (nếu có)
                .into(binding.ivUser)
        }
        val headerView = binding.nvTrangChuAdmin.getHeaderView(0)
        val headerBinding = NavAdminBinding.bind(headerView)
        headerBinding.tvTenUser.text = hoTen
        Glide.with(this)
            .load(img) // đây là URL
            .placeholder(R.drawable.p01) // ảnh tạm (nếu có)
            .error(R.drawable.p01) // ảnh lỗi (nếu có)
            .into(headerBinding.ivAnhUser)
    }

    fun demGheToanBoRoomsRealtime() {
        db.collection("Rooms").addSnapshotListener { snapshot, exception ->
            if (exception != null) {
                return@addSnapshotListener
            }

            if (snapshot != null) {
                var tongTatCaGhe = 0
                var tongGheDaDat = 0

                // Duyệt qua từng Document (từng phòng) trong Collection Rooms
                for (document in snapshot.documents) {
                    val room = document.toObject(PhongChieu::class.java)
                    if (room != null && room.mapConfig != null) {
                        val dsGheCuaPhong = room.mapConfig // Giả sử đây là List<Ghe>

                        // Cộng dồn số lượng của phòng này vào tổng hệ thống
                        tongTatCaGhe += dsGheCuaPhong.size
                        tongGheDaDat += dsGheCuaPhong.count { it.type == 0 }
                    }
                }

                // Hiển thị kết quả lên UI sau khi đã duyệt qua tất cả các phòng
                binding.pgTiLe.progress = (tongGheDaDat * 100) / tongTatCaGhe
                binding.tvTiLe.text = "${(tongGheDaDat * 100) / tongTatCaGhe}% ghế được đặt"
            }
        }
    }

    fun doanhThuRealtime() {
        db.collection("Accounts").addSnapshotListener { snapshot, exception ->
            if (exception != null) {
                return@addSnapshotListener
            }

            if (snapshot != null) {
                var tongDoanhThu = 0
                var tongVe = 0

                // Duyệt qua từng Document (từng phòng) trong Collection Rooms
                for (document in snapshot.documents) {
                    val tk = document.toObject(TaiKhoan::class.java)
                    if (tk != null) {
                       tongDoanhThu += tk.tongChi
                        tongVe += tk.tongVe
                    }
                }
                binding.tvTongDanhThu.text = tongDoanhThu.toString()
                binding.tvVeBan.text = tongVe.toString()
            }
        }
    }

    fun getDataFromFireBase(tenBang: String, list: ArrayList<Phim>) {
        db.collection(tenBang)
            .limit(3)
            .get()
            .addOnSuccessListener { result ->
                list.clear()
                for (doc in result) {
                    val item = doc.toObject(Phim::class.java)
                    list.add(item)
                }
                adapter_phim.notifyDataSetChanged()
            }
    }

    fun loadDataRecycerView(rv: RecyclerView, adapter: RecyclerView.Adapter<*>) {
        val layout = GridLayoutManager(this, 1)
        layout.orientation = LinearLayoutManager.VERTICAL
        rv.layoutManager = layout
        rv.adapter = adapter
        adapter.notifyDataSetChanged()
    }

    fun setEvent() {
        //Menu
        binding.btnMenu.setOnClickListener {
            binding.dlMainAdmin.openDrawer(GravityCompat.END)
            binding.dlMainAdmin
        }
        val headerView = binding.nvTrangChuAdmin.getHeaderView(0)
        val headerBinding = NavAdminBinding.bind(headerView)

        binding.ivUser.setOnClickListener {
            startActivity(Intent(this, TrangChuActivity::class.java))
        }
        headerBinding.btnTaiKhoan.setOnClickListener {
            startActivity(Intent(this, AccountsActivity::class.java))
        }
        headerBinding.btnTrangChu.setOnClickListener {
            startActivity(Intent(this, AdminActivity::class.java))
        }
        headerBinding.btnVe.setOnClickListener {
            startActivity(Intent(this, TicketManagementActivity::class.java))
        }
        headerBinding.btnNews.setOnClickListener {
            startActivity(Intent(this, QuanLyTinTuc::class.java))
        }
        headerBinding.btnVoucher.setOnClickListener {
            startActivity(Intent(this, QuanLyVoucherActivity::class.java))
        }
        headerBinding.btnSanPham.setOnClickListener {
            startActivity(Intent(this, QuanLySanPhamActivity::class.java))
        }
        headerBinding.btnPhim.setOnClickListener {
            startActivity(Intent(this, QuanLyPhimActivity::class.java))
        }
        headerBinding.btnDangXuat.setOnClickListener {
            val pref = getSharedPreferences("USER", MODE_PRIVATE)
            pref.edit().clear().apply()
            startActivity(Intent(this, TrangChuActivity::class.java))
            finishAffinity()
        }
        headerBinding.btnHoTro.setOnClickListener {
            startActivity(Intent(this, QuanLyLienHeActivity::class.java))
        }
        headerBinding.btnCumRap.setOnClickListener {
            startActivity(Intent(this, AdminCinemaClusterActivity::class.java))
        }
        headerBinding.btnLichChieu.setOnClickListener {
            startActivity(Intent(this, AdminLichChieuActivity::class.java))
        }
        getCount("movies", callback = {
            binding.tvTongPhim.text = it.toString()
        })
        getCount("CinemaClusters", callback = {
            binding.tvTongRap.text = it.toString()
        })
        getDataFromFireBase("movies", dsPhim)
        adapter_phim = AdapterAdmin_Phim(this, dsPhim)
        loadDataRecycerView(binding.rvMovie, adapter_phim)

    }
}