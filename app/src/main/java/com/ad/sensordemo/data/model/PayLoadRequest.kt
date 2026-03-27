package com.ad.sensordemo.data.model

import com.google.gson.annotations.SerializedName


data class PayLoadRequest(
    @SerializedName("timestamp")
    var timestamp: String?,

    @SerializedName("sensorId")
    val sensorId: String,

    @SerializedName("value")
    var value: Int?,

    @SerializedName("ceil")
    var ceil: Int?,

    @SerializedName("floor")
    var floor: Int?,

    @SerializedName("score")
    var score: Int?,

    @SerializedName("level")
    var level: String?
)