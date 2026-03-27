package com.ad.sensordemo.utility

import java.text.SimpleDateFormat
import java.util.Locale

object AppConstants {


    /**
     * Network constants
     * */
    const val CONNECTION_TIMEOUT: Long = 180
    const val READ_TIMEOUT: Long = 120
    const val WRITE_TIMEOUT: Long = 120

    /**
     * Data Producer Interval in millisecond
     * */
    const val PRODUCER_INTERVAL_MS = 200L

    /**
     * Max readings value in integer
     * */
    const val MAX_READINGS = 50

    const val LEVEL_HIGH = "High"
    const val LEVEL_MEDIUM = "Medium"
    const val LEVEL_LOW = "Low"

    /**
     * display messages
     * */
    const val SENSOR_START_MESSAGE = "Live — 3 Thread running (200 ms each)"
    const val SENSOR_STOP_MESSAGE = "Stopped"
    const val SENSOR_RUNNING_MESSAGE = "Now Collecting via A1, A2, A3"
    const val SENSOR_STOPEED_MESSAGE = "Stopped"
    const val SENSOR_IDEA_MESSAGE = "NotWorking, Tap to Start"


}