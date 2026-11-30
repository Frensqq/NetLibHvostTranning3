package com.example.netlib.domain.websocket

import com.example.netlib.domain.models.WSEvent
import kotlinx.coroutines.flow.Flow

interface WSConnection {

    suspend fun connection(token: String)

    suspend fun disconnection()

    suspend fun send(message: String)

    suspend fun listen(onMessage: suspend(String) -> Unit): Int?

}