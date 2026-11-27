package com.example.cgtfoixhauteariege

import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.cgtfoixhauteariege.data.LocalMemberStorage
import com.example.cgtfoixhauteariege.data.PushBridge
import com.example.cgtfoixhauteariege.data.PushRepository
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

const val EXTRA_PUSH_EVENT_ID = "cgt_extra_push_event_id"
const val EXTRA_OPEN_AGENDA = "cgt_extra_open_agenda"

/**
 * Service Firebase Cloud Messaging de l'UL CGT Foix Haute-Ariège.
 * Gère le renouvellement des tokens FCM et l'affichage des notifications
 * temps réel sur le canal `cgt_events`.
 */
class CgtFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        initAndroidPlatform(
            context = applicationContext,
            formsApiKey = BuildConfig.CGT_FORMS_API_KEY,
            calendarApiKey = BuildConfig.CGT_CALENDAR_API_KEY
        )

        val storage = LocalMemberStorage()
        storage.saveFcmToken(token)
        PushBridge.publishFcmToken(token)

        if (storage.loadCalendarPushEnabled()) {
            val topics = storage.loadPushTopics().toList()
            serviceScope.launch {
                PushRepository().registerDevice(
                    pushToken = token,
                    topics = topics,
                    requiresAppKey = BuildConfig.CGT_CALENDAR_API_KEY.isNotBlank()
                )
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        ensureNotificationChannels(applicationContext)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val payload = PushRepository.parseFcmDataPayload(remoteMessage.data)
        val title = remoteMessage.notification?.title?.takeIf { it.isNotBlank() }
            ?: remoteMessage.data["title"]?.takeIf { it.isNotBlank() }
            ?: "UL CGT Foix Haute-Ariège"
        val body = remoteMessage.notification?.body?.takeIf { it.isNotBlank() }
            ?: remoteMessage.data["body"]?.takeIf { it.isNotBlank() }
            ?: "Nouvel événement ou annonce dans votre agenda syndical."

        val launchIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(EXTRA_PUSH_EVENT_ID, payload.eventId)
            putExtra(EXTRA_OPEN_AGENDA, true)
        }
        val notificationId = if (payload.eventId > 0L) {
            3000 + (payload.eventId % 100_000L).toInt()
        } else {
            3000 + (System.currentTimeMillis() % 100_000L).toInt()
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_EVENTS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(this).notify(notificationId, notification)
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
