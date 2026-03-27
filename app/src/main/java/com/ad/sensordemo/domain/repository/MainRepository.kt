package com.ad.sensordemo.domain.repository

import com.ad.sensordemo.data.model.ProcessedReading

interface MainRepository {
    suspend fun sendReading(reading: ProcessedReading): Result<String>
}