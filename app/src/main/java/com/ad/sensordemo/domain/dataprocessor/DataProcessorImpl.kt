package com.ad.sensordemo.domain.dataprocessor

import com.ad.sensordemo.data.model.ProcessedReading
import com.ad.sensordemo.data.model.SensorReading
import com.ad.sensordemo.utility.helper.computeLevel
import com.ad.sensordemo.utility.helper.nextNonZeroFloat
import javax.inject.Inject
import kotlin.math.ceil
import kotlin.math.floor

class DataProcessorImpl @Inject constructor() : DataProcessor {

    override fun process(reading: SensorReading): ProcessedReading {
        val randomFloat = nextNonZeroFloat()
        val divided = reading.rawValue / randomFloat

        val ceilResult = ceil(divided.toDouble()).toInt()
        val floorResult = floor(divided.toDouble()).toInt()
        val score = (reading.rawValue / 100.0) * 100.0

        return ProcessedReading(
            timestamp = reading.timestamp,
            sensorId = reading.sensorId,
            rawValue = reading.rawValue,
            ceil = ceilResult,
            floor = floorResult,
            score = score,
            level = computeLevel(score)
        )
    }
}