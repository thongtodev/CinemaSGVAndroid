package vn.edu.tdc.cinemasgv.Activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.cinemasgv.Adapters.AdapterTrangChu_Banner
import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.tdc.cinemasgv.Adapters.AdapterTrangChu_DoiTac
import vn.edu.tdc.cinemasgv.Adapters.AdapterTrangChu_Phim
import vn.edu.tdc.cinemasgv.Adapters.AdapterTrangChu_Rap
import vn.edu.tdc.cinemasgv.Adapters.AdapterTrangChu_UuDai
import vn.edu.tdc.cinemasgv.Models.Banner_DoiTac
import vn.edu.tdc.cinemasgv.Models.CinemaCluster
import vn.edu.tdc.cinemasgv.Models.Phim
import vn.edu.tdc.cinemasgv.Models.TaiKhoan
import vn.edu.tdc.cinemasgv.Models.UuDai
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.Widgets.LichPhim
import vn.edu.tdc.cinemasgv.databinding.ActivityTrangChuBinding
import vn.edu.tdc.cinemasgv.databinding.NavHeaderBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.jvm.java

class TrangChuActivity : AppCompatActivity() {
    lateinit var binding: ActivityTrangChuBinding
    lateinit var dsPhim: ArrayList<Phim>
    lateinit var adapter_phim: AdapterTrangChu_Phim
    lateinit var adapter_banner: AdapterTrangChu_Banner
    lateinit var adapter_uudai: AdapterTrangChu_UuDai
    lateinit var adapter_rap: AdapterTrangChu_Rap
    lateinit var adapter_doitac: AdapterTrangChu_DoiTac
    lateinit var snapHelper: PagerSnapHelper
    lateinit var db: FirebaseFirestore
    lateinit var dsBanner: ArrayList<Banner_DoiTac>
    lateinit var dsDoiTac: ArrayList<Banner_DoiTac>
    lateinit var dsUudai: ArrayList<UuDai>
    lateinit var dsRap: ArrayList<CinemaCluster>
    private var quyen: Boolean = false
    private var sdt: String = ""
    private var img: String = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        binding = ActivityTrangChuBinding.inflate(layoutInflater)
        dsPhim = arrayListOf()
        dsBanner = arrayListOf()
        dsDoiTac = arrayListOf()
        dsUudai = arrayListOf()
        dsRap = arrayListOf()
        snapHelper = PagerSnapHelper()
        db = FirebaseFirestore.getInstance()
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setupAdapters()
        getDataFromFireBase("movies", dsPhim, Phim::class.java)
        getDataFromFireBase("Banners", dsBanner, Banner_DoiTac::class.java)
        getDataFromFireBase("DoiTac", dsDoiTac, Banner_DoiTac::class.java)
        getDataFromFireBase("CinemaClusters", dsRap, CinemaCluster::class.java)
        getDataFromFireBase("UuDai", dsUudai, UuDai::class.java)

    }

    fun setupAdapters() { //Khai báo adapter
        adapter_banner = AdapterTrangChu_Banner(this, dsBanner)
        adapter_rap = AdapterTrangChu_Rap(this, dsRap)
        adapter_uudai = AdapterTrangChu_UuDai(this, dsUudai)
        adapter_doitac = AdapterTrangChu_DoiTac(this, dsDoiTac)
    }

    //Lấy dữ liệu từ FireStore
    fun <T> getDataFromFireBase(tenBang: String, list: ArrayList<T>, activity: Class<T>) {
        db.collection(tenBang)
            .get()
            .addOnSuccessListener { result ->
                list.clear()
                for (doc in result) {
                    val item = doc.toObject(activity)
                    list.add(item)
                }
                adapter_banner.notifyDataSetChanged()
                adapter_uudai.notifyDataSetChanged()
                adapter_rap.notifyDataSetChanged()
                adapter_doitac.notifyDataSetChanged()
                setEvent()
            }
    }

    fun toTimestamp(dateStr: String?): Long { // Chuyển tham số thành String? để nhận được cả null
        // 1. Kiểm tra nếu chuỗi bị null hoặc rỗng thì trả về mốc thời gian 0 (hoặc thời gian hiện tại tùy bạn)
        if (dateStr.isNullOrEmpty()) {
            return 0L
        }
        // 2. Dùng try-catch phòng trường hợp chuỗi nhập sai định dạng (ví dụ: "abc" thay vì "26/05/2026")
        return try {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val date = sdf.parse(dateStr)
            date?.time ?: 0L
        } catch (e: Exception) {
            e.printStackTrace()
            0L // Trả về 0 nếu parse lỗi
        }
    }

    fun isHoliday(timestamp: Long): Boolean { //Kiểm tra ngày lễ
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = cal.get(Calendar.MONTH) + 1
        return (day == 1 && month == 1) ||
                (day == 30 && month == 4) ||
                (day == 1 && month == 5) ||
                (day == 2 && month == 9)
    }

    fun slideShow(rv: RecyclerView, ds: ArrayList<*>) { //Sliding show
        val handler = Handler(Looper.getMainLooper())
        var currentPosition = 0
        var isForward = true // hướng chạy
        val runnable = object : Runnable {
            override fun run() {
                if (ds.isEmpty()) return
                rv.smoothScrollToPosition(currentPosition)
                // xử lý đổi hướng
                if (isForward) {
                    currentPosition++
                    if (currentPosition == ds.size - 1)
                        isForward = false // đổi sang chạy ngược
                } else {
                    currentPosition--
                    if (currentPosition == 0)
                        isForward = true // đổi sang chạy xuôi
                }
                handler.postDelayed(this, 3000)
            }
        }
        handler.post(runnable)
    }

    //Đưa dữ liệu lên RecycerView
    fun loadDataRecycerView(rv: RecyclerView, adapter: RecyclerView.Adapter<*>) {
        val layout = GridLayoutManager(this, 1)
        layout.orientation = LinearLayoutManager.HORIZONTAL
        rv.layoutManager = layout
        rv.adapter = adapter
        adapter.notifyDataSetChanged()
    }

    //Đưa dữ liệu lên RecycerView của Phim
    fun loadData_rvPhim(type: String) {
        val now = System.currentTimeMillis()
        val list = when (type) {
            "Đang chiếu" -> dsPhim.filter { toTimestamp(it.ngayKhoiChieu) <= System.currentTimeMillis() }
            "Sắp chiếu" -> dsPhim.filter { toTimestamp(it.ngayKhoiChieu) > System.currentTimeMillis() }
            "Đặc biệt" -> dsPhim.filter {
                toTimestamp(it.ngayKhoiChieu) >= now && isHoliday(toTimestamp(it.ngayKhoiChieu))
            }

            else -> emptyList()
        }
        adapter_phim = AdapterTrangChu_Phim(this, list as ArrayList<Phim>)
        adapter_phim.setOnClickListenerPhim(object : AdapterTrangChu_Phim.onClickListenerPhim {
            override fun onCLickImage(view: View, position: Int) {
                // Lấy mã phim vừa click
                val phimClick = list[position]
                val intent = Intent(this@TrangChuActivity, ThongTinPhim::class.java)
                // Gửi mã phim đi
                intent.putExtra("MA_PHIM", phimClick.maPhim)
                startActivity(intent)
            }

            override fun onClickDatVe(view: View, position: Int) {
                val intent = Intent(this@TrangChuActivity, SelectClusterActivity::class.java)
                intent.putExtra("maPhim", list[position].maPhim)
                startActivity(intent)
            }

        })
        loadDataRecycerView(binding.rvPhim, adapter_phim)

    }

    override fun onResume() {
        super.onResume()
        val pref = getSharedPreferences("USER", MODE_PRIVATE)
        quyen = pref.getBoolean("ROLE", false)
        sdt = pref.getString("PHONE", "") ?: ""
        img = pref.getString("IMG", "") ?: ""
        if (sdt != "") {
            Glide.with(this)
                .load(img) // đây là URL
                .placeholder(R.drawable.p01) // ảnh tạm (nếu có)
                .error(R.drawable.p01) // ảnh lỗi (nếu có)
                .into(binding.btnUser)
        } else {
            binding.btnUser.setImageResource(R.drawable.account)
        }
    }

    fun setEvent() {
        //Xử lý sự kiện cho 3 button
        binding.lichPhim.setOnClickButtonsLichPhim(object : LichPhim.onClickListenerLichPhim {
            override fun onClickDangChieu(view: View, isPress: Boolean) {
                loadData_rvPhim("Đang chiếu")
            }

            override fun onClickSapChieu(view: View, isPress: Boolean) {
                loadData_rvPhim("Sắp chiếu")
            }

            override fun onClickDacBiet(view: View, isPress: Boolean) {
                loadData_rvPhim("Đặc biệt")
            }
        })
        //RecycerView Banner
        loadDataRecycerView(binding.rvBanner, adapter_banner)
        slideShow(binding.rvBanner, dsBanner)
        //RecycerView Ưu đãi
        loadDataRecycerView(binding.rvUuDai, adapter_uudai)
        //RecycerView Rạp
        loadDataRecycerView(binding.rvRap, adapter_rap)
        //RecycerView Đối tác
        loadDataRecycerView(binding.rvDoiTac, adapter_doitac)
        slideShow(binding.rvDoiTac, dsDoiTac)
        //Tự chỉnh item về giữa và chỉ vuốt được 1 item trong RecycerView
        snapHelper.attachToRecyclerView(binding.rvPhim)
        //Button Đang chiếu tự click khi chạy ứng dụng
        binding.lichPhim.performClickDangChieu()
        //Button đăng nhập
        binding.btnUser.setOnClickListener {
            if (sdt != "" && quyen) {
                startActivity(Intent(this, AdminActivity::class.java))
            } else if (sdt != "" && !quyen) {

            } else {
                startActivity(Intent(this, LoginActivity::class.java))
            }
        }
        //Menu
        binding.btnMenu.setOnClickListener {
            binding.dlMain.openDrawer(GravityCompat.START)
            binding.dlMain
        }
        //Xử lý sự kiện các nút button của NavigationView button menu
        setUpEventNav()
    }

    fun setUpEventNav() {
        val headerView = binding.nvTrangChu.getHeaderView(0)
        val headerBinding = NavHeaderBinding.bind(headerView)
        headerBinding.btnDangXuat.setOnClickListener {
            val pref = getSharedPreferences("USER", MODE_PRIVATE)
            pref.edit().clear().apply()
            Toast.makeText(this, "Đã đăng xuất!!!", Toast.LENGTH_LONG).show()
            startActivity(
                Intent(this, TrangChuActivity::class.java)
            )
            finishAffinity()
        }
        if (!sdt.isEmpty()){
            db.collection("Accounts").document(sdt).addSnapshotListener { snapshot, exception ->
                if (exception != null) {
                    return@addSnapshotListener
                }
                val tk = snapshot?.toObject(TaiKhoan::class.java)
                if (snapshot != null && snapshot.exists()) {
                    headerBinding.tvTenUser.text = tk!!.hoTen
                    headerBinding.tvTongTien.text = tk!!.tongChi.toString()
                    headerBinding.tvDiemThuong.text = tk!!.diem.toString()
                    Glide.with(this)
                        .load(img) // đây là URL
                        .placeholder(R.drawable.p01) // ảnh tạm (nếu có)
                        .error(R.drawable.p01) // ảnh lỗi (nếu có)
                        .into(headerBinding.ivAnhUser)
                }
            }
        }


        if(sdt.isEmpty()){
            headerBinding.llChucNang.visibility = View.GONE
            headerBinding.btnDangXuat.visibility = View.GONE
        } else
        {
            headerBinding.llChucNang.visibility = View.VISIBLE
            headerBinding.btnDangXuat.visibility = View.VISIBLE
        }
        headerBinding.btnThanhVien.setOnClickListener {
            val intent = Intent(this, MemberActivity::class.java)
            startActivity(intent)
        }
        headerBinding.btnStore.setOnClickListener {
            val intent = Intent(this, SGVStoreActivity::class.java)
            startActivity(intent)
        }
        headerBinding.btnUuDai.setOnClickListener {
            val intent = Intent(this, DoiUuDaiActivity::class.java)
            startActivity(intent)
        }
        headerBinding.btnVe.setOnClickListener {
            val intent = Intent(this, MyTicketActivity::class.java)
            startActivity(intent)
        }
        headerBinding.btnSetting.setOnClickListener {
            val intent = Intent(this, ThanhVienSGVActivity::class.java)
            startActivity(intent)
        }
        headerBinding.btnTinTuc.setOnClickListener {
            startActivity(Intent(this, CuaHangLuuNiem::class.java))
        }
        headerBinding.btnLienHe.setOnClickListener {
            val intent = Intent(this, LienHeUserActivity::class.java)
            startActivity(intent)
        }
    }
}