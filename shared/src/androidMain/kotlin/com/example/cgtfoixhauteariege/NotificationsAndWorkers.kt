package com.example.cgtfoixhauteariege

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.cgtfoixhauteariege.network.ApiConfig
import com.example.cgtfoixhauteariege.network.CgtHttpClientProvider
import com.example.cgtfoixhauteariege.network.WpRenderedTextDto
import com.example.cgtfoixhauteariege.network.decodeHtmlEntities
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.isSuccess
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlinx.serialization.Serializable

const val CHANNEL_EVENTS = "cgt_events"
const val CHANNEL_LOCAL_REMINDERS = "cgt_local_reminders"

private const val WORK_NAME_STAMP_REMINDER = "cgt_stamp_monthly_reminder"
private const val WORK_NAME_NEWS_POLLING = "cgt_news_polling_alerts"
private const val PREFS_WORKERS = "cgt_local_workers_prefs"
private const val KEY_LAST_STAMP_NOTIFIED_YM = "last_stamp_notified_ym"
private const val KEY_LAST_NOTIFIED_POST_ID = "last_notified_post_id"
private const val KEY_REMINDER_DAY = "reminder_day"

fun ensureNotificationChannels(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

    val eventsChannel = NotificationChannel(
        CHANNEL_EVENTS,
        "Actualités & Agenda CGT",
        NotificationManager.IMPORTANCE_HIGH
    ).apply {
        description = "Alertes de mobilisation, nouveaux articles et événements de l'UL CGT Foix Haute-Ariège."
    }

    val remindersChannel = NotificationChannel(
        CHANNEL_LOCAL_REMINDERS,
        "Rappels locaux de cotisation",
        NotificationManager.IMPORTANCE_DEFAULT
    ).apply {
        description = "Rappels 100 % locaux pour pointer vos timbres syndicaux sur votre téléphone."
    }

    manager.createNotificationChannel(eventsChannel)
    manager.createNotificationChannel(remindersChannel)
}

fun scheduleAndroidStampReminder(context: Context, enabled: Boolean, dayOfMonth: Int) {
    val wm = runCatching { WorkManager.getInstance(context) }.getOrNull() ?: return
    if (!enabled) {
        wm.cancelUniqueWork(WORK_NAME_STAMP_REMINDER)
        return
    }

    val safeDay = dayOfMonth.coerceIn(1, 28)
    context.getSharedPreferences(PREFS_WORKERS, Context.MODE_PRIVATE)
        .edit()
        .putInt(KEY_REMINDER_DAY, safeDay)
        .apply()

    val request = PeriodicWorkRequestBuilder<StampReminderWorker>(24, TimeUnit.HOURS)
        .setInputData(workDataOf(KEY_REMINDER_DAY to safeDay))
        .build()

    wm.enqueueUniquePeriodicWork(
        WORK_NAME_STAMP_REMINDER,
        ExistingPeriodicWorkPolicy.UPDATE,
        request
    )
}

fun scheduleAndroidNewsAlerts(context: Context, enabled: Boolean) {
    val wm = runCatching { WorkManager.getInstance(context) }.getOrNull() ?: return
    if (!enabled) {
        wm.cancelUniqueWork(WORK_NAME_NEWS_POLLING)
        return
    }

    val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    val request = PeriodicWorkRequestBuilder<NewsPollingWorker>(2, TimeUnit.HOURS)
        .setConstraints(constraints)
        .build()

    wm.enqueueUniquePeriodicWork(
        WORK_NAME_NEWS_POLLING,
        ExistingPeriodicWorkPolicy.UPDATE,
        request
    )
}

class StampReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        ensureNotificationChannels(applicationContext)
        if (!hasNotificationPermission(applicationContext)) {
            return Result.success()
        }

        val prefs = applicationContext.getSharedPreferences(PREFS_WORKERS, Context.MODE_PRIVATE)
        val reminderDay = inputData.getInt(
            KEY_REMINDER_DAY,
            prefs.getInt(KEY_REMINDER_DAY, 10)
        ).coerceIn(1, 28)

        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)

        if (day < reminderDay) {
            return Result.success()
        }

        val ymKey = "$year-${month.toString().padStart(2, '0')}"
        if (prefs.getString(KEY_LAST_STAMP_NOTIFIED_YM, null) == ymKey) {
            return Result.success()
        }

        val launchIntent = applicationContext.packageManager
            .getLaunchIntentForPackage(applicationContext.packageName)
        val pendingIntent = launchIntent?.let {
            android.app.PendingIntent.getActivity(
                applicationContext,
                2001,
                it,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
        }

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_LOCAL_REMINDERS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Rappel cotisation CGT ($ymKey)")
            .setContentText("Pensez à pointer votre timbre syndical du mois dans l'onglet Ma carte (100 % local).")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .apply { if (pendingIntent != null) setContentIntent(pendingIntent) }
            .build()

        runCatching {
            NotificationManagerCompat.from(applicationContext).notify(2001, notification)
            prefs.edit().putString(KEY_LAST_STAMP_NOTIFIED_YM, ymKey).apply()
        }

        return Result.success()
    }
}

class NewsPollingWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    @Serializable
    private data class MinimalWpPost(
        val id: Int,
        val title: WpRenderedTextDto = WpRenderedTextDto(),
        val link: String = ""
    )

    override suspend fun doWork(): Result {
        ensureNotificationChannels(applicationContext)
        val prefs = applicationContext.getSharedPreferences(PREFS_WORKERS, Context.MODE_PRIVATE)

        val latestPost = runCatching {
            val response = CgtHttpClientProvider.client.get(ApiConfig.WP_POSTS) {
                parameter("per_page", 1)
                parameter("_fields", "id,title,link")
            }
            if (!response.status.isSuccess()) return@runCatching null
            response.body<List<MinimalWpPost>>().firstOrNull()
        }.getOrNull() ?: return Result.retry()

        val lastSeenId = prefs.getInt(KEY_LAST_NOTIFIED_POST_ID, -1)
        if (lastSeenId == -1) {
            prefs.edit().putInt(KEY_LAST_NOTIFIED_POST_ID, latestPost.id).apply()
            return Result.success()
        }

        if (latestPost.id > lastSeenId) {
            prefs.edit().putInt(KEY_LAST_NOTIFIED_POST_ID, latestPost.id).apply()
            if (hasNotificationPermission(applicationContext)) {
                val cleanTitle = decodeHtmlEntities(latestPost.title.rendered).trim()
                val launchIntent = applicationContext.packageManager
                    .getLaunchIntentForPackage(applicationContext.packageName)
                val pendingIntent = launchIntent?.let {
                    android.app.PendingIntent.getActivity(
                        applicationContext,
                        2002,
                        it,
                        android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                    )
                }

                val notification = NotificationCompat.Builder(applicationContext, CHANNEL_EVENTS)
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle("Nouvelle actualité UL CGT 09")
                    .setContentText(cleanTitle.ifBlank { "Un nouvel article est disponible sur cgt-fha.fr." })
                    .setStyle(
                        NotificationCompat.BigTextStyle()
                            .bigText(cleanTitle.ifBlank { "Un nouvel article est disponible sur cgt-fha.fr." })
                    )
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true)
                    .apply { if (pendingIntent != null) setContentIntent(pendingIntent) }
                    .build()

                runCatching {
                    NotificationManagerCompat.from(applicationContext).notify(2002, notification)
                }
            }
        }

        return Result.success()
    }
}

private fun hasNotificationPermission(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS
    ) == PackageManager.PERMISSION_GRANTED
}
