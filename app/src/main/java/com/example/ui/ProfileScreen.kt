package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.User
import com.example.data.Video
import com.example.ui.theme.TikTokBlack
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokDeepBlack
import com.example.ui.theme.TikTokLightGray
import com.example.ui.theme.TikTokMagenta

@Composable
fun ProfileScreen(
    viewModel: SalahtubeViewModel,
    viewingCreatorId: Int?,
    onBack: (() -> Unit)? = null,
    onVideoClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var creatorUser by remember { mutableStateOf<User?>(null) }
    var creatorVideos by remember { mutableStateOf<List<Video>>(emptyList()) }
    val currentUser by viewModel.currentUser.collectAsState()
    val currentUserVideos by viewModel.currentUserVideos.collectAsState()

    val videosFlow = remember(viewingCreatorId, currentUserVideos) {
        if (viewingCreatorId == null || viewingCreatorId == currentUser?.id) {
            viewModel.currentUserVideos
        } else {
            // Fetch dynamically from database
            null
        }
    }

    // Load custom profile details if we are viewing a specific creator
    LaunchedEffect(viewingCreatorId, currentUser) {
        if (viewingCreatorId == null || viewingCreatorId == currentUser?.id) {
            creatorUser = currentUser
        } else {
            // Retrieve details of the creator from database using the viewmodel's repository context
            // We can add a temporary database fetch or use state
            // Let's call database helper or fetch creator details
            val db = com.example.data.SalahtubeDatabase.getDatabase(viewModel.getApplication())
            val user = db.dao().getUserById(viewingCreatorId)
            creatorUser = user
            if (user != null) {
                db.dao().getVideosByCreator(user.id).collect {
                    creatorVideos = it
                }
            }
        }
    }

    val finalVideosList = if (viewingCreatorId == null || viewingCreatorId == currentUser?.id) {
        currentUserVideos
    } else {
        creatorVideos
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TikTokDeepBlack)
            .statusBarsPadding()
    ) {
        // App bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (onBack != null && viewingCreatorId != null && viewingCreatorId != currentUser?.id) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(48.dp))
            }

            Text(
                text = creatorUser?.name ?: "Profile",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.size(48.dp))
        }

        creatorUser?.let { user ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Profile Avatar with high-contrast colored glow
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .border(2.dp, TikTokCyan, CircleShape)
                        .padding(3.dp)
                ) {
                    AsyncImage(
                        model = user.profilePicture,
                        contentDescription = "Profile picture",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color.DarkGray)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "@${user.username}",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = user.email,
                    color = TikTokLightGray,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth(0.85f),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ProfileStatItem(count = formatFollowers(user.followersCount), label = "Followers")
                    ProfileStatItem(count = "251", label = "Following")
                    ProfileStatItem(count = "12.4K", label = "Likes")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bio
                Text(
                    text = user.bio,
                    color = Color.LightGray,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action buttons
                if (user.id == currentUser?.id) {
                    Button(
                        onClick = { /* Edit profile dialog stub */ },
                        colors = ButtonDefaults.buttonColors(containerColor = TikTokBlack),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(40.dp)
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = "Edit Profile",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(0.9f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { /* Follow toggle */ },
                            colors = ButtonDefaults.buttonColors(containerColor = TikTokCyan),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                        ) {
                            Text(
                                text = "Follow",
                                color = Color.Black,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = { /* Message stub */ },
                            colors = ButtonDefaults.buttonColors(containerColor = TikTokBlack),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        ) {
                            Text(
                                text = "Message",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Tab selection (Grid of videos)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.GridOn,
                    contentDescription = null,
                    tint = TikTokCyan,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Videos",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Divider(
                color = Color.White.copy(alpha = 0.1f),
                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
            )

            // Grid layout of uploaded videos
            if (finalVideosList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color.DarkGray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No videos uploaded yet",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp)
                        .testTag("profile_videos_grid"),
                    contentPadding = PaddingValues(bottom = 90.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(finalVideosList) { video ->
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clickable { onVideoClick(video.id) }
                        ) {
                            AsyncImage(
                                model = video.coverImage,
                                contentDescription = video.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            // Play count / Likes placeholder at bottom left
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = video.likesCount.toString(),
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        } ?: run {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = TikTokCyan)
            }
        }
    }
}

@Composable
fun ProfileStatItem(count: String, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = count,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = TikTokLightGray,
            fontSize = 11.sp
        )
    }
}

private fun formatFollowers(count: Int): String {
    return when {
        count >= 1_000_000 -> "%.1fM".format(count / 1_000_000f)
        count >= 1_000 -> "%.1fK".format(count / 1_000f)
        else -> count.toString()
    }
}
