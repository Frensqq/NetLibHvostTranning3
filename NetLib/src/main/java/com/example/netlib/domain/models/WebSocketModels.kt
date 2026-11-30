package com.example.netlib.domain.models

interface WSEvent


data class WSUser(
    val id: String,
    val email: String,
    val name: String,
): WSEvent

data class HelloEvent(
    val user: WSUser,
    val serverTime: String,
): WSEvent

data class ErrorEvent(
    val code: String,
    val message: String?,
): WSEvent

data class PongEvent(
    val time: String,
): WSEvent

data class SubscribedEvent(
    val topic: String = "slots",
    val doctor: String,
    val date: String,
): WSEvent

data class UnsubscribedEvent(
    val topic: String = "slots",
    val doctor: String?,
    val date: String?,
): WSEvent

data class SlotTakenEvent(
    val doctor: String,
    val date: String,
    val time: String,
    val start: String,
): WSEvent

data class SlotFreedEvent(
    val doctor: String,
    val date: String,
    val time: String,
    val start: String,
): WSEvent


data class StatusEvent(
    val appointmentId: String,
    val number: Int,
    val status: String,
    val statusLabel: String,
    val previous: String,
    val cancelReason: String,
    val start: String,
    val changeAt: String,
): WSEvent

data class DelayEvent(
    val appointmentId: String,
    val number: Int,
    val minutes: Int,
    val newTime: String,
    val message: String
): WSEvent

data class QueueEvent(
    val appointmentId: String,
    val number: Int,
    val state: String,
    val ahead: Int,
    val etaMin: Int,
    val room: String,
    val delayMin: Int,
    val message: String,

    ): WSEvent

data class QueueDemoStartedEvent(
    val appointmentId: String,
    val stepSec: Int,
): WSEvent

