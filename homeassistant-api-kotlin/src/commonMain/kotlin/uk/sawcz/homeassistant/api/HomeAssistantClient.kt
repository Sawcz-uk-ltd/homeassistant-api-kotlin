package uk.sawcz.homeassistant.api

interface HomeAssistantClient {
    suspend fun session(block: suspend HomeAssistantClientSession.() -> Unit)
}