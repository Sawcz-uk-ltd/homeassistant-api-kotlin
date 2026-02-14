package uk.sawcz.homeassistant.api

import io.ktor.util.reflect.TypeInfo
import io.ktor.util.reflect.typeInfo
import kotlinx.coroutines.CoroutineScope

interface HomeAssistantClientSession : CoroutineScope {
    suspend fun <T> send(message: T, typeInfo: TypeInfo)
    suspend fun <T> receive(typeInfo: TypeInfo): T
}

suspend inline fun <reified T: Any> HomeAssistantClientSession.send(message: T) {
    send(message as Any, typeInfo<T>())
}

suspend inline fun <reified T> HomeAssistantClientSession.receive(): T {
    return receive(typeInfo<T>())
}