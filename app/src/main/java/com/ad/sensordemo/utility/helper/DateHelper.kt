package com.ad.sensordemo.utility.helper

import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateHelper {

    const val DATE_PATTERN_SIMPLE = "HH:mm:ss.SSS"
    const val DATE_PATTERN_FULL = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"


    fun getFullDateFormat() = SimpleDateFormat(DATE_PATTERN_FULL, Locale.US)

    fun getSimpleDateFormat() = SimpleDateFormat(DATE_PATTERN_SIMPLE, Locale.US)

    fun formatTimeStampToFullDate(timestamp: Long): String? {
        return try {
            getFullDateFormat().format(Date(timestamp))
        } catch (e: Exception) {
            Timber.Forest.e("TimeParse Exception ${e.printStackTrace()}")
            ""
        }
    }
}