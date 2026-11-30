package com.example.netlib.domain.websocket

import com.example.netlib.domain.models.WSEvent
import kotlinx.coroutines.flow.Flow

interface WSClient {

    val event: Flow<WSEvent>
    val IsConnected: Boolean

    suspend fun connect()

    suspend fun disconnect()

    suspend fun ping()

    suspend fun subscribeSlot(date: String , doctor: String)

    suspend fun unsubscribeSlot(date: String? , doctor: String?)

    suspend fun queueDemo(appointmentId: String)

}