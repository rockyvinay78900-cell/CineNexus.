package com.example.data.cloud

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.data.local.CineNexusDatabase
import com.example.data.local.HelpfulVoteEntity
import com.example.data.local.SmartFilterEntity
import com.example.data.local.UpcomingAlertEntity
import com.example.data.local.UserReviewEntity
import com.example.data.local.WatchlistEntity
import com.example.data.model.ReviewItem
import com.example.data.model.SmartFilterItem
import com.example.data.model.UpcomingAlertItem
import com.example.data.model.WatchlistEntry
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

@Keep
@IgnoreExtraProperties
data class WatchlistDoc(
    val movieId: String = "",
    val title: String = "",
    val year: Int = 2026,
    val language: String = "English",
    val genres: List<String> = emptyList(),
    val posterUrl: String = "",
    val rating: Double = 0.0,
    val isUpcoming: Boolean = false,
    val addedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReviewDoc(
    val movieId: String = "",
    val movieTitle: String = "",
    val authorName: String = "",
    val rating: Int = 8,
    val comment: String = "",
    val helpfulCount: Int = 0,
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HelpfulVoteDoc(
    val reviewId: String = "",
    val movieId: String = "",
    val votedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UpcomingAlertDoc(
    val movieId: String = "",
    val title: String = "",
    val releaseDate: String = "",
    val language: String = "English",
    val posterUrl: String = "",
    val hasTrailer: Boolean = false,
    val hasStreaming: Boolean = false,
    val lastCheckedAt: Timestamp? = null,
    val trackedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SmartFilterDoc(
    val filterId: String = "",
    val label: String = "",
    val query: String = "",
    val genre: String = "",
    val language: String = "",
    val minRating: Double = 0.0,
    val maxRuntime: Int = 0,
    val createdAt: Timestamp? = null
)

object FirestoreErrorHandler {
    fun toUserMessage(e: Throwable): String {
        val ffe = e as? FirebaseFirestoreException ?: e.cause as? FirebaseFirestoreException
        return when (ffe?.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> "Cloud sync permission denied. Please sign in again."
            FirebaseFirestoreException.Code.UNAVAILABLE -> "Cloud sync temporarily offline. Changes are saved locally."
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> "Cloud sync timed out. Saved locally."
            else -> "Saved locally. Cloud sync will retry when connected."
        }
    }
}

class FirestoreSyncRepository(
    context: Context,
    private val localDb: CineNexusDatabase
) {
    private val db: FirebaseFirestore =
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))

    private val activeListeners = mutableListOf<ListenerRegistration>()

    private fun userRoot(uid: String) = db.collection("users").document(uid)

    fun startSyncListeners(uid: String, scope: CoroutineScope, onSyncError: (String) -> Unit) {
        stopSyncListeners()

        // 1. Watchlist listener
        activeListeners += userRoot(uid).collection("watchlist")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    onSyncError(FirestoreErrorHandler.toUserMessage(err))
                    return@addSnapshotListener
                }
                val docs = snap?.documents ?: return@addSnapshotListener
                scope.launch(Dispatchers.IO) {
                    val entities = docs.mapNotNull { doc ->
                        val item = doc.toObject(WatchlistDoc::class.java) ?: return@mapNotNull null
                        val ts = doc.getTimestamp("addedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        WatchlistEntity(
                            movieId = item.movieId.ifBlank { doc.id },
                            title = item.title,
                            year = item.year,
                            language = item.language,
                            genresCsv = item.genres.joinToString(","),
                            posterUrl = item.posterUrl,
                            rating = item.rating,
                            isUpcoming = item.isUpcoming,
                            addedAtMillis = ts?.toDate()?.time ?: System.currentTimeMillis()
                        )
                    }
                    if (entities.isNotEmpty()) localDb.watchlistDao().upsertAll(entities)
                }
            }

        // 2. Reviews listener
        activeListeners += userRoot(uid).collection("reviews")
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val docs = snap?.documents ?: return@addSnapshotListener
                scope.launch(Dispatchers.IO) {
                    val entities = docs.mapNotNull { doc ->
                        val item = doc.toObject(ReviewDoc::class.java) ?: return@mapNotNull null
                        val ts = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        UserReviewEntity(
                            reviewId = doc.id,
                            movieId = item.movieId,
                            movieTitle = item.movieTitle,
                            authorName = item.authorName,
                            rating = item.rating,
                            comment = item.comment,
                            helpfulCount = item.helpfulCount,
                            createdAtMillis = ts?.toDate()?.time ?: System.currentTimeMillis()
                        )
                    }
                    if (entities.isNotEmpty()) localDb.reviewDao().upsertAll(entities)
                }
            }

        // 3. Helpful votes listener
        activeListeners += userRoot(uid).collection("helpfulVotes")
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val docs = snap?.documents ?: return@addSnapshotListener
                scope.launch(Dispatchers.IO) {
                    val entities = docs.mapNotNull { doc ->
                        val item = doc.toObject(HelpfulVoteDoc::class.java) ?: return@mapNotNull null
                        val ts = doc.getTimestamp("votedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        HelpfulVoteEntity(
                            reviewId = item.reviewId.ifBlank { doc.id },
                            movieId = item.movieId,
                            votedAtMillis = ts?.toDate()?.time ?: System.currentTimeMillis()
                        )
                    }
                    if (entities.isNotEmpty()) localDb.helpfulVoteDao().upsertAll(entities)
                }
            }

        // 4. Upcoming alerts listener
        activeListeners += userRoot(uid).collection("upcomingAlerts")
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val docs = snap?.documents ?: return@addSnapshotListener
                scope.launch(Dispatchers.IO) {
                    val entities = docs.mapNotNull { doc ->
                        val item = doc.toObject(UpcomingAlertDoc::class.java) ?: return@mapNotNull null
                        val lastChecked = doc.getTimestamp("lastCheckedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        val trackedAt = doc.getTimestamp("trackedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        UpcomingAlertEntity(
                            movieId = item.movieId.ifBlank { doc.id },
                            title = item.title,
                            releaseDate = item.releaseDate,
                            language = item.language,
                            posterUrl = item.posterUrl,
                            hasTrailer = item.hasTrailer,
                            hasStreaming = item.hasStreaming,
                            lastCheckedMillis = lastChecked?.toDate()?.time ?: System.currentTimeMillis(),
                            trackedAtMillis = trackedAt?.toDate()?.time ?: System.currentTimeMillis()
                        )
                    }
                    if (entities.isNotEmpty()) localDb.upcomingAlertDao().upsertAll(entities)
                }
            }

        // 5. Smart filters listener
        activeListeners += userRoot(uid).collection("smartFilters")
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val docs = snap?.documents ?: return@addSnapshotListener
                scope.launch(Dispatchers.IO) {
                    val entities = docs.mapNotNull { doc ->
                        val item = doc.toObject(SmartFilterDoc::class.java) ?: return@mapNotNull null
                        val ts = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        SmartFilterEntity(
                            filterId = item.filterId.ifBlank { doc.id },
                            label = item.label,
                            query = item.query,
                            genre = item.genre,
                            language = item.language,
                            minRating = item.minRating,
                            maxRuntime = item.maxRuntime,
                            createdAtMillis = ts?.toDate()?.time ?: System.currentTimeMillis()
                        )
                    }
                    if (entities.isNotEmpty()) localDb.smartFilterDao().upsertAll(entities)
                }
            }
    }

    fun stopSyncListeners() {
        activeListeners.forEach { it.remove() }
        activeListeners.clear()
    }

    /** Push any locally authored guest records into the user's cloud account upon sign-in. */
    suspend fun mergeLocalGuestDataToCloud(uid: String): Result<Unit> = safeFirestoreCall {
        withContext(Dispatchers.IO) {
            localDb.watchlistDao().getAllOnce().forEach { e ->
                val payload = mapOf(
                    "movieId" to e.movieId,
                    "title" to e.title.take(200),
                    "year" to e.year.coerceIn(1888, 2100),
                    "language" to e.language.take(60),
                    "genres" to e.genresCsv.split(",").filter { it.isNotBlank() }.take(10),
                    "posterUrl" to e.posterUrl.take(500),
                    "rating" to e.rating.coerceIn(0.0, 10.0),
                    "isUpcoming" to e.isUpcoming,
                    "addedAt" to FieldValue.serverTimestamp()
                )
                userRoot(uid).collection("watchlist").document(e.movieId).set(payload).await()
            }
            localDb.reviewDao().getAllOnce().forEach { r ->
                val payload = mapOf(
                    "movieId" to r.movieId,
                    "movieTitle" to r.movieTitle.take(200),
                    "authorName" to r.authorName.take(100),
                    "rating" to r.rating.coerceIn(1, 10),
                    "comment" to r.comment.take(2000),
                    "helpfulCount" to r.helpfulCount.coerceAtLeast(0),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                userRoot(uid).collection("reviews").document(r.reviewId).set(payload).await()
            }
            localDb.upcomingAlertDao().getAllOnce().forEach { a ->
                val payload = mapOf(
                    "movieId" to a.movieId,
                    "title" to a.title.take(200),
                    "releaseDate" to a.releaseDate.take(40),
                    "language" to a.language.take(60),
                    "posterUrl" to a.posterUrl.take(500),
                    "hasTrailer" to a.hasTrailer,
                    "hasStreaming" to a.hasStreaming,
                    "lastCheckedAt" to FieldValue.serverTimestamp(),
                    "trackedAt" to FieldValue.serverTimestamp()
                )
                userRoot(uid).collection("upcomingAlerts").document(a.movieId).set(payload).await()
            }
            localDb.smartFilterDao().getAllOnce().forEach { sf ->
                val payload = mapOf(
                    "filterId" to sf.filterId,
                    "label" to sf.label.take(120),
                    "query" to sf.query.take(300),
                    "genre" to sf.genre.take(60),
                    "language" to sf.language.take(60),
                    "minRating" to sf.minRating.coerceIn(0.0, 10.0),
                    "maxRuntime" to sf.maxRuntime.coerceIn(0, 600),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                userRoot(uid).collection("smartFilters").document(sf.filterId).set(payload).await()
            }
        }
    }

    suspend fun upsertWatchlist(uid: String?, entry: WatchlistEntry): Result<Unit> = safeFirestoreCall {
        withContext(Dispatchers.IO) {
            localDb.watchlistDao().upsert(
                WatchlistEntity(
                    movieId = entry.movieId,
                    title = entry.title,
                    year = entry.year,
                    language = entry.language,
                    genresCsv = entry.genres.joinToString(","),
                    posterUrl = entry.posterUrl,
                    rating = entry.rating,
                    isUpcoming = entry.isUpcoming,
                    addedAtMillis = entry.addedAtMillis
                )
            )
            if (uid != null) {
                val payload = mapOf(
                    "movieId" to entry.movieId,
                    "title" to entry.title.take(200),
                    "year" to entry.year.coerceIn(1888, 2100),
                    "language" to entry.language.take(60),
                    "genres" to entry.genres.take(10),
                    "posterUrl" to entry.posterUrl.take(500),
                    "rating" to entry.rating.coerceIn(0.0, 10.0),
                    "isUpcoming" to entry.isUpcoming,
                    "addedAt" to FieldValue.serverTimestamp()
                )
                userRoot(uid).collection("watchlist").document(entry.movieId).set(payload).await()
            }
        }
    }

    suspend fun removeWatchlist(uid: String?, movieId: String): Result<Unit> = safeFirestoreCall {
        withContext(Dispatchers.IO) {
            localDb.watchlistDao().deleteById(movieId)
            if (uid != null) {
                userRoot(uid).collection("watchlist").document(movieId).delete().await()
            }
        }
    }

    suspend fun addReview(uid: String?, review: ReviewItem): Result<Unit> = safeFirestoreCall {
        withContext(Dispatchers.IO) {
            localDb.reviewDao().upsert(
                UserReviewEntity(
                    reviewId = review.id,
                    movieId = review.movieId,
                    movieTitle = review.movieTitle,
                    authorName = review.author,
                    rating = review.rating,
                    comment = review.text,
                    helpfulCount = review.helpful,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            if (uid != null) {
                val payload = mapOf(
                    "movieId" to review.movieId,
                    "movieTitle" to review.movieTitle.take(200),
                    "authorName" to review.author.take(100),
                    "rating" to review.rating.coerceIn(1, 10),
                    "comment" to review.text.take(2000),
                    "helpfulCount" to review.helpful.coerceAtLeast(0),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                userRoot(uid).collection("reviews").document(review.id).set(payload).await()
            }
        }
    }

    suspend fun toggleHelpfulVote(uid: String?, reviewId: String, movieId: String, currentlyVoted: Boolean): Result<Unit> =
        safeFirestoreCall {
            withContext(Dispatchers.IO) {
                if (currentlyVoted) {
                    localDb.helpfulVoteDao().deleteById(reviewId)
                    if (uid != null) {
                        userRoot(uid).collection("helpfulVotes").document(reviewId).delete().await()
                    }
                } else {
                    localDb.helpfulVoteDao().upsert(
                        HelpfulVoteEntity(reviewId, movieId, System.currentTimeMillis())
                    )
                    if (uid != null) {
                        val payload = mapOf(
                            "reviewId" to reviewId,
                            "movieId" to movieId,
                            "votedAt" to FieldValue.serverTimestamp()
                        )
                        userRoot(uid).collection("helpfulVotes").document(reviewId).set(payload).await()
                    }
                }
            }
        }

    suspend fun upsertUpcomingAlert(uid: String?, alert: UpcomingAlertItem, isUpdate: Boolean = false): Result<Unit> =
        safeFirestoreCall {
            withContext(Dispatchers.IO) {
                localDb.upcomingAlertDao().upsert(
                    UpcomingAlertEntity(
                        movieId = alert.movieId,
                        title = alert.title,
                        releaseDate = alert.releaseDate,
                        language = alert.language,
                        posterUrl = alert.posterUrl,
                        hasTrailer = alert.hasTrailer,
                        hasStreaming = alert.hasStreaming,
                        lastCheckedMillis = alert.lastCheckedMillis,
                        trackedAtMillis = alert.trackedAtMillis
                    )
                )
                if (uid != null) {
                    val ref = userRoot(uid).collection("upcomingAlerts").document(alert.movieId)
                    if (isUpdate) {
                        ref.update(
                            mapOf(
                                "releaseDate" to alert.releaseDate.take(40),
                                "posterUrl" to alert.posterUrl.take(500),
                                "hasTrailer" to alert.hasTrailer,
                                "hasStreaming" to alert.hasStreaming,
                                "lastCheckedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    } else {
                        val payload = mapOf(
                            "movieId" to alert.movieId,
                            "title" to alert.title.take(200),
                            "releaseDate" to alert.releaseDate.take(40),
                            "language" to alert.language.take(60),
                            "posterUrl" to alert.posterUrl.take(500),
                            "hasTrailer" to alert.hasTrailer,
                            "hasStreaming" to alert.hasStreaming,
                            "lastCheckedAt" to FieldValue.serverTimestamp(),
                            "trackedAt" to FieldValue.serverTimestamp()
                        )
                        ref.set(payload).await()
                    }
                }
            }
        }

    suspend fun removeUpcomingAlert(uid: String?, movieId: String): Result<Unit> = safeFirestoreCall {
        withContext(Dispatchers.IO) {
            localDb.upcomingAlertDao().deleteById(movieId)
            if (uid != null) {
                userRoot(uid).collection("upcomingAlerts").document(movieId).delete().await()
            }
        }
    }

    suspend fun saveSmartFilter(uid: String?, filter: SmartFilterItem): Result<Unit> = safeFirestoreCall {
        withContext(Dispatchers.IO) {
            localDb.smartFilterDao().upsert(
                SmartFilterEntity(
                    filterId = filter.filterId,
                    label = filter.label,
                    query = filter.query,
                    genre = filter.genre,
                    language = filter.language,
                    minRating = filter.minRating,
                    maxRuntime = filter.maxRuntime,
                    createdAtMillis = filter.createdAtMillis
                )
            )
            if (uid != null) {
                val payload = mapOf(
                    "filterId" to filter.filterId,
                    "label" to filter.label.take(120),
                    "query" to filter.query.take(300),
                    "genre" to filter.genre.take(60),
                    "language" to filter.language.take(60),
                    "minRating" to filter.minRating.coerceIn(0.0, 10.0),
                    "maxRuntime" to filter.maxRuntime.coerceIn(0, 600),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                userRoot(uid).collection("smartFilters").document(filter.filterId).set(payload).await()
            }
        }
    }

    suspend fun removeSmartFilter(uid: String?, filterId: String): Result<Unit> = safeFirestoreCall {
        withContext(Dispatchers.IO) {
            localDb.smartFilterDao().deleteById(filterId)
            if (uid != null) {
                userRoot(uid).collection("smartFilters").document(filterId).delete().await()
            }
        }
    }

    private suspend fun <T> safeFirestoreCall(block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            if (e.cause is FirebaseFirestoreException) {
                Result.failure(e.cause!!)
            } else {
                throw e
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
