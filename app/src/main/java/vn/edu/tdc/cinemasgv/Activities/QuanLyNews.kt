package vn.edu.tdc.cinemasgv.Activities

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.tdc.cinemasgv.Models.TinTuc
import vn.edu.tdc.cinemasgv.databinding.ActivityQuanLyNewsBinding
import java.util.Calendar

class QuanLyNews : AppCompatActivity() {

    private lateinit var binding: ActivityQuanLyNewsBinding
    private val db = FirebaseFirestore.getInstance()

    // Danh sách tên rạp để đổ vào Spinner
    private val danhSachTenRap = ArrayList<String>()

    // Biến cờ xác định đang ở chế độ Sửa hay Thêm mới
    private var isEditMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityQuanLyNewsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Tải danh sách cụm rạp từ Firestore lên Spinner
        loadDanhSachRapTuFirestore()

        // 2. Cài đặt các sự kiện cơ bản (Chọn ngày, thêm rạp từ Spinner, Back)
        setupBasicEvents()

        // 3. Kiểm tra xem có nhận được ID từ màn hình trước không
        checkIntentAndSetupMode()

        // 4. Xử lý các nút chức năng (Thêm, Sửa, Xóa, Làm Mới)
        setupActionButtons()
    }

    /**
     * Tải tên cụm rạp từ Firebase Firestore (Collection: CumRap)
     */
    private fun loadDanhSachRapTuFirestore() {
        // Lưu ý: Đổi "CumRap" thành tên collection chứa CinemaCluster thực tế của bạn nếu khác
        db.collection("CinemaClusters").get().addOnSuccessListener { result ->
            danhSachTenRap.clear()
            for (document in result) {
                // Lấy field tenCumRap
                val tenRap = document.getString("tenCumRap")
                if (!tenRap.isNullOrEmpty()) {
                    danhSachTenRap.add(tenRap)
                }
            }
            // Cập nhật Spinner
            val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, danhSachTenRap)
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spRap.adapter = spinnerAdapter
        }.addOnFailureListener {
            Toast.makeText(this, "Lỗi tải danh sách rạp: ${it.message}", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Nhận Intent và quyết định khóa hay mở ô nhập ID
     */
    private fun checkIntentAndSetupMode() {
        val maTinTucNhanDuoc = intent.getStringExtra("MA_TIN_TUC")

        if (maTinTucNhanDuoc != null && maTinTucNhanDuoc.isNotEmpty()) {
            // MODO SỬA/XÓA: Khóa ô ID và tải dữ liệu
            setEditMode(maTinTucNhanDuoc)
        } else {
            // MODO THÊM MỚI: Mở khóa ô ID, reset trắng form
            setAddMode()
        }
    }

    /**
     * Chế độ Thêm: Mở khóa ID, cho phép Thêm, cấm Sửa/Xóa
     */
    private fun setAddMode() {
        isEditMode = false
        binding.edtMaTinTuc.isEnabled = true
        binding.edtMaTinTuc.setText("")
        binding.edtTieuDe.setText("")
        binding.edtNoiDung.setText("")
        binding.edtUrlHinhAnh.setText("")
        binding.edtRapApDung.setText("")
        binding.edtThoiGianBatDau.setText("")
        binding.edtThoiGianKetThuc.setText("")

        // Giao diện nút
        binding.btnThem.isEnabled = true
        binding.btnSua.isEnabled = false
        binding.btnSua.alpha = 0.5f // Làm mờ nút
        binding.btnXoa.isEnabled = false
        binding.btnXoa.alpha = 0.5f
    }

    /**
     * Chế độ Sửa/Xóa: Khóa ID, cho phép Sửa/Xóa, cấm Thêm
     */
    private fun setEditMode(maTinTuc: String) {
        isEditMode = true
        binding.edtMaTinTuc.isEnabled = false // KHÓA MÃ TIN TỨC
        binding.edtMaTinTuc.setText(maTinTuc)

        // Giao diện nút
        binding.btnThem.isEnabled = false
        binding.btnThem.alpha = 0.5f
        binding.btnSua.isEnabled = true
        binding.btnSua.alpha = 1.0f
        binding.btnXoa.isEnabled = true
        binding.btnXoa.alpha = 1.0f

        // Truy xuất dữ liệu trên Firestore để đổ lên UI
        db.collection("TinTuc").document(maTinTuc).get().addOnSuccessListener { doc ->
            if (doc.exists()) {
                val tinTuc = doc.toObject(TinTuc::class.java)
                if (tinTuc != null) {
                    binding.edtTieuDe.setText(tinTuc.tieuDe)
                    binding.edtNoiDung.setText(tinTuc.noiDung)
                    binding.edtUrlHinhAnh.setText(tinTuc.hinhAnh)
                    binding.edtThoiGianBatDau.setText(tinTuc.thoiGianBatDau)
                    binding.edtThoiGianKetThuc.setText(tinTuc.thoiGianKetThuc)

                    // Ghép mảng chuỗi rạp lại thành chuỗi ngăn cách bởi dấu phẩy
                    binding.edtRapApDung.setText(tinTuc.rapApDung.joinToString(", "))
                }
            }
        }.addOnFailureListener {
            Toast.makeText(this, "Lỗi khi lấy dữ liệu tin tức", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Xử lý sự kiện click các nút chức năng dưới cùng
     */
    private fun setupActionButtons() {
        // Nút Mới (Reset)
        binding.btnLamMoi.setOnClickListener {
            setAddMode()
        }

        // Nút Thêm
        binding.btnThem.setOnClickListener {
            if (isEditMode) {
                Toast.makeText(this, "Đang ở chế độ Sửa, hãy nhấn 'Mới' để thêm!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val maTin = binding.edtMaTinTuc.text.toString().trim()
            if (maTin.isEmpty()) {
                binding.edtMaTinTuc.error = "Không được để trống"
                return@setOnClickListener
            }

            // Kiểm tra ID có tồn tại chưa
            db.collection("TinTuc").document(maTin).get().addOnSuccessListener { doc ->
                if (doc.exists()) {
                    Toast.makeText(this, "Mã tin tức này đã tồn tại! Vui lòng nhập mã khác.", Toast.LENGTH_SHORT).show()
                } else {
                    luuDuLieuLenFirestore(maTin, "Thêm mới thành công!")
                }
            }
        }

        // Nút Sửa
        binding.btnSua.setOnClickListener {
            if (!isEditMode || binding.edtMaTinTuc.isEnabled) {
                Toast.makeText(this, "Chỉ được sửa khi chọn từ danh sách!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val maTin = binding.edtMaTinTuc.text.toString()
            luuDuLieuLenFirestore(maTin, "Cập nhật thành công!")
        }

        // Nút Xóa
        binding.btnXoa.setOnClickListener {
            if (!isEditMode || binding.edtMaTinTuc.isEnabled) return@setOnClickListener

            val maTin = binding.edtMaTinTuc.text.toString()

            // Hiện Dialog xác nhận trước khi xóa
            AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa bài viết này không?")
                .setPositiveButton("Xóa") { _, _ ->
                    db.collection("TinTuc").document(maTin).delete()
                        .addOnSuccessListener {
                            Toast.makeText(this, "Đã xóa tin tức!", Toast.LENGTH_SHORT).show()
                            setAddMode() // Xóa xong thì reset form và mở khóa ID
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Lỗi khi xóa", Toast.LENGTH_SHORT).show()
                        }
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }

    /**
     * Hàm dùng chung để gom dữ liệu và lưu (Thêm/Sửa) lên Firestore
     */
    private fun luuDuLieuLenFirestore(maTin: String, messageSuccess: String) {
        // Cắt bỏ dấu phẩy và tạo thành ArrayList<String>
        val chuoiRap = binding.edtRapApDung.text.toString()
        val danhSachRapArr = chuoiRap.split(",")
            .map { it.trim() } // Cắt khoảng trắng 2 đầu mỗi phần tử
            .filter { it.isNotEmpty() } // Loại bỏ các phần tử rỗng

        val rapApDungList = ArrayList(danhSachRapArr)

        val tinTuc = TinTuc(
            maTinTuc = maTin,
            tieuDe = binding.edtTieuDe.text.toString(),
            noiDung = binding.edtNoiDung.text.toString(),
            hinhAnh = binding.edtUrlHinhAnh.text.toString(),
            thoiGianBatDau = binding.edtThoiGianBatDau.text.toString(),
            thoiGianKetThuc = binding.edtThoiGianKetThuc.text.toString(),
            rapApDung = rapApDungList
        )

        db.collection("TinTuc").document(maTin).set(tinTuc)
            .addOnSuccessListener {
                Toast.makeText(this, messageSuccess, Toast.LENGTH_SHORT).show()
                // Nếu thêm mới thành công, chuyển thẳng sang chế độ sửa để tránh ấn đúp
                if (!isEditMode) {
                    setEditMode(maTin)
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi kết nối: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    /**
     * Cài đặt Spinner thêm rạp và DatePicker
     */
    private fun setupBasicEvents() {
        binding.imgBack.setOnClickListener { finish() }

        // Logic thêm rạp từ Spinner vào EditText
        binding.btnThemRap.setOnClickListener {
            val rapDuocChon = binding.spRap.selectedItem?.toString() ?: ""
            val danhSachHienTai = binding.edtRapApDung.text.toString().trim()

            if (rapDuocChon.isNotEmpty()) {
                if (danhSachHienTai.contains(rapDuocChon)) {
                    Toast.makeText(this, "Rạp này đã được thêm!", Toast.LENGTH_SHORT).show()
                } else {
                    if (danhSachHienTai.isEmpty() || danhSachHienTai.endsWith(",")) {
                        binding.edtRapApDung.setText(danhSachHienTai + rapDuocChon)
                    } else {
                        binding.edtRapApDung.setText("$danhSachHienTai, $rapDuocChon")
                    }
                }
            }
        }

        binding.edtThoiGianBatDau.setOnClickListener { showDatePickerDialog(binding.edtThoiGianBatDau) }
        binding.edtThoiGianKetThuc.setOnClickListener { showDatePickerDialog(binding.edtThoiGianKetThuc) }
    }

    private fun showDatePickerDialog(editText: EditText) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        // Định dạng dd/MM/yyyy chuẩn xác
        val datePickerDialog = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            val formattedDate = String.format("%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear)
            editText.setText(formattedDate)
        }, year, month, day)

        datePickerDialog.show()
    }
}