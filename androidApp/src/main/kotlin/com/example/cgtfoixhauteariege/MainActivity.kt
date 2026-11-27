package com.example.cgtfoixhauteariege

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.cgtfoixhauteariege.data.LocalMemberStorage
import com.example.cgtfoixhauteariege.data.PushBridge
import com.example.cgtfoixhauteariege.network.ALLOWED_ATTACHMENT_EXTENSIONS
import com.example.cgtfoixhauteariege.network.MAX_ATTACHMENT_FILE_BYTES
import com.google.firebase.messaging.FirebaseMessaging
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

class MainActivity : ComponentActivity() {

    private var pendingDocumentsCallback: ((List<SelectedAttachment>, String?) -> Unit)? = null
    private var pendingCameraCallback: ((SelectedAttachment?, String?) -> Unit)? = null
    private var pendingMemberPhotoCallback: ((String?) -> Unit)? = null
    private var pendingCameraFile: File? = null

    private val requestNotificationsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    private val pickMemberPhotoLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        val callback = pendingMemberPhotoCallback
        pendingMemberPhotoCallback = null
        if (callback == null) return@registerForActivityResult
        if (uri == null) {
            callback(null)
            return@registerForActivityResult
        }
        val savedPath = runCatching { saveMemberPhotoLocally(uri) }.getOrNull()
        callback(savedPath)
    }

    private val openDocumentsLauncher = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        val callback = pendingDocumentsCallback
        pendingDocumentsCallback = null
        if (callback == null) return@registerForActivityResult

        if (uris.isEmpty()) {
            callback(emptyList(), null)
            return@registerForActivityResult
        }

        val selected = mutableListOf<SelectedAttachment>()
        val rejected = mutableListOf<String>()

        for (uri in uris) {
            val attachment = readAttachmentFromUri(uri)
            if (attachment != null) {
                selected.add(attachment)
            } else {
                rejected.add(resolveDisplayName(uri) ?: "fichier")
            }
        }

        val errorMsg = if (rejected.isNotEmpty()) {
            "Ignoré (format non autorisé ou vide) : ${rejected.joinToString(", ")}"
        } else {
            null
        }
        callback(selected, errorMsg)
    }

    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val callback = pendingCameraCallback
        val tempFile = pendingCameraFile
        pendingCameraCallback = null
        pendingCameraFile = null

        if (callback == null) {
            tempFile?.delete()
            return@registerForActivityResult
        }

        if (!success || tempFile == null || !tempFile.exists()) {
            tempFile?.delete()
            callback(null, null)
            return@registerForActivityResult
        }

        val compressedBytes = runCatching { compressPhotoForUpload(tempFile) }.getOrNull()
        tempFile.delete()

        if (compressedBytes == null || compressedBytes.isEmpty()) {
            callback(null, "Impossible de lire la photo capturée.")
            return@registerForActivityResult
        }

        val filename = "photo_permanence_${System.currentTimeMillis()}.jpg"
        callback(
            SelectedAttachment(
                id = UUID.randomUUID().toString(),
                filename = filename,
                mimeType = "image/jpeg",
                bytes = compressedBytes
            ),
            null
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        initAndroidPlatform(
            context = applicationContext,
            formsApiKey = BuildConfig.CGT_FORMS_API_KEY,
            calendarApiKey = BuildConfig.CGT_CALENDAR_API_KEY
        )

        runCatching {
            FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                if (!token.isNullOrBlank()) {
                    LocalMemberStorage().saveFcmToken(token)
                    PushBridge.publishFcmToken(token)
                }
            }
        }
        handlePushLaunchIntent(intent)

        registerAndroidAttachmentPickers(
            onPickDocuments = { callback ->
                pendingDocumentsCallback = callback
                openDocumentsLauncher.launch(
                    arrayOf(
                        "application/pdf",
                        "image/jpeg",
                        "image/png",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/vnd.oasis.opendocument.text"
                    )
                )
            },
            onCapturePhoto = { callback ->
                runCatching {
                    val dir = File(cacheDir, "camera_uploads").apply { mkdirs() }
                    val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
                    val uri = FileProvider.getUriForFile(
                        this,
                        "$packageName.fileprovider",
                        file
                    )
                    pendingCameraCallback = callback
                    pendingCameraFile = file
                    takePictureLauncher.launch(uri)
                }.onFailure { err ->
                    pendingCameraCallback = null
                    pendingCameraFile?.delete()
                    pendingCameraFile = null
                    callback(null, err.message ?: "Impossible d'ouvrir l'appareil photo.")
                }
            },
            onPickMemberPhoto = { callback ->
                pendingMemberPhotoCallback = callback
                pickMemberPhotoLauncher.launch("image/*")
            }
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestNotificationsPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            App()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handlePushLaunchIntent(intent)
    }

    override fun onDestroy() {
        unregisterAndroidAttachmentPickers()
        super.onDestroy()
    }

    private fun handlePushLaunchIntent(intent: Intent?) {
        val extras = intent?.extras ?: return
        val hasExplicitPushExtra = extras.containsKey(EXTRA_PUSH_EVENT_ID) ||
            extras.getBoolean(EXTRA_OPEN_AGENDA, false) ||
            extras.containsKey("event_id") ||
            extras.containsKey("notification_type")
        if (!hasExplicitPushExtra) return

        val eventIdFromExtra = if (extras.containsKey(EXTRA_PUSH_EVENT_ID)) {
            extras.getLong(EXTRA_PUSH_EVENT_ID, -1L)
        } else {
            -1L
        }
        val eventIdFromFcmData = extras.getString("event_id")?.toLongOrNull() ?: -1L
        val resolvedEventId = when {
            eventIdFromExtra >= 0L -> eventIdFromExtra
            eventIdFromFcmData >= 0L -> eventIdFromFcmData
            else -> 0L
        }
        PushBridge.publishOpenedPushEvent(resolvedEventId)
    }

    private fun resolveDisplayName(uri: Uri): String? = runCatching {
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) cursor.getString(idx) else null
            } else {
                null
            }
        }
    }.getOrNull()

    private fun readAttachmentFromUri(uri: Uri): SelectedAttachment? {
        val rawName = resolveDisplayName(uri) ?: "document_${System.currentTimeMillis()}"
        val mime = contentResolver.getType(uri)?.lowercase().orEmpty()
        val extFromName = rawName.substringAfterLast('.', "").lowercase()
        val resolvedExt = when {
            extFromName in ALLOWED_ATTACHMENT_EXTENSIONS -> extFromName
            mime == "application/pdf" -> "pdf"
            mime == "image/jpeg" || mime == "image/jpg" -> "jpg"
            mime == "image/png" -> "png"
            mime == "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> "docx"
            mime == "application/vnd.oasis.opendocument.text" -> "odt"
            else -> return null
        }

        val finalName = if (rawName.contains('.')) rawName else "$rawName.$resolvedExt"
        val resolvedMime = mime.ifBlank {
            when (resolvedExt) {
                "pdf" -> "application/pdf"
                "jpg", "jpeg" -> "image/jpeg"
                "png" -> "image/png"
                "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                "odt" -> "application/vnd.oasis.opendocument.text"
                else -> "application/octet-stream"
            }
        }

        val bytes = runCatching {
            contentResolver.openInputStream(uri)?.use { it.readBytes() }
        }.getOrNull() ?: return null

        if (bytes.isEmpty()) return null

        return SelectedAttachment(
            id = UUID.randomUUID().toString(),
            filename = finalName,
            mimeType = resolvedMime,
            bytes = bytes
        )
    }

    private fun compressPhotoForUpload(file: File): ByteArray {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, boundsOpts)
        val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
        var sampleSize = 1
        while (maxDim / sampleSize > 1920) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val bitmap = BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
            ?: return file.readBytes()

        val scaled = if (maxOf(bitmap.width, bitmap.height) > 1920) {
            val ratio = 1920f / maxOf(bitmap.width, bitmap.height).toFloat()
            val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
            val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(bitmap, w, h, true).also {
                if (it !== bitmap) bitmap.recycle()
            }
        } else {
            bitmap
        }

        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 85, out)
        if (out.size() > MAX_ATTACHMENT_FILE_BYTES - 200_000) {
            out.reset()
            scaled.compress(Bitmap.CompressFormat.JPEG, 70, out)
        }
        scaled.recycle()
        return out.toByteArray()
    }

    private fun saveMemberPhotoLocally(uri: Uri): String? {
        val rawBytes = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        if (rawBytes.isEmpty()) return null

        val bitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size) ?: return null
        val maxDim = maxOf(bitmap.width, bitmap.height)
        val scaled = if (maxDim > 512) {
            val ratio = 512f / maxDim.toFloat()
            val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
            val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(bitmap, w, h, true).also {
                if (it !== bitmap) bitmap.recycle()
            }
        } else {
            bitmap
        }

        val targetFile = File(filesDir, "member_card_photo.jpg")
        targetFile.outputStream().use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }
        scaled.recycle()
        return targetFile.absolutePath
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
