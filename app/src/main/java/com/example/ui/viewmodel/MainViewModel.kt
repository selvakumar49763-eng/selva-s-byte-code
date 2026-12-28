package com.example.ui.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SelvaRepository
import com.example.data.friendlyFirestoreMessage
import com.example.model.ChannelEvent
import com.example.model.EbookDownload
import com.example.model.UiState
import com.example.model.UserSettings
import com.example.model.VideoPost
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: SelvaRepository,
    val currentUserId: String,
) : ViewModel() {

    val settingsState: StateFlow<UiState<UserSettings>> = repository.observeSettings(currentUserId)
        .map<UserSettings, UiState<UserSettings>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = unwrapFirestoreException(error)
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Failed observing settings", root)
            emit(UiState.Error(friendlyFirestoreMessage(root)))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    val postsState: StateFlow<UiState<List<VideoPost>>> = repository.observeVideoPosts(currentUserId)
        .map<List<VideoPost>, UiState<List<VideoPost>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = unwrapFirestoreException(error)
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Failed observing video posts", root)
            emit(UiState.Error(friendlyFirestoreMessage(root)))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    val eventsState: StateFlow<UiState<List<ChannelEvent>>> = repository.observeEvents(currentUserId)
        .map<List<ChannelEvent>, UiState<List<ChannelEvent>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = unwrapFirestoreException(error)
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Failed observing events", root)
            emit(UiState.Error(friendlyFirestoreMessage(root)))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    val downloadsState: StateFlow<UiState<List<EbookDownload>>> =
        repository.observeEbookDownloads(currentUserId)
            .map<List<EbookDownload>, UiState<List<EbookDownload>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreException(error)
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Failed observing downloads", root)
                emit(UiState.Error(friendlyFirestoreMessage(root)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading,
            )

    private val _downloadedUris = MutableStateFlow<Map<String, Uri>>(emptyMap())
    val downloadedUris: StateFlow<Map<String, Uri>> = _downloadedUris.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(message: String) {
        _feedbackMessage.value = message
    }

    fun registerSavedPdfUri(ebookKey: String, uri: Uri) {
        _downloadedUris.update { it + (ebookKey to uri) }
    }

    private fun currentSettings(): UserSettings =
        (settingsState.value as? UiState.Success)?.data ?: UserSettings(userId = currentUserId)

    fun saveSettingsMutation(
        transform: (UserSettings) -> UserSettings,
        successMessage: String? = null,
    ) {
        val next = transform(currentSettings())
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveSettings(
                userId = currentUserId,
                subscribedYouTube = next.subscribedYouTube,
                instagramConnected = next.instagramConnected,
                instagramHandle = next.instagramHandle,
                igAutoReel = next.igAutoReel,
                igAutoStory = next.igAutoStory,
                igDefaultHashtags = next.igDefaultHashtags,
                notifyNewVideos = next.notifyNewVideos,
                notifyAutoPost = next.notifyAutoPost,
                notifyEbooks = next.notifyEbooks,
                notifyEvents = next.notifyEvents,
                notifyInstagram = next.notifyInstagram,
            )
            _isBusy.value = false
            result.onSuccess {
                if (!successMessage.isNullOrBlank()) _feedbackMessage.value = successMessage
            }.onFailure { err ->
                _feedbackMessage.value = friendlyFirestoreMessage(err)
            }
        }
    }

    fun saveVideoPost(
        post: VideoPost,
        onSaved: (String) -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveVideoPost(currentUserId, post)
            _isBusy.value = false
            result.onSuccess { savedId ->
                _feedbackMessage.value = if (post.id.isBlank()) {
                    "Video added to Auto-Post queue."
                } else {
                    "Video schedule updated."
                }
                onSaved(savedId)
            }.onFailure { err ->
                _feedbackMessage.value = friendlyFirestoreMessage(err)
            }
        }
    }

    fun updateVideoPostStatus(postId: String, status: String, label: String) {
        viewModelScope.launch {
            val result = repository.updateVideoPostStatus(currentUserId, postId, status)
            result.onSuccess {
                _feedbackMessage.value = "Marked as $label."
            }.onFailure { err ->
                _feedbackMessage.value = friendlyFirestoreMessage(err)
            }
        }
    }

    fun deleteVideoPost(postId: String) {
        viewModelScope.launch {
            val result = repository.deleteVideoPost(currentUserId, postId)
            result.onSuccess {
                _feedbackMessage.value = "Scheduled video removed."
            }.onFailure { err ->
                _feedbackMessage.value = friendlyFirestoreMessage(err)
            }
        }
    }

    fun saveEvent(
        event: ChannelEvent,
        onSaved: (String) -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveEvent(currentUserId, event)
            _isBusy.value = false
            result.onSuccess { savedId ->
                _feedbackMessage.value = if (event.id.isBlank()) {
                    "Upcoming event added."
                } else {
                    "Event updated."
                }
                onSaved(savedId)
            }.onFailure { err ->
                _feedbackMessage.value = friendlyFirestoreMessage(err)
            }
        }
    }

    fun toggleEventReminder(eventId: String, enabled: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleEventReminder(currentUserId, eventId, enabled)
            result.onSuccess {
                _feedbackMessage.value = if (enabled) "Reminder enabled." else "Reminder muted."
            }.onFailure { err ->
                _feedbackMessage.value = friendlyFirestoreMessage(err)
            }
        }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            val result = repository.deleteEvent(currentUserId, eventId)
            result.onSuccess {
                _feedbackMessage.value = "Event deleted."
            }.onFailure { err ->
                _feedbackMessage.value = friendlyFirestoreMessage(err)
            }
        }
    }

    fun recordEbookDownload(ebookKey: String, title: String) {
        viewModelScope.launch {
            val result = repository.recordEbookDownload(currentUserId, ebookKey, title)
            result.onFailure { err ->
                Log.w(TAG, "Failed recording ebook download", err)
            }
        }
    }

    private fun unwrapFirestoreException(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
