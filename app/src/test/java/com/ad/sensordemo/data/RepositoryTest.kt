package com.ad.sensordemo.data

import com.ad.sensordemo.data.api.ApiService
import com.ad.sensordemo.data.model.PayLoadRequest
import com.ad.sensordemo.data.model.ProcessedReading
import com.ad.sensordemo.data.model.SensorId
import com.ad.sensordemo.domain.repository.MainRepositoryImpl
import com.ad.sensordemo.utility.AppConstants
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import kotlin.test.assertEquals
import kotlin.test.assertNotNull


class RepositoryTest {
    private lateinit var apiService: ApiService
    private lateinit var repository: MainRepositoryImpl

    private val testData = ProcessedReading(
        timestamp = 1700000000000L,
        sensorId = SensorId.A1,
        rawValue = 52,
        ceil = 7,
        floor = 6,
        score = 52.0,
        level = AppConstants.LEVEL_MEDIUM
    )

    @Before
    fun setttingUp() {
        apiService = mockk()
        repository = MainRepositoryImpl(apiService)
    }


    @Test
    fun `send payload returns success when API responds with 200`() = runTest {
        coEvery { apiService.sendPayload(any()) } returns Response.success("Success result")

        val result = repository.sendReading(testData)

        assertTrue(result.isSuccess)
        coVerify(exactly = 1) { apiService.sendPayload(any()) }
    }

    @Test
    fun `send payload returns failed when API respods with 500`() = runTest {
        coEvery { apiService.sendPayload(any()) } returns
                Response.error(500, "internal server error ".toResponseBody())

        val res = repository.sendReading(testData)

        assertTrue(res.isFailure)
        assertTrue(res.exceptionOrNull()?.message?.contains("500") == true)
    }

    @Test
    fun `send payload returns failure when API responds with 404`() = runTest {
        coEvery { apiService.sendPayload(any()) } returns
                Response.error(404, "Not Found".toResponseBody())

        val result = repository.sendReading(testData)

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("404") == true)
    }


    @Test
    fun `send payload return failure on netowrk expetion `() = runTest {
        coEvery { apiService.sendPayload(any()) } throws Exception("Connection timeout")

        val res = repository.sendReading(testData)

        assertTrue(res.isFailure)
        assertEquals("Connection timeout", res.exceptionOrNull()?.message)
    }


    @Test
    fun `send payloaf returns failure on socket exception`() = runTest {
        coEvery { apiService.sendPayload(any()) } throws java.net.SocketException("Socket closed")

        val result = repository.sendReading(testData)

        assertTrue(result.isFailure)
    }

    @Test
    fun `payload maps all sensor fields correctly`() = runTest {
        val slot = slot<PayLoadRequest>()
        coEvery { apiService.sendPayload(capture(slot)) } returns Response.success("Success")

        repository.sendReading(testData)

        val payload = slot.captured
        assertEquals("Sensor-A1", payload.sensorId)
        assertEquals(52, payload.value)
        assertEquals(7, payload.ceil)
        assertEquals(6, payload.floor)
        assertEquals(52, payload.score)
        assertEquals("Medium", payload.level)
    }


    @Test
    fun `send payload works correctly with a fake API implementation`() = runTest {
        // A hand-written fake avoids mockk entirely — useful for verifying
        // that the repository contract works with any compliant implementation.
        val fakeService = object : ApiService {
            var lastPayload: PayLoadRequest? = null
            override suspend fun sendPayload(payload: PayLoadRequest): Response<String> {
                lastPayload = payload
                return Response.success("Sucess")
            }
        }
        val fakeRepo = MainRepositoryImpl(fakeService)

        val result = fakeRepo.sendReading(testData)

        assertTrue(result.isSuccess)
        assertNotNull(fakeService.lastPayload)
        assertEquals(52, fakeService.lastPayload!!.value)
    }
}
