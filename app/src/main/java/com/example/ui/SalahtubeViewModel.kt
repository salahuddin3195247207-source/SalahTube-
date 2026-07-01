package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Comment
import com.example.data.SalahtubeDatabase
import com.example.data.SalahtubeRepository
import com.example.data.User
import com.example.data.Video
import com.example.data.VideoWithCreator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SalahtubeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SalahtubeRepository

    init {
        val database = SalahtubeDatabase.getDatabase(application)
        repository = SalahtubeRepository(database.dao())
    }

    val videos: StateFlow<List<VideoWithCreator>> = repository.allVideosWithCreators
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<VideoWithCreator>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.allVideosWithCreators
            } else {
                repository.searchVideos(query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedVideoIdForComments = MutableStateFlow<Int?>(null)
    val selectedVideoIdForComments = _selectedVideoIdForComments.asStateFlow()

    val activeVideoComments: StateFlow<List<Comment>> = _selectedVideoIdForComments
        .flatMapLatest { videoId ->
            if (videoId != null) {
                repository.getCommentsForVideo(videoId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUserVideos: StateFlow<List<Video>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) {
                repository.getVideosByCreator(user.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            val email = "salahuddin3195247207@gmail.com"
            var user = repository.getUserByEmail(email)
            if (user == null) {
                delay(800) // Small wait for database preloading
                user = repository.getUserByEmail(email)
            }
            if (user == null) {
                val newId = repository.insertUser(User(
                    name = "Salahuddin",
                    username = "salahuddin",
                    profilePicture = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80",
                    bio = "Creating Salahtube, the next short video sensation! 🚀 Let's connect!",
                    email = email,
                    followersCount = 1250
                ))
                user = repository.getUserById(newId.toInt())
            }
            _currentUser.value = user
        }
    }

    fun toggleLike(video: Video) {
        viewModelScope.launch {
            repository.toggleLike(video)
        }
    }

    fun selectVideoForComments(videoId: Int?) {
        _selectedVideoIdForComments.value = videoId
    }

    fun addComment(videoId: Int, content: String) {
        val user = _currentUser.value ?: return
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.insertComment(Comment(
                videoId = videoId,
                userName = user.name,
                userAvatar = user.profilePicture,
                content = content.trim(),
                timestamp = "Just now"
            ))
        }
    }

    fun uploadVideo(title: String, videoUrl: String, coverImage: String) {
        val user = _currentUser.value ?: return
        if (title.isBlank() || videoUrl.isBlank()) return

        val finalCover = if (coverImage.isBlank()) {
            "https://images.unsplash.com/photo-1498050108023-c5249f4df085?auto=format&fit=crop&w=400&q=80"
        } else {
            coverImage
        }

        viewModelScope.launch {
            repository.insertVideo(Video(
                title = title.trim(),
                videoUrl = videoUrl.trim(),
                coverImage = finalCover.trim(),
                creatorId = user.id,
                uploadDate = "2026-07-01",
                likesCount = 0,
                isLiked = false
            ))
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }
}
