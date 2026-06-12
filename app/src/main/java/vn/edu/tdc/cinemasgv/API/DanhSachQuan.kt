package vn.edu.tdc.cinemasgv.API

import com.google.gson.annotations.SerializedName
import vn.edu.tdc.cinemasgv.Models.District2

class DanhSachQuan {
    @SerializedName("districts")
    var list: ArrayList<District2>
    @SerializedName("name")
    var thanhPho: String
    constructor(list: ArrayList<District2>, thanhPho: String) {
        this.list = list
        this.thanhPho = thanhPho
    }
}