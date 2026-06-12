package vn.edu.tdc.cinemasgv.Models

import com.google.firebase.Timestamp

data class LienHe(
    var id:String="",
    var userID:String="",
    var tieuDe:String="",
    var noiDung:String="",
    var adminTraLoi:String="",
    var trangThai: Boolean = false,
    var thoiGian: Timestamp?=null
)