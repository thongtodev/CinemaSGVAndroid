package vn.edu.tdc.cinemasgv.Activities

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.text.HtmlCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ActivityChiTietTinTucBinding

class ChiTietTinTuc : AppCompatActivity() {
    private lateinit var binding: ActivityChiTietTinTucBinding
    private val db = FirebaseFirestore.getInstance() // 1. Khởi tạo Firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityChiTietTinTucBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Sự kiện nút back trên toolbar quay về màn hình trước
        binding.imgBack.setOnClickListener { finish() }

        // 2. Nhận ID tin tức từ Intent (Lưu ý: Key này phải trùng với bên màn hình gửi qua nhé)
        val maTinTuc = intent.getStringExtra("MA_TIN_TUC")

        if (!maTinTuc.isNullOrEmpty()) {
            getChiTietTinTuc(maTinTuc)
        } else {
            Toast.makeText(this, "Không tìm thấy mã tin tức!", Toast.LENGTH_SHORT).show()
        }
    }

    // 3. Hàm truy xuất Firestore theo ID Document
    private fun getChiTietTinTuc(idDoc: String) {
        db.collection("TinTuc").document(idDoc).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    // Lấy các trường dữ liệu từ Firebase ra
                    val tieuDe = document.getString("tieuDe") ?: ""
                    val hinhAnh = document.getString("hinhAnh") ?: ""
                    val thoiGianBatDau = document.getString("thoiGianBatDau") ?: ""
                    val thoiGianKetThuc = document.getString("thoiGianKetThuc") ?: ""
                    val noiDung = document.getString("noiDung") ?: ""

                    // Lấy mảng rạp áp dụng (trong Firestore của bạn đang lưu mảng String)
                    val rapApDungList = document.get("rapApDung") as? ArrayList<String>

                    // Đổ dữ liệu vào các View trên XML
                    binding.tvTieuDe.text = tieuDe
                    binding.tvThoiGian.text = "$thoiGianBatDau - $thoiGianKetThuc"

                    // Render nội dung (Hỗ trợ in đậm nếu chuỗi trên Firebase có chứa thẻ html như <b>)
                    binding.tvNoiDung.text = HtmlCompat.fromHtml(
                        noiDung.replace("\\n", "<br>"), // Đổi các ký tự xuống dòng từ Firebase thành định dạng HTML
                        HtmlCompat.FROM_HTML_MODE_COMPACT
                    )

                    // Hiển thị danh sách rạp áp dụng
                    if (!rapApDungList.isNullOrEmpty()) {
                        binding.tvTitleRapApDung.visibility = View.VISIBLE
                        binding.tvRapApDung.visibility = View.VISIBLE

                        // Ghép các rạp lại thành chuỗi, mỗi rạp xuống 1 dòng kèm dấu gạch đầu dòng
                        val danhSachRapText = rapApDungList.joinToString("\n") { r -> "- $r" }
                        binding.tvRapApDung.text = danhSachRapText
                    } else {
                        // Ẩn đi nếu tin tức này không giới hạn rạp
                        binding.tvTitleRapApDung.visibility = View.GONE
                        binding.tvRapApDung.visibility = View.GONE
                    }

                    // Dùng Glide để load ảnh từ URL Firebase Storage vào ImageView
                    if (hinhAnh.isNotEmpty()) {
                        Glide.with(this@ChiTietTinTuc)
                            .load(hinhAnh)
                            .placeholder(R.drawable.outline_arrow_back_24) // Ảnh hiển thị khi đang chờ load
                            .error(R.drawable.menu_burger) // Ảnh hiển thị nếu link lỗi
                            .into(binding.imgHinhAnh)
                    }
                } else {
                    Toast.makeText(this, "Tin tức không tồn tại!", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Lỗi kết nối dữ liệu: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }
}