package vn.edu.tdc.cinemasgv.Models

import com.google.firebase.Timestamp

data class LichChieu(
    var id: String = "",

    val maPhim: String = "",
    val tenPhim: String = "",
    val hinhAnhPhim: String = "",
    val thoiLuong: Int = 0,

    val maCumRap: String = "",
    val tenCumRap: String = "",
    val diaChiCumRap: String = "",

    val maPhong: String = "",
    val tenPhong: String = "",
    val tenKhuVuc: String = "",
    val tenQuan: String = "",
    val ngayChieu: String = "",
    val gioBatDau: String = "",
    val gioKetThuc: String = "",

    val doanhThu: Double = 0.0,

    val trangThai: String = "Đang mở",

    val ngayTao: Timestamp? = null,
    val ngayCapNhat: Timestamp? = null
)