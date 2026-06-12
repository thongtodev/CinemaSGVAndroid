package vn.edu.tdc.cinemasgv.Models

import com.google.gson.annotations.SerializedName

data class City(

    @SerializedName("name")
    var name: String = "",

    @SerializedName("province_code")
    var province_code: String = ""

) {
    override fun toString(): String {
        return name
    }
}