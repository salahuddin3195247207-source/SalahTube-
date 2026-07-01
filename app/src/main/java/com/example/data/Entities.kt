package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val username: String,
    val profilePicture: String, // URL or local resource key
    val bio: String,
    val email: String,
    val followersCount: Int = 0
)

@Entity(tableName = "videos")
data class Video(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val videoUrl: String,
    val coverImage: String,
    val creatorId: Int, // references User.id
    val uploadDate: String,
    val likesCount: Int = 0,
    val isLiked: Boolean = false
)

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val videoId: Int, // references Video.id
    val userName: String,
    val userAvatar: String,
    val content: String,
    val timestamp: String
)
