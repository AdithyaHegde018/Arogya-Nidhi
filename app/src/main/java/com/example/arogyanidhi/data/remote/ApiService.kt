package com.example.arogyanidhi.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: Map<String, String>): LoginResponse

    @GET("hospitals")
    suspend fun getHospitals(): List<Hospital>
}
