package com.example.netlib

import com.example.netlib.data.remote.NextDelayRecoonectTime
import com.example.netlib.data.remote.WSClientImpl
import com.example.netlib.data.remote.parse
import com.example.netlib.domain.models.HelloEvent
import com.example.netlib.domain.models.SlotTakenEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class WSMockTest {


    val json = Json { ignoreUnknownKeys = true }

    @Test
    fun parseSlotTakenEventRequest(){

        val message = """
            { "type": "slot_taken", "doctor": "doctor_test", "date": "2026-11-02", "time": "10:30", "start": "2026-11-02 07:30:00.000Z" }
        """.trimIndent()


        val event = parse(message, json)

        assertIs<SlotTakenEvent>(event)

        assertEquals("doctor_test", event.doctor )
        assertEquals("2026-11-02", event.date )
        assertEquals("10:30", event.time )
        assertEquals("2026-11-02 07:30:00.000Z", event.start )
    }

    @Test
    fun maxReconnectTime30000() {

        var reconnectTime = 1000L

         reconnectTime = NextDelayRecoonectTime(reconnectTime)
            assertEquals(2000L, reconnectTime)

         reconnectTime = NextDelayRecoonectTime(reconnectTime)
            assertEquals(4000L, reconnectTime)

         reconnectTime = NextDelayRecoonectTime(reconnectTime)
            assertEquals(8000L, reconnectTime)

         reconnectTime = NextDelayRecoonectTime(reconnectTime)
            assertEquals(16000L, reconnectTime)

         reconnectTime = NextDelayRecoonectTime(reconnectTime)
            assertEquals(30000L, reconnectTime)

         reconnectTime = NextDelayRecoonectTime(reconnectTime)
            assertEquals(30000L, reconnectTime)

         reconnectTime = NextDelayRecoonectTime(30000L)
            assertEquals(30000L, reconnectTime)

    }


    @Test
    fun subscriptionRestore() = runBlocking {
        val connection = FakeWsConnection()
        connection.closeCode = null

        val helloEvent = parse(connection.message, json)
        assertIs<HelloEvent>(helloEvent)

        val client = WSClientImpl(
            connection = connection,
            json = json,
            getToken = { "test-token" }
        )

        client.subscribeSlot("2026-11-02", "doctor-test")  //вот тут перепутал местами date и doctor
        connection.sentMessages.clear()

        client.connect()

        withTimeout(5000) {
            while (connection.listenCount < 2) {
                delay(10)
            }
        }

        val subscriptions = connection.sentMessages.count {
            it.contains("\"doctor\":\"doctor-test\"")
        }

        assertEquals(2, connection.connectCount)
        assertEquals(2, connection.listenCount)
        assertEquals(2, subscriptions)

        client.disconnect()
    }

    @Test
    fun closeCode4001NotReconnect() = runTest {
        val connection = FakeWsConnection()
        connection.disconnectFirst = false
        connection.closeCode = 4001

        val client = WSClientImpl(
            connection = connection,
            json = json,
            dispatcher = StandardTestDispatcher(testScheduler),
            getToken = { "test-token" }
        )

        try {
            client.connect()

            runCurrent()

            assertEquals(1, connection.connectCount)
            assertEquals(1, connection.listenCount)

            advanceTimeBy(5000)
            runCurrent()

            assertEquals(1, connection.connectCount)
            assertEquals(1, connection.listenCount)
        } finally {
            client.disconnect()
        }
    }



}