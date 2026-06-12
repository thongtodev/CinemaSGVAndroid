package vn.edu.tdc.cinemasgv.Models

import com.google.gson.annotations.SerializedName

class District2 {

    @SerializedName("name")
    var name: String = ""

    @SerializedName("code")
    var code: Int = -1

    @SerializedName("codename")
    var codename: String = ""

    @SerializedName("province_code")
    var provinceCode: Int = 0

    constructor()

    constructor(name: String) {
        this.name = name
    }

    constructor(name: String, code: Int) {
        this.name = name
        this.code = code
    }

    constructor(name: String, code: Int, provinceCode: Int) {
        this.name = name
        this.code = code
        this.provinceCode = provinceCode
    }

    override fun toString(): String {
        return name
    }
}