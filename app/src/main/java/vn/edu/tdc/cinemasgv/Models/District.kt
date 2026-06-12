package vn.edu.tdc.cinemasgv.Models

import com.google.gson.annotations.SerializedName

class District {
    @SerializedName("name")
        var name: String = ""

    constructor(name: String) {
        this.name = name
    }
    override fun toString(): String {
        return name
    }
}