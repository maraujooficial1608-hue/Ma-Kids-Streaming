package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// ==========================================
// ENTITIES
// ==========================================

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val password: String = "",
    val isAdmin: Boolean = false,
    val avatarUrl: String = "avatar_1"
)

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val iconName: String = "movie"
)

@Entity(
    tableName = "videos",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["categoryId"])]
)
data class Video(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val videoUrl: String,
    val thumbnailUrl: String,
    val categoryId: Int,
    val duration: String,
    val viewsCount: Int = 0,
    val rating: Float = 4.5f,
    val releaseYear: Int = 2026,
    val isFeatured: Boolean = false
)

@Entity(
    tableName = "favorites",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Video::class,
            parentColumns = ["id"],
            childColumns = ["videoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"]), Index(value = ["videoId"])]
)
data class Favorite(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val videoId: Int
)

@Entity(
    tableName = "watch_history",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Video::class,
            parentColumns = ["id"],
            childColumns = ["videoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"]), Index(value = ["videoId"])]
)
data class WatchHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val videoId: Int,
    val positionMs: Long,
    val durationMs: Long,
    val lastWatched: Long = System.currentTimeMillis()
)

// ==========================================
// DAOS
// ==========================================

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun getUserById(id: Int): Flow<User?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Delete
    suspend fun deleteUser(user: User)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun getAllCategories(): Flow<List<Category>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: Category): Long

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteCategoryById(id: Int)

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun getCategoryCount(): Int
}

@Dao
interface VideoDao {
    @Query("SELECT * FROM videos ORDER BY id DESC")
    fun getAllVideos(): Flow<List<Video>>

    @Query("SELECT * FROM videos WHERE categoryId = :categoryId ORDER BY id DESC")
    fun getVideosByCategory(categoryId: Int): Flow<List<Video>>

    @Query("SELECT * FROM videos WHERE isFeatured = 1 LIMIT 3")
    fun getFeaturedVideos(): Flow<List<Video>>

    @Query("SELECT * FROM videos WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%'")
    fun searchVideos(query: String): Flow<List<Video>>

    @Query("SELECT * FROM videos WHERE id = :id LIMIT 1")
    suspend fun getVideoById(id: Int): Video?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideo(video: Video): Long

    @Update
    suspend fun updateVideo(video: Video)

    @Delete
    suspend fun deleteVideo(video: Video)

    @Query("UPDATE videos SET viewsCount = viewsCount + 1 WHERE id = :videoId")
    suspend fun incrementViews(videoId: Int)

    @Query("SELECT COUNT(*) FROM videos")
    suspend fun getVideoCount(): Int
}

@Dao
interface FavoriteDao {
    @Query("""
        SELECT v.* FROM videos v 
        INNER JOIN favorites f ON v.id = f.videoId 
        WHERE f.userId = :userId ORDER BY f.id DESC
    """)
    fun getFavoritesForUser(userId: Int): Flow<List<Video>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND videoId = :videoId)")
    fun isFavorite(userId: Int, videoId: Int): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: Favorite)

    @Query("DELETE FROM favorites WHERE userId = :userId AND videoId = :videoId")
    suspend fun deleteFavorite(userId: Int, videoId: Int)
}

@Dao
interface WatchHistoryDao {
    @Query("""
        SELECT v.*, h.positionMs, h.durationMs, h.lastWatched FROM videos v
        INNER JOIN watch_history h ON v.id = h.videoId
        WHERE h.userId = :userId ORDER BY h.lastWatched DESC
    """)
    fun getWatchHistoryForUser(userId: Int): Flow<List<Video>>

    @Query("SELECT * FROM watch_history WHERE userId = :userId AND videoId = :videoId LIMIT 1")
    suspend fun getHistoryEntry(userId: Int, videoId: Int): WatchHistory?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(watchHistory: WatchHistory)

    @Query("DELETE FROM watch_history WHERE userId = :userId AND videoId = :videoId")
    suspend fun deleteHistory(userId: Int, videoId: Int)

    @Query("DELETE FROM watch_history WHERE userId = :userId")
    suspend fun clearHistoryForUser(userId: Int)
}

// Model to combine Video with its progress for continue watching
data class VideoWithProgress(
    val video: Video,
    val positionMs: Long,
    val durationMs: Long
)

// ==========================================
// DATABASE
// ==========================================

