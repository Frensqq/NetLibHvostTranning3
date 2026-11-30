package com.example.netlib.data.remote

import com.example.netlib.data.remote.DTO.PingEventOut
import com.example.netlib.data.remote.DTO.QueueDemoEventOut
import com.example.netlib.data.remote.DTO.SubscribeEventOut
import com.example.netlib.data.remote.DTO.UnsubscribeEventOut
import com.example.netlib.domain.models.ErrorEvent
import com.example.netlib.domain.models.HelloEvent
import com.example.netlib.domain.models.WSEvent
import com.example.netlib.domain.websocket.WSClient
import com.example.netlib.domain.websocket.WSConnection
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.Connection
import okhttp3.Dispatcher
import kotlin.time.Duration.Companion.microseconds
import kotlin.time.Duration.Companion.milliseconds

internal class WSClientImpl(
    private val connection: WSConnection,
    private val json: Json,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val getToken: () -> String,

): WSClient {

    var listenJob: Job? = null

    val lifecycleMutex = Mutex()
    val subscribedMutex = Mutex()

    var lastCodeConnection: Int? = null

    var activeDoctor: String? = null
    var activeDate: String? = null

    var _event = MutableSharedFlow<WSEvent>()

    override val event: Flow<WSEvent> = _event.asSharedFlow()


    @Volatile
    private var connected: Boolean = false

    override val IsConnected: Boolean
        get() = connected

    override suspend fun connect() {
        lifecycleMutex.withLock {

            if (listenJob?.isActive == true) return

            listenJob = CoroutineScope(
                SupervisorJob() + dispatcher
            ).launch {

                var reconnectDelay = 1000L

                try {
                    while (isActive){

                        try {
                            lastCodeConnection = null

                            val currentToken = getToken()
                            if (currentToken.isNullOrEmpty()) break

                            connection.connection(currentToken)
                            connected = true

                            val closeCode = connection.listen { message ->
                                val event = parse(message, json)

                                if (event is ErrorEvent &&
                                    event.code == "unauthorized"
                                ) {
                                    lastCodeConnection = 4001
                                }

                                if (event is HelloEvent) {
                                    reconnectDelay = 1000L

                                    subscribedMutex.withLock {
                                        val doctor = activeDoctor
                                        val date = activeDate

                                        if (doctor != null && date != null) {
                                            connection.send(
                                                json.encodeToString(
                                                    SubscribeEventOut(
                                                        doctor = doctor,
                                                        date = date
                                                    )
                                                )
                                            )
                                        }
                                    }
                                }

                                if (event != null) {
                                    _event.emit(event)
                                }
                            }

                            if (closeCode == 4001 && lastCodeConnection != 4001){
                                _event.emit(ErrorEvent("unauthorized", "Требуется повторный вход"))
                            }
                            if (closeCode != null && lastCodeConnection != 4001) {
                                lastCodeConnection = closeCode
                            }

                        }catch (e: CancellationException){
                            throw e
                        }
                        catch (e: Exception){

                        } finally {
                            connected = false
                            connection.disconnection()
                        }

                        if (!isActive ||  lastCodeConnection == 4001) break

                        delay(reconnectDelay.milliseconds)
                        reconnectDelay = NextDelayRecoonectTime(reconnectDelay)
                    }
                } finally {
                    connected = false
                    connection.disconnection()
                }
            }
        }
    }





    override suspend fun disconnect() {
        lifecycleMutex.withLock {
            connected = false

            val job = listenJob
            listenJob = null

            job?.cancelAndJoin()
            subscribedMutex.withLock {
                activeDoctor = null
                activeDate = null
            }

            connection.disconnection()
        }
    }

    override suspend fun ping() {
        connection.send(
            json.encodeToString(
                PingEventOut()
            )
        )
    }


    override suspend fun subscribeSlot(date: String, doctor: String) {
        subscribedMutex.withLock {

            if (activeDate == date && activeDoctor == doctor) return
            if (connected && activeDoctor != null){
                connection.send(json.encodeToString(
                    UnsubscribeEventOut(
                        doctor = activeDoctor,
                        date = activeDate
                    )
                ))
            }
            activeDoctor = doctor
            activeDate = date

            if (connected) {
                connection.send(
                    json.encodeToString(
                        SubscribeEventOut(
                            doctor = doctor,
                            date = date
                        )
                    )
                )
            }
        }
    }

    override suspend fun unsubscribeSlot(date: String?, doctor: String? ) {
        subscribedMutex.withLock {
            if ((doctor == null || doctor == activeDoctor ) && (date == null || date == activeDate)){
                activeDoctor = null
                activeDate = null
            }


            if (connected){
                connection.send(
                    json.encodeToString(
                        unsubscribeSlot(
                            date = activeDate,
                            doctor = activeDoctor
                        )
                    )
                )
            }
        }
    }

    override suspend fun queueDemo(appointmentId: String) {
        connection.send(
            json.encodeToString(
                QueueDemoEventOut(
                    appointmentId = appointmentId
                )
            )
        )
    }
}

internal fun NextDelayRecoonectTime(time: Long): Long =
    (time*2).coerceAtMost(30_000L)