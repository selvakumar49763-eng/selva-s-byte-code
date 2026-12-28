package com.example.data

import android.content.Context
import com.example.R
import com.example.model.ChannelEvent
import com.example.model.EbookDownload
import com.example.model.UserSettings
import com.example.model.VideoPost
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class SelvaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing cloud data.")

    private fun verifyMatchingUser(userId: String) {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in account changed; refusing cross-user operation." }
    }

    private fun userDoc(userId: String) = db.collection("users").document(userId)

    // --- SETTINGS (YouTube Subscribe, Instagram Link, Push Prefs) ---

    fun observeSettings(userId: String): Flow<UserSettings> = flow {
        val path = "users/$userId/profile/settings"
        emitAll(
            userDoc(userId).collection("profile").document("settings")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserSettings::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: UserSettings(userId = userId)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveSettings(
        userId: String,
        subscribedYouTube: Boolean,
        instagramConnected: Boolean,
        instagramHandle: String,
        igAutoReel: Boolean,
        igAutoStory: Boolean,
        igDefaultHashtags: String,
        notifyNewVideos: Boolean,
        notifyAutoPost: Boolean,
        notifyEbooks: Boolean,
        notifyEvents: Boolean,
        notifyInstagram: Boolean,
    ): Result<Unit> {
        val path = "users/$userId/profile/settings"
        return try {
            verifyMatchingUser(userId)
            val cleanHandle = instagramHandle.trim().removePrefix("@").take(40)
            val cleanTags = igDefaultHashtags.trim().take(200)
            val docRef = userDoc(userId).collection("profile").document("settings")
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val createPayload = mapOf(
                    "userId" to userId,
                    "subscribedYouTube" to subscribedYouTube,
                    "instagramConnected" to instagramConnected,
                    "instagramHandle" to cleanHandle,
                    "igAutoReel" to igAutoReel,
                    "igAutoStory" to igAutoStory,
                    "igDefaultHashtags" to cleanTags,
                    "notifyNewVideos" to notifyNewVideos,
                    "notifyAutoPost" to notifyAutoPost,
                    "notifyEbooks" to notifyEbooks,
                    "notifyEvents" to notifyEvents,
                    "notifyInstagram" to notifyInstagram,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "subscribedYouTube" to subscribedYouTube,
                    "instagramConnected" to instagramConnected,
                    "instagramHandle" to cleanHandle,
                    "igAutoReel" to igAutoReel,
                    "igAutoStory" to igAutoStory,
                    "igDefaultHashtags" to cleanTags,
                    "notifyNewVideos" to notifyNewVideos,
                    "notifyAutoPost" to notifyAutoPost,
                    "notifyEbooks" to notifyEbooks,
                    "notifyEvents" to notifyEvents,
                    "notifyInstagram" to notifyInstagram,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- VIDEO POSTS (Auto-Post Studio) ---

    fun observeVideoPosts(userId: String): Flow<List<VideoPost>> = flow {
        val path = "users/$userId/video_posts"
        emitAll(
            userDoc(userId).collection("video_posts")
                .orderBy("scheduledAtMillis", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        VideoPost::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveVideoPost(userId: String, post: VideoPost): Result<String> {
        val postId = post.id.ifBlank { "post_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
        val path = "users/$userId/video_posts/$postId"
        return try {
            verifyMatchingUser(userId)
            val cleanTitle = post.title.trim().take(120)
            require(cleanTitle.isNotEmpty()) { "Video title is required." }
            val cleanDesc = post.description.trim().take(1000)
            val cleanTags = post.tags
                .map { it.trim().removePrefix("#").take(40) }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(10)
            val cleanThumb = if (post.thumbnailKey in setOf("banner", "python", "algo")) {
                post.thumbnailKey
            } else {
                "banner"
            }
            val cleanUrl = post.youtubeUrl.trim().take(300).takeIf { it.isNotEmpty() }
            val docRef = userDoc(userId).collection("video_posts").document(postId)

            if (post.id.isBlank()) {
                val payload = buildMap<String, Any> {
                    put("userId", userId)
                    put("title", cleanTitle)
                    put("description", cleanDesc)
                    put("category", post.category)
                    put("status", post.status)
                    put("scheduledAtMillis", post.scheduledAtMillis.coerceAtLeast(0L))
                    put("tags", cleanTags)
                    put("crosspostInstagram", post.crosspostInstagram)
                    put("notifySubscribers", post.notifySubscribers)
                    put("thumbnailKey", cleanThumb)
                    if (cleanUrl != null) put("youtubeUrl", cleanUrl)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            } else {
                val payload = buildMap<String, Any> {
                    put("title", cleanTitle)
                    put("description", cleanDesc)
                    put("category", post.category)
                    put("status", post.status)
                    put("scheduledAtMillis", post.scheduledAtMillis.coerceAtLeast(0L))
                    put("tags", cleanTags)
                    put("crosspostInstagram", post.crosspostInstagram)
                    put("notifySubscribers", post.notifySubscribers)
                    put("thumbnailKey", cleanThumb)
                    if (cleanUrl != null) put("youtubeUrl", cleanUrl)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(payload).await()
            }
            Result.success(postId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateVideoPostStatus(userId: String, postId: String, status: String): Result<Unit> {
        val path = "users/$userId/video_posts/$postId"
        return try {
            verifyMatchingUser(userId)
            require(postId.isNotBlank()) { "Post ID required." }
            userDoc(userId).collection("video_posts").document(postId)
                .update(
                    mapOf(
                        "status" to status,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteVideoPost(userId: String, postId: String): Result<Unit> {
        val path = "users/$userId/video_posts/$postId"
        return try {
            verifyMatchingUser(userId)
            userDoc(userId).collection("video_posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- UPCOMING EVENTS ---

    fun observeEvents(userId: String): Flow<List<ChannelEvent>> = flow {
        val path = "users/$userId/events"
        emitAll(
            userDoc(userId).collection("events")
                .orderBy("eventTimeMillis", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChannelEvent::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveEvent(userId: String, event: ChannelEvent): Result<String> {
        val eventId = event.id.ifBlank { "evt_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
        val path = "users/$userId/events/$eventId"
        return try {
            verifyMatchingUser(userId)
            val cleanTitle = event.title.trim().take(100)
            require(cleanTitle.isNotEmpty()) { "Event title is required." }
            val cleanDesc = event.description.trim().take(600)
            val cleanLoc = event.locationOrLink.trim().take(300)
            val docRef = userDoc(userId).collection("events").document(eventId)
            if (event.id.isBlank()) {
                val payload = mapOf(
                    "userId" to userId,
                    "title" to cleanTitle,
                    "description" to cleanDesc,
                    "eventType" to event.eventType,
                    "eventTimeMillis" to event.eventTimeMillis.coerceAtLeast(0L),
                    "locationOrLink" to cleanLoc,
                    "reminderEnabled" to event.reminderEnabled,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            } else {
                val payload = mapOf(
                    "title" to cleanTitle,
                    "description" to cleanDesc,
                    "eventType" to event.eventType,
                    "eventTimeMillis" to event.eventTimeMillis.coerceAtLeast(0L),
                    "locationOrLink" to cleanLoc,
                    "reminderEnabled" to event.reminderEnabled,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.update(payload).await()
            }
            Result.success(eventId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleEventReminder(userId: String, eventId: String, enabled: Boolean): Result<Unit> {
        val path = "users/$userId/events/$eventId"
        return try {
            verifyMatchingUser(userId)
            userDoc(userId).collection("events").document(eventId)
                .update(
                    mapOf(
                        "reminderEnabled" to enabled,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteEvent(userId: String, eventId: String): Result<Unit> {
        val path = "users/$userId/events/$eventId"
        return try {
            verifyMatchingUser(userId)
            userDoc(userId).collection("events").document(eventId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- E-BOOK DOWNLOAD TRACKING ---

    fun observeEbookDownloads(userId: String): Flow<List<EbookDownload>> = flow {
        val path = "users/$userId/ebook_downloads"
        emitAll(
            userDoc(userId).collection("ebook_downloads")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        EbookDownload::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun recordEbookDownload(userId: String, ebookKey: String, title: String): Result<Unit> {
        val safeDocId = ebookKey.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(64)
        val path = "users/$userId/ebook_downloads/$safeDocId"
        return try {
            verifyMatchingUser(userId)
            val docRef = userDoc(userId).collection("ebook_downloads").document(safeDocId)
            val snap = docRef.get().await()
            val cleanTitle = title.trim().take(120)
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to userId,
                        "ebookKey" to safeDocId,
                        "title" to cleanTitle,
                        "downloadCount" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                val current = (snap.getLong("downloadCount") ?: 0L).coerceAtLeast(0L)
                docRef.update(
                    mapOf(
                        "title" to cleanTitle,
                        "downloadCount" to (current + 1L).coerceAtMost(10000L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
