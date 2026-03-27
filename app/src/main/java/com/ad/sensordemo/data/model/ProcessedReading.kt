package com.ad.sensordemo.data.model

data class ProcessedReading(
    val timestamp: Long,
    val sensorId: SensorId,
    val rawValue: Int,
    val ceil: Int,
    val floor: Int,
    val score: Double,// storing persentages value
    val level: String     // storing levels values
)