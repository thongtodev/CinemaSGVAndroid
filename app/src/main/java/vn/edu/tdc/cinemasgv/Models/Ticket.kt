package vn.edu.tdc.cinemasgv.Models

import com.google.firebase.Timestamp

data class Ticket(
    val id: String = "",

    // Người đặt vé
    val sdt: String = "",
    val hoTen: String = "",
    val email: String = "",

    // Lịch chiếu
    val maLichChieu: String = "",
    val showtimeId: String = "",

    // Phim
    val maPhim: String = "",
    val tenPhim: String = "",
    val hinhAnhPhim: String = "",

    // Cụm rạp
    val maCumRap: String = "",
    val tenCumRap: String = "",
    val diaChiCumRap: String = "",

    // Phòng chiếu
    val maPhong: String = "",
    val tenPhong: String = "",

    // Thời gian chiếu
    val ngayChieu: String = "",
    val gioBatDau: String = "",
    val gioKetThuc: String = "",

    // Ghế đã đặt
    val danhSachGhe: List<String> = emptyList(),

    // Tiền vé
    val tongTien: Double = 0.0,

    // Trạng thái vé:
    // Chưa sử dụng, Đã sử dụng, Đã hủy, Hết hạn
    var trangThaiVe: String = "Chưa sử dụng",

    val ngayDat: Timestamp? = null,
    val ngayCapNhat: Timestamp? = null,

    val checkedInAt: Timestamp? = null,
    val canceledAt: Timestamp? = null
)