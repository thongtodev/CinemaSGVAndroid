package vn.edu.tdc.cinemasgv.Models

data class Voucher(
    var idVoucher: String = "",
    var thuonghieu: String = "",
    var tenVoucher: String = "",
    var diemChi: Int = 0,
    var hanBatDau: String = "",
    var hanKetThuc: String = "",
    var anhVoucher: String = "",
    var giaTriThucTe: String = "",
    var moTa: String = "",
    var thongTinBoSung: List<String>? = null,
    var huongDanDoi: List<String> = listOf(),
    var dieuKienApDung: List<String> = listOf(),
    var heThongApDung: List<String> = listOf(),
    var loiKet: String = "",
    var idphanLoai: String = "",
    var idTk: List<String> = listOf(),

)
