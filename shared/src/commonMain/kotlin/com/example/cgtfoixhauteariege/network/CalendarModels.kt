package com.example.cgtfoixhauteariege.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CalendarManifestDto(
    @SerialName("plugin_version") val pluginVersion: String = "1.0.0",
    @SerialName("site_name") val siteName: String = "",
    val timezone: String = "Europe/Paris",
    @SerialName("server_utc") val serverUtc: String = "",
    @SerialName("events_generation") val eventsGeneration: String = "",
    @SerialName("calendar_page_url") val calendarPageUrl: String = "",
    @SerialName("ics_feed_url") val icsFeedUrl: String = "",
    @SerialName("push_enabled") val pushEnabled: Boolean = false,
    @SerialName("push_providers") val pushProviders: List<String> = emptyList(),
    @SerialName("requires_app_key") val requiresAppKey: Boolean = false,
    val types: List<EventTypeDto> = emptyList()
)

@Serializable
data class EventDeltaSyncDto(
    @SerialName("server_utc") val serverUtc: String = "",
    @SerialName("events_generation") val eventsGeneration: String = "",
    val updated: List<CalendarEventDto> = emptyList(),
    @SerialName("deleted_ids") val deletedIds: List<Long> = emptyList()
)

@Serializable
data class CalendarEventDto(
    val id: Long,
    val slug: String = "",
    val url: String = "",
    @SerialName("ics_url") val icsUrl: String = "",
    val title: String = "",
    val excerpt: String = "",
    @SerialName("description_html") val descriptionHtml: String = "",
    @SerialName("description_plain") val descriptionPlain: String = "",
    @SerialName("start_local") val startLocal: String = "",
    @SerialName("end_local") val endLocal: String = "",
    @SerialName("start_iso") val startIso: String = "",
    @SerialName("end_iso") val endIso: String = "",
    @SerialName("start_utc") val startUtc: String = "",
    @SerialName("end_utc") val endUtc: String = "",
    val timezone: String = "Europe/Paris",
    @SerialName("is_all_day") val isAllDay: Boolean = false,
    @SerialName("formatted_date_box") val formattedDateBox: EventDateBoxDto = EventDateBoxDto(),
    val status: CodeLabelDto = CodeLabelDto(),
    val audience: CodeLabelDto = CodeLabelDto(),
    val types: List<EventTypeDto> = emptyList(),
    @SerialName("cover_image") val coverImage: EventCoverImageDto = EventCoverImageDto(),
    val location: EventLocationDto = EventLocationDto(),
    val attachment: EventAttachmentDto? = null,
    val registration: EventRegistrationDto? = null,
    @SerialName("updated_utc") val updatedUtc: String = ""
)

@Serializable
data class EventDateBoxDto(
    @SerialName("day_number") val dayNumber: String = "",
    @SerialName("month_short") val monthShort: String = "",
    val weekday: String = "",
    @SerialName("date_label") val dateLabel: String = "",
    @SerialName("card_date") val cardDate: String = "",
    @SerialName("time_label") val timeLabel: String = "",
    @SerialName("compact_label") val compactLabel: String = ""
)

@Serializable
data class CodeLabelDto(
    val code: String = "",
    val label: String = ""
)

@Serializable
data class EventTypeDto(
    val id: Long,
    val slug: String,
    val name: String,
    val color: String = "#d20012",
    @SerialName("upcoming_count") val upcomingCount: Int = 0
)

@Serializable
data class EventCoverImageDto(
    val url: String = "",
    @SerialName("has_image") val hasImage: Boolean = false,
    @SerialName("fallback_color") val fallbackColor: String = "#d20012"
)

@Serializable
data class EventLocationDto(
    val name: String = "",
    val address: String = "",
    @SerialName("map_url") val mapUrl: String = ""
)

@Serializable
data class EventAttachmentDto(
    val type: String = "file",
    val url: String = "",
    val label: String = "",
    val filename: String = "",
    @SerialName("mime_type") val mimeType: String = "",
    @SerialName("size_bytes") val sizeBytes: Long = 0,
    @SerialName("size_human") val sizeHuman: String = ""
)

@Serializable
data class EventRegistrationDto(
    val enabled: Boolean = false,
    val mode: String = "",
    val label: String = "",
    @SerialName("external_url") val externalUrl: String = "",
    @SerialName("max_seats") val maxSeats: Int = 0,
    @SerialName("registered_count") val registeredCount: Int = 0,
    @SerialName("remaining_seats") val remainingSeats: Int? = null,
    @SerialName("is_open") val isOpen: Boolean = true,
    @SerialName("deadline_local") val deadlineLocal: String = "",
    @SerialName("deadline_utc") val deadlineUtc: String = ""
)

@Serializable
data class EventRegisterRequest(
    @SerialName("full_name") val fullName: String,
    val email: String,
    val phone: String = "",
    @SerialName("union_or_company") val unionOrCompany: String = "",
    @SerialName("guests_count") val guestsCount: Int = 1,
    val notes: String = ""
)

@Serializable
data class PushRegisterRequest(
    @SerialName("push_token") val pushToken: String,
    val provider: String = "fcm",
    val platform: String = "android",
    val topics: List<String> = listOf("all"),
    @SerialName("app_version") val appVersion: String = ""
)
