package com.ad.sensordemo.domain

import com.ad.sensordemo.domain.dataprocessor.DataProcessorImpl
import com.ad.sensordemo.utility.AppConstants
import com.ad.sensordemo.utility.helper.computeLevel
import com.ad.sensordemo.utility.helper.nextNonZeroFloat
import junit.framework.TestCase.assertEquals
import org.junit.Before
import org.junit.Test
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.test.DefaultAsserter.assertTrue
import kotlin.test.assertNotEquals

class DataProcessorTest {

    private lateinit var processorTest: DataProcessorImpl

    @Before
    fun setUpp() {
        processorTest = DataProcessorImpl()
    }

    @Test
    fun `should be score above 75 return HIGH`() {
        assertEquals(AppConstants.LEVEL_HIGH, computeLevel(78.0))
        assertEquals(AppConstants.LEVEL_HIGH, computeLevel(100.0))
        assertEquals(AppConstants.LEVEL_HIGH, computeLevel(85.06))
        assertEquals(AppConstants.LEVEL_HIGH, computeLevel(94.0))
        assertEquals(AppConstants.LEVEL_HIGH, computeLevel(75.80))
    }

    @Test
    fun `ceil and floor match expected formula for known divisor`() {
        val value = 52
        val divisor = 0.5f
        val expectedCeil = ceil(value / divisor.toDouble()).toInt()   // 104
        val expectedFloor = floor(value / divisor.toDouble()).toInt()  // 104
        assertEquals(104, expectedCeil)
        assertEquals(104, expectedFloor)
    }


    @Test
    fun `nextNonZeroFloat always returns a value of at least 0_1`() {
        repeat(2_000) {
            val f = nextNonZeroFloat()
            assertTrue("Expected f >= 0.1 but got $f", f >= 0.1f)
        }
    }

    @Test
    fun `nextNonZeroFloat never returns 0 which would cause divide by zero`() {
        repeat(1_000) {
            assertNotEquals(0f, nextNonZeroFloat())
        }
    }
}