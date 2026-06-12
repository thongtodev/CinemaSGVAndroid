package vn.edu.tdc.cinemasgv.API

import com.google.gson.annotations.SerializedName
import vn.edu.tdc.cinemasgv.Models.District

class DistrictList {
    @SerializedName("districts")
    var list: ArrayList<District>
    @SerializedName("name")
    var thanhPho: String
    constructor(list: ArrayList<District>, thanhPho: String) {
        this.list = list
        this.thanhPho = thanhPho
    }
}
