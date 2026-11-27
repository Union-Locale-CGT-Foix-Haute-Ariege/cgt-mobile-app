package com.example.cgtfoixhauteariege.data

import com.example.cgtfoixhauteariege.model.EventDto
import com.example.cgtfoixhauteariege.network.ApiConfig
import com.example.cgtfoixhauteariege.network.CalendarEventDto
import com.example.cgtfoixhauteariege.network.CalendarManifestDto
import com.example.cgtfoixhauteariege.network.CgtHttpClientProvider
import com.example.cgtfoixhauteariege.network.EventDeltaSyncDto
import com.example.cgtfoixhauteariege.network.EventTypeDto
import com.example.cgtfoixhauteariege.network.decodeHtmlEntities
import com.example.cgtfoixhauteariege.network.extractMonthAndYearFr
import com.example.cgtfoixhauteariege.network.formatWpDateToFrench
import com.example.cgtfoixhauteariege.network.htmlToReadableText
import com.example.cgtfoixhauteariege.network.parseHexColorToLong
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.isSuccess

data class CalendarSyncResult(
    val types: List<EventTypeDto>,
    val allEvents: List<EventDto>,
    val serverUtc: String,
    val eventsGeneration: String,
    val usedFallbackSync: Boolean = false,
    val pushEnabled: Boolean = false,
    val pushProviders: List<String> = emptyList(),
    val requiresAppKey: Boolean = false
)

