package com.ad.sensordemo.di

import com.ad.sensordemo.data.api.ApiService
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertNotEquals
import org.junit.Test
import kotlin.test.assertNotSame


class DIModuleTest {
    @Test
    fun `should be providing IO Dispatcher so return IO Dispatcher`() {
        val dispatcher: CoroutineDispatcher = DispatcherModule.provideIoDispatcher()
        assertEquals(Dispatchers.IO, dispatcher)
    }

    @Test
    fun `should be providing Default Dispatcher so return Default Dispatcher`() {
        val dispatcher: CoroutineDispatcher = DispatcherModule.provideDefaultDispatcher()
        assertEquals(Dispatchers.Default, dispatcher)
    }

    @Test
    fun `should be providing MAIn Dispatcher so return Main Dispatcher`() {
        val dispatcher: CoroutineDispatcher = DispatcherModule.provideMainDispatcher()
        assertEquals(Dispatchers.Main, dispatcher)
    }

    @Test
    fun `should all dispatcher are different`() {
        val io = DispatcherModule.provideIoDispatcher()
        val main = DispatcherModule.provideMainDispatcher()
        val default = DispatcherModule.provideDefaultDispatcher()

        assertNotEquals(io, default)
        assertNotEquals(io, main)
        assertNotEquals(default, main)
    }

    @Test
    fun `provideOkHTttpCLient return a non-null client`() {
        val basedUrl = ApiClientModule.provideBaseUrl()
        val okhttp = ApiClientModule.provideHttpInterceptor()
        val client = ApiClientModule.provideRetrofit(basedUrl, okhttp)

        assertEquals(basedUrl, client.baseUrl().toString())
    }

    @Test
    fun `provde retroft is not null`() {
        val basedUrl = ApiClientModule.provideBaseUrl()
        val okhttp = ApiClientModule.provideHttpInterceptor()
        val retroft = ApiClientModule.provideRetrofit(basedUrl, okhttp)
        val service = ApiClientModule.provideApiService(retroft)

        assertNotNull(retroft)
        assertTrue(service is ApiService)
    }

    @Test
    fun `two objects OkHttpClient instances are independent`() {
        val client1 = ApiClientModule.provideHttpInterceptor()
        val client2 = ApiClientModule.provideHttpInterceptor()

        assertNotSame(client1, client2)
    }
}