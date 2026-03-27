package com.ad.sensordemo.data.mapper

import com.ad.sensordemo.data.model.PayLoadRequest
import com.ad.sensordemo.data.model.ProcessedReading
import com.ad.sensordemo.utility.helper.DateHelper

fun ProcessedReading.toPayload() = PayLoadRequest(
    timestamp = DateHelper.formatTimeStampToFullDate(timestamp),
    sensorId = sensorId.label,
    value = rawValue,
    ceil = ceil,
    floor = floor,
    score = score.toInt(),
    level = level
)