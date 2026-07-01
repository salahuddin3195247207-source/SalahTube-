package com.example.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.TikTokBlack
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokDeepBlack
import com.example.ui.theme.TikTokLightGray
import com.example.ui.theme.TikTokMagenta

@Composable
fun UploadScreen(
    viewModel: SalahtubeViewModel,
    onUploadSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var caption by remember { mutableStateOf("") }
    var videoUrl by remember { mutableStateOf("") }
    var coverImage by remember { mutableStateOf("") }

    // Predefined high-quality sample video options to make uploading super easy and interactive!
    val sampleVideos = listOf(
        Triple(
            "Neon Dance 💃",
            "https://assets.mixkit.co/videos/preview/mixkit-woman-dancing-under-neon-lights-34279-large.mp4",
            "https://images.unsplash.com/photo-1516450360452-9312f5e86fc7?auto=format&fit=crop&w=400&q=80"
        ),
        Triple(
            "City Midnight 🌃",
            "https://assets.mixkit.co/videos/preview/mixkit-girl-in-neon-sign-holding-camera-34282-large.mp4",
            "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=400&q=80"
        ),
        Triple(
            "Serene Blossom 🌼",
            "https://assets.mixkit.co/videos/preview/mixkit-tree-with-yellow-flowers-against-the-sky-34538-large.mp4",
            "https://images.unsplash.com/photo-1470240731273-7821a6eeb6bd?auto=format&fit=crop&w=400&q=80"
        ),
        Triple(
            "Tech Scroll 📱",
            "https://assets.mixkit.co/videos/preview/mixkit-holding-a-smartphone-showing-a-social-media-feed-short-41481-large.mp4",
            "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=400&q=80"
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TikTokDeepBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title Bar
        Text(
            text = "Post New Video",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Video Thumbnail Preview Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(TikTokBlack)
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (coverImage.isNotBlank()) {
                AsyncImage(
                    model = coverImage,
                    contentDescription = "Cover preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f))
                )
                Icon(
                    imageVector = Icons.Default.Movie,
                    contentDescription = null,
                    tint = TikTokCyan,
                    modifier = Modifier.size(36.dp)
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.CloudUpload,
                        contentDescription = null,
                        tint = TikTokLightGray,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Enter details or choose a template below",
                        color = TikTokLightGray,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Form Fields
        OutlinedTextField(
            value = caption,
            onValueChange = { caption = it },
            label = { Text("Video Caption / Title") },
            placeholder = { Text("Write a catchy caption... #epic") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedLabelColor = TikTokCyan,
                unfocusedLabelColor = TikTokLightGray,
                focusedBorderColor = TikTokCyan,
                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                focusedContainerColor = TikTokBlack,
                unfocusedContainerColor = TikTokBlack
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("upload_caption_input"),
            maxLines = 3
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = videoUrl,
            onValueChange = { videoUrl = it },
            label = { Text("Video URL (MP4 Direct Link)") },
            placeholder = { Text("https://example.com/video.mp4") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedLabelColor = TikTokCyan,
                unfocusedLabelColor = TikTokLightGray,
                focusedBorderColor = TikTokCyan,
                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                focusedContainerColor = TikTokBlack,
                unfocusedContainerColor = TikTokBlack
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("upload_video_url_input"),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = coverImage,
            onValueChange = { coverImage = it },
            label = { Text("Cover Image URL (Optional)") },
            placeholder = { Text("https://example.com/cover.jpg") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedLabelColor = TikTokCyan,
                unfocusedLabelColor = TikTokLightGray,
                focusedBorderColor = TikTokCyan,
                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                focusedContainerColor = TikTokBlack,
                unfocusedContainerColor = TikTokBlack
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Predefined templates picker
        Text(
            text = "Or Choose from Templates",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sampleVideos.forEach { sample ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(Color(0xFF1E1E1E), RoundedCornerShape(8.dp))
                        .border(
                            width = if (videoUrl == sample.second) 1.5.dp else 0.5.dp,
                            color = if (videoUrl == sample.second) TikTokCyan else Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            videoUrl = sample.second
                            coverImage = sample.third
                            if (caption.isBlank()) {
                                caption = "Watching this spectacular ${sample.first}! ✨ #salahtube"
                            }
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = sample.first,
                        color = if (videoUrl == sample.second) TikTokCyan else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Action Button with a beautiful cyan-magenta double neon background
        Button(
            onClick = {
                if (caption.isBlank()) {
                    Toast.makeText(context, "Please enter a caption", Toast.LENGTH_SHORT).show()
                } else if (videoUrl.isBlank()) {
                    Toast.makeText(context, "Please enter a video URL", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.uploadVideo(caption, videoUrl, coverImage)
                    Toast.makeText(context, "Video uploaded successfully! 🚀", Toast.LENGTH_SHORT).show()
                    caption = ""
                    videoUrl = ""
                    coverImage = ""
                    onUploadSuccess()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(TikTokCyan, TikTokMagenta)
                    )
                )
                .testTag("post_button")
        ) {
            Text(
                text = "Post Now",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
