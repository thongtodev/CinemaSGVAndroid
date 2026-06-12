package vn.edu.tdc.cinemasgv.Models

data class SanPham(
    var maSP: String = "",
    var idTk: List<String> = listOf(),
    var idRap: String = "",
    var tenSP: String = "",
    var motaSP: String = "",
    var gia: Long = 0,
    var anhSP: String = "",
    var loaiSP: String = "",
    var thanhPhanSP: List<String> = listOf(),
    var chiTietSP: List<String> = listOf(),
    )