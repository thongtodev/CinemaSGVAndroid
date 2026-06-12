package vn.edu.tdc.cinemasgv.API

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface QuanAPI {
    companion object {
        const val BASE_URL = "https://provinces.open-api.vn/"
    }

    @GET("api/v1/p/{code}?")
    fun getDistrictFromWebservice(
        @Path("code") code: Int,
        @Query("depth") kv: Int
    ): Call<DanhSachQuan>
}