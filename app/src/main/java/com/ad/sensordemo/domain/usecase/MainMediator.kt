package com.ad.sensordemo.domain.usecase

import com.ad.sensordemo.data.model.ProcessedReading
import com.ad.sensordemo.data.model.SensorId
import com.ad.sensordemo.data.model.SensorReading
import com.ad.sensordemo.domain.dataprocessor.DataProcessor
import com.ad.sensordemo.domain.repository.MainRepository
import com.ad.sensordemo.utility.AppConstants
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Named
import kotlin.random.Random

class MainMediator @Inject constructor(
    private val processor: DataProcessor,
    private val repository: MainRepository,
    @Named("IO") private val ioDispatcher: CoroutineDispatcher,
    @Named("Default") private val defaultDispatcher: CoroutineDispatcher
) {
    private val channel = Channel<SensorReading>(capacity = Channel.BUFFERED)

    private val processMutableFlow = MutableSharedFlow<ProcessedReading>(
        replay = 20, extraBufferCapacity = 64
    )

    val processedFlow: SharedFlow<ProcessedReading> = processMutableFlow.asSharedFlow()

    private val apiResultMutableFlow = MutableSharedFlow<Result<String>>(extraBufferCapacity = 64)
    val apiResult: SharedFlow<Result<String>> = apiResultMutableFlow.asSharedFlow()

    private var mediatorScope: CoroutineScope? = null

    fun start() {
        Timber.d("Inside main mediator start()")
        if (mediatorScope != null) return

        val scope = CoroutineScope(ioDispatcher + SupervisorJob())
        mediatorScope = scope

        // Produce THREAD:::::A
        scope.launch { runProducer(SensorId.A1) }
        scope.launch { runProducer(SensorId.A2) }
        scope.launch { runProducer(SensorId.A3) }

        // Consumer THREAD::::B
        scope.launch(defaultDispatcher) { runConsumer() }

    }

    fun stop() {
        Timber.d("Inside main mediator stop()")
        mediatorScope?.cancel()
        mediatorScope = null
    }

    val isRunning: Boolean get() = mediatorScope != null


    private suspend fun runProducer(id: SensorId) {
        Timber.d("generating signal via $id sensor id")
        while (true) {
            channel.send(
                SensorReading(
                    sensorId = id,
                    rawValue = Random.nextInt(0, 101),
                    timestamp = System.currentTimeMillis()
                )
            )
            delay(AppConstants.PRODUCER_INTERVAL_MS)
        }
    }

    private suspend fun runConsumer() {
        Timber.d("Consumer")
        for (readingData in channel) {
            val processedData = processor.process(reading = readingData)
            processMutableFlow.emit(processedData)

            mediatorScope?.launch(ioDispatcher) {
                val res = repository.sendReading(processedData)
                apiResultMutableFlow.emit(res)
            }
        }
    }
}