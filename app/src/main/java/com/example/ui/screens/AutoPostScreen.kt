package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScheduleSend
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.PostCategory
import com.example.model.PostStatus
import com.example.model.UiState
import com.example.model.UserSettings
import com.example.model.VideoPost
import com.example.notifications.NotificationHelper
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.StatusBadge
import com.example.ui.components.thumbnailResForKey
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.ByteCyan
import com.example.ui.theme.DeepNavySurface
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
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoPostScreen(
    postsState: UiState<List<VideoPost>>,
    settings: UserSettings,
    onSavePost: (VideoPost, onSaved: (String) -> Unit) -> Unit,
    onUpdateStatus: (postId: String, status: String, label: String) -> Unit,
    onDeletePost: (String) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf("ALL") }
    var editingPost by remember { mutableStateOf<VideoPost?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var pickedPreviewUri by remember { mutableStateOf<Uri?>(null) }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedPreviewUri = uri
            onShowMessage("Local cover preview attached.")
        }
    }

    Scaffold(
        containerColor = ObsidianBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingPost = null
                    pickedPreviewUri = null
                    showEditor = true
                },
                containerColor = ByteCyan,
                contentColor = ObsidianBg,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("studio_add_post_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Schedule new video")
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AUTO-POST STUDIO",
                            style = MaterialTheme.typography.labelSmall,
                            color = ByteCyan,
                        )
                        Text(
                            text = "Video Queue & Scheduler",
                            style = MaterialTheme.typography.headlineMedium,
                            color = IceWhite,
                        )
                    }
                    OutlinedButton(
                        onClick = { ExternalLinks.openYouTubeStudio(context) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, YouTubeCrimson.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = IceWhite),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("open_youtube_studio_button"),
                    ) {
                        Icon(Icons.Rounded.RocketLaunch, null, tint = YouTubeCrimson, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("YT Studio")
                    }
                }
            }

            // Honest automation scope card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ByteCyan.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, ByteCyan.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            Icons.Rounded.Info,
                            contentDescription = null,
                            tint = ByteCyan,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Scheduled posts trigger automated local publish reminders, copy-ready Instagram captions, and one-tap YouTube Studio launch. Direct unattended video upload requires a server-side YouTube Data API OAuth setup.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted,
                        )
                    }
                }
            }

            // Filter Chips
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("ALL" to "All", "SCHEDULED" to "Scheduled", "DRAFT" to "Drafts", "PUBLISHED" to "Published")
                        .forEach { (key, label) ->
                            FilterChip(
                                selected = selectedFilter == key,
                                onClick = { selectedFilter = key },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ByteCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = ByteCyan,
                                    containerColor = ElevatedCard,
                                    labelColor = SlateMuted,
                                ),
                                modifier = Modifier.height(48.dp),
                            )
                        }
                }
            }

            when (postsState) {
                is UiState.Loading -> item { LoadingStateBox("Loading video queue...") }
                is UiState.Error -> item { ErrorStateCard(postsState.message) }
                is UiState.Success -> {
                    val filtered = if (selectedFilter == "ALL") {
                        postsState.data
                    } else {
                        postsState.data.filter { it.status == selectedFilter }
                    }
                    if (filtered.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.ScheduleSend,
                                title = "No videos in this view yet",
                                subtitle = "Plan your next @selvasbytecode tutorial with tags, thumbnail, scheduled time, and Instagram cross-post kit.",
                                actionLabel = "Schedule First Video",
                                onAction = {
                                    editingPost = null
                                    showEditor = true
                                },
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { post ->
                            VideoPostCard(
                                post = post,
                                igHashtags = settings.igDefaultHashtags,
                                onEdit = {
                                    editingPost = post
                                    showEditor = true
                                },
                                onPublishNow = {
                                    onUpdateStatus(post.id, PostStatus.PUBLISHED.name, "Published")
                                    NotificationHelper.cancelReminder(context, "post_${post.id}")
                                    if (post.notifySubscribers) {
                                        NotificationHelper.showNotification(
                                            context = context,
                                            title = "Published on @selvasbytecode",
                                            body = "${post.title} is ready! Open YouTube Studio to finalize & share.",
                                        )
                                    }
                                },
                                onCopyIgCaption = {
                                    val tagsText = post.tags.joinToString(" ") { "#$it" }
                                    val caption = "${post.title}\n\n${post.description}\n\nWatch on YouTube: ${ExternalLinks.YOUTUBE_CHANNEL}\n$tagsText ${settings.igDefaultHashtags}".trim()
                                    ExternalLinks.copyToClipboard(context, "Instagram Caption", caption)
                                    onShowMessage("Instagram caption copied to clipboard.")
                                },
                                onOpenStudio = { ExternalLinks.openYouTubeStudio(context) },
                                onDelete = {
                                    NotificationHelper.cancelReminder(context, "post_${post.id}")
                                    onDeletePost(post.id)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        VideoPostEditorSheet(
            initial = editingPost,
            pickedPreviewUri = pickedPreviewUri,
            onPickCover = {
                mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onDismiss = { showEditor = false },
            onSave = { post ->
                showEditor = false
                onSavePost(post) { savedId ->
                    if (post.status == PostStatus.SCHEDULED.name && post.notifySubscribers) {
                        val scheduled = NotificationHelper.scheduleReminder(
                            context = context,
                            requestKey = "post_$savedId",
                            title = "Time to publish: ${post.title}",
                            body = "Tap to launch @selvasbytecode Studio and publish your scheduled video.",
                            triggerAtMillis = post.scheduledAtMillis,
                        )
                        if (scheduled) {
                            onShowMessage("Scheduled + local publish reminder armed.")
                        }
                    }
                }
            },
        )
    }
}

@Composable
private fun VideoPostCard(
    post: VideoPost,
    igHashtags: String,
    onEdit: () -> Unit,
    onPublishNow: () -> Unit,
    onCopyIgCaption: () -> Unit,
    onOpenStudio: () -> Unit,
    onDelete: () -> Unit,
) {
    val status = PostStatus.fromRaw(post.status)
    val category = PostCategory.fromRaw(post.category)
    val statusAccent = when (status) {
        PostStatus.PUBLISHED -> EmeraldOk
        PostStatus.SCHEDULED -> ByteCyan
        PostStatus.DRAFT -> AmberWarn
    }
    val thumbRes = thumbnailResForKey(post.thumbnailKey)
    val preview = if (LocalInspectionMode.current) painterResource(thumbRes) else null

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ElevatedCard,
        border = BorderStroke(1.dp, OutlineSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                AsyncImage(
                    model = thumbRes,
                    contentDescription = post.title,
                    placeholder = preview,
                    error = preview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(14.dp)),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusBadge(status.label, statusAccent)
                        StatusBadge(category.label, SlateMuted)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = post.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = IceWhite,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.Schedule, null, tint = ByteCyan, modifier = Modifier.size(14.dp))
                        Text(
                            text = DateTimeFmt.formatDateTime(post.scheduledAtMillis),
                            style = MaterialTheme.typography.labelMedium,
                            color = SlateMuted,
                        )
                    }
                }
            }

            if (post.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = post.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (post.crosspostInstagram) {
                    StatusBadge("IG Cross-post", InstagramPink)
                }
                if (post.notifySubscribers) {
                    StatusBadge("Alert On", EmeraldOk, Icons.Rounded.NotificationsActive)
                }
                if (post.tags.isNotEmpty()) {
                    Text(
                        text = post.tags.take(3).joinToString(" ") { "#$it" },
                        style = MaterialTheme.typography.labelSmall,
                        color = ByteCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (status != PostStatus.PUBLISHED) {
                    Button(
                        onClick = onPublishNow,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldOk,
                            contentColor = ObsidianBg,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Publish", maxLines = 1, fontWeight = FontWeight.Bold)
                    }
                } else {
                    OutlinedButton(
                        onClick = onOpenStudio,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, YouTubeCrimson.copy(alpha = 0.6f)),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Text("Open Studio", color = IceWhite, maxLines = 1)
                    }
                }

                IconButton(onClick = onCopyIgCaption) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Instagram caption", tint = InstagramPink)
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit video post", tint = ByteCyan)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete video post", tint = YouTubeCrimson)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VideoPostEditorSheet(
    initial: VideoPost?,
    pickedPreviewUri: Uri?,
    onPickCover: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (VideoPost) -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var tagsRaw by remember { mutableStateOf(initial?.tags?.joinToString(", ").orEmpty()) }
    var category by remember { mutableStateOf(PostCategory.fromRaw(initial?.category ?: PostCategory.PYTHON_TAMIL.name)) }
    var status by remember { mutableStateOf(PostStatus.fromRaw(initial?.status ?: PostStatus.SCHEDULED.name)) }
    var thumbnailKey by remember { mutableStateOf(initial?.thumbnailKey?.ifBlank { "banner" } ?: "banner") }
    var crosspostIg by remember { mutableStateOf(initial?.crosspostInstagram ?: true) }
    var notifySubs by remember { mutableStateOf(initial?.notifySubscribers ?: true) }
    var scheduledMillis by remember {
        mutableLongStateOf(
            initial?.scheduledAtMillis?.takeIf { it > 0L }
                ?: (System.currentTimeMillis() + 86_400_000L)
        )
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DeepNavySurface,
        contentColor = IceWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (initial == null) "Schedule YouTube Video" else "Edit Scheduled Video",
                style = MaterialTheme.typography.headlineMedium,
                color = IceWhite,
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(120); validationError = null },
                label = { Text("Video Title") },
                placeholder = { Text("e.g., Python Functions Explained in Tamil") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("post_title_input"),
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it.take(1000) },
                label = { Text("Description & Summary") },
                minLines = 3,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = tagsRaw,
                onValueChange = { tagsRaw = it },
                label = { Text("Tags (comma separated, max 10)") },
                placeholder = { Text("python, tamil, bytecode") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Text("Category", style = MaterialTheme.typography.labelLarge, color = SlateMuted)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PostCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label) },
                        modifier = Modifier.height(48.dp),
                    )
                }
            }

            Text("Status", style = MaterialTheme.typography.labelLarge, color = SlateMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PostStatus.entries.forEach { st ->
                    FilterChip(
                        selected = status == st,
                        onClick = { status = st },
                        label = { Text(st.label) },
                        modifier = Modifier.height(48.dp),
                    )
                }
            }

            Text("Thumbnail Style", style = MaterialTheme.typography.labelLarge, color = SlateMuted)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf("banner" to "Studio", "python" to "Python", "algo" to "Graph").forEach { (key, label) ->
                    val selected = thumbnailKey == key
                    Surface(
                        onClick = { thumbnailKey = key },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) ByteCyan.copy(alpha = 0.2f) else ElevatedCard,
                        border = BorderStroke(1.dp, if (selected) ByteCyan else OutlineSubtle),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(label, color = if (selected) ByteCyan else IceWhite)
                        }
                    }
                }
                IconButton(onClick = onPickCover) {
                    Icon(Icons.Rounded.Image, contentDescription = "Pick local cover preview", tint = ByteCyan)
                }
            }

            if (pickedPreviewUri != null) {
                AsyncImage(
                    model = pickedPreviewUri,
                    contentDescription = "Selected cover preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(14.dp)),
                )
            }

            // Date & Time Picker row
            OutlinedButton(
                onClick = {
                    val cal = Calendar.getInstance().apply { timeInMillis = scheduledMillis }
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    val updated = Calendar.getInstance().apply {
                                        set(year, month, day, hour, minute, 0)
                                    }
                                    scheduledMillis = updated.timeInMillis
                                },
                                cal.get(Calendar.HOUR_OF_DAY),
                                cal.get(Calendar.MINUTE),
                                false,
                            ).show()
                        },
                        cal.get(Calendar.YEAR),
                        cal.get(Calendar.MONTH),
                        cal.get(Calendar.DAY_OF_MONTH),
                    ).show()
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ByteCyan.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Icon(Icons.Rounded.Schedule, null, tint = ByteCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Schedule: ${DateTimeFmt.formatDateTime(scheduledMillis)}", color = IceWhite)
            }

            SwitchRow("Prepare Instagram Cross-Post Caption", crosspostIg) { crosspostIg = it }
            SwitchRow("Arm Local Push Publish Reminder", notifySubs) { notifySubs = it }

            if (!validationError.isNullOrBlank()) {
                Text(validationError.orEmpty(), color = YouTubeCrimson, style = MaterialTheme.typography.bodyMedium)
            }

            Button(
                onClick = {
                    if (title.trim().isEmpty()) {
                        validationError = "Please enter a video title."
                        return@Button
                    }
                    val parsedTags = tagsRaw.split(",")
                        .map { it.trim().removePrefix("#").take(40) }
                        .filter { it.isNotEmpty() }
                        .distinct()
                        .take(10)
                    onSave(
                        VideoPost(
                            id = initial?.id.orEmpty(),
                            title = title.trim(),
                            description = description.trim(),
                            category = category.name,
                            status = status.name,
                            scheduledAtMillis = scheduledMillis,
                            tags = parsedTags,
                            crosspostInstagram = crosspostIg,
                            notifySubscribers = notifySubs,
                            thumbnailKey = thumbnailKey,
                            youtubeUrl = initial?.youtubeUrl.orEmpty(),
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ByteCyan, contentColor = ObsidianBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_video_post_button"),
            ) {
                Text(if (initial == null) "Save to Auto-Post Queue" else "Update Schedule", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}

@Composable
fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = IceWhite, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBg,
                checkedTrackColor = ByteCyan,
                uncheckedTrackColor = ElevatedCard,
                uncheckedBorderColor = OutlineSubtle,
            ),
        )
    }
}
