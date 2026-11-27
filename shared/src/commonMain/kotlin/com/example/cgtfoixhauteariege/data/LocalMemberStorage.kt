package com.example.cgtfoixhauteariege.data

import com.example.cgtfoixhauteariege.model.LocalMemberCardEntity
import com.example.cgtfoixhauteariege.model.LocalStampEntity
import com.russhwolf.settings.Settings
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Stockage 100 % LOCAL (RGPD art. 9) :
 * Aucune donnée de la carte de syndiqué, photo locale, grille des 13 timbres
 * ou code militant ne quitte jamais le téléphone.
 */
class LocalMemberStorage {
    private val settings: Settings? by lazy {
        runCatching { Settings() }.getOrNull()
    }

    @OptIn(ExperimentalSerializationApi::class)
    private val localJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        explicitNulls = false
    }

    fun saveMemberCard(card: LocalMemberCardEntity) {
        runCatching {
            settings?.putString(KEY_MEMBER_CARD, localJson.encodeToString(card))
        }
    }

    fun loadMemberCard(): LocalMemberCardEntity? {
        val raw = settings?.getStringOrNull(KEY_MEMBER_CARD) ?: return null
        return runCatching { localJson.decodeFromString<LocalMemberCardEntity>(raw) }.getOrNull()
    }

    fun saveStampsByYear(stampsByYear: Map<Int, List<LocalStampEntity>>) {
        runCatching {
            val stringKeyMap = stampsByYear.mapKeys { it.key.toString() }
            settings?.putString(KEY_STAMPS_BY_YEAR, localJson.encodeToString(stringKeyMap))
        }
    }

    fun loadStampsByYear(): Map<Int, List<LocalStampEntity>>? {
        val raw = settings?.getStringOrNull(KEY_STAMPS_BY_YEAR) ?: return null
        return runCatching {
            val stringKeyMap = localJson.decodeFromString<Map<String, List<LocalStampEntity>>>(raw)
            stringKeyMap.mapNotNull { (yearStr, list) ->
                val y = yearStr.toIntOrNull() ?: return@mapNotNull null
                y to list
            }.toMap()
        }.getOrNull()
    }

    fun saveMilitantUnlocked(unlocked: Boolean) {
        runCatching { settings?.putBoolean(KEY_MILITANT_UNLOCKED, unlocked) }
    }

    fun loadMilitantUnlocked(): Boolean =
        settings?.getBooleanOrNull(KEY_MILITANT_UNLOCKED) ?: false

    fun savePushPreferences(
        newsAlertsEnabled: Boolean,
        calendarPushEnabled: Boolean,
        topics: Set<String>
    ) {
        runCatching {
            settings?.putBoolean(KEY_NEWS_ALERTS_ENABLED, newsAlertsEnabled)
            settings?.putBoolean(KEY_CALENDAR_PUSH_ENABLED, calendarPushEnabled)
            settings?.putString(KEY_PUSH_TOPICS, localJson.encodeToString(topics.toList()))
        }
    }

    fun loadNewsAlertsEnabled(): Boolean =
        settings?.getBooleanOrNull(KEY_NEWS_ALERTS_ENABLED) ?: true

    fun loadCalendarPushEnabled(): Boolean =
        settings?.getBooleanOrNull(KEY_CALENDAR_PUSH_ENABLED) ?: true

    fun loadPushTopics(): Set<String> {
        val raw = settings?.getStringOrNull(KEY_PUSH_TOPICS) ?: return setOf("all")
        val list = runCatching { localJson.decodeFromString<List<String>>(raw) }.getOrNull()
        return list?.toSet()?.ifEmpty { setOf("all") } ?: setOf("all")
    }

    fun saveFcmToken(token: String?) {
        runCatching {
            if (token.isNullOrBlank()) {
                settings?.remove(KEY_FCM_TOKEN)
            } else {
                settings?.putString(KEY_FCM_TOKEN, token)
            }
        }
    }

    fun loadFcmToken(): String? = settings?.getStringOrNull(KEY_FCM_TOKEN)

    private companion object {
        const val KEY_MEMBER_CARD = "cgt_rgpd_local_member_card_v1"
        const val KEY_STAMPS_BY_YEAR = "cgt_rgpd_local_stamps_by_year_v1"
        const val KEY_MILITANT_UNLOCKED = "cgt_local_militant_unlocked_v1"
        const val KEY_NEWS_ALERTS_ENABLED = "cgt_local_news_alerts_enabled_v1"
        const val KEY_CALENDAR_PUSH_ENABLED = "cgt_local_calendar_push_enabled_v1"
        const val KEY_PUSH_TOPICS = "cgt_local_push_topics_v1"
        const val KEY_FCM_TOKEN = "cgt_local_fcm_token_v1"
    }
}
