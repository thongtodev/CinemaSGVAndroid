package vn.edu.tdc.cinemasgv.API

import retrofit2.Call
import retrofit2.http.GET
import vn.edu.tdc.cinemasgv.Models.City

interface CityAPI {

    companion object {
        const val BASE_URL = "https://34tinhthanh.com/"
    }

    @GET("api/provinces")
    fun getCitiesFromWebservice(): Call<ArrayList<City>>
}