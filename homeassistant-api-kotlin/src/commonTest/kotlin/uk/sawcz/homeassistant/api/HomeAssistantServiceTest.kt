package uk.sawcz.homeassistant.api

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.serialization.kotlinx.KotlinxWebsocketSerializationConverter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import uk.sawcz.homeassistant.api.ktor.KtorHttpClientHomeAssistantClient
import kotlin.test.Test

class HomeAssistantServiceTest {
    private val httpClient = HttpClient {
        val kxJson = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
        install(ContentNegotiation) {
            json(kxJson)
        }
        install(WebSockets.Plugin) {
            contentConverter = KotlinxWebsocketSerializationConverter(kxJson)
        }
    }

    @Test
    fun acceptanceTest() = runTest {
        val homeAssistantService = HomeAssistantService(
            KtorHttpClientHomeAssistantClient(
                TestSecrets.websocketUrl, TestSecrets.acceptanceApiKey, httpClient
            )
        )

        backgroundScope.launch {
            homeAssistantService.processCommands()
        }

        homeAssistantService.turnOn(TestSecrets.deviceEntityId)
    }

    @Test
    fun canSendAction() = runTest {
        val homeAssistantService = HomeAssistantService(
            KtorHttpClientHomeAssistantClient(
                TestSecrets.websocketUrl, TestSecrets.acceptanceApiKey, httpClient
            )
        )

        backgroundScope.launch {
            homeAssistantService.processCommands()
        }

        homeAssistantService.turnOn(TestSecrets.deviceEntityId)

        homeAssistantService.turnOff(TestSecrets.deviceEntityId)
    }
}