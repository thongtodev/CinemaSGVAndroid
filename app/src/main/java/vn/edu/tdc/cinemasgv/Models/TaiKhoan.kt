package vn.edu.tdc.cinemasgv.Models

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class TaiKhoan(
    var hoTen: String = "",
    var sdt: String = "",
    var matKhau: String = "",
    var email: String = "",
    var hinhAnh: String = "",
    var ngaySinh: String = "",
    var gioiTinh: String = "",
    var khuVuc: String = "",
    var quan: String = "",
    var quyen: Boolean = false,
    var trangThai: Boolean = false,
    var ngayTao: String = "",
    var ngayDangNhap: Long = 0,
    var maThe: String = "",
    var diem: Int = 0,
    var tongChi: Int = 0,
    var hangThanhVien: String = "",
    var tongVe: Int = 0,
    var listVoucher: ArrayList<Voucher> = ArrayList()
)

