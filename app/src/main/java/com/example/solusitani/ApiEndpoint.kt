package com.example.solusitani

import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST


interface ApiEndpoint{
    @GET("data.php")
    fun data(): Call<DataModel>

    @FormUrlEncoded
    @POST("get.php")
    fun getData (
        @Field("nama") nama: String?
    ): Call<DataModel>
}
