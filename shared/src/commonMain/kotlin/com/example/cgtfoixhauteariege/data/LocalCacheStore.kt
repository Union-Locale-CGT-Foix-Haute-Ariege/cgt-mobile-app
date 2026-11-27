package com.example.cgtfoixhauteariege.data

import com.example.cgtfoixhauteariege.model.ArticleDto
import com.example.cgtfoixhauteariege.model.EventDto
import com.example.cgtfoixhauteariege.network.ApiConfig
import com.example.cgtfoixhauteariege.network.EventTypeDto
import com.example.cgtfoixhauteariege.network.WpCategoryDto
import com.russhwolf.settings.Settings
import kotlinx.serialization.encodeToString

class LocalCacheStore {
    private val settings: Settings? by lazy {
        runCatching { Settings() }.getOrNull()
    }
    private val json = ApiConfig.CgtJson

    fun saveNewsCategories(categories: List<WpCategoryDto>) {
        runCatching {
            settings?.putString(KEY_NEWS_CATEGORIES, json.encodeToString(categories))
        }
    }

    fun loadNewsCategories(): List<WpCategoryDto> {
        val raw = settings?.getStringOrNull(KEY_NEWS_CATEGORIES) ?: return emptyList()
        return runCatching { json.decodeFromString<List<WpCategoryDto>>(raw) }.getOrDefault(emptyList())
    }

    fun saveArticles(articles: List<ArticleDto>) {
        runCatching {
            settings?.putString(KEY_NEWS_ARTICLES, json.encodeToString(articles))
        }
    }

    fun loadArticles(): List<ArticleDto> {
        val raw = settings?.getStringOrNull(KEY_NEWS_ARTICLES) ?: return emptyList()
        return runCatching { json.decodeFromString<List<ArticleDto>>(raw) }.getOrDefault(emptyList())
    }

    fun saveCalendarTypes(types: List<EventTypeDto>) {
        runCatching {
            settings?.putString(KEY_CALENDAR_TYPES, json.encodeToString(types))
        }
    }

    fun loadCalendarTypes(): List<EventTypeDto> {
        val raw = settings?.getStringOrNull(KEY_CALENDAR_TYPES) ?: return emptyList()
        return runCatching { json.decodeFromString<List<EventTypeDto>>(raw) }.getOrDefault(emptyList())
    }

    fun saveCalendarEvents(events: List<EventDto>) {
        runCatching {
            settings?.putString(KEY_CALENDAR_EVENTS, json.encodeToString(events))
        }
    }

    fun loadCalendarEvents(): List<EventDto> {
        val raw = settings?.getStringOrNull(KEY_CALENDAR_EVENTS) ?: return emptyList()
        return runCatching { json.decodeFromString<List<EventDto>>(raw) }.getOrDefault(emptyList())
    }

    fun saveCalendarSyncMeta(generation: String, serverUtc: String) {
        runCatching {
            settings?.putString(KEY_CALENDAR_GENERATION, generation)
            settings?.putString(KEY_CALENDAR_SERVER_UTC, serverUtc)
        }
    }

    fun loadCalendarGeneration(): String? = settings?.getStringOrNull(KEY_CALENDAR_GENERATION)

    fun loadCalendarServerUtc(): String? = settings?.getStringOrNull(KEY_CALENDAR_SERVER_UTC)

    private companion object {
        const val KEY_NEWS_CATEGORIES = "cgt_cache_news_categories_v1"
        const val KEY_NEWS_ARTICLES = "cgt_cache_news_articles_v1"
        const val KEY_CALENDAR_TYPES = "cgt_cache_calendar_types_v1"
        const val KEY_CALENDAR_EVENTS = "cgt_cache_calendar_events_v1"
        const val KEY_CALENDAR_GENERATION = "cgt_cache_calendar_generation_v1"
        const val KEY_CALENDAR_SERVER_UTC = "cgt_cache_calendar_server_utc_v1"
    }
}
