package com.example.netlib

import com.example.netlib.domain.websocket.WSConnection

class WSFakeConnection(

): WSConnection{

    val message = """
        {"type":"hello","user":{"id":"user_id","email":"demo@hvost.local","name":"Демо Пользователь"},"serverTime":"2026-11-01T09:00:00.000Z"}
    """.trimIndent()


    val sentMessage = mutableListOf<String>()



    var connectCount = 0

    var listenCount = 0

    var disconnectFirst = true

    var closeCode: Int? = null

    override suspend fun connection(token: String) {
        connectCount ++
    }

    override suspend fun disconnection() {
    }

    override suspend fun send(message: String) {
        sentMessage.add(message)
    }

    override suspend fun listen(onMessage: suspend (String) -> Unit): Int? {

            listenCount++

            onMessage(message)

            if (disconnectFirst && listenCount == 1) {
                return null
            }
            return closeCode

    }


}