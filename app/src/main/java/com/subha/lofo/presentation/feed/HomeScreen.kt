package com.subha.lofo.presentation.feed

// Domain Models
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LocalMall
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel

// --- Custom Color Palette from Mockup ---
val AppBeige = Color(0xFFF6EFE6)
val TextDark = Color(0xFF1E1E1E)
val TextGray = Color(0xFF6E6E6E)
val PrimaryBlue = Color(0xFF385EFA)
val SearchBg = Color(0xFFFFFFFF)
val DividerColor = Color(0xFFE5DCD0)

// Tag Colors (Removed Orange for Teammate)
val TagPurpleBg = Color(0xFFE9E4FE)
val TagPurpleText = Color(0xFF7A59E3)
val TagGreenBg = Color(0xFFDFF5E8)
val TagGreenText = Color(0xFF2EA667)
val TagBlueBg = Color(0xFFDFEAFF)
val TagBlueText = Color(0xFF4980F0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    // Inject the ViewModel here
    viewModel: HomeViewModel = viewModel(),
    // Added navigation callback
    onNavigateToCreatePost: () -> Unit,
    onPostClick: (String) -> Unit,
    onNavigateToProfile: () -> Unit
) {
    // Collect the live data from Supabase
    val posts by viewModel.posts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val currentUserId by viewModel.currentUserId.collectAsState()

    // Refresh data every time the screen is displayed (e.g., returning from post details)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.fetchPosts()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        containerColor = AppBeige,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreatePost, // Wired up the navigation here
                containerColor = PrimaryBlue,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(64.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(32.dp))
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(top = 24.dp, bottom = 100.dp)
        ) {
            // Static Headers - Passing the profile navigation action
            item { TopHeader(onNavigateToProfile = onNavigateToProfile) }
            item { SearchBarSection() }
            item { CategoryChips() }

            // Handle Dynamic States (Loading, Empty, and Feed)
            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = PrimaryBlue)
                    }
                }
            } else if (posts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No posts yet. Be the first to ask!",
                            color = TextGray,
                            fontSize = 15.sp
                        )
                    }
                }
            } else {
                // Populate the feed with real data from Supabase
                items(items = posts) { post ->

                    // Dynamically assign tag colors based on category (Removed Teammate case)
                    val tagBgColor = when (post.category) {
                        "Academic Help" -> TagPurpleBg
                        "Lost & Found" -> TagGreenBg
                        else -> TagBlueBg // Fallback for General
                    }
                    val tagTextColor = when (post.category) {
                        "Academic Help" -> TagPurpleText
                        "Lost & Found" -> TagGreenText
                        else -> TagBlueText // Fallback for General
                    }

                    val isLikedByMe = post.likes.any { it.userId == currentUserId }

                    Box(modifier = Modifier.clickable { onPostClick(post.id) }) {
                        PostItem(
                            name = post.author?.fullName ?: "Anonymous",
                            branchTime = "Student • Just now",
                            category = post.category,
                            tagBg = tagBgColor,
                            tagText = tagTextColor,
                            title = post.title,
                            desc = post.description,
                            likes = "${post.likes.size}",
                            comments = "${post.comments.size}",
                            isLikedByMe = isLikedByMe,
                            onLikeClick = {
                                viewModel.toggleLike(post.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TopHeader(onNavigateToProfile: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier
            .weight(1f)
            .padding(end = 16.dp)) {
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = TextDark)) { append("LO&") }
                    withStyle(style = SpanStyle(color = PrimaryBlue)) { append("FO") }
                },
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1).sp
            )
            Text(
                text = "A student community for a stronger campus",
                color = TextGray,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 4.dp),
                maxLines = 2,
                lineHeight = 18.sp
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                Icon(Icons.Outlined.Notifications, contentDescription = "Alerts", tint = TextDark)
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(PrimaryBlue, CircleShape)
                        .align(Alignment.TopEnd)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            // Replaced the empty Gray Box with the actionable Profile IconButton
            IconButton(onClick = onNavigateToProfile) {
                Icon(
                    imageVector = Icons.Outlined.PersonOutline,
                    contentDescription = "Profile",
                    tint = TextDark
                )
            }
        }
    }
}

