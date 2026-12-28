package com.example.util

import android.content.ContentValues
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.CalendarContract
import android.provider.MediaStore
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExternalLinks {
    const val YOUTUBE_CHANNEL = "https://www.youtube.com/@selvasbytecode"
    const val YOUTUBE_SUBSCRIBE = "https://www.youtube.com/@selvasbytecode?sub_confirmation=1"
    const val YOUTUBE_VIDEOS = "https://www.youtube.com/@selvasbytecode/videos"
    const val YOUTUBE_SHORTS = "https://www.youtube.com/@selvasbytecode/shorts"
    const val YOUTUBE_STUDIO = "https://studio.youtube.com"
    const val APP_DEMO_URL = "https://ais-pre-icttleggkizp7mchg4xvlu-1059351033946.asia-east1.run.app"
    private const val SHARED_APK_NAME = "SelvasByteCode.apk"

    fun openUrl(context: Context, url: String, preferredPackage: String? = null): Boolean {
        val uri = Uri.parse(url)
        if (!preferredPackage.isNullOrBlank()) {
            try {
                val appIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                    setPackage(preferredPackage)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(appIntent)
                return true
            } catch (_: Exception) {
                // Fall back to default browser / chooser
            }
        }
        return try {
            val webIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(webIntent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openYouTubeSubscribe(context: Context): Boolean =
        openUrl(context, YOUTUBE_SUBSCRIBE, "com.google.android.youtube")

    fun openYouTubeChannel(context: Context): Boolean =
        openUrl(context, YOUTUBE_CHANNEL, "com.google.android.youtube")

    fun openYouTubeVideos(context: Context): Boolean =
        openUrl(context, YOUTUBE_VIDEOS, "com.google.android.youtube")

    fun openYouTubeShorts(context: Context): Boolean =
        openUrl(context, YOUTUBE_SHORTS, "com.google.android.youtube")

    fun openYouTubeStudio(context: Context): Boolean {
        val launch = context.packageManager.getLaunchIntentForPackage(
            "com.google.android.apps.youtube.creator"
        )
        if (launch != null) {
            return try {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launch)
                true
            } catch (_: Exception) {
                openUrl(context, YOUTUBE_STUDIO)
            }
        }
        return openUrl(context, YOUTUBE_STUDIO)
    }

    fun openInstagramProfile(context: Context, handle: String): Boolean {
        val clean = handle.trim().removePrefix("@")
        val url = if (clean.isNotEmpty()) {
            "https://www.instagram.com/$clean/"
        } else {
            "https://www.instagram.com/"
        }
        return openUrl(context, url, "com.instagram.android")
    }

    fun shareCaption(context: Context, text: String, preferredPackage: String? = null) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            if (!preferredPackage.isNullOrBlank()) {
                setPackage(preferredPackage)
            }
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Share Post Caption"))
        } catch (_: Exception) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            try {
                context.startActivity(Intent.createChooser(fallback, "Share Post Caption"))
            } catch (_: Exception) {
                // No share handler available
            }
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun addToCalendar(
        context: Context,
        title: String,
        description: String,
        location: String,
        startMillis: Long,
    ): Boolean {
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title)
            putExtra(CalendarContract.Events.DESCRIPTION, description)
            putExtra(CalendarContract.Events.EVENT_LOCATION, location.ifBlank { YOUTUBE_CHANNEL })
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, startMillis + 3_600_000L)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openNotificationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(fallback)
            } catch (_: Exception) {
                // Ignore if device lacks settings handler
            }
        }
    }

    fun shareDemoLink(context: Context) {
        val message = "Check out the Selva's ByteCode app!\n\nLive Demo: $APP_DEMO_URL\nYouTube: $YOUTUBE_CHANNEL"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Selva's ByteCode App")
            putExtra(Intent.EXTRA_TEXT, message)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Share App Link"))
        } catch (_: Exception) {
            // No share target available
        }
    }

    suspend fun shareAppApk(context: Context): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val sourcePath = context.applicationInfo.sourceDir
                ?: return@withContext Result.failure(IllegalStateException("APK source not found."))
            val sourceFile = File(sourcePath)
            val cacheDir = File(context.cacheDir, "apks").apply { mkdirs() }
            val targetApk = File(cacheDir, SHARED_APK_NAME)
            FileInputStream(sourceFile).use { input ->
                FileOutputStream(targetApk).use { output ->
                    input.copyTo(output)
                }
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                targetApk,
            )
            withContext(Dispatchers.Main) {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/vnd.android.package-archive"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "Selva's ByteCode APK")
                    putExtra(Intent.EXTRA_TEXT, "Install Selva's ByteCode — YouTube: $YOUTUBE_CHANNEL")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share APK File"))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveApkToDownloads(context: Context): Result<String> = withContext(Dispatchers.IO) {
        try {
            val sourcePath = context.applicationInfo.sourceDir
                ?: return@withContext Result.failure(IllegalStateException("APK source not found."))
            val sourceFile = File(sourcePath)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, SHARED_APK_NAME)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/vnd.android.package-archive")
                    put(
                        MediaStore.MediaColumns.RELATIVE_PATH,
                        "${Environment.DIRECTORY_DOWNLOADS}/SelvasByteCode",
                    )
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return@withContext Result.failure(IllegalStateException("Could not create Downloads entry."))
                resolver.openOutputStream(uri)?.use { out ->
                    FileInputStream(sourceFile).use { input -> input.copyTo(out) }
                } ?: return@withContext Result.failure(IllegalStateException("Could not write APK file."))
                Result.success("Downloads/SelvasByteCode/$SHARED_APK_NAME")
            } else {
                val dir = File(
                    context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
                    "SelvasByteCode",
                ).apply { mkdirs() }
                val dest = File(dir, SHARED_APK_NAME)
                FileInputStream(sourceFile).use { input ->
                    FileOutputStream(dest).use { output -> input.copyTo(output) }
                }
                Result.success("Downloads/SelvasByteCode/$SHARED_APK_NAME")
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

object DateTimeFmt {
    private val dateTimeFormat = SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault())
    private val shortDateFormat = SimpleDateFormat("MMM d", Locale.getDefault())
    private val timeOnlyFormat = SimpleDateFormat("h:mm a", Locale.getDefault())

    fun formatDateTime(millis: Long): String {
        if (millis <= 0L) return "Not scheduled"
        return dateTimeFormat.format(Date(millis))
    }

    fun formatShortDate(millis: Long): String =
        if (millis <= 0L) "--" else shortDateFormat.format(Date(millis))

    fun formatTime(millis: Long): String =
        if (millis <= 0L) "--" else timeOnlyFormat.format(Date(millis))

    fun countdownLabel(targetMillis: Long): String {
        val diff = targetMillis - System.currentTimeMillis()
        if (diff <= 0L) return "Past / Live"
        val minutes = diff / 60_000L
        val hours = minutes / 60L
        val days = hours / 24L
        return when {
            days >= 1L -> "In ${days}d ${hours % 24L}h"
            hours >= 1L -> "In ${hours}h ${minutes % 60L}m"
            else -> "In ${minutes.coerceAtLeast(1L)}m"
        }
    }
}
