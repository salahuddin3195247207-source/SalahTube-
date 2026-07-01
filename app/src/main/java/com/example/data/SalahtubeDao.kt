package com.example.data

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class VideoWithCreator(
    @Embedded val video: Video,
    @Relation(
        parentColumn = "creatorId",
        entityColumn = "id"
    )
    val creator: User
)

@Dao
interface SalahtubeDao {

    @Query("SELECT * FROM videos ORDER BY id DESC")
    fun getAllVideos(): Flow<List<Video>>

    // Get videos with creator details
    @Query("SELECT * FROM videos ORDER BY id DESC")
    fun getAllVideosWithCreators(): Flow<List<VideoWithCreator>>

    // Get specific creator's videos
    @Query("SELECT * FROM videos WHERE creatorId = :creatorId ORDER BY id DESC")
    fun getVideosByCreator(creatorId: Int): Flow<List<Video>>

    // Get comments for a specific video
    @Query("SELECT * FROM comments WHERE videoId = :videoId ORDER BY id DESC")
    fun getCommentsForVideo(videoId: Int): Flow<List<Comment>>

    // Get user by ID
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Int): User?

    // Get user by email (for logging in / setting current profile)
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    // Search videos by title or creator username/name
    @Query("""
        SELECT videos.* FROM videos 
        INNER JOIN users ON videos.creatorId = users.id 
        WHERE videos.title LIKE :query OR users.name LIKE :query OR users.username LIKE :query
    """)
    fun searchVideos(query: String): Flow<List<VideoWithCreator>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideo(video: Video): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment): Long

    @Update
    suspend fun updateVideo(video: Video)

    @Update
    suspend fun updateUser(user: User)
}
