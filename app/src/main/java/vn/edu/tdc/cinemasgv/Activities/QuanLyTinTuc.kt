package vn.edu.tdc.cinemasgv.Activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.tdc.cinemasgv.Adapters.AdapterNews
import vn.edu.tdc.cinemasgv.Models.TinTuc
import vn.edu.tdc.cinemasgv.databinding.ActivityQuanLyTinTucBinding

class QuanLyTinTuc : AppCompatActivity() {


    private lateinit var binding: ActivityQuanLyTinTucBinding


    private lateinit var adapterTinTuc: AdapterNews
    private val dsTinTuc = ArrayList<TinTuc>()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Khởi tạo ViewBinding
        binding = ActivityQuanLyTinTucBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        setupRecyclerView()


        docDuLieuTinTucTuFirestore()


        setupClickListeners()
    }


    private fun setupRecyclerView() {
        binding.rvTinTuc.layoutManager = LinearLayoutManager(this)

        // 1. Khởi tạo adapter chuẩn hóa (chỉ truyền context và danh sách)
        adapterTinTuc = AdapterNews(this, dsTinTuc)

        // 2. Gọi hàm lắng nghe sự kiện click item được khai báo trong thân class
        adapterTinTuc.setOnItemClickListener { tinTuc ->
            // Khi ấn vào item, chuyển sang màn hình chi tiết và truyền theo mã tin tức để Sửa/Xóa
            val intent = Intent(this, QuanLyNews::class.java)
            intent.putExtra("MA_TIN_TUC", tinTuc.maTinTuc)
            startActivity(intent)
        }

        binding.rvTinTuc.adapter = adapterTinTuc
    }


    private fun docDuLieuTinTucTuFirestore() {
        // Lắng nghe realtime (addSnapshotListener)
        db.collection("TinTuc")
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Toast.makeText(this, "Lỗi tải dữ liệu: ${error.message}", Toast.LENGTH_SHORT)
                        .show()
                    return@addSnapshotListener
                }

                if (value != null) {
                    dsTinTuc.clear() // Xóa sạch danh sách cũ để tránh nhân bản trùng lặp
                    for (doc in value.documents) {
                        val tinTuc = doc.toObject(TinTuc::class.java)
                        if (tinTuc != null) {
                            dsTinTuc.add(tinTuc)
                        }
                    }

                    adapterTinTuc.notifyDataSetChanged()
                }
            }
    }


    private fun setupClickListeners() {

        binding.btnAddNews.setOnClickListener {
            val intent = Intent(this, QuanLyNews::class.java)

            startActivity(intent)
        }


        binding.imgBack.setOnClickListener {
            finish()
        }
    }
}