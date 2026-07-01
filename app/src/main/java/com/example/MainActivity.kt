package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.*
import com.example.ui.theme.*

enum class SalahtubeScreen {
    FEED, DISCOVER, UPLOAD, PROFILE
}

class MainActivity : ComponentActivity() {
    private val viewModel: SalahtubeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var currentTab by remember { mutableStateOf(SalahtubeScreen.FEED) }
                var viewingCreatorId by remember { mutableStateOf<Int?>(null) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        SalahtubeBottomNavigationBar(
                            currentTab = currentTab,
                            onTabSelected = { tab ->
                                currentTab = tab
                                viewingCreatorId = null // clear creator view when changing tabs
                            }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(TikTokDeepBlack)
                            .padding(bottom = innerPadding.calculateBottomPadding()) // respect bottom navigation padding
                    ) {
                        // Viewing specific creator profile overlay
                        if (viewingCreatorId != null) {
                            ProfileScreen(
                                viewModel = viewModel,
                                viewingCreatorId = viewingCreatorId,
                                onBack = { viewingCreatorId = null },
                                onVideoClick = { videoId ->
                                    // When a video in creator's grid is clicked, jump back to feed and scroll/set target video
                                    // For simplicity and solid experience, we can return to feed
                                    viewingCreatorId = null
                                    currentTab = SalahtubeScreen.FEED
                                    // Optional: set active index if we want
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            // Tab Content switcher
                            when (currentTab) {
                                SalahtubeScreen.FEED -> {
                                    FeedScreen(
                                        viewModel = viewModel,
                                        onCreatorClick = { creatorId ->
                                            viewingCreatorId = creatorId
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                SalahtubeScreen.DISCOVER -> {
                                    DiscoverScreen(
                                        viewModel = viewModel,
                                        onVideoClick = { videoId ->
                                            // Click search result to play in feed
                                            currentTab = SalahtubeScreen.FEED
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                SalahtubeScreen.UPLOAD -> {
                                    UploadScreen(
                                        viewModel = viewModel,
                                        onUploadSuccess = {
                                            currentTab = SalahtubeScreen.FEED
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                SalahtubeScreen.PROFILE -> {
                                    ProfileScreen(
                                        viewModel = viewModel,
                                        viewingCreatorId = null,
                                        onVideoClick = { videoId ->
                                            currentTab = SalahtubeScreen.FEED
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SalahtubeBottomNavigationBar(
    currentTab: SalahtubeScreen,
    onTabSelected: (SalahtubeScreen) -> Unit
) {
    // Pure black, solid bottom bar with a modern edge-to-edge design
    Surface(
        color = Color.Black,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding() // avoid overlapping system bar
    ) {
        Column {
            Divider(color = Color.White.copy(alpha = 0.08f), thickness = 0.5.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Home Tab
                BottomNavItem(
                    isSelected = currentTab == SalahtubeScreen.FEED,
                    selectedIcon = Icons.Default.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    label = "Home",
                    onClick = { onTabSelected(SalahtubeScreen.FEED) },
                    modifier = Modifier.testTag("feed_tab")
                )

                // Discover Tab
                BottomNavItem(
                    isSelected = currentTab == SalahtubeScreen.DISCOVER,
                    selectedIcon = Icons.Default.Search,
                    unselectedIcon = Icons.Outlined.Search,
                    label = "Discover",
                    onClick = { onTabSelected(SalahtubeScreen.DISCOVER) },
                    modifier = Modifier.testTag("discover_tab")
                )

                // Central Upload Tab with premium TikTok cyber glowing "+" button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(onClick = { onTabSelected(SalahtubeScreen.UPLOAD) })
                        .testTag("upload_tab"),
                    contentAlignment = Alignment.Center
                ) {
                    TikTokUploadButton()
                }

                // Profile Tab
                BottomNavItem(
                    isSelected = currentTab == SalahtubeScreen.PROFILE,
                    selectedIcon = Icons.Default.Person,
                    unselectedIcon = Icons.Outlined.Person,
                    label = "Profile",
                    onClick = { onTabSelected(SalahtubeScreen.PROFILE) },
                    modifier = Modifier.testTag("profile_tab")
                )
            }
        }
    }
}

@Composable
fun RowScope.BottomNavItem(
    isSelected: Boolean,
    selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isSelected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = if (isSelected) Color.White else TikTokLightGray,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = if (isSelected) Color.White else TikTokLightGray,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun TikTokUploadButton() {
    Box(
        modifier = Modifier
            .width(44.dp)
            .height(28.dp)
    ) {
        // Cyan left accent background
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(36.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(TikTokCyan)
                .align(Alignment.CenterStart)
        )
        // Magenta right accent background
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(36.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(TikTokMagenta)
                .align(Alignment.CenterEnd)
        )
        // White foreground box
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(34.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.White)
                .align(Alignment.Center)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Upload icon",
                tint = Color.Black,
                modifier = Modifier
                    .size(18.dp)
                    .align(Alignment.Center)
            )
        }
    }
}
