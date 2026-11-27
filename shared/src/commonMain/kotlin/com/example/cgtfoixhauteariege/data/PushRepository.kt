package com.example.cgtfoixhauteariege.data

import com.example.cgtfoixhauteariege.getCalendarApiKey
import com.example.cgtfoixhauteariege.network.ApiConfig
import com.example.cgtfoixhauteariege.network.CgtHttpClientProvider
import com.example.cgtfoixhauteariege.network.PushRegisterRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PushRegisterResponse(
    val registered: Boolean = false,
    @SerialName("device_id") val deviceId: Int = 0,
    val provider: String = "fcm",
    val platform: String = "android",
    val topics: List<String> = emptyList(),
    @SerialName("updated_utc") val updatedUtc: String = ""
)

@Serializable
data class PushUnregisterRequest(
    @SerialName("push_token") val pushToken: String
)

data class CgtPushNotificationData(
    val eventId: Long,
    val notificationType: String,
    val slug: String,
    val url: String,
    val startUtc: String,
    val audience: String
)

object PushBridge {
    private val _latestToken = MutableStateFlow<String?>(null)
    val latestToken: StateFlow<String?> = _latestToken.asStateFlow()

    private val _openedPushEventId = MutableStateFlow<Long?>(null)
    val openedPushEventId: StateFlow<Long?> = _openedPushEventId.asStateFlow()

    fun publishFcmToken(token: String) {
        if (token.isNotBlank()) _latestToken.value = token
    }

    fun publishOpenedPushEvent(eventId: Long) {
        _openedPushEventId.value = eventId
    }

    fun consumeOpenedPushEvent() {
        _openedPushEventId.value = null
    }
}

class PushRepository(
    private val client: HttpClient = CgtHttpClientProvider.client
) {
    suspend fun registerDevice(
        pushToken: String,
        topics: List<String>,
        requiresAppKey: Boolean,
        appVersion: String = "1.0.0"
    ): Result<PushRegisterResponse> = runCatching {
        val response = client.post(ApiConfig.CALENDAR_PUSH_REGISTER) {
            if (requiresAppKey) {
                val apiKey = getCalendarApiKey().trim()
                if (apiKey.isNotEmpty()) {
                    header(ApiConfig.HEADER_APP_KEY, apiKey)
                }
            }
            contentType(ContentType.Application.Json)
            setBody(
                PushRegisterRequest(
                    pushToken = pushToken,
                    provider = "fcm",
                    platform = "android",
                    topics = topics.ifEmpty { listOf("all") },
                    appVersion = appVersion
                )
            )
        }
        if (!response.status.isSuccess()) {
            error("HTTP ${response.status.value} sur /push/register")
        }
        response.body<PushRegisterResponse>()
    }

    suspend fun unregisterDevice(
        pushToken: String,
        requiresAppKey: Boolean
    ): Result<Unit> = runCatching {
        val response = client.post(ApiConfig.CALENDAR_PUSH_UNREGISTER) {
            if (requiresAppKey) {
                val apiKey = getCalendarApiKey().trim()
                if (apiKey.isNotEmpty()) {
                    header(ApiConfig.HEADER_APP_KEY, apiKey)
                }
            }
            contentType(ContentType.Application.Json)
            setBody(PushUnregisterRequest(pushToken = pushToken))
        }
        if (!response.status.isSuccess()) {
            error("HTTP ${response.status.value} sur /push/unregister")
        }
    }

    companion object {
        fun parseFcmDataPayload(data: Map<String, String>): CgtPushNotificationData =
            CgtPushNotificationData(
                eventId = data["event_id"]?.toLongOrNull() ?: 0L,
                notificationType = data["notification_type"] ?: "announcement",
                slug = data["slug"].orEmpty(),
                url = data["url"].orEmpty(),
                startUtc = data["start_utc"].orEmpty(),
                audience = data["audience"] ?: "public"
            )
    }
}
