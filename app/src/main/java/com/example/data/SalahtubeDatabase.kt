package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [User::class, Video::class, Comment::class], version = 1, exportSchema = false)
abstract class SalahtubeDatabase : RoomDatabase() {
    abstract fun dao(): SalahtubeDao

    companion object {
        @Volatile
        private var INSTANCE: SalahtubeDatabase? = null

        fun getDatabase(context: Context): SalahtubeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SalahtubeDatabase::class.java,
                    "salahtube_database"
                )
                .addCallback(DatabaseCallback(context))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val context: Context
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    val dao = database.dao()

                    // 1. Insert Predefined Users
                    val uId1 = dao.insertUser(User(
                        name = "Salahuddin",
                        username = "salahuddin",
                        profilePicture = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80",
                        bio = "Creating Salahtube, the next short video sensation! 🚀 Let's connect!",
                        email = "salahuddin3195247207@gmail.com",
                        followersCount = 1250
                    ))

                    val uId2 = dao.insertUser(User(
                        name = "Sarah Vance",
                        username = "sarah_dance",
                        profilePicture = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=150&q=80",
                        bio = "Dancing through life with rhythm and neon lights! 💃✨",
                        email = "sarah@gmail.com",
                        followersCount = 142000
                    ))

                    val uId3 = dao.insertUser(User(
                        name = "Alex Neon",
                        username = "alex_neon",
                        profilePicture = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=150&q=80",
                        bio = "City lights, neon streets, and beautiful frames 📸🌃",
                        email = "alex@gmail.com",
                        followersCount = 89300
                    ))

                    val uId4 = dao.insertUser(User(
                        name = "Nature Wanderer",
                        username = "nature_wanderer",
                        profilePicture = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=150&q=80",
                        bio = "Finding serenity in the details of our beautiful Earth 🌿☁️",
                        email = "nature@gmail.com",
                        followersCount = 23100
                    ))

                    // 2. Insert Predefined Videos
                    val vId1 = dao.insertVideo(Video(
                        title = "Neon rhythm in the dark! Let's groove! 💃✨ #dance #neon",
                        videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-woman-dancing-under-neon-lights-34279-large.mp4",
                        coverImage = "https://images.unsplash.com/photo-1516450360452-9312f5e86fc7?auto=format&fit=crop&w=400&q=80",
                        creatorId = uId2.toInt(),
                        uploadDate = "2026-06-28",
                        likesCount = 4850,
                        isLiked = false
                    ))

                    val vId2 = dao.insertVideo(Video(
                        title = "Capturing neon stories at midnight 📸🌃 #city #neonvibe",
                        videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-girl-in-neon-sign-holding-camera-34282-large.mp4",
                        coverImage = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=400&q=80",
                        creatorId = uId3.toInt(),
                        uploadDate = "2026-06-29",
                        likesCount = 2340,
                        isLiked = false
                    ))

                    val vId3 = dao.insertVideo(Video(
                        title = "Yellow blossoms and beautiful clear skies 🌼☁️ #nature #serene",
                        videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-tree-with-yellow-flowers-against-the-sky-34538-large.mp4",
                        coverImage = "https://images.unsplash.com/photo-1470240731273-7821a6eeb6bd?auto=format&fit=crop&w=400&q=80",
                        creatorId = uId4.toInt(),
                        uploadDate = "2026-06-30",
                        likesCount = 1290,
                        isLiked = false
                    ))

                    val vId4 = dao.insertVideo(Video(
                        title = "Always connected, always scrolling 📱🚀 #social #technology",
                        videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-holding-a-smartphone-showing-a-social-media-feed-short-41481-large.mp4",
                        coverImage = "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=400&q=80",
                        creatorId = uId3.toInt(),
                        uploadDate = "2026-07-01",
                        likesCount = 942,
                        isLiked = false
                    ))

                    // 3. Insert Comments
                    dao.insertComment(Comment(
                        videoId = vId1.toInt(),
                        userName = "Salahuddin",
                        userAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80",
                        content = "This choreography is insane! 🔥 Keep up the incredible work!",
                        timestamp = "2 hours ago"
                    ))

                    dao.insertComment(Comment(
                        videoId = vId1.toInt(),
                        userName = "Alex Neon",
                        userAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=150&q=80",
                        content = "Love the neon backlight setup! Perfect vibe for this song.",
                        timestamp = "4 hours ago"
                    ))

                    dao.insertComment(Comment(
                        videoId = vId2.toInt(),
                        userName = "Sarah Vance",
                        userAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=150&q=80",
                        content = "Incredible video quality! What lens or camera settings did you use here?",
                        timestamp = "1 day ago"
                    ))

                    dao.insertComment(Comment(
                        videoId = vId2.toInt(),
                        userName = "Nature Wanderer",
                        userAvatar = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=150&q=80",
                        content = "Midnight walks are the best for aesthetic inspiration 💙 Beautiful frame.",
                        timestamp = "1 day ago"
                    ))

                    dao.insertComment(Comment(
                        videoId = vId3.toInt(),
                        userName = "Salahuddin",
                        userAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80",
                        content = "So peaceful... I could watch this looping all day! 😍 Nature is incredible.",
                        timestamp = "12 hours ago"
                    ))
                }
            }
        }
    }
}
