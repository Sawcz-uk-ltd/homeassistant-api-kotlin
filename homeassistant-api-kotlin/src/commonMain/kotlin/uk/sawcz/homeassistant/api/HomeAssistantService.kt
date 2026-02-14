package uk.sawcz.homeassistant.api

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive

class HomeAssistantAuthenticationFailureException : Exception()
class HomeAssistantSubscriptionFailedException(val reason: String) : Exception()
class HomeAssistantCallServiceIdMismatchException : Exception()
class HomeAssistantCallServiceUnsuccessfulException : Exception()


class HomeAssistantService(private val client: HomeAssistantClient) {

    sealed interface ServiceCommand {
        data class TurnOn(val entityId: String) : ServiceCommand
        data class TurnOff(val entityId: String) : ServiceCommand
    }

    private val commandChannel: Channel<ServiceCommand> = Channel()

    suspend fun processCommands() {
        client.session {
            var commandId = 1
            commandChannel.consumeAsFlow().collect {
                when (it) {
                    is ServiceCommand.TurnOn -> {
                        send(
                            HomeAssistantCallServiceMessage(
                                id = commandId,
                                domain = HomeAssistantServiceDomain.Light,
                                service = "turn_on",
                                target = HomeAssistantServiceTarget(it.entityId),
                                returnResponse = false
                            )
                        )

                        val response = receive<HomeAssistantCallServiceResponse>()
                        if (response.id != commandId) {
                            throw HomeAssistantCallServiceIdMismatchException()
                        }
                    }

                    is ServiceCommand.TurnOff -> {
                        send(
                            HomeAssistantCallServiceMessage(
                                id = commandId,
                                domain = HomeAssistantServiceDomain.Light,
                                service = "turn_off",
                                target = HomeAssistantServiceTarget(it.entityId),
                                returnResponse = false
                            )
                        )

                        val response = receive<HomeAssistantCallServiceResponse>()
                        if (response.id != commandId) {
                            throw HomeAssistantCallServiceIdMismatchException()
                        } else if (!response.success) {
                            throw HomeAssistantCallServiceUnsuccessfulException()
                        }
                    }
                }
                commandId++
            }
        }
    }

    fun receiveEvents(): Flow<HomeAssistantEntityState> {
        return flow {
            client.session {
                send(HomeAssistantGetStatesMessage(1))

                val getStateResponse = receive<HomeAssistantGetStatesResponse>()
                getStateResponse.result.forEach {
                    emit(it)
                }

                val commandId = 2

                send(
                    HomeAssistantSubscribeEventsMessage(
                        id = commandId,
                        type = "subscribe_events",
                        eventType = "state_changed"
                    )
                )

                val subscriptionResponse = receive<HomeAssistantSubscribeEventsResponse>()

                if (!subscriptionResponse.success) {
                    throw HomeAssistantSubscriptionFailedException(
                        subscriptionResponse.result ?: "No error provided"
                    )
                }

                while (isActive) {
                    val event = receive<HomeAssistantStateChangeEvent>()
                    println("${event.type} - ${event.event.eventType} - ${event.event.data.entityId} - ${event.event.data.newState.state} - $event")
                    emit(event.event.data.newState)
                }
            }
        }
    }

    suspend fun turnOff(entityId: String) {
        commandChannel.send(ServiceCommand.TurnOff(entityId))
    }

    suspend fun turnOn(entityId: String) {
        commandChannel.send(ServiceCommand.TurnOn(entityId))
    }
}