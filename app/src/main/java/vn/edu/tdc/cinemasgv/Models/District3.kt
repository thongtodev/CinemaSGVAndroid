package vn.edu.tdc.cinemasgv.Models

import com.google.gson.annotations.SerializedName

class District3 {
    @SerializedName("name")
    var name: String = ""

    // Sửa lại đúng key "code" của API provinces.open-api.vn và đổi sang kiểu Int
    @SerializedName("code")
    var district_code: Int = 0

    // Khởi tạo constructor không tham số cho Gson
    constructor()

    constructor(name: String, district_code: Int) {
        this.name = name
        this.district_code = district_code
    }

    override fun toString(): String {
        return name
    }
}