package com.example.netlib.domain.websocket

import com.example.netlib.domain.models.WSEvent
import kotlinx.coroutines.flow.Flow

interface WSClient {

    val session: Flow<WSEvent>
    val IsConnected: Boolean

    suspend fun connect()

    suspend fun disconnect()

    suspend fun ping()

    suspend fun subscribeSlot()

    suspend fun unsubscribeSlot()

    suspend fun queueDemo()

}