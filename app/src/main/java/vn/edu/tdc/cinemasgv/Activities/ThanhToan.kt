package vn.edu.tdc.cinemasgv.Activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Timestamp
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import vn.edu.tdc.cinemasgv.Models.TaiKhoan
import vn.edu.tdc.cinemasgv.Models.TicketStatus
import vn.edu.tdc.cinemasgv.Models.Voucher
import vn.edu.tdc.cinemasgv.databinding.ActivityThanhToanBinding
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

class ThanhToan : AppCompatActivity() {
    private lateinit var binding: ActivityThanhToanBinding
    private val db = Firebase.firestore // Kết nối database Firestore

    // Khai báo các biến lưu trữ thông tin nhận từ màn hình trước (Đặt ghế)
    private var user: TaiKhoan? = null
    private var sdt = ""
    private var hoTen = ""
    private var email = ""
    private var lichChieuId = ""
    private var currentShowtimeId = ""
    private var maPhim = ""
    private var tenPhim = ""
    private var hinhAnhPhim = ""
    private var maCumRap = ""
    private var tenCumRap = ""
    private var diaChiCumRap = ""
    private var maPhong = ""
    private var tenPhong = ""
    private var ngayChieu = ""
    private var gioBatDau = ""
    private var gioKetThuc = ""
    private var sdtUser = ""

    private var tk: TaiKhoan? = TaiKhoan()
    private var dsVouchers = ArrayList<Voucher>() // Danh sách voucher của user
    private var viTriVoucher = -1 // Vị trí voucher đang được chọn trong Spinner (-1 là chưa chọn)
    private var voucher = Voucher() // Đối tượng voucher đang được chọn

    private var tongTien = 0.0 // Tổng tiền gốc của các ghế đã chọn

    private var tienSauKhiGiam = 0.0
    private var danhSachGhe = ArrayList<String>() // Danh sách mã ghế (ví dụ: A1, A2)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityThanhToanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        user = TaiKhoan()

        // BƯỚC 1: Hứng toàn bộ dữ liệu từ Intent do màn hình trước truyền sang
        intent?.let {
            sdt = it.getStringExtra("sdt") ?: ""
            hoTen = it.getStringExtra("hoTen") ?: ""
            email = it.getStringExtra("email") ?: ""
            lichChieuId = it.getStringExtra("lichChieuId") ?: ""
            currentShowtimeId = it.getStringExtra("currentShowtimeId") ?: ""
            maPhim = it.getStringExtra("maPhim") ?: ""
            tenPhim = it.getStringExtra("tenPhim") ?: ""
            hinhAnhPhim = it.getStringExtra("hinhAnhPhim") ?: ""
            maCumRap = it.getStringExtra("maCumRap") ?: ""
            tenCumRap = it.getStringExtra("tenCumRap") ?: ""
            diaChiCumRap = it.getStringExtra("diaChiCumRap") ?: ""
            maPhong = it.getStringExtra("maPhong") ?: ""
            tenPhong = it.getStringExtra("tenPhong") ?: ""
            ngayChieu = it.getStringExtra("ngayChieu") ?: ""
            gioBatDau = it.getStringExtra("gioBatDau") ?: ""
            gioKetThuc = it.getStringExtra("gioKetThuc") ?: ""
            tongTien = it.getDoubleExtra("tongTien", 0.0) // Nhận số tiền kiểu Double
            danhSachGhe = it.getStringArrayListExtra("danhSachGhe") ?: ArrayList()
        }
        tienSauKhiGiam = tongTien
        // BƯỚC 2: Hiển thị thông tin phim, rạp, ghế và load danh sách Voucher lên UI
        fillDataToUI()

        // Nút quay lại màn hình trước
        binding.imgBack.setOnClickListener { finish() }

