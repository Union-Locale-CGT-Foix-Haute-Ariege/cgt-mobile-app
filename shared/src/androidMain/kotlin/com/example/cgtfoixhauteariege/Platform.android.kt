package com.example.cgtfoixhauteariege

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.CalendarContract
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.observer.ResponseObserver
import io.ktor.client.request.header
import io.ktor.client.statement.request
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import java.io.File
import java.util.Calendar
import kotlinx.serialization.json.Json

private var appContext: Context? = null
private var androidFormsApiKey: String = ""
private var androidCalendarApiKey: String = ""
private var documentPickerLauncher: (((List<SelectedAttachment>, String?) -> Unit) -> Unit)? = null
private var cameraCaptureLauncher: (((SelectedAttachment?, String?) -> Unit) -> Unit)? = null
private var memberPhotoPickerLauncher: (((String?) -> Unit) -> Unit)? = null

fun initAndroidPlatform(
    context: Context,
    formsApiKey: String = "",
    calendarApiKey: String = ""
) {
    appContext = context.applicationContext
    androidFormsApiKey = formsApiKey
    androidCalendarApiKey = calendarApiKey
    appContext?.let(::ensureNotificationChannels)
}

fun registerAndroidAttachmentPickers(
    onPickDocuments: ((List<SelectedAttachment>, String?) -> Unit) -> Unit,
    onCapturePhoto: ((SelectedAttachment?, String?) -> Unit) -> Unit,
    onPickMemberPhoto: ((String?) -> Unit) -> Unit = {}
) {
    documentPickerLauncher = onPickDocuments
    cameraCaptureLauncher = onCapturePhoto
    memberPhotoPickerLauncher = onPickMemberPhoto
}

fun unregisterAndroidAttachmentPickers() {
    documentPickerLauncher = null
    cameraCaptureLauncher = null
    memberPhotoPickerLauncher = null
}

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()

actual fun isDebugBuild(): Boolean =
    ((appContext?.applicationInfo?.flags ?: 0) and ApplicationInfo.FLAG_DEBUGGABLE) != 0

actual fun getFormsApiKey(): String = androidFormsApiKey

actual fun getCalendarApiKey(): String = androidCalendarApiKey

actual fun getCurrentLocalDate(): LocalDateTriple {
    val cal = Calendar.getInstance()
    return LocalDateTriple(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        day = cal.get(Calendar.DAY_OF_MONTH)
    )
}

actual fun createPlatformHttpClient(json: Json, isDebug: Boolean): HttpClient = HttpClient(OkHttp) {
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
        header(HttpHeaders.UserAgent, "CGT-FHA-Mobile/1.0 (Android)")
    }
    if (isDebug) {
        install(ResponseObserver) {
            onResponse { response ->
                println("[CGT-NET] ${response.status.value} ${response.request.url}")
            }
        }
    }
}

actual fun decodeImageBitmap(bytes: ByteArray): ImageBitmap? =
    runCatching {
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }.getOrNull()

actual fun shareTextContent(title: String, text: String) {
    val context = appContext ?: return
    runCatching {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}

actual fun openLocationInMaps(query: String, mapUrl: String?) {
    val context = appContext ?: return
    val targetUrl = mapUrl?.trim().orEmpty()
    if (targetUrl.isNotEmpty()) {
        val opened = runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.isSuccess
        if (opened) return
    }

    val cleanQuery = query.trim().ifEmpty { "Espace Sabart, 10 Avenue de l'Ayroule, 09400 Tarascon-sur-Ariège" }
    val geoOpened = runCatching {
        val geoUri = Uri.parse("geo:0,0?q=${Uri.encode(cleanQuery)}")
        val intent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.isSuccess

    if (!geoOpened) {
        runCatching {
            val osmUri = Uri.parse("https://www.openstreetmap.org/search?query=${Uri.encode(cleanQuery)}")
            val intent = Intent(Intent.ACTION_VIEW, osmUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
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
    val context = appContext ?: return
    val inserted = runCatching {
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title)
            if (description.isNotBlank()) {
                putExtra(CalendarContract.Events.DESCRIPTION, description)
            }
            if (location.isNotBlank()) {
                putExtra(CalendarContract.Events.EVENT_LOCATION, location)
            }
            putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, isAllDay)
            if (startEpochMillis != null) {
                putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startEpochMillis)
            }
            if (endEpochMillis != null) {
                putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endEpochMillis)
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.isSuccess

    if (!inserted && !icsUrl.isNullOrBlank()) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(icsUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}

actual fun launchDocumentPicker(onResult: (List<SelectedAttachment>, String?) -> Unit) {
    val launcher = documentPickerLauncher
    if (launcher == null) {
        onResult(emptyList(), "Sélecteur de fichiers indisponible.")
        return
    }
    launcher(onResult)
}

actual fun launchCameraPhotoCapture(onResult: (SelectedAttachment?, String?) -> Unit) {
    val launcher = cameraCaptureLauncher
    if (launcher == null) {
        onResult(null, "Appareil photo indisponible.")
        return
    }
    launcher(onResult)
}

actual fun loadLocalFileImageBitmap(localPath: String): ImageBitmap? {
    if (localPath.isBlank()) return null
    return runCatching {
        val file = File(localPath)
        if (!file.exists()) return null
        BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
    }.getOrNull()
}

actual fun deleteLocalFileIfExists(localPath: String) {
    if (localPath.isBlank()) return
    runCatching { File(localPath).delete() }
}

actual fun launchMemberCardPhotoPicker(onResult: (String?) -> Unit) {
    val launcher = memberPhotoPickerLauncher
    if (launcher == null) {
        onResult(null)
        return
    }
    launcher(onResult)
}

actual fun scheduleStampMonthlyReminder(enabled: Boolean, dayOfMonth: Int) {
    val context = appContext ?: return
    scheduleAndroidStampReminder(context, enabled, dayOfMonth)
}

actual fun scheduleNewsBackgroundAlerts(enabled: Boolean) {
    val context = appContext ?: return
    scheduleAndroidNewsAlerts(context, enabled)
}
