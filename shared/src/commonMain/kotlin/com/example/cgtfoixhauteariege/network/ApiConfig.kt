package com.example.cgtfoixhauteariege.network

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json

object ApiConfig {
    const val BASE_URL = "https://cgt-fha.fr"
    const val WP_V2_BASE_URL = "$BASE_URL/wp-json/wp/v2"
    const val CALENDAR_V1_BASE_URL = "$BASE_URL/wp-json/cgt-calendar/v1"
    const val FORMS_V1_BASE_URL = "$BASE_URL/wp-json/ul-cgt/v1"

    // WordPress REST API v2
    const val WP_POSTS = "$WP_V2_BASE_URL/posts"
    const val WP_CATEGORIES = "$WP_V2_BASE_URL/categories"

    // Extension cgt-wp-calendar
    const val CALENDAR_MANIFEST = "$CALENDAR_V1_BASE_URL/manifest"
    const val CALENDAR_EVENTS = "$CALENDAR_V1_BASE_URL/events"
    const val CALENDAR_EVENTS_SYNC = "$CALENDAR_V1_BASE_URL/events/sync"
    const val CALENDAR_TYPES = "$CALENDAR_V1_BASE_URL/types"
    const val CALENDAR_EVENT_REGISTER = "$CALENDAR_V1_BASE_URL/events/{id}/register"
    const val CALENDAR_PUSH_REGISTER = "$CALENDAR_V1_BASE_URL/push/register"
    const val CALENDAR_PUSH_UNREGISTER = "$CALENDAR_V1_BASE_URL/push/unregister"

    // Extension cgt-wp-forms
    const val FORMS_CONTACT = "$FORMS_V1_BASE_URL/forms/contact"
    const val FORMS_ADHESION = "$FORMS_V1_BASE_URL/forms/adhesion"
    const val FORMS_PERMANENCE = "$FORMS_V1_BASE_URL/forms/permanence"
    const val FORMS_SUBMIT_ALIAS = "$FORMS_V1_BASE_URL/submit-form"
    const val HEADER_APP_KEY = "X-CGT-App-Key"

    const val CONNECT_TIMEOUT_MS = 12_000L
    const val REQUEST_TIMEOUT_MS = 20_000L
    const val SOCKET_TIMEOUT_MS = 20_000L

    const val DEFAULT_PER_PAGE = 20
    const val CALENDAR_SYNC_EPOCH = "2000-01-01T00:00:00Z"

    @OptIn(ExperimentalSerializationApi::class)
    val CgtJson: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        explicitNulls = false
    }
}
