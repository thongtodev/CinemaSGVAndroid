package vn.edu.tdc.cinemasgv.Models

import com.google.firebase.Timestamp

data class CinemaCluster(
    val id: String = "",

    val tenCumRap: String = "",
    val diaChi: String = "",

    val hinhAnh: String = "",
    val hotline: String = "",

    val maKhuVuc: Int = 0,
    val tenKhuVuc: String = "",

    val maQuan: Int = 0,
    val tenQuan: String = "",
    val soPhong: Int = 0,

    val trangThai: String = "Đang hoạt động",
    val ngayTao: Timestamp? = null,
    val ngayCapNhat: Timestamp? = null
)