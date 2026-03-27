package com.ad.sensordemo.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ad.sensordemo.data.model.SensorUiState
import com.ad.sensordemo.domain.usecase.MainMediator
import com.ad.sensordemo.utility.AppConstants
import com.ad.sensordemo.utility.helper.NetworkHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val mediator: MainMediator
) : ViewModel() {

    private val uiStateMutableLiveData = MutableLiveData(SensorUiState())
    val uiStateLiveData: LiveData<SensorUiState> = uiStateMutableLiveData

    private var apiSuccess = 0
    private var apiError = 0


    init {

        Timber.d("MainView Model init block")
        //..cfor collect
        viewModelScope.launch {
            mediator.processedFlow.collect { processedReading ->
                val current = uiStateMutableLiveData.value ?: SensorUiState()
                val reading = listOf(processedReading)
                val updatedVal = (reading + current.readings).take(AppConstants.MAX_READINGS)

                uiStateMutableLiveData.postValue(
                    current.copy(
                        readings = updatedVal,
                        statusMessage = NetworkHelper.buildStatusMessage(current.isRunning)
                    )
                )

            }
        }


        //for tracking calls
        viewModelScope.launch {
            mediator.apiResult.collect { res ->
                if (res.isSuccess) apiSuccess++ else apiError++

                val lastApiMessage = res.getOrDefault("N/A")

                val current = uiStateMutableLiveData.value ?: SensorUiState()

                uiStateMutableLiveData.postValue(
                    current.copy(
                        apiSuccess = apiSuccess,
                        apiError = apiError,
                        apiFailureMsg = lastApiMessage
                    )
                )
            }
        }
    }


    fun startSensorReading() {
        Timber.d("start sensor reading")
        mediator.start()
        uiStateMutableLiveData.value = (uiStateMutableLiveData.value ?: SensorUiState()).copy(
            isRunning = true,
            statusMessage = AppConstants.SENSOR_START_MESSAGE
        )
    }

    fun stopSensorsReading() {
        Timber.d("stop sensor reading")
        mediator.stop()
        uiStateMutableLiveData.value = (uiStateMutableLiveData.value ?: SensorUiState()).copy(
            isRunning = false,
            statusMessage = AppConstants.SENSOR_STOP_MESSAGE
        )
    }

    fun clearReading() {
        Timber.d("clear sensor reading")
        uiStateMutableLiveData.value = (uiStateMutableLiveData.value ?: SensorUiState()).copy(
            readings = emptyList()
        )
    }

    override fun onCleared() {
        super.onCleared()
        mediator.stop()
    }

}