package com.community.helmef.api
import com.community.helmef.model.Boutique

import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Path
import retrofit2.http.Body

interface ApiService {
    @GET("boutique")
    suspend fun getBoutique(): List<Boutique>

    @GET("boutique/{id}")
    suspend fun getBoutique(@Path("id") id: Int): Boutique

    @POST("boutiques")
    suspend fun createBoutique(@Body user: Boutique): Boutique

    @PUT("boutiques/{id}")
    suspend fun updateBoutique(@Path("id") id: Int, @Body user: Boutique): Boutique

    @DELETE("boutiques/{id}")
    suspend fun deleteBoutique(@Path("id") id: Int)
}