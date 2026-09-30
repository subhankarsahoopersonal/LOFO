package com.subha.lofo.presentation.feed

// Domain Models
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.CompositionLocalProvider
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

// Tag Colors
val TagPurpleBg = Color(0xFFE9E4FE)
val TagPurpleText = Color(0xFF7A59E3)
val TagGreenBg = Color(0xFFDFF5E8)
val TagGreenText = Color(0xFF2EA667)
val TagBlueBg = Color(0xFFDFEAFF)
val TagBlueText = Color(0xFF4980F0)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    onNavigateToCreatePost: () -> Unit,
    onPostClick: (String) -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val posts by viewModel.posts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val currentUserId by viewModel.currentUserId.collectAsState()

    // NEW: Observe the selected category
    val selectedCategory by viewModel.selectedCategory.collectAsState()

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

    // NEW: Filter the posts based on the selected tab!
    val filteredPosts = if (selectedCategory == "All") {
        posts
    } else {
        posts.filter { it.category == selectedCategory }
    }

    Scaffold(
        containerColor = AppBeige,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreatePost,
                containerColor = PrimaryBlue,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(64.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(32.dp))
            }
        }
    ) { paddingValues ->
        CompositionLocalProvider(
            LocalOverscrollConfiguration provides null
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(top = 24.dp, bottom = 100.dp)
            ) {
                item { TopHeader(onNavigateToProfile = onNavigateToProfile) }
                item { SearchBarSection() }

                // Pass the current state and click handler down to the chips
                item {
                    CategoryChips(
                        selectedCategory = selectedCategory,
                        onCategorySelect = { viewModel.setCategory(it) }
                    )
                }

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
                } else if (filteredPosts.isEmpty()) { // Check if the FILTERED list is empty
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (selectedCategory == "All") "No posts yet. Be the first to ask!" else "No posts in $selectedCategory.",
                                color = TextGray,
                                fontSize = 15.sp
                            )
                        }
                    }
                } else {
                    // Use filteredPosts here instead of posts
                    items(items = filteredPosts) { post ->

                        val tagBgColor = when (post.category) {
                            "Academic", "Academic Help" -> TagPurpleBg
                            "Lost & Found" -> TagGreenBg
                            else -> TagBlueBg
                        }
                        val tagTextColor = when (post.category) {
                            "Academic", "Academic Help" -> TagPurpleText
                            "Lost & Found" -> TagGreenText
                            else -> TagBlueText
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
}

@Composable
fun TopHeader(onNavigateToProfile: () -> Unit) {
    // ... No changes here ...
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
    // ... No changes here ...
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

// NEW: Accept state and click events
@Composable
fun CategoryChips(
    selectedCategory: String,
    onCategorySelect: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.padding(bottom = 24.dp)
    ) {
        item { Chip(text = "All", icon = null, isSelected = selectedCategory == "All", onClick = { onCategorySelect("All") }) }
        item { Chip(text = "Academic", icon = Icons.Outlined.School, isSelected = selectedCategory == "Academic", onClick = { onCategorySelect("Academic") }) }
        item { Chip(text = "Lost & Found", icon = Icons.Outlined.LocalMall, isSelected = selectedCategory == "Lost & Found", onClick = { onCategorySelect("Lost & Found") }) }
        item { Chip(text = "General", icon = Icons.Outlined.GridView, isSelected = selectedCategory == "General", onClick = { onCategorySelect("General") }) }
    }
}

// NEW: Added onClick logic and wrapped with a clip so the click ripple is rounded
@Composable
fun Chip(text: String, icon: ImageVector?, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .background(
                color = if (isSelected) PrimaryBlue else Color.Transparent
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
                tint = if (isSelected) Color.White else TextDark,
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
    onLikeClick: () -> Unit = {},
    contentLayout: @Composable (() -> Unit)? = null
) {
    // ... No changes here ...
    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 12.dp)) {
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

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onLikeClick() }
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

    Spacer(modifier = Modifier.height(12.dp))
    HorizontalDivider(thickness = 1.dp, color = DividerColor, modifier = Modifier.padding(horizontal = 20.dp))
}