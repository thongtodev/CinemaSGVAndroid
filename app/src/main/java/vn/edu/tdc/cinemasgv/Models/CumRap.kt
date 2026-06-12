package vn.edu.tdc.cinemasgv.Models

data class CumRap(
    var tenCumRap: String = "",
    var diaChi: String = "",
    var dsLichChieu: MutableList<LichChieu> = mutableListOf()
)