        // BƯỚC 3: Xử lý sự kiện khi người dùng chọn Voucher từ Spinner
        binding.spVouchers.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                positionLong: Long
            ) {
                val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
                var tienGiamGia = 0.0

                // Nếu position != 0 (Tức là chọn một voucher thực sự, không phải dòng chữ mặc định)
                if (position != 0) {
                    tienGiamGia = dsVouchers[position].giaTriThucTe.toDouble()
                    viTriVoucher = position
                    voucher = dsVouchers[position]

                    Toast.makeText(this@ThanhToan, "${dsVouchers[position].giaTriThucTe}", Toast.LENGTH_SHORT).show()

                    // Cập nhật số tiền giảm giá lên giao diện
                    binding.tvPriceDiscount.text = "${formatter.format(tienGiamGia)} đ"

                    // Tính số tiền còn lại sau khi trừ giảm giá
                    val tienConLai = tongTien - tienGiamGia

                    if (tienConLai < 0) {
                        tienSauKhiGiam = 0.0
                        binding.tvConLai.text = "0 đ"
                        binding.txtTotal.text = "0 đ"
                    } else {
                        binding.tvConLai.text = "${formatter.format(tienConLai)} đ"
                        binding.txtTotal.text = "${formatter.format(tienConLai)} đ"
                        tienSauKhiGiam = tienConLai
                    }
                } else {
                    tienSauKhiGiam = tongTien
                    // Nếu chọn position = 0 (Không dùng voucher hoặc hủy chọn)
                    binding.tvPriceDiscount.text = "${formatter.format(tienGiamGia)} đ"
                    binding.tvConLai.text = "${formatter.format(tongTien)} đ"
                    binding.txtTotal.text = "${formatter.format(tongTien)} đ"
                }
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
                TODO("Not yet implemented")
            }
        }

        // BƯỚC 4: Nhấn nút "Thanh toán" để bắt đầu xử lý mua vé
        binding.btnThanhToan.setOnClickListener { processPayment() }
    }

    /**
     * Hàm hiển thị thông tin lên giao diện & lấy dữ liệu Voucher từ Firestore
     */
    private fun fillDataToUI() {
        // Lắng nghe Realtime tài khoản người dùng để lấy danh sách Voucher đang sở hữu
        db.collection("Accounts")
            .document(sdt)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    println("Lỗi Firestore: ${e.message}")
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    tk = snapshot.toObject(TaiKhoan::class.java)

                    tk?.let {
                        dsVouchers.clear() // Xóa danh sách cũ đi để tránh trùng lặp khi re-load
                        dsVouchers.add(Voucher()) // Thêm item trống ở vị trí 0 (Dòng mặc định)
                        dsVouchers.addAll(it.listVoucher) // Thêm tất cả voucher của user vào

                        // Tạo list tên hiển thị cho Spinner
                        val dsTenVoucher = listOf("Chọn Voucher bạn muốn dùng") +
                                it.listVoucher.map { it.tenVoucher }

                        // Gán dữ liệu vào Spinner thông qua ArrayAdapter
                        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, dsTenVoucher)
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        binding.spVouchers.adapter = adapter
                    }
                } else {
                    println("Không tìm thấy tài khoản!")
                }
            }

        // Định dạng tiền tệ VND (Ví dụ: 100,000 đ)
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        val formatGia = "${formatter.format(tongTien)} đ"

        // Set các thông tin phim lên view công khai
        binding.txtName.text = tenPhim.uppercase(Locale.getDefault())
        binding.txtTime.text = "$gioBatDau ~ $gioKetThuc"

        // Sử dụng thư viện Glide để load ảnh poster phim từ URL
        if (hinhAnhPhim.isNotEmpty()) {
            com.bumptech.glide.Glide.with(this)
                .load(hinhAnhPhim)
                .into(binding.imgPoster)
        }

        // Chuyển mảng ghế [A1, A2] thành chuỗi "A1, A2" để hiển thị
        val chuoiGhe = danhSachGhe.joinToString(", ")
        binding.txtCinema.text = "$tenCumRap - Ghế $chuoiGhe"
        binding.txtPrice.text = formatGia

        // Khối try-catch này dùng để set cứng dữ liệu tiền vào các ô Textview lồng sâu trong LinearLayout/RelativeLayout
        try {
            val layoutContainer = binding.scrollContent.getChildAt(0) as? android.widget.LinearLayout
            val blockTien = layoutContainer?.getChildAt(1) as? android.widget.LinearLayout
            blockTien?.let {
                val rowTong = it.getChildAt(0) as? android.widget.RelativeLayout
                (rowTong?.getChildAt(1) as? TextView)?.text = formatGia

                val rowConLai = it.getChildAt(4) as? android.widget.RelativeLayout
                (rowConLai?.getChildAt(1) as? TextView)?.text = formatGia
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        binding.txtTotal.text = "Tổng: $formatGia"
    }

    /**
     * Hàm xử lý thanh toán: Check trùng ghế bằng Transaction và xóa voucher nếu có dùng
     */
    private fun processPayment() {
        // Vô hiệu hóa nút tránh người dùng bấm liên tục (Spam) tạo nhiều vé trùng
        binding.btnThanhToan.isEnabled = false
        binding.btnThanhToan.text = "ĐANG XỬ LÝ ĐẶT VÉ..."

        val ref = db.collection("Showtimes").document(currentShowtimeId)

        // CHỨC NĂNG QUAN TRỌNG: Dùng Firestore Transaction để đảm bảo tính an toàn đồng thời (Concurrency)
        db.runTransaction { tx ->
            val snap = tx.get(ref)
            // Lấy danh sách các ghế đã được mua thực tế trên server
            val booked = snap.get("bookedSeats") as? List<String> ?: emptyList()
            // Lấy map các ghế đang bị giữ (held seats)
            val held = (snap.get("heldSeats") as? Map<String, Any>)?.toMutableMap() ?: mutableMapOf()

            // Kiểm tra xem có ghế nào user chọn đã bị người khác đặt trước đó (trong vài giây qua) hay chưa
            if (danhSachGhe.any { booked.contains(it) }) {
                throw Exception("Ghế bạn chọn vừa có người khác đặt mua mất rồi!")
            }

            // Nếu chưa bị ai đặt, tiến hành gom ghế cũ và ghế mới lại
            val newBooked = booked.toMutableSet()
            newBooked.addAll(danhSachGhe)

            // Xóa các ghế này khỏi danh sách "Đang giữ hộ" (heldSeats) vì giờ đã mua thật rồi
            danhSachGhe.forEach { seatId -> held.remove(seatId) }

            // Cập nhật lại thông tin Showtimes lên Firestore
            tx.set(ref, mapOf(
                "lichChieuId" to lichChieuId,
                "bookedSeats" to newBooked.toList(),
                "heldSeats" to held
            ),
                SetOptions.merge()
            )
        }.addOnSuccessListener {
            // Bước tiếp theo: Nếu cập nhật lịch chiếu thành công thì đi tạo vé
            createTicketOnFirebase()
        }.addOnFailureListener {
            // Nếu thất bại (trùng ghế hoặc mất mạng...), bật lại nút để user thử lại
            Toast.makeText(this, it.message ?: "Lỗi đặt vé thất bại", Toast.LENGTH_LONG).show()
            binding.btnThanhToan.isEnabled = true
            binding.btnThanhToan.text = "Thanh toán"
        }


    }

    override fun onResume() {
        super.onResume()
        // Lấy số điện thoại của tài khoản đang đăng nhập hiện tại từ SharedPreferences
        val pref = getSharedPreferences("USER", MODE_PRIVATE)
        sdtUser = pref.getString("PHONE", "") ?: ""
    }

    /**
     * Hàm tạo hóa đơn vé mới (Tickets) và cộng điểm tích lũy cho người dùng
     */
    private fun createTicketOnFirebase() {
        // Tạo ngẫu nhiên 1 mã ID duy nhất cho vé mới
        val ticketId = db.collection("Tickets").document().id

        // Tạo mảng lịch sử trạng thái ban đầu của vé
        val initialHistory = arrayListOf(
            mapOf(
                "ghiChu" to "Đặt vé thành công từ ứng dụng",
                "nguoiCapNhat" to "Bởi hệ thống",
                "thoiGian" to Timestamp.now(),
                "trangThai" to TicketStatus.CHUA_SU_DUNG
            )
        )

        // Đóng gói toàn bộ thông tin chi tiết vé thành một Map dữ liệu
        val ticketData = hashMapOf(
            "id" to ticketId,
            "sdt" to sdt,
            "hoTen" to hoTen,
            "email" to email,
            "maLichChieu" to lichChieuId,
            "showtimeId" to currentShowtimeId,
            "maPhim" to maPhim,
            "tenPhim" to tenPhim,
            "hinhAnhPhim" to hinhAnhPhim,
            "maCumRap" to maCumRap,
            "tenCumRap" to tenCumRap,
            "diaChiCumRap" to diaChiCumRap,
            "maPhong" to maPhong,
            "tenPhong" to tenPhong,
            "ngayChieu" to ngayChieu,
            "gioBatDau" to gioBatDau,
            "gioKetThuc" to gioKetThuc,
            "danhSachGhe" to danhSachGhe,
            "tongTien" to tienSauKhiGiam,
            "trangThaiVe" to TicketStatus.CHUA_SU_DUNG,
            "lichSuThayDoi" to initialHistory,
            "ngayDat" to Timestamp.now(),
            "ngayCapNhat" to Timestamp.now()
        )

        // 1. Lưu tài liệu Vé lên collection "Tickets"
        // 1. Lưu tài liệu Vé lên collection "Tickets" trước
        db.collection("Tickets")
            .document(ticketId)
            .set(ticketData)
            .addOnSuccessListener {
                // TỚI ĐÂY: Vé đã được lưu lên Firebase thành công mỹ mãn với giá tiền chuẩn!
                Toast.makeText(this, "Thanh toán thành công!", Toast.LENGTH_LONG).show()

                // ĐOẠN CODE XÓA VOUCHER ĐƯỢC DI CHUYỂN ĐẾN ĐÂY:
                if (viTriVoucher != -1) {
                    // Khách hàng đã mua vé xong xuôi -> Tiến hành xóa Voucher trên Firestore
                    db.collection("Vouchers").document(voucher.idVoucher).delete()

                    // Xóa voucher khỏi danh sách cục bộ của tài khoản
                    val ds = tk?.listVoucher
                    val index = ds!!.indexOfFirst { it.idVoucher == voucher.idVoucher }
                    if (index != -1) {
                        val dsConLai = ds - ds[index]
                        tk!!.listVoucher = dsConLai as ArrayList<Voucher>

                        // Cập nhật lại Accounts (User mất voucher mãi mãi, không dùng lại được nữa)
                        db.collection("Accounts").document(tk!!.sdt).set(tk!!)
                    }
                }
            }

        // 2. Cập nhật chỉ số tích lũy cho người mua (Tổng số vé, tổng tiền chi tiêu, điểm thành viên)
        db.collection("Accounts")
            .document(sdtUser)
            .get()
            .addOnSuccessListener { document ->
                if (!document.exists()) {
                    Toast.makeText(this, "Tài khoản không tồn tại!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    user = document.toObject(TaiKhoan::class.java)
                    user?.let {
                        it.tongVe++ // Tăng tổng số vé đã mua lên 1
                        it.tongChi += tienSauKhiGiam.toInt() // Cộng dồn số tiền thanh toán vào tổng chi tiêu
                        it.diem += (tienSauKhiGiam / 1000).roundToInt() // Quy đổi điểm thưởng (Cứ 1000đ được 1 điểm)

                        // Đẩy dữ liệu tài khoản sau khi đã cộng điểm lên Firestore
                        db.collection("Accounts")
                            .document(it.sdt)
                            .set(it)
                            .addOnSuccessListener {
                                val intent = Intent(this, MyTicketActivity::class.java).apply {
                                    putExtra("tongTien", tongTien)
                                    putExtra("idTicket", ticketId)
                                }
                                // Chuyển hướng người dùng sang màn hình xem vé của tôi (MyTicketActivity)
                                startActivity(intent)
                            }
                    }
                }
            }
    }
}