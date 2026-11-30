package com.example.netlib.data.remote.DTO

import android.os.Message
import kotlinx.serialization.Serializable

@kotlinx.serialization.Serializable
 internal data class WSUserDTO(
    val id: String,
    val email: String,
    val name: String,
)
@kotlinx.serialization.Serializable
 internal data class HelloEventDTO(
    val user: WSUserDTO,
    val serverTime: String,
)
@kotlinx.serialization.Serializable
internal data class ErrorEventDTO(
    val code: String,
    val message: String?,
)
@kotlinx.serialization.Serializable
internal data class PongEventDTO(
    val time: String,
)
@kotlinx.serialization.Serializable
internal data class SubscribedEventDTO(
    val topic: String = "slots",
    val doctor: String,
    val date: String,
)
@kotlinx.serialization.Serializable
internal data class UnsubscribedEventDTO(
    val topic: String = "slots",
    val doctor: String?,
    val date: String?,
)
@kotlinx.serialization.Serializable
internal data class SlotTakenEventDTO(
    val doctor: String,
    val date: String,
    val time: String,
    val start: String,
)
@kotlinx.serialization.Serializable
internal data class SlotFreedEventDTO(
    val doctor: String,
    val date: String,
    val time: String,
    val start: String,
)

@kotlinx.serialization.Serializable
internal data class StatusEventDTO(
    val appointmentId: String,
    val number: Int,
    val status: String,
    val statusLabel: String,
    val previous: String,
    val cancelReason: String,
    val start: String,
    val changeAt: String,
)
@kotlinx.serialization.Serializable
internal data class DelayEventDTO(
    val appointmentId: String,
    val number: Int,
    val minutes: Int,
    val newTime: String,
    val message: String
)
@kotlinx.serialization.Serializable
internal data class QueueEventDTO(
    val appointmentId: String,
    val number: Int,
    val state: String,
    val ahead: Int,
    val etaMin: Int,
    val room: String,
    val delayMin: Int,
    val message: String,

)
@Serializable
 internal data class QueueDemoStartedEventDTO(
    val appointmentId: String,
    val stepSec: Int,
    )

