package com.ad.sensordemo.data.model

import com.ad.sensordemo.utility.AppConstants

data class SensorUiState(
    val readings: List<ProcessedReading> = emptyList(),
    val isRunning: Boolean = false,
    val statusMessage: String = AppConstants.SENSOR_IDEA_MESSAGE,
    val apiSuccess: Int = 0,       // total success APIs calls
    val apiError: Int = 0,          // total failure APIs calls
    val apiFailureMsg: String = "" // failure messages
)