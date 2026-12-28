package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ChannelEvent
import com.example.model.EventType
import com.example.model.UiState
import com.example.notifications.NotificationHelper
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ByteCyan
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.IceWhite
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.YouTubeCrimson
import com.example.util.DateTimeFmt
import com.example.util.ExternalLinks
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsScreen(
    eventsState: UiState<List<ChannelEvent>>,
    onSaveEvent: (ChannelEvent, onSaved: (String) -> Unit) -> Unit,
    onToggleReminder: (eventId: String, enabled: Boolean) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    var selectedType by remember { mutableStateOf("ALL") }
    var editingEvent by remember { mutableStateOf<ChannelEvent?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ObsidianBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingEvent = null
                    showEditor = true
                },
                containerColor = YouTubeCrimson,
                contentColor = IceWhite,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("events_add_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add upcoming event")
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
                Column {
                    Text(
                        text = "LIVE SCHEDULE",
                        style = MaterialTheme.typography.labelSmall,
                        color = YouTubeCrimson,
                    )
                    Text(
                        text = "Upcoming Events",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IceWhite,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Add livestreams, workshops, premieres & Q&A sessions with instant calendar export and push reminders.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted,
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val chips = listOf("ALL" to "All") + EventType.entries.map { it.name to it.label }
                    chips.forEach { (key, label) ->
                        FilterChip(
                            selected = selectedType == key,
                            onClick = { selectedType = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = YouTubeCrimson.copy(alpha = 0.22f),
                                selectedLabelColor = YouTubeCrimson,
                                containerColor = ElevatedCard,
                                labelColor = SlateMuted,
                            ),
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }
            }

            when (eventsState) {
                is UiState.Loading -> item { LoadingStateBox("Loading upcoming events...") }
                is UiState.Error -> item { ErrorStateCard(eventsState.message) }
                is UiState.Success -> {
                    val filtered = if (selectedType == "ALL") {
                        eventsState.data
                    } else {
                        eventsState.data.filter { it.eventType == selectedType }
                    }
                    if (filtered.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.CalendarMonth,
                                title = "No upcoming events yet",
                                subtitle = "Plan a Python Tamil live Q&A, workshop, or YouTube premiere countdown for your community.",
                                actionLabel = "Add Upcoming Event",
                                onAction = {
                                    editingEvent = null
                                    showEditor = true
                                },
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { event ->
                            EventCard(
                                event = event,
                                onToggleReminder = { next ->
                                    onToggleReminder(event.id, next)
                                    if (next) {
                                        val ok = NotificationHelper.scheduleReminder(
                                            context = context,
                                            requestKey = "event_${event.id}",
                                            title = "Live Event Starting: ${event.title}",
                                            body = event.description.ifBlank { "Join @selvasbytecode live now!" },
                                            triggerAtMillis = event.eventTimeMillis - 900_000L, // 15 min before
                                        )
                                        if (ok) onShowMessage("Reminder armed 15 minutes before start.")
                                    } else {
                                        NotificationHelper.cancelReminder(context, "event_${event.id}")
                                    }
                                },
                                onAddToCalendar = {
                                    val opened = ExternalLinks.addToCalendar(
                                        context = context,
                                        title = event.title,
                                        description = event.description,
                                        location = event.locationOrLink,
                                        startMillis = event.eventTimeMillis,
                                    )
                                    if (!opened) onShowMessage("No Calendar app found.")
                                },
                                onOpenLink = {
                                    val target = event.locationOrLink.ifBlank { ExternalLinks.YOUTUBE_CHANNEL }
                                    if (target.startsWith("http")) {
                                        ExternalLinks.openUrl(context, target)
                                    } else {
                                        ExternalLinks.openYouTubeChannel(context)
                                    }
                                },
                                onEdit = {
                                    editingEvent = event
                                    showEditor = true
                                },
                                onDelete = {
                                    NotificationHelper.cancelReminder(context, "event_${event.id}")
                                    onDeleteEvent(event.id)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        EventEditorSheet(
            initial = editingEvent,
            onDismiss = { showEditor = false },
            onSave = { event ->
                showEditor = false
                onSaveEvent(event) { savedId ->
                    if (event.reminderEnabled) {
                        val trigger = (event.eventTimeMillis - 900_000L)
                            .coerceAtLeast(System.currentTimeMillis() + 10_000L)
                        NotificationHelper.scheduleReminder(
                            context = context,
                            requestKey = "event_$savedId",
                            title = "Upcoming Event: ${event.title}",
                            body = event.description.ifBlank { "Tap to view @selvasbytecode event details." },
                            triggerAtMillis = trigger,
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun EventCard(
    event: ChannelEvent,
    onToggleReminder: (Boolean) -> Unit,
    onAddToCalendar: () -> Unit,
    onOpenLink: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val type = EventType.fromRaw(event.eventType)
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ElevatedCard,
        border = BorderStroke(1.dp, OutlineSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .background(YouTubeCrimson.copy(alpha = 0.16f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = DateTimeFmt.formatShortDate(event.eventTimeMillis),
                        style = MaterialTheme.typography.labelMedium,
                        color = YouTubeCrimson,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusBadge(type.label, ByteCyan)
                        StatusBadge(DateTimeFmt.countdownLabel(event.eventTimeMillis), YouTubeCrimson)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = IceWhite,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = DateTimeFmt.formatDateTime(event.eventTimeMillis),
                        style = MaterialTheme.typography.labelMedium,
                        color = SlateMuted,
                    )
                }
            }

            if (event.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = event.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onAddToCalendar,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, OutlineSubtle),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Icon(Icons.Rounded.EventAvailable, null, tint = ByteCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Calendar", color = IceWhite, maxLines = 1)
                }

                IconButton(onClick = { onToggleReminder(!event.reminderEnabled) }) {
                    Icon(
                        imageVector = if (event.reminderEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                        contentDescription = if (event.reminderEnabled) "Disable reminder" else "Enable reminder",
                        tint = if (event.reminderEnabled) EmeraldOk else SlateMuted,
                    )
                }
                IconButton(onClick = onOpenLink) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open event link", tint = ByteCyan)
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit event", tint = ByteCyan)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete event", tint = YouTubeCrimson)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventEditorSheet(
    initial: ChannelEvent?,
    onDismiss: () -> Unit,
    onSave: (ChannelEvent) -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var locationOrLink by remember {
        mutableStateOf(initial?.locationOrLink?.ifBlank { ExternalLinks.YOUTUBE_CHANNEL } ?: ExternalLinks.YOUTUBE_CHANNEL)
    }
    var eventType by remember {
        mutableStateOf(EventType.fromRaw(initial?.eventType ?: EventType.LIVE_STREAM.name))
    }
    var reminderEnabled by remember { mutableStateOf(initial?.reminderEnabled ?: true) }
    var eventTimeMillis by remember {
        mutableLongStateOf(
            initial?.eventTimeMillis?.takeIf { it > 0L }
                ?: (System.currentTimeMillis() + 172_800_000L)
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
                text = if (initial == null) "Add Upcoming Event" else "Edit Event",
                style = MaterialTheme.typography.headlineMedium,
                color = IceWhite,
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(100); validationError = null },
                label = { Text("Event Title") },
                placeholder = { Text("e.g., Live Python ByteCode Workshop") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("event_title_input"),
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it.take(600) },
                label = { Text("Details & Agenda") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = locationOrLink,
                onValueChange = { locationOrLink = it.take(300) },
                label = { Text("Stream URL or Location") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Text("Event Type", style = MaterialTheme.typography.labelLarge, color = SlateMuted)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                EventType.entries.forEach { et ->
                    FilterChip(
                        selected = eventType == et,
                        onClick = { eventType = et },
                        label = { Text(et.label) },
                        modifier = Modifier.height(48.dp),
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    val cal = Calendar.getInstance().apply { timeInMillis = eventTimeMillis }
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    val updated = Calendar.getInstance().apply {
                                        set(year, month, day, hour, minute, 0)
                                    }
                                    eventTimeMillis = updated.timeInMillis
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
                border = BorderStroke(1.dp, YouTubeCrimson.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Icon(Icons.Rounded.Schedule, null, tint = YouTubeCrimson, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Date & Time: ${DateTimeFmt.formatDateTime(eventTimeMillis)}", color = IceWhite)
            }

            SwitchRow("Send Push Notification Reminder", reminderEnabled) { reminderEnabled = it }

            if (!validationError.isNullOrBlank()) {
                Text(validationError.orEmpty(), color = YouTubeCrimson, style = MaterialTheme.typography.bodyMedium)
            }

            Button(
                onClick = {
                    if (title.trim().isEmpty()) {
                        validationError = "Please enter an event title."
                        return@Button
                    }
                    onSave(
                        ChannelEvent(
                            id = initial?.id.orEmpty(),
                            title = title.trim(),
                            description = description.trim(),
                            eventType = eventType.name,
                            eventTimeMillis = eventTimeMillis,
                            locationOrLink = locationOrLink.trim(),
                            reminderEnabled = reminderEnabled,
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = YouTubeCrimson, contentColor = IceWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_event_button"),
            ) {
                Text(if (initial == null) "Save Upcoming Event" else "Update Event", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}
