package vn.edu.tdc.cinemasgv.Models

import com.google.firebase.Timestamp
import vn.edu.tdc.cinemasgv.Models.Seat

data class PhongChieu(
    val id: String = "",

    val maCumRap: String = "",
    val tenCumRap: String = "",

    val maPhong: String = "",
    val tenPhong: String = "",

    val soHang: Int = 0,
    val soCot: Int = 0,
    val soGhe: Int = 0,

    val mapConfig: List<Seat> = emptyList(),

    val trangThai: String = "Đang hoạt động",

    val ngayTao: Timestamp? = null,
    val ngayCapNhat: Timestamp? = null
)