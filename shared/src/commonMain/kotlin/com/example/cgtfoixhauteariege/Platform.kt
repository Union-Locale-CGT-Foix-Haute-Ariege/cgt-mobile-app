package com.example.cgtfoixhauteariege

import androidx.compose.ui.graphics.ImageBitmap
import io.ktor.client.HttpClient
import kotlinx.serialization.json.Json

interface Platform {
    val name: String
}

data class SelectedAttachment(
    val id: String,
    val filename: String,
    val mimeType: String,
    val bytes: ByteArray
) {
    val sizeBytes: Int get() = bytes.size

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SelectedAttachment) return false
        return id == other.id &&
            filename == other.filename &&
            mimeType == other.mimeType &&
            bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + filename.hashCode()
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + bytes.contentHashCode()
        return result
    }
}

data class LocalDateTriple(
    val year: Int,
    val month: Int,
    val day: Int
)

expect fun getPlatform(): Platform

expect fun createPlatformHttpClient(json: Json, isDebug: Boolean): HttpClient

expect fun isDebugBuild(): Boolean

expect fun getFormsApiKey(): String

expect fun getCalendarApiKey(): String

expect fun getCurrentLocalDate(): LocalDateTriple

expect fun decodeImageBitmap(bytes: ByteArray): ImageBitmap?

expect fun loadLocalFileImageBitmap(localPath: String): ImageBitmap?

expect fun deleteLocalFileIfExists(localPath: String)

expect fun launchMemberCardPhotoPicker(onResult: (String?) -> Unit)

expect fun scheduleStampMonthlyReminder(enabled: Boolean, dayOfMonth: Int)

expect fun scheduleNewsBackgroundAlerts(enabled: Boolean)

expect fun shareTextContent(title: String, text: String)

expect fun openLocationInMaps(query: String, mapUrl: String?)

expect fun addEventToDeviceCalendar(
    title: String,
    description: String,
    location: String,
    startEpochMillis: Long?,
    endEpochMillis: Long?,
    isAllDay: Boolean,
    icsUrl: String?
)

expect fun launchDocumentPicker(onResult: (List<SelectedAttachment>, String?) -> Unit)

expect fun launchCameraPhotoCapture(onResult: (SelectedAttachment?, String?) -> Unit)
