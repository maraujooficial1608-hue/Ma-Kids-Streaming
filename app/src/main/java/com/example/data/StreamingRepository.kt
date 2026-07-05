package com.example.data

import kotlinx.coroutines.flow.Flow

class StreamingRepository(private val database: StreamingDatabase) {

    private val userDao = database.userDao()
    private val categoryDao = database.categoryDao()
    private val videoDao = database.videoDao()
    private val favoriteDao = database.favoriteDao()
    private val watchHistoryDao = database.watchHistoryDao()

    // Users
    suspend fun getUserByEmail(email: String): User? = userDao.getUserByEmail(email)
    
    fun getUserById(id: Int): Flow<User?> = userDao.getUserById(id)
    
    suspend fun insertUser(user: User): Long = userDao.insertUser(user)
    
    suspend fun updateUser(user: User) = userDao.updateUser(user)
    
    suspend fun getUserCount(): Int = userDao.getUserCount()
    
    fun getAllUsers(): Flow<List<User>> = userDao.getAllUsers()
    
    suspend fun deleteUser(user: User) = userDao.deleteUser(user)

    // Categories
    fun getAllCategories(): Flow<List<Category>> = categoryDao.getAllCategories()
    
    suspend fun insertCategory(category: Category): Long = categoryDao.insertCategory(category)
    
    suspend fun deleteCategoryById(id: Int) = categoryDao.deleteCategoryById(id)
    
    suspend fun getCategoryCount(): Int = categoryDao.getCategoryCount()

    // Videos
    fun getAllVideos(): Flow<List<Video>> = videoDao.getAllVideos()
    
    fun getVideosByCategory(categoryId: Int): Flow<List<Video>> = videoDao.getVideosByCategory(categoryId)
    
    fun getFeaturedVideos(): Flow<List<Video>> = videoDao.getFeaturedVideos()
    
    fun searchVideos(query: String): Flow<List<Video>> = videoDao.searchVideos(query)
    
    suspend fun getVideoById(id: Int): Video? = videoDao.getVideoById(id)
    
    suspend fun insertVideo(video: Video): Long = videoDao.insertVideo(video)
    
    suspend fun updateVideo(video: Video) = videoDao.updateVideo(video)
    
    suspend fun deleteVideo(video: Video) = videoDao.deleteVideo(video)
    
    suspend fun incrementViews(videoId: Int) = videoDao.incrementViews(videoId)
    
    suspend fun getVideoCount(): Int = videoDao.getVideoCount()

    // Favorites
    fun getFavoritesForUser(userId: Int): Flow<List<Video>> = favoriteDao.getFavoritesForUser(userId)
    
    fun isFavorite(userId: Int, videoId: Int): Flow<Boolean> = favoriteDao.isFavorite(userId, videoId)
    
    suspend fun addFavorite(userId: Int, videoId: Int) = favoriteDao.insertFavorite(Favorite(userId = userId, videoId = videoId))
    
    suspend fun removeFavorite(userId: Int, videoId: Int) = favoriteDao.deleteFavorite(userId, videoId)

    // Watch History / Continue Watching
    fun getWatchHistoryForUser(userId: Int): Flow<List<Video>> = watchHistoryDao.getWatchHistoryForUser(userId)
    
    suspend fun getHistoryEntry(userId: Int, videoId: Int): WatchHistory? = watchHistoryDao.getHistoryEntry(userId, videoId)
    
    suspend fun saveWatchProgress(userId: Int, videoId: Int, positionMs: Long, durationMs: Long) {
        val existing = watchHistoryDao.getHistoryEntry(userId, videoId)
        if (existing != null) {
            watchHistoryDao.insertHistory(
                existing.copy(
                    positionMs = positionMs,
                    durationMs = durationMs,
                    lastWatched = System.currentTimeMillis()
                )
            )
        } else {
            watchHistoryDao.insertHistory(
                WatchHistory(
                    userId = userId,
                    videoId = videoId,
                    positionMs = positionMs,
                    durationMs = durationMs
                )
            )
        }
    }
    
    suspend fun deleteHistory(userId: Int, videoId: Int) = watchHistoryDao.deleteHistory(userId, videoId)
    
    suspend fun clearHistoryForUser(userId: Int) = watchHistoryDao.clearHistoryForUser(userId)
}