@Database(
    entities = [User::class, Category::class, Video::class, Favorite::class, WatchHistory::class],
    version = 1,
    exportSchema = false
)
abstract class StreamingDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun videoDao(): VideoDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun watchHistoryDao(): WatchHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: StreamingDatabase? = null

        fun getDatabase(context: Context): StreamingDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StreamingDatabase::class.java,
                    "ma_streaming_database"
                )
                .addCallback(DatabaseCallback(context))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    prepopulateDatabase(database)
                }
            }
        }

        private suspend fun prepopulateDatabase(db: StreamingDatabase) {
            // 1. Seed Categories
            val catActionId = db.categoryDao().insertCategory(Category(name = "Ação & Aventura", iconName = "movie"))
            val catSciFiId = db.categoryDao().insertCategory(Category(name = "Ficção Científica", iconName = "science"))
            val catDramaId = db.categoryDao().insertCategory(Category(name = "Drama & Romance", iconName = "theater_comedy"))
            val catComedyId = db.categoryDao().insertCategory(Category(name = "Comédia & Família", iconName = "emoji_emotions"))
            val catDocId = db.categoryDao().insertCategory(Category(name = "Documentários", iconName = "description"))

            // 2. Seed Default Users (one admin, one normal)
            db.userDao().insertUser(
                User(
                    name = "M. Araújo",
                    email = "admin@ma.com",
                    password = "admin", // simple offline auth password
                    isAdmin = true,
                    avatarUrl = "avatar_admin"
                )
            )
            db.userDao().insertUser(
                User(
                    name = "Premium User",
                    email = "user@ma.com",
                    password = "user",
                    isAdmin = false,
                    avatarUrl = "avatar_user_1"
                )
            )

            // 3. Seed real-streaming Videos with actual playable HLS and MP4 URLs
            // Big Buck Bunny (Classic HLS Stream)
            db.videoDao().insertVideo(
                Video(
                    title = "Big Buck Bunny",
                    description = "Uma comédia animada em 3D de alta qualidade sobre uma cobra raivosa e um coelho gigante e amável que decide dar uma lição em seus vizinhos travessos da floresta.",
                    videoUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                    thumbnailUrl = "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=800&q=80",
                    categoryId = catComedyId.toInt(),
                    duration = "9 min",
                    viewsCount = 1520,
                    rating = 4.8f,
                    releaseYear = 2008,
                    isFeatured = true
                )
            )

            // Sintel (Epic Fantasy Drama HLS)
            db.videoDao().insertVideo(
                Video(
                    title = "Sintel",
                    description = "Uma jornada emocionante de uma jovem chamada Sintel que resgata um pequeno dragão ferido. Quando ele é capturado, ela inicia uma busca épica e emocionante para reencontrá-lo.",
                    videoUrl = "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8",
                    thumbnailUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=800&q=80",
                    categoryId = catDramaId.toInt(),
                    duration = "14 min",
                    viewsCount = 980,
                    rating = 4.9f,
                    releaseYear = 2010,
                    isFeatured = true
                )
            )

            // Tears of Steel (Sci-Fi Action HLS)
            db.videoDao().insertVideo(
                Video(
                    title = "Tears of Steel",
                    description = "Em uma Amsterdã futurista, um grupo de cientistas tenta salvar o mundo de uma invasão de robôs gigantes reescrevendo memórias românticas do passado.",
                    videoUrl = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8",
                    thumbnailUrl = "https://images.unsplash.com/photo-1478760329108-5c3ed9d495a0?w=800&q=80",
                    categoryId = catSciFiId.toInt(),
                    duration = "12 min",
                    viewsCount = 2100,
                    rating = 4.7f,
                    releaseYear = 2012,
                    isFeatured = true
                )
            )

            // Elephants Dream (MP4 Sci-Fi Comedy)
            db.videoDao().insertVideo(
                Video(
                    title = "Elephants Dream",
                    description = "Dois personagens exploram uma máquina estranha e misteriosa, descobrindo os segredos profundos que governam seu mundo mecânico fantástico.",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                    thumbnailUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=800&q=80",
                    categoryId = catSciFiId.toInt(),
                    duration = "10 min",
                    viewsCount = 640,
                    rating = 4.4f,
                    releaseYear = 2006,
                    isFeatured = false
                )
            )

            // For Bigger Fun (MP4 Action Demo)
            db.videoDao().insertVideo(
                Video(
                    title = "For Bigger Fun",
                    description = "Uma compilação eletrizante e cheia de adrenalina de esportes radicais e paisagens naturais de tirar o fôlego ao redor do mundo.",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                    thumbnailUrl = "https://images.unsplash.com/photo-1502680390469-be75c86b636f?w=800&q=80",
                    categoryId = catActionId.toInt(),
                    duration = "1 min",
                    viewsCount = 310,
                    rating = 4.5f,
                    releaseYear = 2015,
                    isFeatured = false
                )
            )

            // Documentário Natureza (MP4 Nature Documentary)
            db.videoDao().insertVideo(
                Video(
                    title = "Planeta Verde: Maravilhas Naturais",
                    description = "Um mergulho fascinante pelos ecossistemas mais intocados do nosso planeta, revelando a beleza poética da fauna e da flora selvagens.",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                    thumbnailUrl = "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?w=800&q=80",
                    categoryId = catDocId.toInt(),
                    duration = "5 min",
                    viewsCount = 4200,
                    rating = 4.9f,
                    releaseYear = 2024,
                    isFeatured = false
                )
            )
        }
    }
}
