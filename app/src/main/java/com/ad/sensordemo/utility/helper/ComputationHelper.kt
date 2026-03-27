package com.ad.sensordemo.utility.helper

import com.ad.sensordemo.utility.AppConstants
import kotlin.random.Random

fun computeLevel(score: Double): String = when {
    score > 75.0 -> AppConstants.LEVEL_HIGH
    score >= 25.0 -> AppConstants.LEVEL_MEDIUM
    else -> AppConstants.LEVEL_LOW
}

fun nextNonZeroFloat(): Float {
    var f: Float
    do {
        f = Random.nextFloat()
    } while (f < 0.1f)
    return f
}
