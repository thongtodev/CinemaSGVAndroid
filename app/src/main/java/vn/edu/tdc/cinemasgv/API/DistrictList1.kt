package vn.edu.tdc.cinemasgv.API

import com.google.gson.annotations.SerializedName
import vn.edu.tdc.cinemasgv.Models.District
import vn.edu.tdc.cinemasgv.Models.District3

class DistrictList1 {
    @SerializedName("districts")
    var list: ArrayList<District3>
    @SerializedName("name")
    var thanhPho: String
    constructor(list: ArrayList<District3>, thanhPho: String) {
        this.list = list
        this.thanhPho = thanhPho
    }
}
