package com.ad.sensordemo.domain.dataprocessor

import com.ad.sensordemo.data.model.ProcessedReading
import com.ad.sensordemo.data.model.SensorReading

interface DataProcessor {
    fun process(reading: SensorReading): ProcessedReading
}
