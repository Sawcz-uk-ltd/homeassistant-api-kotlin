package uk.sawcz.homeassistant.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class HomeAssistantAuthRequiredResponse(
    val type: String,
    @SerialName("ha_version") val version: String
)

@Serializable
data class HomeAssistantAuthMessage(
    val type: String = "auth",
    @SerialName("access_token") val token: String
)

@Serializable
data class HomeAssistantGetStatesMessage(
    val id: Int,
    val type: String = "get_states"
)

@Serializable
data class HomeAssistantGetStatesResponse(
    val id: Int,
    val type: String,
    val success: Boolean,
    val result: List<HomeAssistantEntityState>
)

enum class HomeAssistantAuthResponseType {
    @SerialName("auth_ok")
    AuthOk,

    @SerialName("auth_invalid")
    AuthInvalid,
}

@Serializable
data class HomeAssistantAuthResponse(
    val type: HomeAssistantAuthResponseType,
    @SerialName("ha_version") val version: String? = null,
    val message: String? = null
)

@Serializable
data class HomeAssistantSubscribeEventsMessage(
    val id: Int,
    val type: String,
    @SerialName("event_type")
    val eventType: String,
)

@Serializable
data class HomeAssistantSubscribeEventsResponse(
    val id: Int,
    val type: String,
    val success: Boolean,
    val result: String? = null
)

@Serializable
data class HomeAssistantStateChangeEvent(
    val id: Int,
    val type: String,
    val event: HomeAssistantEvent,
)

@Serializable
data class HomeAssistantEvent(
    val data: HomeAssistantEventData,
    @SerialName("event_type")
    val eventType: String,
    @SerialName("time_fired")
    val timeFired: String,
    val origin: String,
    val context: HomeAssistantEventContext
)

@Serializable
data class HomeAssistantEventData(
    @SerialName("entity_id") val entityId: String,
    @SerialName("new_state") val newState: HomeAssistantEntityState,
    @SerialName("old_state") val oldState: HomeAssistantEntityState
)

@Serializable
data class HomeAssistantEntityState(
    @SerialName("entity_id") val entityId: String,
    @SerialName("last_changed") val lastChanged: String,
    val state: String,
    @SerialName("last_updated") val lastUpdated: String,
    val attributes: JsonObject, //HomeAssistantEntityStateAttributes,
    val context: HomeAssistantEventContext
)

@Serializable
data class HomeAssistantEntityStateAttributes(@SerialName("friendly_name") val friendlyName: String)

@Serializable
data class HomeAssistantEventContext(
    val id: String,
    val parentId: String? = null,
    val userId: String? = null
)


enum class HomeAssistantServiceDomain {
    @SerialName("persistent_notification")
    PersistentNotification,

    @SerialName("homeassistant")
    HomeAssistant,

    @SerialName("system_log")
    SystemLog,

    @SerialName("logger")
    Logger,

    @SerialName("person")
    Person,

    @SerialName("frontend")
    Frontend,

    @SerialName("recorder")
    Recorder,

    @SerialName("cloud")
    Cloud,

    @SerialName("ffmpeg")
    Ffmpeg,

    @SerialName("scene")
    Scene,

    @SerialName("camera")
    Camera,

    @SerialName("input_number")
    InputNumber,

    @SerialName("logbook")
    Logbook,

    @SerialName("group")
    Group,

    @SerialName("input_select")
    InputSelect,

    @SerialName("input_button")
    InputButton,

    @SerialName("script")
    Script,

    @SerialName("timer")
    Timer,

    @SerialName("zone")
    Zone,

    @SerialName("input_boolean")
    InputBoolean,

    @SerialName("tts")
    Tts,

    @SerialName("conversation")
    Conversation,

    @SerialName("input_datetime")
    InputDateTime,

    @SerialName("backup")
    Backup,

    @SerialName("input_text")
    InputText,

    @SerialName("counter")
    Counter,

    @SerialName("mqtt")
    Mqtt,

    @SerialName("google_assistant")
    Google_assistant,

    @SerialName("schedule")
    Schedule,

    @SerialName("octopus_energy")
    OctopusEnergy,

    @SerialName("cast")
    Cast,

    @SerialName("template")
    Template,

    @SerialName("notify")
    Notify,

    @SerialName("device_tracker")
    DeviceTracker,

    @SerialName("media_player")
    MediaPlayer,

    @SerialName("remote")
    Remote,

    @SerialName("switch")
    Switch,

    @SerialName("update")
    Update,

    @SerialName("button")
    Button,

    @SerialName("weather")
    Weather,

    @SerialName("light")
    Light,

    @SerialName("cover")
    Cover,

    @SerialName("fan")
    Fan,

    @SerialName("automation")
    Automation,

    @SerialName("select")
    Select,

    @SerialName("number")
    Number,

    @SerialName("myenergi")
    MyEnergi,

    @SerialName("text")
    Text,

    @SerialName("time")
    Time,

    @SerialName("moonraker")
    Moonraker,

    @SerialName("zha")
    Zha,

    @SerialName("alarm_control_panel")
    AlarmControlPanel,

    @SerialName("climate")
    Climate,

    @SerialName("lock")
    Lock,

    @SerialName("siren")
    Siren,
}

@Serializable
data class HomeAssistantCallServiceMessage(
    val id: Int,
    val type: String = "call_service",
    val domain: HomeAssistantServiceDomain,
    val service: String,
    val target: HomeAssistantServiceTarget,
    @SerialName("return_response")
    val returnResponse: Boolean = true
)

@Serializable
data class HomeAssistantCallServiceResponse(
    val id: Int,
    val type: String,
    val success: Boolean,
    val result: HomeAssistantCallServiceResult? = null
)

@Serializable
data class HomeAssistantCallServiceResult(
    val context: HomeAssistantEventContext,
    val response: String? = null
)

@Serializable
data class HomeAssistantServiceTarget(@SerialName("entity_id") val entityId: String)