class CalendarRepository(
    private val cache: LocalCacheStore,
    private val client: HttpClient = CgtHttpClientProvider.client
) {
    fun loadCachedTypes(): List<EventTypeDto> = cache.loadCalendarTypes()

    fun loadCachedEvents(): List<EventDto> = cache.loadCalendarEvents()

    fun loadCachedServerUtc(): String = cache.loadCalendarServerUtc().orEmpty()

    suspend fun syncCalendar(forceFullRefresh: Boolean = false): Result<CalendarSyncResult> = runCatching {
        val manifestResponse = client.get(ApiConfig.CALENDAR_MANIFEST)
        if (!manifestResponse.status.isSuccess()) {
            error("HTTP ${manifestResponse.status.value} sur /manifest")
        }
        val manifest = manifestResponse.body<CalendarManifestDto>()
        val cleanTypes = manifest.types.map { it.copy(name = decodeHtmlEntities(it.name)) }
        if (cleanTypes.isNotEmpty()) {
            cache.saveCalendarTypes(cleanTypes)
        }

        val cachedEvents = cache.loadCalendarEvents()
        val cachedGeneration = cache.loadCalendarGeneration()
        val lastServerUtc = cache.loadCalendarServerUtc()

        if (!forceFullRefresh &&
            cachedGeneration != null &&
            cachedGeneration == manifest.eventsGeneration &&
            cachedEvents.isNotEmpty()
        ) {
            return@runCatching CalendarSyncResult(
                types = cleanTypes,
                allEvents = cachedEvents,
                serverUtc = lastServerUtc ?: manifest.serverUtc,
                eventsGeneration = manifest.eventsGeneration,
                pushEnabled = manifest.pushEnabled,
                pushProviders = manifest.pushProviders,
                requiresAppKey = manifest.requiresAppKey
            )
        }

        var usedFallbackSync = false
        val finalEvents: List<EventDto>
        val finalServerUtc: String
        val finalGeneration: String

        if (!forceFullRefresh && cachedEvents.isNotEmpty() && !lastServerUtc.isNullOrBlank()) {
            val deltaResponse = client.get(ApiConfig.CALENDAR_EVENTS_SYNC) {
                parameter("since", lastServerUtc)
            }
            if (!deltaResponse.status.isSuccess()) {
                error("HTTP ${deltaResponse.status.value} sur /events/sync")
            }
            val delta = deltaResponse.body<EventDeltaSyncDto>()
            val deletedSet = delta.deletedIds.map { it.toInt() }.toSet()
            val mergedById = cachedEvents
                .filterNot { it.id in deletedSet }
                .associateBy { it.id }
                .toMutableMap()
            delta.updated.map(::mapCalendarEventToDto).forEach { updated ->
                mergedById[updated.id] = updated
            }
            finalEvents = mergedById.values.sortedBy { it.dateStartIso }
            finalServerUtc = delta.serverUtc.ifBlank { manifest.serverUtc }
            finalGeneration = delta.eventsGeneration.ifBlank { manifest.eventsGeneration }
        } else {
            val fullAttempt = runCatching {
                val eventsResp = client.get(ApiConfig.CALENDAR_EVENTS) {
                    parameter("include_past", true)
                    parameter("per_page", 100)
                    parameter("page", 1)
                }
                if (!eventsResp.status.isSuccess()) {
                    error("HTTP ${eventsResp.status.value} sur /events")
                }
                eventsResp.body<List<CalendarEventDto>>()
            }

            if (fullAttempt.isSuccess) {
                finalEvents = fullAttempt.getOrThrow().map(::mapCalendarEventToDto).sortedBy { it.dateStartIso }
                finalServerUtc = manifest.serverUtc
                finalGeneration = manifest.eventsGeneration
            } else {
                // Repli automatique sur /events/sync (notamment si /events renvoie HTTP 500 côté serveur)
                usedFallbackSync = true
                val syncResp = client.get(ApiConfig.CALENDAR_EVENTS_SYNC) {
                    parameter("since", ApiConfig.CALENDAR_SYNC_EPOCH)
                }
                if (!syncResp.status.isSuccess()) {
                    error("HTTP ${syncResp.status.value} sur /events/sync")
                }
                val syncPayload = syncResp.body<EventDeltaSyncDto>()
                finalEvents = syncPayload.updated.map(::mapCalendarEventToDto).sortedBy { it.dateStartIso }
                finalServerUtc = syncPayload.serverUtc.ifBlank { manifest.serverUtc }
                finalGeneration = syncPayload.eventsGeneration.ifBlank { manifest.eventsGeneration }
            }
        }

        cache.saveCalendarEvents(finalEvents)
        cache.saveCalendarSyncMeta(finalGeneration, finalServerUtc)

        CalendarSyncResult(
            types = cleanTypes,
            allEvents = finalEvents,
            serverUtc = finalServerUtc,
            eventsGeneration = finalGeneration,
            usedFallbackSync = usedFallbackSync,
            pushEnabled = manifest.pushEnabled,
            pushProviders = manifest.pushProviders,
            requiresAppKey = manifest.requiresAppKey
        )
    }

    private fun mapCalendarEventToDto(dto: CalendarEventDto): EventDto {
        val startRef = dto.startLocal.ifBlank { dto.startIso }
        val (monthUpper, yearStr) = extractMonthAndYearFr(startRef)
        val firstType = dto.types.firstOrNull()
        val typeColorHex = parseHexColorToLong(firstType?.color ?: dto.coverImage.fallbackColor)
        val audienceCode = dto.audience.code.ifBlank { "public" }
        val audienceLabel = decodeHtmlEntities(
            dto.audience.label.ifBlank {
                if (audienceCode == "syndique" || audienceCode == "syndiques") "Syndiqué·e·s" else "Public"
            }
        )

        val locationName = decodeHtmlEntities(
            dto.location.name.ifBlank {
                dto.location.address.ifBlank { "Foix & Haute-Ariège" }
            }
        )
        val locationAddress = decodeHtmlEntities(dto.location.address)
        val gpsQuery = listOf(locationName, locationAddress)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
            .ifBlank { "Espace Sabart, 10 Avenue de l'Ayroule, 09400 Tarascon-sur-Ariège" }

        val cardDate = dto.formattedDateBox.cardDate.ifBlank { formatWpDateToFrench(startRef) }
        val timeLabel = dto.formattedDateBox.timeLabel.ifBlank {
            if (dto.isAllDay) "Journée entière" else ""
        }
        val compactLabel = dto.formattedDateBox.compactLabel.ifBlank {
            listOf(cardDate, timeLabel).filter { it.isNotBlank() }.joinToString(" • ")
        }
        val fullDateLabel = dto.formattedDateBox.dateLabel.ifBlank { compactLabel }

        val description = dto.descriptionPlain.ifBlank {
            htmlToReadableText(dto.descriptionHtml)
        }.ifBlank {
            decodeHtmlEntities(dto.excerpt)
        }

        return EventDto(
            id = dto.id.toInt(),
            title = decodeHtmlEntities(dto.title).trim(),
            description = description.trim(),
            dateStartIso = dto.startIso.ifBlank { dto.startUtc.ifBlank { dto.startLocal } },
            dateEndIso = dto.endIso.ifBlank { dto.endUtc.ifBlank { dto.endLocal } },
            dateLabel = compactLabel,
            locationName = locationName,
            gpsQuery = gpsQuery,
            audience = audienceCode,
            monthGroupLabel = monthUpper,
            yearLabel = yearStr,
            cardDate = cardDate,
            timeLabel = timeLabel,
            typeSlug = firstType?.slug ?: "evenement",
            typeLabel = decodeHtmlEntities(firstType?.name ?: "Événement"),
            typeColorHex = typeColorHex,
            audienceLabel = audienceLabel,
            coverImageUrl = dto.coverImage.url.takeIf { dto.coverImage.hasImage && it.isNotBlank() },
            mapUrl = dto.location.mapUrl,
            icsUrl = dto.icsUrl,
            webUrl = dto.url,
            attachmentUrl = dto.attachment?.url?.takeIf { it.isNotBlank() },
            attachmentLabel = dto.attachment?.label?.let(::decodeHtmlEntities)?.takeIf { it.isNotBlank() },
            statusCode = dto.status.code.ifBlank { "scheduled" },
            statusLabel = decodeHtmlEntities(dto.status.label.ifBlank { "Maintenu" }),
            startUtc = dto.startUtc,
            endUtc = dto.endUtc,
            isAllDay = dto.isAllDay,
            fullDateLabel = fullDateLabel,
            locationAddress = locationAddress
        )
    }
}
