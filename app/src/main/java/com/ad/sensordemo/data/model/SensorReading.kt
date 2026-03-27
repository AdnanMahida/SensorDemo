package com.ad.sensordemo.data.model

data class SensorReading(
    val sensorId: SensorId,
    val rawValue: Int,
    val timestamp: Long = System.currentTimeMillis()
)
