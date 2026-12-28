package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsPaused
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.UiState
import com.example.model.UserSettings
import com.example.notifications.NotificationHelper
import com.example.ui.components.ChannelAvatar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.ByteCyan
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.IceWhite
import com.example.ui.theme.InstagramAmber
import com.example.ui.theme.InstagramPink
import com.example.ui.theme.InstagramPurple
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.YouTubeCrimson
import com.example.util.ExternalLinks

@Composable
fun ConnectScreen(
    userEmail: String,
    userDisplayName: String,
    settingsState: UiState<UserSettings>,
    onUpdateSettings: ((UserSettings) -> UserSettings, String?) -> Unit,
    onSignOut: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = (settingsState as? UiState.Success)?.data ?: UserSettings()

    var igHandleInput by remember(settings.instagramHandle) { mutableStateOf(settings.instagramHandle) }
    var igTagsInput by remember(settings.igDefaultHashtags) { mutableStateOf(settings.igDefaultHashtags) }
    var hasNotifPerm by remember { mutableStateOf(NotificationHelper.hasPermission(context)) }
    var isExportingApk by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
        if (granted) {
            onShowMessage("Push notifications enabled.")
            NotificationHelper.showNotification(
                context = context,
                title = "Alerts Enabled — Selva's Byte Code",
                body = "You will now receive scheduled video, event, and e-book alerts.",
            )
        } else {
            onShowMessage("Notification permission denied. Enable anytime in Settings.")
        }
    }

    LaunchedEffect(Unit) {
        hasNotifPerm = NotificationHelper.hasPermission(context)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column {
                Text(
                    text = "INTEGRATIONS & ALERTS",
                    style = MaterialTheme.typography.labelSmall,
                    color = InstagramPink,
                )
                Text(
                    text = "Instagram & Notifications",
                    style = MaterialTheme.typography.headlineMedium,
                    color = IceWhite,
                )
            }
        }

        // Instagram Account Connection Card
        item {
            val igGradient = Brush.linearGradient(
                listOf(InstagramPurple, InstagramPink, InstagramAmber)
            )
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ElevatedCard,
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(igGradient, CircleShape)
                                .border(2.dp, ObsidianBg, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.Share,
                                contentDescription = "Instagram integration",
                                tint = IceWhite,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text("Instagram Account", style = MaterialTheme.typography.titleLarge, color = IceWhite)
                            }
                            StatusBadge(
                                label = if (settings.instagramConnected && settings.instagramHandle.isNotBlank()) {
                                    "Linked @${settings.instagramHandle}"
                                } else {
                                    "Not Connected"
                                },
                                accent = if (settings.instagramConnected) EmeraldOk else AmberWarn,
                                icon = if (settings.instagramConnected) Icons.Rounded.CheckCircle else Icons.Rounded.Link,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = igHandleInput,
                        onValueChange = { igHandleInput = it.take(40) },
                        label = { Text("Instagram Username") },
                        placeholder = { Text("selvasbytecode") },
                        prefix = { Text("@", color = InstagramPink) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("instagram_handle_input"),
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = igTagsInput,
                        onValueChange = { igTagsInput = it.take(200) },
                        label = { Text("Default Instagram Hashtags") },
                        singleLine = false,
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SwitchRow("Reels Cross-Post Reminder", settings.igAutoReel) { enabled ->
                        onUpdateSettings({ it.copy(igAutoReel = enabled) }, null)
                    }
                    SwitchRow("Story Countdown for Events", settings.igAutoStory) { enabled ->
                        onUpdateSettings({ it.copy(igAutoStory = enabled) }, null)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = {
                                val clean = igHandleInput.trim().removePrefix("@")
                                if (clean.isEmpty()) {
                                    onShowMessage("Enter your Instagram username first.")
                                    return@Button
                                }
                                onUpdateSettings(
                                    {
                                        it.copy(
                                            instagramConnected = true,
                                            instagramHandle = clean,
                                            igDefaultHashtags = igTagsInput.trim(),
                                        )
                                    },
                                    "Connected @$clean for cross-posting.",
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = InstagramPink,
                                contentColor = IceWhite,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("connect_instagram_button"),
                        ) {
                            Text(if (settings.instagramConnected) "Update Link" else "Connect IG", fontWeight = FontWeight.Bold)
                        }

                        if (settings.instagramConnected) {
                            OutlinedButton(
                                onClick = {
                                    onUpdateSettings(
                                        { it.copy(instagramConnected = false) },
                                        "Instagram link paused.",
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, OutlineSubtle),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text("Disconnect", color = SlateMuted)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                val handle = igHandleInput.trim().removePrefix("@")
                                ExternalLinks.openInstagramProfile(context, handle)
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, InstagramPink.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, tint = InstagramPink, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open IG", color = IceWhite)
                        }

                        OutlinedButton(
                            onClick = {
                                val kit = "New tutorial live on Selva's Byte Code! Watch now: ${ExternalLinks.YOUTUBE_CHANNEL}\n\n${igTagsInput.trim()}"
                                ExternalLinks.shareCaption(context, kit, "com.instagram.android")
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, OutlineSubtle),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Icon(Icons.Rounded.ContentCopy, null, tint = ByteCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share Kit", color = IceWhite)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(Icons.Rounded.Info, null, tint = SlateMuted, modifier = Modifier.size(15.dp))
                        Text(
                            text = "Links your Instagram profile and caption workflow locally. Automated server-side Reels posting requires a Meta Graph API business token.",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateMuted,
                        )
                    }
                }
            }
        }

        // Push Notification Control Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ElevatedCard,
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(ByteCyan.copy(alpha = 0.16f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (hasNotifPerm) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsPaused,
                                contentDescription = null,
                                tint = if (hasNotifPerm) ByteCyan else AmberWarn,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Push Notifications", style = MaterialTheme.typography.titleLarge, color = IceWhite)
                            StatusBadge(
                                label = if (hasNotifPerm) "Permission Granted" else "Permission Needed",
                                accent = if (hasNotifPerm) EmeraldOk else AmberWarn,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Button(
                            onClick = {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ByteCyan,
                                contentColor = ObsidianBg,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("request_notification_permission_button"),
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Enable Push Notifications", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    SwitchRow("New YouTube Video Drops", settings.notifyNewVideos) { v ->
                        onUpdateSettings({ it.copy(notifyNewVideos = v) }, null)
                    }
                    SwitchRow("Auto-Post Schedule Reminders", settings.notifyAutoPost) { v ->
                        onUpdateSettings({ it.copy(notifyAutoPost = v) }, null)
                    }
                    SwitchRow("E-Book Download Alerts", settings.notifyEbooks) { v ->
                        onUpdateSettings({ it.copy(notifyEbooks = v) }, null)
                    }
                    SwitchRow("Upcoming Event Countdowns", settings.notifyEvents) { v ->
                        onUpdateSettings({ it.copy(notifyEvents = v) }, null)
                    }
                    SwitchRow("Instagram Cross-Post Alerts", settings.notifyInstagram) { v ->
                        onUpdateSettings({ it.copy(notifyInstagram = v) }, null)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = {
                                if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    val sent = NotificationHelper.showNotification(
                                        context = context,
                                        title = "Selva's Byte Code Alert",
                                        body = "Push notifications are live! Your video drops and events will alert right here.",
                                    )
                                    onShowMessage(
                                        if (sent) "Test notification sent! Check your shade."
                                        else "Notifications are turned off in system settings."
                                    )
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ByteCyan,
                                contentColor = ObsidianBg,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("send_test_notification_button"),
                        ) {
                            Text("Test Alert", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { ExternalLinks.openNotificationSettings(context) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, OutlineSubtle),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Icon(Icons.Rounded.Settings, null, tint = SlateMuted, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("System", color = IceWhite)
                        }
                    }
                }
            }
        }

        // Share App & APK File Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ElevatedCard,
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(EmeraldOk.copy(alpha = 0.16f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.Android,
                                contentDescription = null,
                                tint = EmeraldOk,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Share App & APK", style = MaterialTheme.typography.titleLarge, color = IceWhite)
                            Text(
                                text = "Send the APK file or live demo link",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            if (isExportingApk) return@Button
                            isExportingApk = true
                            scope.launch {
                                val res = ExternalLinks.shareAppApk(context)
                                isExportingApk = false
                                res.onFailure {
                                    onShowMessage("Could not share APK: ${it.localizedMessage ?: "error"}")
                                }
                            }
                        },
                        enabled = !isExportingApk,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldOk,
                            contentColor = ObsidianBg,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("share_apk_button"),
                    ) {
                        if (isExportingApk) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = ObsidianBg,
                                strokeWidth = 2.dp,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Preparing APK...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Rounded.Share, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Share APK File", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (isExportingApk) return@OutlinedButton
                                isExportingApk = true
                                scope.launch {
                                    val res = ExternalLinks.saveApkToDownloads(context)
                                    isExportingApk = false
                                    res.onSuccess { path ->
                                        onShowMessage("APK saved to $path")
                                    }.onFailure {
                                        onShowMessage("Could not save APK: ${it.localizedMessage ?: "error"}")
                                    }
                                }
                            },
                            enabled = !isExportingApk,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldOk.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_apk_button"),
                        ) {
                            Icon(Icons.Rounded.Download, null, tint = EmeraldOk, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save APK", color = IceWhite)
                        }

                        OutlinedButton(
                            onClick = { ExternalLinks.shareDemoLink(context) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ByteCyan.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_demo_link_button"),
                        ) {
                            Icon(Icons.Rounded.Link, null, tint = ByteCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share Link", color = IceWhite)
                        }
                    }
                }
            }
        }

        // Account & Sign Out Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ElevatedCard,
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ChannelAvatar(size = 46.dp, showGlowBorder = false)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userDisplayName.ifBlank { "Creator Account" },
                            style = MaterialTheme.typography.titleMedium,
                            color = IceWhite,
                        )
                        Text(
                            text = userEmail.ifBlank { "Signed in with Google" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted,
                        )
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, YouTubeCrimson.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("sign_out_button"),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Sign out",
                            tint = YouTubeCrimson,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Exit", color = IceWhite)
                    }
                }
            }
        }
    }
}
