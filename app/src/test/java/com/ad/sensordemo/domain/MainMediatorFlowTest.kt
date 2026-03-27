package com.ad.sensordemo.domain

import app.cash.turbine.test
import com.ad.sensordemo.data.model.ProcessedReading
import com.ad.sensordemo.data.model.SensorId
import com.ad.sensordemo.data.model.SensorReading
import com.ad.sensordemo.domain.dataprocessor.DataProcessor
import com.ad.sensordemo.domain.repository.MainRepository
import com.ad.sensordemo.domain.usecase.MainMediator
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Before
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull


@OptIn(ExperimentalCoroutinesApi::class)
class MainMediatorFlowTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var processor: DataProcessor
    private lateinit var repository: MainRepository
    private lateinit var mediator: MainMediator

    private fun fakeProcessed(id: SensorId, value: Int) = ProcessedReading(
        timestamp = System.currentTimeMillis(),
        sensorId = id,
        rawValue = value,
        ceil = value,
        floor = value,
        score = value.toDouble(),
        level = when {
            value > 75 -> "High"
            value >= 25 -> "Medium"
            else -> "Low"
        }
    )

    @Before
    fun setUpp() {
        processor = mockk {
            every { process(any()) } answers {
                val r = firstArg<SensorReading>()
                fakeProcessed(r.sensorId, r.rawValue)
            }
        }
        repository = mockk {
            coEvery { sendReading(any()) } returns Result.success("Success")
        }
        mediator = MainMediator(
            processor = processor,
            repository = repository,
            ioDispatcher = testDispatcher,
            defaultDispatcher = testDispatcher
        )
    }


    @Test
    fun `processedFlow emits readings after start`() = runTest(testDispatcher) {
        mediator.start()

        mediator.processedFlow.test {
            advanceTimeBy(250)   // one full producer cycle
            val item = awaitItem()
            assertNotNull(item)
            assertTrue(item.sensorId in SensorId.entries)
            cancelAndIgnoreRemainingEvents()
        }

        mediator.stop()
    }

    @Test
    fun `processedFlow emits nothing before start is called`() = runTest(testDispatcher) {
        mediator.processedFlow.test {
            advanceTimeBy(500)
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }


    @Test
    fun `all three sensor IDs appear in emitted readings`() = runTest(testDispatcher) {
        mediator.start()

        val collectedIds = mutableSetOf<SensorId>()

        mediator.processedFlow.test {
            advanceTimeBy(1_100)
            while (true) {
                val events = cancelAndConsumeRemainingEvents()
                events.filterIsInstance<app.cash.turbine.Event.Item<ProcessedReading>>()
                    .forEach { collectedIds.add(it.value.sensorId) }
                break
            }
            cancelAndIgnoreRemainingEvents()
        }

        mediator.stop()

        assertTrue("A1 must have emitted", SensorId.A1 in collectedIds)
        assertTrue("A2 must have emitted", SensorId.A2 in collectedIds)
        assertTrue("A3 must have emitted", SensorId.A3 in collectedIds)
    }


    @Test
    fun `isRunning reflects start and stop state correctly`() = runTest(testDispatcher) {
        assertFalse(mediator.isRunning)
        mediator.start()
        assertTrue(mediator.isRunning)
        mediator.stop()
        assertFalse(mediator.isRunning)
    }

    @Test
    fun `double start is idempotent and does not throw`() = runTest(testDispatcher) {
        mediator.start()
        mediator.start()   // second call must be a no-op
        assertTrue(mediator.isRunning)
        mediator.stop()
    }

    @Test
    fun `stop after stop does not throw`() = runTest(testDispatcher) {
        mediator.start()
        mediator.stop()
        mediator.stop()   // should be safe
        assertFalse(mediator.isRunning)
    }


    @Test
    fun `consumer processes readings from all producers sequentially`() =
        runTest(testDispatcher) {
            mediator.start()

            val received = mutableListOf<ProcessedReading>()

            mediator.processedFlow.test {
                advanceTimeBy(700)
                // Collect everything available
                val events = cancelAndConsumeRemainingEvents()
                events.filterIsInstance<app.cash.turbine.Event.Item<ProcessedReading>>()
                    .forEach { received.add(it.value) }
                cancelAndIgnoreRemainingEvents()
            }

            mediator.stop()

            // At 200 ms per producer, 3 producers, 700 ms → expect at least 6 readings
            assertTrue(
                "Expected at least 6 readings, got ${received.size}",
                received.size >= 6
            )
        }


    @Test
    fun `apiResult emits success when repository succeeds`() = runTest(testDispatcher) {
        mediator.start()

        mediator.apiResult.test {
            advanceTimeBy(300)
            val result = awaitItem()
            assertTrue(result.isSuccess)
            cancelAndIgnoreRemainingEvents()
        }

        mediator.stop()
    }

    @Test
    fun `apiResult emits failure when repository fails`() = runTest(testDispatcher) {
        coEvery { repository.sendReading(any()) } returns
                Result.failure(Exception("Network error"))

        mediator.start()

        mediator.apiResult.test {
            advanceTimeBy(300)
            val result = awaitItem()
            assertTrue(result.isFailure)
            assertEquals("Network error", result.exceptionOrNull()?.message)
            cancelAndIgnoreRemainingEvents()
        }

        mediator.stop()
    }
}
