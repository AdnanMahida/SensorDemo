package com.ad.sensordemo.domain.repository

import com.ad.sensordemo.data.api.ApiService
import com.ad.sensordemo.data.mapper.toPayload
import com.ad.sensordemo.data.model.ProcessedReading
import timber.log.Timber
import javax.inject.Inject

class MainRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : MainRepository {

    override suspend fun sendReading(reading: ProcessedReading): Result<String> {
        return try {
            val payload = reading.toPayload()
            val response = apiService.sendPayload(payload)
            if (response.isSuccessful) {
                Timber.e("API::CALL_ Successs ${response.message()}")
                Result.success("Api call Success")
            } else {
                Timber.e("API::CALL_ Failure ${response.message()}")
                Result.failure(
                    Exception("API ${response.code()}: ${response.message()}")
                )
            }
        } catch (e: Exception) {
            Timber.e("API::CALL_ Exception ${e.message}")
            Result.failure(e)
        }
    }
}
