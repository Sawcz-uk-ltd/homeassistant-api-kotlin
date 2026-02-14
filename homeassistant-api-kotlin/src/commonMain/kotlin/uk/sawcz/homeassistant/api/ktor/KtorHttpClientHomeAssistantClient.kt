package uk.sawcz.homeassistant.api.ktor

import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.receiveDeserialized
import io.ktor.client.plugins.websocket.sendSerialized
import io.ktor.client.plugins.websocket.ws
import io.ktor.serialization.kotlinx.KotlinxWebsocketSerializationConverter
import io.ktor.util.reflect.TypeInfo
import io.ktor.utils.io.InternalAPI
import kotlinx.serialization.json.Json
import uk.sawcz.homeassistant.api.HomeAssistantAuthMessage
import uk.sawcz.homeassistant.api.HomeAssistantAuthRequiredResponse
import uk.sawcz.homeassistant.api.HomeAssistantAuthResponse
import uk.sawcz.homeassistant.api.HomeAssistantAuthResponseType
import uk.sawcz.homeassistant.api.HomeAssistantAuthenticationFailureException
import uk.sawcz.homeassistant.api.HomeAssistantClient
import uk.sawcz.homeassistant.api.HomeAssistantClientSession
import kotlin.coroutines.CoroutineContext

class KtorHttpClientHomeAssistantClient(
    private val websocketUrl: String,
    private val accessToken: String,
    private val client: HttpClient = HttpClient {
        install(WebSockets.Plugin) {
            contentConverter = KotlinxWebsocketSerializationConverter(Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
            })
        }
    }
) : HomeAssistantClient {
    @OptIn(InternalAPI::class)
    override suspend fun session(block: suspend HomeAssistantClientSession.() -> Unit) {
        authenticatedWebSocketSession {
            val session = object: HomeAssistantClientSession {
                override suspend fun <T> send(message: T, typeInfo: TypeInfo) {
                    sendSerialized(message, typeInfo)
                }

                override suspend fun <T> receive(typeInfo: TypeInfo): T {
                    return receiveDeserialized(typeInfo)
                }

                override val coroutineContext: CoroutineContext
                    get() = this@authenticatedWebSocketSession.coroutineContext
            }

            session.block()
        }
    }

    private suspend fun authenticatedWebSocketSession(block: suspend DefaultClientWebSocketSession.() -> Unit) {
        client.ws(websocketUrl) {
            authenticateWithHomeAssistant()
            block()
        }
    }

    private suspend fun DefaultClientWebSocketSession.authenticateWithHomeAssistant() {
        receiveDeserialized<HomeAssistantAuthRequiredResponse>()
        sendSerialized(HomeAssistantAuthMessage(token = accessToken))

        val response = receiveDeserialized<HomeAssistantAuthResponse>()

        if (response.type != HomeAssistantAuthResponseType.AuthOk) {
            throw HomeAssistantAuthenticationFailureException()
        }
    }
}