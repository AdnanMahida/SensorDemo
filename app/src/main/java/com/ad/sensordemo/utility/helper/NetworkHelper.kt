package com.ad.sensordemo.utility.helper

import com.ad.sensordemo.utility.AppConstants

object NetworkHelper {

    fun buildStatusMessage(isRunning: Boolean) =
        if (isRunning) AppConstants.SENSOR_RUNNING_MESSAGE else AppConstants.SENSOR_STOPEED_MESSAGE

}