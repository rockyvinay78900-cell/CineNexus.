package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "watchlist")
data class WatchlistEntity(
    @PrimaryKey val movieId: String,
    val title: String,
    val year: Int,
    val language: String,
    val genresCsv: String,
    val posterUrl: String,
    val rating: Double,
    val isUpcoming: Boolean,
    val addedAtMillis: Long
)

@Entity(tableName = "user_reviews")
data class UserReviewEntity(
    @PrimaryKey val reviewId: String,
    val movieId: String,
    val movieTitle: String,
    val authorName: String,
    val rating: Int,
    val comment: String,
    val helpfulCount: Int,
    val createdAtMillis: Long
)

@Entity(tableName = "helpful_votes")
data class HelpfulVoteEntity(
    @PrimaryKey val reviewId: String,
    val movieId: String,
    val votedAtMillis: Long
)

@Entity(tableName = "upcoming_alerts")
data class UpcomingAlertEntity(
    @PrimaryKey val movieId: String,
    val title: String,
    val releaseDate: String,
    val language: String,
    val posterUrl: String,
    val hasTrailer: Boolean,
    val hasStreaming: Boolean,
    val lastCheckedMillis: Long,
    val trackedAtMillis: Long
)

@Entity(tableName = "smart_filters")
data class SmartFilterEntity(
    @PrimaryKey val filterId: String,
    val label: String,
    val query: String,
    val genre: String,
    val language: String,
    val minRating: Double,
    val maxRuntime: Int,
    val createdAtMillis: Long
)

@Entity(tableName = "cached_movies")
data class CachedMovieEntity(
    @PrimaryKey val movieId: String,
    val tmdbId: Int?,
    val title: String,
    val tagline: String,
    val year: Int,
    val releaseDate: String,
    val runtime: String,
    val runtimeMinutes: Int,
    val language: String,
    val genresCsv: String,
    val directorName: String,
    val synopsis: String,
    val posterUrl: String,
    val backdropUrl: String,
    val baseRating: Double,
    val budget: Long,
    val revenue: Long,
    val releaseStatus: String,
    val categoryTag: String,
    val cachedAtMillis: Long
)

@Entity(tableName = "cached_people")
data class CachedPersonEntity(
    @PrimaryKey val personId: String,
    val tmdbId: Int?,
    val profileUrl: String,
    val cachedAtMillis: Long
)

@Dao
interface WatchlistDao {
    @Query("SELECT * FROM watchlist ORDER BY addedAtMillis DESC")
    fun observeAll(): Flow<List<WatchlistEntity>>

    @Query("SELECT * FROM watchlist")
    suspend fun getAllOnce(): List<WatchlistEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: WatchlistEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<WatchlistEntity>)

    @Query("DELETE FROM watchlist WHERE movieId = :movieId")
    suspend fun deleteById(movieId: String)
}

@Dao
interface ReviewDao {
    @Query("SELECT * FROM user_reviews ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<UserReviewEntity>>

    @Query("SELECT * FROM user_reviews WHERE movieId = :movieId ORDER BY createdAtMillis DESC")
    fun observeForMovie(movieId: String): Flow<List<UserReviewEntity>>

    @Query("SELECT * FROM user_reviews")
    suspend fun getAllOnce(): List<UserReviewEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: UserReviewEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<UserReviewEntity>)

    @Query("UPDATE user_reviews SET helpfulCount = :count WHERE reviewId = :reviewId")
    suspend fun updateHelpfulCount(reviewId: String, count: Int)
}

@Dao
interface HelpfulVoteDao {
    @Query("SELECT * FROM helpful_votes")
    fun observeAll(): Flow<List<HelpfulVoteEntity>>

    @Query("SELECT * FROM helpful_votes")
    suspend fun getAllOnce(): List<HelpfulVoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: HelpfulVoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<HelpfulVoteEntity>)

    @Query("DELETE FROM helpful_votes WHERE reviewId = :reviewId")
    suspend fun deleteById(reviewId: String)
}

@Dao
interface UpcomingAlertDao {
    @Query("SELECT * FROM upcoming_alerts ORDER BY trackedAtMillis DESC")
    fun observeAll(): Flow<List<UpcomingAlertEntity>>

    @Query("SELECT * FROM upcoming_alerts")
    suspend fun getAllOnce(): List<UpcomingAlertEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: UpcomingAlertEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<UpcomingAlertEntity>)

    @Query("DELETE FROM upcoming_alerts WHERE movieId = :movieId")
    suspend fun deleteById(movieId: String)
}

@Dao
interface SmartFilterDao {
    @Query("SELECT * FROM smart_filters ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<SmartFilterEntity>>

    @Query("SELECT * FROM smart_filters")
    suspend fun getAllOnce(): List<SmartFilterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: SmartFilterEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<SmartFilterEntity>)

    @Query("DELETE FROM smart_filters WHERE filterId = :filterId")
    suspend fun deleteById(filterId: String)
}

@Dao
interface CachedMovieDao {
    @Query("SELECT * FROM cached_movies WHERE categoryTag = :categoryTag ORDER BY cachedAtMillis DESC")
    suspend fun getByCategory(categoryTag: String): List<CachedMovieEntity>

    @Query("SELECT * FROM cached_movies WHERE movieId = :movieId LIMIT 1")
    suspend fun getById(movieId: String): CachedMovieEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CachedMovieEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CachedMovieEntity>)
}

@Dao
interface CachedPersonDao {
    @Query("SELECT * FROM cached_people")
    suspend fun getAllOnce(): List<CachedPersonEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CachedPersonEntity)
}

@Database(
    entities = [
        WatchlistEntity::class,
        UserReviewEntity::class,
        HelpfulVoteEntity::class,
        UpcomingAlertEntity::class,
        SmartFilterEntity::class,
        CachedMovieEntity::class,
        CachedPersonEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CineNexusDatabase : RoomDatabase() {
    abstract fun watchlistDao(): WatchlistDao
    abstract fun reviewDao(): ReviewDao
    abstract fun helpfulVoteDao(): HelpfulVoteDao
    abstract fun upcomingAlertDao(): UpcomingAlertDao
    abstract fun smartFilterDao(): SmartFilterDao
    abstract fun cachedMovieDao(): CachedMovieDao
    abstract fun cachedPersonDao(): CachedPersonDao

    companion object {
        @Volatile
        private var INSTANCE: CineNexusDatabase? = null

        fun getInstance(context: Context): CineNexusDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CineNexusDatabase::class.java,
                    "cinenexus_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}
