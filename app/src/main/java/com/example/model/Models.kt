package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class PostCategory(val label: String) {
    PYTHON_TAMIL("Python Tamil"),
    DATA_STRUCTURES("DSA"),
    SHORTS("Shorts"),
    WEB_DEV("Web Dev"),
    TECH_UPDATE("Tech Update");

    companion object {
        fun fromRaw(raw: String): PostCategory =
            entries.firstOrNull { it.name == raw } ?: PYTHON_TAMIL
    }
}

enum class PostStatus(val label: String) {
    DRAFT("Draft"),
    SCHEDULED("Scheduled"),
    PUBLISHED("Published");

    companion object {
        fun fromRaw(raw: String): PostStatus =
            entries.firstOrNull { it.name == raw } ?: DRAFT
    }
}

enum class EventType(val label: String) {
    LIVE_STREAM("Live Stream"),
    WORKSHOP("Workshop"),
    PREMIERE("Premiere"),
    Q_AND_A("Q&A");

    companion object {
        fun fromRaw(raw: String): EventType =
            entries.firstOrNull { it.name == raw } ?: LIVE_STREAM
    }
}

@Keep
@IgnoreExtraProperties
data class UserSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subscribedYouTube: Boolean = false,
    val instagramConnected: Boolean = false,
    val instagramHandle: String = "",
    val igAutoReel: Boolean = true,
    val igAutoStory: Boolean = true,
    val igDefaultHashtags: String = "#selvasbytecode #python #tamilcoding #bytecode",
    val notifyNewVideos: Boolean = true,
    val notifyAutoPost: Boolean = true,
    val notifyEbooks: Boolean = true,
    val notifyEvents: Boolean = true,
    val notifyInstagram: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VideoPost(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = PostCategory.PYTHON_TAMIL.name,
    val status: String = PostStatus.SCHEDULED.name,
    val scheduledAtMillis: Long = 0L,
    val tags: List<String> = emptyList(),
    val crosspostInstagram: Boolean = true,
    val notifySubscribers: Boolean = true,
    val thumbnailKey: String = "banner",
    val youtubeUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChannelEvent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val eventType: String = EventType.LIVE_STREAM.name,
    val eventTimeMillis: Long = 0L,
    val locationOrLink: String = "",
    val reminderEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class EbookDownload(
    @DocumentId val id: String = "",
    val userId: String = "",
    val ebookKey: String = "",
    val title: String = "",
    val downloadCount: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class EbookItem(
    val key: String,
    val title: String,
    val subtitle: String,
    val author: String,
    val level: String,
    val pagesLabel: String,
    val coverKey: String,
    val fileName: String,
    val summary: String,
    val chapters: List<EbookChapter>,
)

data class EbookChapter(
    val number: Int,
    val title: String,
    val keyPoint: String,
    val codeSnippet: String,
)
