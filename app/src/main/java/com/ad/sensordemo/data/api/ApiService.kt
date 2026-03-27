package com.ad.sensordemo.data.api

import com.ad.sensordemo.data.model.PayLoadRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST("payload")
    suspend fun sendPayload(@Body payload: PayLoadRequest): Response<String>
}