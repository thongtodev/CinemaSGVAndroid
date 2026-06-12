package vn.edu.tdc.cinemasgv.Models

data class TinTuc (
    val maTinTuc: String = "",
    val hinhAnh: String = "",
    val noiDung: String = "",
    val thoiGianBatDau: String = "",
    val thoiGianKetThuc: String = "",
    val tieuDe: String = "",
    val rapApDung: ArrayList<String> = ArrayList()
)