package vn.edu.tdc.cinemasgv.Models

data class Rap(
    var idRap: String = "",
    var hinhAnh: String = "",
    var tenRap: String = "",
    var diaChi: String = "",
    var soHotLine: String = "",
    var quan: String = "",
    var listPhong: ArrayList<Phong> = ArrayList(),
)
