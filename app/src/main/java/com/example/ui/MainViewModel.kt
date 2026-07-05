package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class Screen {
    object Splash : Screen()
    object Login : Screen()
    object Register : Screen()
    object ForgotPassword : Screen()
    object Home : Screen()
    object Categories : Screen()
    object Search : Screen()
    object Favorites : Screen()
    object Profile : Screen()
    object Settings : Screen()
    object VideoDetails : Screen()
    object VideoPlayer : Screen()
    object AdminDashboard : Screen()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StreamingRepository

    init {
        val database = StreamingDatabase.getDatabase(application)
        repository = StreamingRepository(database)
    }

    // ==========================================
    // NAVIGATION & GENERAL STATE
    // ==========================================
    var currentScreen by mutableStateOf<Screen>(Screen.Splash)
        private set

    var selectedVideoId by mutableStateOf<Int?>(null)
        private set

    var selectedCategoryId by mutableStateOf<Int?>(null)
        private set

    fun navigateTo(screen: Screen, videoId: Int? = null, categoryId: Int? = null) {
        if (videoId != null) selectedVideoId = videoId
        if (categoryId != null) selectedCategoryId = categoryId
        currentScreen = screen
    }

    // ==========================================
    // AUTHENTICATION STATE
    // ==========================================
    var currentUser by mutableStateOf<User?>(null)
        private set

    var loginEmail by mutableStateOf("")
    var loginPassword by mutableStateOf("")
    var authError by mutableStateOf<String?>(null)

    var regName by mutableStateOf("")
    var regEmail by mutableStateOf("")
    var regPassword by mutableStateOf("")
    var regConfirmPassword by mutableStateOf("")
    var regError by mutableStateOf<String?>(null)

    var forgotEmail by mutableStateOf("")
    var forgotStatusMessage by mutableStateOf<String?>(null)

    fun login() {
        if (loginEmail.isEmpty() || loginPassword.isEmpty()) {
            authError = "Por favor, preencha todos os campos."
            return
        }
        viewModelScope.launch {
            val user = repository.getUserByEmail(loginEmail.trim())
            if (user != null && user.password == loginPassword) {
                currentUser = user
                authError = null
                loginEmail = ""
                loginPassword = ""
                navigateTo(Screen.Home)
                observeUserData(user.id)
            } else {
                authError = "E-mail ou senha incorretos."
            }
        }
    }

    fun loginWithGoogle() {
        // Simulating Google Login, checking or registering standard Google User
        viewModelScope.launch {
            val googleEmail = "google.user@ma.com"
            var user = repository.getUserByEmail(googleEmail)
            if (user == null) {
                val newUserId = repository.insertUser(
                    User(
                        name = "Google User",
                        email = googleEmail,
                        password = "oauth_google",
                        isAdmin = false,
                        avatarUrl = "avatar_user_2"
                    )
                )
                user = User(id = newUserId.toInt(), name = "Google User", email = googleEmail, password = "oauth_google", avatarUrl = "avatar_user_2")
            }
            currentUser = user
            navigateTo(Screen.Home)
            observeUserData(user!!.id)
        }
    }

    fun register() {
        if (regName.isEmpty() || regEmail.isEmpty() || regPassword.isEmpty()) {
            regError = "Por favor, preencha todos os campos."
            return
        }
        if (regPassword != regConfirmPassword) {
            regError = "As senhas não coincidem."
            return
        }
        viewModelScope.launch {
            val existing = repository.getUserByEmail(regEmail.trim())
            if (existing != null) {
                regError = "Este e-mail já está cadastrado."
                return@launch
            }
            val newUserId = repository.insertUser(
                User(
                    name = regName.trim(),
                    email = regEmail.trim().lowercase(),
                    password = regPassword,
                    isAdmin = false,
                    avatarUrl = "avatar_user_${(1..5).random()}"
                )
            )
            val user = User(id = newUserId.toInt(), name = regName.trim(), email = regEmail.trim(), password = regPassword)
            currentUser = user
            regError = null
            regName = ""
            regEmail = ""
            regPassword = ""
            regConfirmPassword = ""
            navigateTo(Screen.Home)
            observeUserData(user.id)
        }
    }

    fun recoverPassword() {
        if (forgotEmail.isEmpty()) {
            forgotStatusMessage = "Por favor, informe seu e-mail."
            return
        }
        viewModelScope.launch {
            val user = repository.getUserByEmail(forgotEmail.trim())
            if (user != null) {
                forgotStatusMessage = "Instruções de recuperação enviadas para o e-mail cadastrado."
            } else {
                forgotStatusMessage = "E-mail não encontrado no sistema."
            }
        }
    }

    fun logout() {
        currentUser = null
        navigateTo(Screen.Login)
    }

    fun changeAvatar(avatarName: String) {
        val user = currentUser ?: return
        viewModelScope.launch {
            val updated = user.copy(avatarUrl = avatarName)
            repository.updateUser(updated)
            currentUser = updated
        }
    }

    fun updateProfile(name: String, email: String) {
        val user = currentUser ?: return
        viewModelScope.launch {
            val updated = user.copy(name = name, email = email)
            repository.updateUser(updated)
            currentUser = updated
        }
    }

    // ==========================================
    // HOME & CONTENT FLOWS
    // ==========================================
    val categories = repository.getAllCategories().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val featuredVideos = repository.getFeaturedVideos().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allVideos = repository.getAllVideos().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Reactive streams dependent on logged-in user
    private val _userFavorites = MutableStateFlow<List<Video>>(emptyList())
    val userFavorites: StateFlow<List<Video>> = _userFavorites.asStateFlow()

    private val _userHistory = MutableStateFlow<List<Video>>(emptyList())
    val userHistory: StateFlow<List<Video>> = _userHistory.asStateFlow()

    // Map to hold video positions: videoId -> Progress (position, duration)
    var watchProgressMap by mutableStateOf<Map<Int, Pair<Long, Long>>>(emptyMap())
        private set

    private fun observeUserData(userId: Int) {
        viewModelScope.launch {
            repository.getFavoritesForUser(userId).collect {
                _userFavorites.value = it
            }
        }
        viewModelScope.launch {
            repository.getWatchHistoryForUser(userId).collect { videos ->
                _userHistory.value = videos
                // Fetch progress details for each video in history
                val progress = mutableMapOf<Int, Pair<Long, Long>>()
                videos.forEach { video ->
                    val entry = repository.getHistoryEntry(userId, video.id)
                    if (entry != null) {
                        progress[video.id] = Pair(entry.positionMs, entry.durationMs)
                    }
                }
                watchProgressMap = progress
            }
        }
    }

    fun toggleFavorite(videoId: Int) {
        val userId = currentUser?.id ?: return
        viewModelScope.launch {
            val isFav = userFavorites.value.any { it.id == videoId }
            if (isFav) {
                repository.removeFavorite(userId, videoId)
            } else {
                repository.addFavorite(userId, videoId)
            }
        }
    }

    fun isVideoFavoriteFlow(videoId: Int): Flow<Boolean> {
        val userId = currentUser?.id ?: return flowOf(false)
        return repository.isFavorite(userId, videoId)
    }

    // ==========================================
    // DETAIL VIEW CONTENT
    // ==========================================
    var currentVideoDetail by mutableStateOf<Video?>(null)
        private set

    var categoryVideosForDetail by mutableStateOf<List<Video>>(emptyList())
        private set

    fun loadVideoDetails(videoId: Int) {
        viewModelScope.launch {
            val video = repository.getVideoById(videoId)
            currentVideoDetail = video
            if (video != null) {
                repository.getVideosByCategory(video.categoryId).take(1).collect {
                    categoryVideosForDetail = it.filter { v -> v.id != video.id }
                }
            }
        }
    }

    // ==========================================
    // SEARCH SCREEN STATE
    // ==========================================
    var searchQuery by mutableStateOf("")
    private val _searchResults = MutableStateFlow<List<Video>>(emptyList())
    val searchResults: StateFlow<List<Video>> = _searchResults.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        searchQuery = query
        if (query.trim().isEmpty()) {
            _searchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            repository.searchVideos(query.trim()).collect {
                _searchResults.value = it
            }
        }
    }

    // ==========================================
    // PLAYER CONTROLS & PROGRESS
    // ==========================================
    fun onVideoStarted(videoId: Int) {
        viewModelScope.launch {
            repository.incrementViews(videoId)
        }
    }

    fun saveProgress(videoId: Int, positionMs: Long, durationMs: Long) {
        val userId = currentUser?.id ?: return
        if (durationMs <= 0) return
        viewModelScope.launch {
            repository.saveWatchProgress(userId, videoId, positionMs, durationMs)
        }
    }

    fun deleteProgress(videoId: Int) {
        val userId = currentUser?.id ?: return
        viewModelScope.launch {
            repository.deleteHistory(userId, videoId)
        }
    }

    // ==========================================
    // ADMIN PANEL MANAGEMENT
    // ==========================================
    // Form States for inserting new video
    var adminVideoTitle by mutableStateOf("")
    var adminVideoDescription by mutableStateOf("")
    var adminVideoUrl by mutableStateOf("")
    var adminVideoThumbnail by mutableStateOf("")
    var adminVideoCategoryId by mutableStateOf(0)
    var adminVideoDuration by mutableStateOf("")
    var adminVideoIsFeatured by mutableStateOf(false)
    var adminVideoReleaseYear by mutableStateOf("2026")
    var adminVideoRating by mutableStateOf("4.5")
    var adminError by mutableStateOf<String?>(null)

    // Category Creation
    var adminCategoryName by mutableStateOf("")

    // Admin List Streams
    val allUsers = repository.getAllUsers().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun createVideo() {
        if (adminVideoTitle.isEmpty() || adminVideoDescription.isEmpty() || adminVideoUrl.isEmpty() || adminVideoThumbnail.isEmpty() || adminVideoCategoryId == 0) {
            adminError = "Por favor, preencha os campos obrigatórios e escolha uma categoria."
            return
        }
        viewModelScope.launch {
            try {
                repository.insertVideo(
                    Video(
                        title = adminVideoTitle,
                        description = adminVideoDescription,
                        videoUrl = adminVideoUrl,
                        thumbnailUrl = adminVideoThumbnail,
                        categoryId = adminVideoCategoryId,
                        duration = if (adminVideoDuration.isEmpty()) "10 min" else adminVideoDuration,
                        viewsCount = 0,
                        rating = adminVideoRating.toFloatOrNull() ?: 4.5f,
                        releaseYear = adminVideoReleaseYear.toIntOrNull() ?: 2026,
                        isFeatured = adminVideoIsFeatured
                    )
                )
                adminError = null
                // Clear fields
                adminVideoTitle = ""
                adminVideoDescription = ""
                adminVideoUrl = ""
                adminVideoThumbnail = ""
                adminVideoDuration = ""
                adminVideoIsFeatured = false
                adminVideoReleaseYear = "2026"
                adminVideoRating = "4.5"
            } catch (e: Exception) {
                adminError = "Erro ao salvar vídeo: ${e.message}"
            }
        }
    }

    fun deleteVideo(video: Video) {
        viewModelScope.launch {
            repository.deleteVideo(video)
        }
    }

    fun createCategory() {
        if (adminCategoryName.trim().isEmpty()) return
        viewModelScope.launch {
            repository.insertCategory(
                Category(
                    name = adminCategoryName.trim(),
                    iconName = listOf("movie", "science", "theater_comedy", "emoji_emotions", "description").random()
                )
            )
            adminCategoryName = ""
        }
    }

    fun deleteCategory(categoryId: Int) {
        viewModelScope.launch {
            repository.deleteCategoryById(categoryId)
        }
    }

    fun deleteUser(user: User) {
        viewModelScope.launch {
            repository.deleteUser(user)
        }
    }
}
