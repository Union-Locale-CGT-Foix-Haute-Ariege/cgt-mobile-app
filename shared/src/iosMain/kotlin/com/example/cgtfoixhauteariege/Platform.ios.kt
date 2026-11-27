package com.example.cgtfoixhauteariege

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.jetbrains.skia.Image
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIDevice

class IOSPlatform : Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
}

actual fun getPlatform(): Platform = IOSPlatform()

actual fun isDebugBuild(): Boolean = false

actual fun getFormsApiKey(): String = ""

actual fun getCalendarApiKey(): String = ""

actual fun getCurrentLocalDate(): LocalDateTriple {
    val components = NSCalendar.currentCalendar.components(
        NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay,
        fromDate = NSDate()
    )
    return LocalDateTriple(
        year = components.year.toInt(),
        month = components.month.toInt(),
        day = components.day.toInt()
    )
}

actual fun createPlatformHttpClient(json: Json, isDebug: Boolean): HttpClient = HttpClient(Darwin) {
    install(ContentNegotiation) {
        json(json)
    }
    install(HttpTimeout) {
        connectTimeoutMillis = 12_000L
        requestTimeoutMillis = 20_000L
        socketTimeoutMillis = 20_000L
    }
    install(DefaultRequest) {
        header(HttpHeaders.Accept, "application/json")
        header(HttpHeaders.UserAgent, "CGT-FHA-Mobile/1.0 (iOS)")
    }
}

actual fun decodeImageBitmap(bytes: ByteArray): ImageBitmap? =
    runCatching {
        Image.makeFromEncoded(bytes).toComposeImageBitmap()
    }.getOrNull()

actual fun shareTextContent(title: String, text: String) {
    // Partage natif iOS géré ultérieurement via UIActivityViewController si cible iOS activée
}

actual fun openLocationInMaps(query: String, mapUrl: String?) {
    runCatching {
        val urlString = mapUrl?.takeIf { it.isNotBlank() }
            ?: "https://www.openstreetmap.org/search?query=${query.replace(" ", "+")}"
        val nsUrl = NSURL.URLWithString(urlString) ?: return
        UIApplication.sharedApplication.openURL(nsUrl)
    }
}

actual fun addEventToDeviceCalendar(
    title: String,
    description: String,
    location: String,
    startEpochMillis: Long?,
    endEpochMillis: Long?,
    isAllDay: Boolean,
    icsUrl: String?
) {
    if (!icsUrl.isNullOrBlank()) {
        runCatching {
            val nsUrl = NSURL.URLWithString(icsUrl) ?: return
            UIApplication.sharedApplication.openURL(nsUrl)
        }
    }
}

actual fun launchDocumentPicker(onResult: (List<SelectedAttachment>, String?) -> Unit) {
    onResult(emptyList(), "Sélection de fichiers non disponible sur cette version iOS.")
}

actual fun launchCameraPhotoCapture(onResult: (SelectedAttachment?, String?) -> Unit) {
    onResult(null, "Capture photo non disponible sur cette version iOS.")
}

actual fun loadLocalFileImageBitmap(localPath: String): ImageBitmap? = null

actual fun deleteLocalFileIfExists(localPath: String) {
    if (localPath.isBlank()) return
    runCatching { NSFileManager.defaultManager.removeItemAtPath(localPath, error = null) }
}

actual fun launchMemberCardPhotoPicker(onResult: (String?) -> Unit) {
    onResult(null)
}

actual fun scheduleStampMonthlyReminder(enabled: Boolean, dayOfMonth: Int) {
    // Planification WorkManager spécifique Android
}

actual fun scheduleNewsBackgroundAlerts(enabled: Boolean) {
    // Planification WorkManager spécifique Android
}
