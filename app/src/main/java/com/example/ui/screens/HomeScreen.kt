package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScheduleSend
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.EbookCatalog
import com.example.model.ChannelEvent
import com.example.model.EbookDownload
import com.example.model.PostStatus
import com.example.model.UiState
import com.example.model.UserSettings
import com.example.model.VideoPost
import com.example.ui.components.ChannelAvatar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.thumbnailResForKey
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.ByteCyan
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.IceWhite
import com.example.ui.theme.InstagramPink
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.YouTubeCrimson
import com.example.util.DateTimeFmt
import com.example.util.ExternalLinks

@Composable
fun HomeScreen(
    userDisplayName: String,
    settingsState: UiState<UserSettings>,
    postsState: UiState<List<VideoPost>>,
    eventsState: UiState<List<ChannelEvent>>,
    downloadsState: UiState<List<EbookDownload>>,
    onNavigateStudio: () -> Unit,
    onNavigateEbooks: () -> Unit,
    onNavigateEvents: () -> Unit,
    onNavigateConnect: () -> Unit,
    onToggleSubscribed: (Boolean) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val settings = (settingsState as? UiState.Success)?.data ?: UserSettings()
    val posts = (postsState as? UiState.Success)?.data.orEmpty()
    val events = (eventsState as? UiState.Success)?.data.orEmpty()
    val downloads = (downloadsState as? UiState.Success)?.data.orEmpty()

    val scheduledCount = posts.count { it.status == PostStatus.SCHEDULED.name }
    val nextPost = posts.firstOrNull { it.status == PostStatus.SCHEDULED.name } ?: posts.firstOrNull()
    val now = System.currentTimeMillis()
    val upcomingEvents = events.filter { it.eventTimeMillis >= now - 3_600_000L }
    val nextEvent = upcomingEvents.firstOrNull() ?: events.firstOrNull()

    val previewBanner = if (LocalInspectionMode.current) painterResource(R.drawable.img_channel_banner) else null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Greeting Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CREATOR COMMAND HUB",
                        style = MaterialTheme.typography.labelSmall,
                        color = ByteCyan,
                    )
                    Text(
                        text = if (userDisplayName.isNotBlank()) "Welcome, $userDisplayName" else "Selva's Byte Code",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IceWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    onClick = onNavigateConnect,
                    shape = CircleShape,
                    color = ElevatedCard,
                    border = BorderStroke(1.dp, OutlineSubtle),
                    modifier = Modifier.testTag("home_notifications_button"),
                ) {
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = "Notification settings",
                            tint = if (settings.notifyNewVideos || settings.notifyEvents) ByteCyan else SlateMuted,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }

        // Hero Channel Banner + Overlapping Logo + Direct Subscribe CTA
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = ElevatedCard,
                border = BorderStroke(1.dp, OutlineSubtle),
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(146.dp),
                    ) {
                        AsyncImage(
                            model = R.drawable.img_channel_banner,
                            contentDescription = "Selva's Byte Code channel banner",
                            placeholder = previewBanner,
                            error = previewBanner,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to ObsidianBg.copy(alpha = 0.12f),
                                        1f to ElevatedCard,
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp),
                        ) {
                            StatusBadge(
                                label = "Official Channel",
                                accent = YouTubeCrimson,
                                icon = Icons.Rounded.PlayArrow,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .padding(horizontal = 18.dp)
                            .offset(y = (-34).dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            ChannelAvatar(size = 76.dp)
                            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.channel_display_name),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = IceWhite,
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = "Verified channel",
                                        tint = ByteCyan,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.channel_handle),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ByteCyan,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.channel_tagline),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted,
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = {
                                    onToggleSubscribed(true)
                                    val opened = ExternalLinks.openYouTubeSubscribe(context)
                                    if (!opened) {
                                        onShowMessage("Could not open YouTube link.")
                                    } else {
                                        onShowMessage("Opening @selvasbytecode subscribe page on YouTube.")
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (settings.subscribedYouTube) EmeraldOk else YouTubeCrimson,
                                    contentColor = if (settings.subscribedYouTube) ObsidianBg else IceWhite,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_subscribe_button"),
                            ) {
                                Icon(
                                    imageVector = if (settings.subscribedYouTube) Icons.Rounded.CheckCircle else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (settings.subscribedYouTube) "Subscribed" else "Subscribe",
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            OutlinedButton(
                                onClick = { ExternalLinks.openYouTubeChannel(context) },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, OutlineSubtle),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = IceWhite),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("home_open_channel_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = "Open channel",
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Channel")
                            }
                        }
                    }

                    // Compact Quick Links Strip inside card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = (-16).dp)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        QuickLinkChip(Icons.Rounded.VideoLibrary, "Videos") {
                            ExternalLinks.openYouTubeVideos(context)
                        }
                        QuickLinkChip(Icons.Rounded.PlayArrow, "Shorts") {
                            ExternalLinks.openYouTubeShorts(context)
                        }
                        QuickLinkChip(Icons.Rounded.ScheduleSend, "YT Studio") {
                            ExternalLinks.openYouTubeStudio(context)
                        }
                        QuickLinkChip(Icons.Rounded.Share, "Instagram") {
                            if (settings.instagramConnected && settings.instagramHandle.isNotBlank()) {
                                ExternalLinks.openInstagramProfile(context, settings.instagramHandle)
                            } else {
                                onNavigateConnect()
                            }
                        }
                    }
                }
            }
        }

        // Status Overview 2x2 Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricTile(
                        title = "Auto-Post Queue",
                        value = "$scheduledCount",
                        caption = "scheduled videos",
                        accent = ByteCyan,
                        icon = Icons.Rounded.ScheduleSend,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateStudio,
                    )
                    MetricTile(
                        title = "Upcoming Events",
                        value = "${upcomingEvents.size}",
                        caption = "live & workshops",
                        accent = YouTubeCrimson,
                        icon = Icons.Rounded.CalendarMonth,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateEvents,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricTile(
                        title = "E-Books Saved",
                        value = "${downloads.size}",
                        caption = "of ${EbookCatalog.items.size} PDF guides",
                        accent = EmeraldOk,
                        icon = Icons.Rounded.MenuBook,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateEbooks,
                    )
                    MetricTile(
                        title = "Instagram Sync",
                        value = if (settings.instagramConnected && settings.instagramHandle.isNotBlank()) {
                            "@${settings.instagramHandle.take(10)}"
                        } else {
                            "Link IG"
                        },
                        caption = if (settings.instagramConnected) "connected" else "tap to connect",
                        accent = InstagramPink,
                        icon = Icons.Rounded.Link,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateConnect,
                    )
                }
            }
        }

        // Next Scheduled Auto-Post Preview
        item {
            SectionHeader(
                title = "Auto-Post Spotlight",
                subtitle = "Keep your upload streak active",
                actionLabel = "Open Studio",
                onActionClick = onNavigateStudio,
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (nextPost != null) {
                Surface(
                    onClick = onNavigateStudio,
                    shape = RoundedCornerShape(20.dp),
                    color = ElevatedCard,
                    border = BorderStroke(1.dp, OutlineSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        val thumbRes = thumbnailResForKey(nextPost.thumbnailKey)
                        val thumbPreview = if (LocalInspectionMode.current) painterResource(thumbRes) else null
                        AsyncImage(
                            model = thumbRes,
                            contentDescription = nextPost.title,
                            placeholder = thumbPreview,
                            error = thumbPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(14.dp)),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            val status = PostStatus.fromRaw(nextPost.status)
                            StatusBadge(
                                label = status.label,
                                accent = when (status) {
                                    PostStatus.PUBLISHED -> EmeraldOk
                                    PostStatus.SCHEDULED -> ByteCyan
                                    PostStatus.DRAFT -> AmberWarn
                                },
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = nextPost.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = IceWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = DateTimeFmt.formatDateTime(nextPost.scheduledAtMillis),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted,
                            )
                        }
                    }
                }
            } else {
                Surface(
                    onClick = onNavigateStudio,
                    shape = RoundedCornerShape(20.dp),
                    color = ElevatedCard,
                    border = BorderStroke(1.dp, ByteCyan.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.ScheduleSend, null, tint = ByteCyan, modifier = Modifier.size(28.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Schedule your next YouTube video", style = MaterialTheme.typography.titleMedium, color = IceWhite)
                            Text("Draft titles, tags, Instagram captions & local publish alerts.", style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                        }
                    }
                }
            }
        }

        // Upcoming Event Preview
        item {
            SectionHeader(
                title = "Next Live Event",
                subtitle = "Plan streams, premieres & workshops",
                actionLabel = "View Events",
                onActionClick = onNavigateEvents,
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (nextEvent != null) {
                Surface(
                    onClick = onNavigateEvents,
                    shape = RoundedCornerShape(20.dp),
                    color = ElevatedCard,
                    border = BorderStroke(1.dp, OutlineSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .background(YouTubeCrimson.copy(alpha = 0.16f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = DateTimeFmt.formatShortDate(nextEvent.eventTimeMillis),
                                style = MaterialTheme.typography.labelMedium,
                                color = YouTubeCrimson,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            StatusBadge(
                                label = DateTimeFmt.countdownLabel(nextEvent.eventTimeMillis),
                                accent = YouTubeCrimson,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = nextEvent.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = IceWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = DateTimeFmt.formatDateTime(nextEvent.eventTimeMillis),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted,
                            )
                        }
                    }
                }
            } else {
                Surface(
                    onClick = onNavigateEvents,
                    shape = RoundedCornerShape(20.dp),
                    color = ElevatedCard,
                    border = BorderStroke(1.dp, YouTubeCrimson.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, null, tint = YouTubeCrimson, modifier = Modifier.size(28.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Add an upcoming event", style = MaterialTheme.typography.titleMedium, color = IceWhite)
                            Text("Set live reminders and export straight to Android Calendar.", style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                        }
                    }
                }
            }
        }

        // Featured E-Books Row
        item {
            SectionHeader(
                title = "Free Coding E-Books",
                subtitle = "Offline PDF handbooks from the channel",
                actionLabel = "All E-Books",
                onActionClick = onNavigateEbooks,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                EbookCatalog.items.take(3).forEach { book ->
                    val coverRes = thumbnailResForKey(book.coverKey)
                    val coverPreview = if (LocalInspectionMode.current) painterResource(coverRes) else null
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ElevatedCard,
                        border = BorderStroke(1.dp, OutlineSubtle),
                        modifier = Modifier
                            .width(156.dp)
                            .clickable(onClick = onNavigateEbooks),
                    ) {
                        Column {
                            AsyncImage(
                                model = coverRes,
                                contentDescription = book.title,
                                placeholder = coverPreview,
                                error = coverPreview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 3f),
                            )
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = book.level.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ByteCyan,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = book.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IceWhite,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickLinkChip(icon: ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = ObsidianBg.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, OutlineSubtle),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, contentDescription = null, tint = ByteCyan, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = IceWhite)
        }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    caption: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = ElevatedCard,
        border = BorderStroke(1.dp, OutlineSubtle),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = IceWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.bodyMedium,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