@Composable
fun SearchBarSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp)
            .height(52.dp)
            .background(SearchBg, RoundedCornerShape(26.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Search, contentDescription = "Search", tint = TextDark)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = "Search posts, people, topics...",
            color = TextGray,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f)
        )
        Icon(Icons.Outlined.Tune, contentDescription = "Filter", tint = TextDark)
    }
}

@Composable
fun CategoryChips() {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.padding(bottom = 24.dp)
    ) {
        item { Chip(text = "All", icon = null, isSelected = true) }
        item { Chip(text = "Academic Help", icon = Icons.Outlined.School, isSelected = false) }
        item { Chip(text = "Lost & Found", icon = Icons.Outlined.LocalMall, isSelected = false) }
        // REMOVED THE TEAMMATE CHIP HERE
        item { Chip(text = "General", icon = Icons.Outlined.GridView, isSelected = false) }
    }
}

@Composable
fun Chip(text: String, icon: ImageVector?, isSelected: Boolean) {
    Row(
        modifier = Modifier
            .background(
                color = if (isSelected) PrimaryBlue else Color.Transparent,
                shape = RoundedCornerShape(20.dp)
            )
            .border(
                width = 1.dp,
                color = if (isSelected) Color.Transparent else DividerColor,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextDark,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            color = if (isSelected) Color.White else TextDark,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
        )
    }
}

@Composable
fun PostItem(
    name: String, branchTime: String,
    category: String, tagBg: Color, tagText: Color,
    title: String, desc: String,
    likes: String, comments: String,
    isLikedByMe: Boolean = false,
    onLikeClick: () -> Unit = {}, // ADD THIS
    contentLayout: @Composable (() -> Unit)? = null
) {
    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 12.dp)) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier
                .size(44.dp)
                .background(Color.Gray, CircleShape))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                Text(text = branchTime, fontSize = 13.sp, color = TextGray)
            }
            Box(
                modifier = Modifier
                    .background(tagBg, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(text = category, color = tagText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Icon(Icons.Outlined.MoreHoriz, contentDescription = "More", tint = TextDark)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Body Content
        if (contentLayout != null) {
            contentLayout()
        } else {
            if (title.isNotEmpty()) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
            }
            if (desc.isNotEmpty()) {
                Text(text = desc, fontSize = 15.sp, color = TextDark, lineHeight = 22.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Footer Actions
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onLikeClick() } // Add clickable here
            ) {
                Icon(
                    imageVector = if (isLikedByMe) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (isLikedByMe) Color.Red else TextDark,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = likes, color = if (isLikedByMe) Color.Red else TextDark, fontSize = 15.sp)
            }
            Spacer(modifier = Modifier.width(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment", tint = TextDark, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = comments, color = TextDark, fontSize = 15.sp)
            }
            Spacer(modifier = Modifier.width(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Share, contentDescription = "Share", tint = TextDark, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Share", color = TextDark, fontSize = 15.sp)
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Outlined.BookmarkBorder, contentDescription = "Bookmark", tint = TextDark, modifier = Modifier.size(24.dp))
        }
    }

    // Thin divider between posts
    Spacer(modifier = Modifier.height(12.dp))
    HorizontalDivider(thickness = 1.dp, color = DividerColor, modifier = Modifier.padding(horizontal = 20.dp))
}

// Custom Layout for Post 1 (DSA Notes)
@Composable
fun DoubleImageMockup() {
    Column {
        Text("Can anyone share notes for DSA Unit 2?", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Would be really helpful! Thanks in advance 🙏", fontSize = 15.sp, color = TextDark)
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier
            .fillMaxWidth()
            .height(120.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.LightGray))
            Box(modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.LightGray))
        }
    }
}

// Custom Layout for Post 2 (AirPods)
@Composable
fun SideImageMockup() {
    Row(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier
            .size(80.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.LightGray))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("Lost my AirPods near the library!", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
            Spacer(modifier = Modifier.height(4.dp))
            Text("If anyone finds it, please DM me. It has a small black cover. Thanks! 😊", fontSize = 15.sp, color = TextDark, lineHeight = 20.sp)
        }
    }
}