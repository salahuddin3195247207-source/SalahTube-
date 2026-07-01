package com.example.data

import kotlinx.coroutines.flow.Flow

class SalahtubeRepository(private val dao: SalahtubeDao) {

    val allVideosWithCreators: Flow<List<VideoWithCreator>> = dao.getAllVideosWithCreators()

    fun getCommentsForVideo(videoId: Int): Flow<List<Comment>> {
        return dao.getCommentsForVideo(videoId)
    }

    fun getVideosByCreator(creatorId: Int): Flow<List<Video>> {
        return dao.getVideosByCreator(creatorId)
    }

    suspend fun getUserById(userId: Int): User? {
        return dao.getUserById(userId)
    }

    suspend fun getUserByEmail(email: String): User? {
        return dao.getUserByEmail(email)
    }

    fun searchVideos(query: String): Flow<List<VideoWithCreator>> {
        val dbQuery = "%$query%"
        return dao.searchVideos(dbQuery)
    }

    suspend fun insertUser(user: User): Long {
        return dao.insertUser(user)
    }

    suspend fun insertVideo(video: Video): Long {
        return dao.insertVideo(video)
    }

    suspend fun insertComment(comment: Comment): Long {
        return dao.insertComment(comment)
    }

    suspend fun toggleLike(video: Video) {
        val updated = video.copy(
            isLiked = !video.isLiked,
            likesCount = if (video.isLiked) (video.likesCount - 1).coerceAtLeast(0) else video.likesCount + 1
        )
        dao.updateVideo(updated)
    }

    suspend fun updateUser(user: User) {
        dao.updateUser(user)
    }
}
