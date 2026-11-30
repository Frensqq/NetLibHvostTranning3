package com.example.netlib.data.mapper

import com.example.netlib.data.remote.DTO.DelayEventDTO
import com.example.netlib.data.remote.DTO.ErrorEventDTO
import com.example.netlib.data.remote.DTO.HelloEventDTO
import com.example.netlib.data.remote.DTO.PongEventDTO
import com.example.netlib.data.remote.DTO.QueueDemoStartedEventDTO
import com.example.netlib.data.remote.DTO.QueueEventDTO
import com.example.netlib.data.remote.DTO.SlotFreedEventDTO
import com.example.netlib.data.remote.DTO.SlotTakenEventDTO
import com.example.netlib.data.remote.DTO.StatusEventDTO
import com.example.netlib.data.remote.DTO.SubscribedEventDTO
import com.example.netlib.data.remote.DTO.UnsubscribedEventDTO
import com.example.netlib.data.remote.DTO.WSUserDTO
import com.example.netlib.domain.models.DelayEvent
import com.example.netlib.domain.models.ErrorEvent
import com.example.netlib.domain.models.HelloEvent
import com.example.netlib.domain.models.PongEvent
import com.example.netlib.domain.models.QueueDemoStartedEvent
import com.example.netlib.domain.models.QueueEvent
import com.example.netlib.domain.models.SlotFreedEvent
import com.example.netlib.domain.models.SlotTakenEvent
import com.example.netlib.domain.models.StatusEvent
import com.example.netlib.domain.models.SubscribedEvent
import com.example.netlib.domain.models.UnsubscribedEvent
import com.example.netlib.domain.models.WSEvent
import com.example.netlib.domain.models.WSUser


internal fun WSUserDTO.toDomain() = WSUser(
        id= id,
        email = email,
        name = name
    )

internal fun HelloEventDTO.toDomain() = HelloEvent(
    user =  user.toDomain(),
    serverTime = serverTime
)


internal fun ErrorEventDTO.toDomain() = ErrorEvent(
        code = code,
        message = message
)

internal fun PongEventDTO.toDomain() = PongEvent(
    time = time
)

internal fun SubscribedEventDTO.toDomain() = SubscribedEvent(
    topic = topic,
    doctor = doctor,
    date = date
)


internal fun UnsubscribedEventDTO.toDomain() = UnsubscribedEvent(
    topic = topic,
    doctor = doctor,
    date = date
)

internal fun SlotTakenEventDTO.toDomain() = SlotTakenEvent(
doctor = doctor,
    date = date,
    time =  time,
    start =  start
)



internal fun SlotFreedEventDTO.toDomain() = SlotFreedEvent(
    doctor = doctor,
    date = date,
    time = time,
    start = start
)



internal fun StatusEventDTO.toDomain() = StatusEvent(
appointmentId = appointmentId,
    number = number,
    status = status,
    statusLabel = statusLabel,
    previous = previous,
    cancelReason =  cancelReason,
    start = start,
    changeAt = changeAt
)

internal fun DelayEventDTO.toDomain() = DelayEvent(
    appointmentId = appointmentId,
    number = number,
    minutes = minutes,
    newTime =  newTime,
    message =  message
)

internal fun QueueEventDTO.toDomain() = QueueEvent(
    appointmentId = appointmentId,
    number = number,
    state = state,
    ahead = ahead,
    etaMin = etaMin,
    room = room,
    delayMin = delayMin,
    message = message
)

internal fun QueueDemoStartedEventDTO.toDomain() = QueueDemoStartedEvent(
    appointmentId = appointmentId,
    stepSec = stepSec
)


