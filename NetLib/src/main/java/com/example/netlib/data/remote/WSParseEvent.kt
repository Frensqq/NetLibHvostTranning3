package com.example.netlib.data.remote

import com.example.netlib.data.mapper.toDomain
import com.example.netlib.data.remote.DTO.DelayEventDTO
import com.example.netlib.data.remote.DTO.ErrorEventDTO
import com.example.netlib.data.remote.DTO.HelloEventDTO
import com.example.netlib.data.remote.DTO.QueueDemoEventOut
import com.example.netlib.data.remote.DTO.QueueDemoStartedEventDTO
import com.example.netlib.data.remote.DTO.QueueEventDTO
import com.example.netlib.data.remote.DTO.SlotFreedEventDTO
import com.example.netlib.data.remote.DTO.SlotTakenEventDTO
import com.example.netlib.data.remote.DTO.StatusEventDTO
import com.example.netlib.data.remote.DTO.SubscribedEventDTO
import com.example.netlib.data.remote.DTO.UnsubscribedEventDTO
import com.example.netlib.domain.models.SlotFreedEvent
import com.example.netlib.domain.models.SlotTakenEvent
import com.example.netlib.domain.models.WSEvent
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

internal fun parse(message: String,
                   json: Json): WSEvent? {

    return try {


        val event = json.parseToJsonElement(message)
        val type = (event as? JsonObject)
            ?.get("type")
            ?.jsonPrimitive
            ?.content
            ?: return null

        when(type){
            "hello" -> json.decodeFromString<HelloEventDTO>(message).toDomain()
            "error" -> json.decodeFromString<ErrorEventDTO>(message).toDomain()
            "subscribed" -> json.decodeFromString<SubscribedEventDTO>(message).toDomain()
            "unsubscribed" -> json.decodeFromString<UnsubscribedEventDTO>(message).toDomain()
            "slot_taken" -> json.decodeFromString<SlotTakenEventDTO>(message).toDomain()
            "slot_freed" -> json.decodeFromString<SlotFreedEventDTO>(message).toDomain()
            "status" -> json.decodeFromString<StatusEventDTO>(message).toDomain()
            "delay" -> json.decodeFromString<DelayEventDTO>(message).toDomain()
            "queue" -> json.decodeFromString<QueueEventDTO>(message).toDomain()
            "queue_demo_started" -> json.decodeFromString<QueueDemoStartedEventDTO>(message).toDomain()
            else -> null
        }


    } catch (e: Exception){
        null
    }


}