package com.subha.lofo.presentation.feed

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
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
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.subha.lofo.presentation.notifications.NotificationsViewModel
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant

val AppBeige = Color(0xFFF6EFE6)
val TextDark = Color(0xFF1E1E1E)
val TextGray = Color(0xFF6E6E6E)
val PrimaryBlue = Color(0xFF385EFA)
val SearchBg = Color(0xFFFFFFFF)
val DividerColor = Color(0xFFE5DCD0)

val TagPurpleBg = Color(0xFFE9E4FE)
val TagPurpleText = Color(0xFF7A59E3)
val TagGreenBg = Color(0xFFDFF5E8)
val TagGreenText = Color(0xFF2EA667)
val TagBlueBg = Color(0xFFDFEAFF)
val TagBlueText = Color(0xFF4980F0)

@Immutable
data class PostUiModel(
    val id: String,
    val name: String,
    val branchTime: String,
    val category: String,
    val tagBg: Color,
    val tagText: Color,
    val title: String,
    val desc: String,
    val likesCount: String,
    val commentsCount: String,
    val isLikedByMe: Boolean,
    val isSavedByMe: Boolean,
    val avatarUrl: String?,
    val authorId: String?
)

fun getTimeAgo(createdAt: String?): String {
    if (createdAt.isNullOrEmpty()) return "Just now"
    return try {
        val timeString = if (!createdAt.endsWith("Z") && !createdAt.contains("+")) {
            "${createdAt}Z"
        } else {
            createdAt
        }
        val postTime = Instant.parse(timeString)
        val now = Instant.now()
        val duration = Duration.between(postTime, now)
        val seconds = duration.seconds
        when {
            seconds < 60 -> "Just now"
            seconds < 3600 -> "${seconds / 60}m"
            seconds < 86400 -> "${seconds / 3600}h"
            seconds < 2592000 -> "${seconds / 86400}d"
            seconds < 31536000 -> "${seconds / 2592000}mo"
            else -> "${seconds / 31536000}y"
        }
    } catch (e: Exception) {
        "Just now"
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun HomeScreen(
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    viewModel: HomeViewModel = viewModel(),
    notificationsViewModel: NotificationsViewModel,
    onNavigateToCreatePost: () -> Unit,
    onPostClick: (String) -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToNotifications: () -> Unit
) {
    val posts by viewModel.posts.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val isLoading by viewModel.isLoading.collectAsState()
    val currentUserId by viewModel.currentUserId.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val savedPostIds by viewModel.savedPostIds.collectAsState()

    val unreadCount by notificationsViewModel.unreadCount.collectAsState()

    val haptics = LocalHapticFeedback.current

    val pullToRefreshState = rememberPullToRefreshState()

    LaunchedEffect(pullToRefreshState.isRefreshing) {
        if (pullToRefreshState.isRefreshing) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            viewModel.fetchPosts()
            notificationsViewModel.fetchNotifications(isInitialLoad = false)
        }
    }

    LaunchedEffect(isLoading) {
        if (!isLoading) { pullToRefreshState.endRefresh() }
    }

    val uiPosts = remember(posts, selectedCategory, currentUserId, searchQuery, savedPostIds) {
        val query = searchQuery.trim().lowercase()
        val filteredList = posts.filter { post ->
            val matchesCategory = if (selectedCategory == "All") true else post.category == selectedCategory
            val matchesSearch = if (query.isEmpty()) {
                true
            } else {
                post.title.lowercase().contains(query) ||
                        post.description.lowercase().contains(query) ||
                        post.category.lowercase().contains(query) ||
                        (post.author?.fullName?.lowercase()?.contains(query) == true) ||
                        (post.author?.registrationNumber?.lowercase()?.contains(query) == true)
            }
            matchesCategory && matchesSearch
        }

        filteredList.map { post ->
            val tagBg = when (post.category) {
                "Academic", "Academic Help" -> TagPurpleBg
                "Lost & Found" -> TagGreenBg
                else -> TagBlueBg
            }
            val tagText = when (post.category) {
                "Academic", "Academic Help" -> TagPurpleText
                "Lost & Found" -> TagGreenText
                else -> TagBlueText
            }

            val regNumber = post.author?.registrationNumber ?: "Student"
            val timeAgo = getTimeAgo(post.createdAt)

            PostUiModel(
                id = post.id,
                name = post.author?.fullName ?: "Anonymous",
                branchTime = "$regNumber • $timeAgo",
                category = post.category,
                tagBg = tagBg,
                tagText = tagText,
                title = post.title,
                desc = post.description,
                likesCount = post.likes.size.toString(),
                commentsCount = post.comments.size.toString(),
                isLikedByMe = post.likes.any { it.userId == currentUserId },
                isSavedByMe = savedPostIds.contains(post.id),
                avatarUrl = post.author?.avatarUrl,
                authorId = post.authorId
            )
        }
    }

    val handlePostClick: (String) -> Unit = remember { { postId -> onPostClick(postId) } }
    val handleLikeClick: (String) -> Unit = remember { { postId -> viewModel.toggleLike(postId) } }
    val handleSaveClick: (String) -> Unit = remember { { postId -> viewModel.toggleSave(postId) } }
    val handleCategorySelect: (String) -> Unit = remember { { cat -> viewModel.setCategory(cat) } }
    val handleSearchQuery: (String) -> Unit = remember { { text -> viewModel.updateSearchQuery(text) } }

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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .nestedScroll(pullToRefreshState.nestedScrollConnection)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 24.dp, bottom = 100.dp)
            ) {
                item(contentType = "Header") {
                    Column {
                        TopHeader(
                            onNavigateToProfile = onNavigateToProfile,
                            onNavigateToNotifications = onNavigateToNotifications,
                            unreadCount = unreadCount
                        )
                        SearchBarSection(searchQuery = searchQuery, onSearchQueryChange = handleSearchQuery)
                        CategoryChips(selectedCategory = selectedCategory, onCategorySelect = handleCategorySelect)
                    }
                }

                if (isLoading && uiPosts.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = PrimaryBlue)
                        }
                    }
                } else if (uiPosts.isEmpty() && !isLoading) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = if (searchQuery.isNotEmpty()) "No results found for '$searchQuery'"
                                else if (selectedCategory == "All") "No posts yet. Be the first to ask!"
                                else "No posts in $selectedCategory.",
                                color = TextGray,
                                fontSize = 15.sp
                            )
                        }
                    }
                } else {
                    items(
                        items = uiPosts,
                        key = { it.id },
                        contentType = { "PostItem" }
                    ) { post ->
                        PostItem(
                            modifier = Modifier.animateItem(),
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            post = post,
                            currentUserId = currentUserId,
                            onPostClick = handlePostClick,
                            onLikeClick = handleLikeClick,
                            onSaveClick = handleSaveClick,
                            onReportClick = { id, reason ->
                                viewModel.reportPost(id, reason, context)
                            }
                        )
                    }
                }
            }

            PullToRefreshContainer(
                state = pullToRefreshState,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = Color.White,
                contentColor = PrimaryBlue
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopHeader(
    onNavigateToProfile: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    unreadCount: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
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

            IconButton(onClick = onNavigateToNotifications) {
                Box {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Alerts",
                        tint = TextDark
                    )

                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-2).dp)
                                .requiredSize(18.dp) // FIX: Forces a mathematically perfect square, ignoring text height!
                                .background(Color.Red, CircleShape)
                                .border(1.5.dp, AppBeige, CircleShape) // NEW: Creates a clean "cutout" gap over the bell!
                                .clip(CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                style = androidx.compose.ui.text.TextStyle(
                                    platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            IconButton(onClick = onNavigateToProfile) {
                Icon(Icons.Outlined.PersonOutline, contentDescription = "Profile", tint = TextDark)
            }
        }
    }
}

@Composable
fun SearchBarSection(searchQuery: String, onSearchQueryChange: (String) -> Unit) {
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
        Box(modifier = Modifier.weight(1f)) {
            if (searchQuery.isEmpty()) {
                Text(text = "Search posts, people, topics...", color = TextGray, fontSize = 15.sp)
            }
            BasicTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                textStyle = LocalTextStyle.current.copy(color = TextDark, fontSize = 15.sp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (searchQuery.isNotEmpty()) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Clear",
                tint = TextDark,
                modifier = Modifier.clip(CircleShape).clickable { onSearchQueryChange("") }.padding(4.dp)
            )
        } else {
            Icon(Icons.Outlined.Tune, contentDescription = "Filter", tint = TextDark)
        }
    }
}

@Composable
fun CategoryChips(selectedCategory: String, onCategorySelect: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 24.dp)
    ) {
        Spacer(modifier = Modifier.width(20.dp))
        Chip(text = "All", icon = null, isSelected = selectedCategory == "All", onClick = { onCategorySelect("All") })
        Spacer(modifier = Modifier.width(10.dp))
        Chip(text = "Academic", icon = Icons.Outlined.School, isSelected = selectedCategory == "Academic", onClick = { onCategorySelect("Academic") })
        Spacer(modifier = Modifier.width(10.dp))
        Chip(text = "Lost & Found", icon = Icons.Outlined.LocalMall, isSelected = selectedCategory == "Lost & Found", onClick = { onCategorySelect("Lost & Found") })
        Spacer(modifier = Modifier.width(10.dp))
        Chip(text = "General", icon = Icons.Outlined.GridView, isSelected = selectedCategory == "General", onClick = { onCategorySelect("General") })
        Spacer(modifier = Modifier.width(20.dp))
    }
}

@Composable
fun Chip(text: String, icon: ImageVector?, isSelected: Boolean, onClick: () -> Unit) {
    val animatedBgColor by animateColorAsState(targetValue = if (isSelected) PrimaryBlue else Color.Transparent, animationSpec = tween(300), label = "chipBgColor")
    val animatedContentColor by animateColorAsState(targetValue = if (isSelected) Color.White else TextDark, animationSpec = tween(300), label = "chipContentColor")

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .background(color = animatedBgColor)
            .border(
                width = 1.dp,
                color = if (isSelected) Color.Transparent else DividerColor,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = animatedContentColor, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(text = text, color = animatedContentColor, fontSize = 14.sp, fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun PostItem(
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    appFont: FontFamily? = MaterialTheme.typography.bodyLarge.fontFamily,
    post: PostUiModel,
    currentUserId: String?,
    onPostClick: (String) -> Unit,
    onLikeClick: (String) -> Unit,
    onSaveClick: (String) -> Unit,
    onReportClick: (String, String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var showReportSheet by remember { mutableStateOf(false) }

    val haptics = LocalHapticFeedback.current
    val likeScale = remember { Animatable(1f) }
    val saveScale = remember { Animatable(1f) }
    val coroutineScope = rememberCoroutineScope()

    with(sharedTransitionScope) {
        Column(modifier = modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .sharedBounds(
                        sharedContentState = rememberSharedContentState(key = "post_${post.id}"),
                        animatedVisibilityScope = animatedVisibilityScope,
                        boundsTransform = { _, _ -> tween(300) },
                        resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
                    )
                    .background(AppBeige)
                    .clickable { onPostClick(post.id) }
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Surface(modifier = Modifier.size(44.dp), shape = CircleShape, color = Color.LightGray) {
                        if (post.avatarUrl != null) {
                            coil.compose.AsyncImage(
                                model = coil.request.ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                                    .data(post.avatarUrl)
                                    .crossfade(true)
                                    .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
                                    .build(),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                        } else {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(Icons.Outlined.PersonOutline, contentDescription = null, tint = Color.White)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = post.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                        Text(text = post.branchTime, fontSize = 13.sp, color = TextGray)
                    }
                    Box(modifier = Modifier.background(post.tagBg, RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Text(text = post.category, color = post.tagText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(modifier = Modifier.width(12.dp))

                    Box {
                        Icon(
                            Icons.Outlined.MoreHoriz,
                            contentDescription = "More",
                            tint = TextDark,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { expanded = true }
                                .padding(4.dp)
                        )

                        androidx.compose.material3.DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier
                                .background(SearchBg)
                                .width(180.dp),
                        ) {
                            val composeFont = MaterialTheme.typography.bodyLarge.fontFamily
                            val mediumWeight = FontWeight.Medium

                            if (post.authorId != currentUserId) {
                                DropdownMenuItem(
                                    text = { Text("Report Post", color = Color.Red, fontFamily = composeFont, fontWeight = mediumWeight) },
                                    leadingIcon = { Icon(Icons.Outlined.Warning, contentDescription = null, tint = Color.Red) },
                                    onClick = { expanded = false; showReportSheet = true }
                                )
                            } else {
                                DropdownMenuItem(
                                    text = { Text("Delete Post", color = TextDark, fontFamily = composeFont, fontWeight = mediumWeight) },
                                    leadingIcon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = TextDark) },
                                    onClick = { expanded = false }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (post.title.isNotEmpty()) {
                    Text(
                        text = post.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (post.desc.isNotEmpty()) {
                    var isExpanded by remember { mutableStateOf(false) }
                    var showReadMore by remember { mutableStateOf(false) }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(animationSpec = tween(300))
                    ) {
                        Text(
                            text = post.desc,
                            fontSize = 15.sp,
                            color = TextDark,
                            lineHeight = 22.sp,
                            maxLines = if (isExpanded) Int.MAX_VALUE else 4,
                            overflow = TextOverflow.Ellipsis,
                            onTextLayout = { textLayoutResult ->
                                if (textLayoutResult.hasVisualOverflow && !showReadMore) {
                                    showReadMore = true
                                }
                            }
                        )

                        if (showReadMore && !isExpanded) {
                            Text(
                                text = "Read more",
                                color = PrimaryBlue,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        isExpanded = true
                                    }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            coroutineScope.launch {
                                likeScale.animateTo(0.7f, tween(100))
                                likeScale.animateTo(1.2f, tween(150))
                                likeScale.animateTo(1f, tween(100))
                            }
                            onLikeClick(post.id)
                        }
                    ) {
                        Icon(
                            imageVector = if (post.isLikedByMe) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (post.isLikedByMe) Color.Red else TextDark,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = likeScale.value
                                    scaleY = likeScale.value
                                }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = post.likesCount, color = if (post.isLikedByMe) Color.Red else TextDark, fontSize = 15.sp, fontFamily = appFont)
                    }

                    Spacer(modifier = Modifier.width(24.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment", tint = TextDark, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = post.commentsCount, color = TextDark, fontSize = 15.sp, fontFamily = appFont)
                    }

                    Spacer(modifier = Modifier.width(24.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Share, contentDescription = "Share", tint = TextDark, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share", color = TextDark, fontSize = 15.sp, fontFamily = appFont)
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Icon(
                        imageVector = if (post.isSavedByMe) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save",
                        tint = if (post.isSavedByMe) PrimaryBlue else TextDark,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                coroutineScope.launch {
                                    saveScale.animateTo(0.7f, tween(100))
                                    saveScale.animateTo(1.2f, tween(150))
                                    saveScale.animateTo(1f, tween(100))
                                }
                                onSaveClick(post.id)
                            }
                            .graphicsLayer {
                                scaleX = saveScale.value
                                scaleY = saveScale.value
                            }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 1.dp, color = DividerColor, modifier = Modifier.padding(horizontal = 20.dp))

            if (showReportSheet) {
                ReportBottomSheet(
                    onDismiss = { showReportSheet = false },
                    onSubmit = { reason ->
                        showReportSheet = false
                        onReportClick(post.id, reason)
                    },
                    appFont = appFont
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportBottomSheet(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit,
    appFont: FontFamily?
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedReason by remember { mutableStateOf<String?>(null) }
    val reasons = listOf("Spam", "Harassment", "Inappropriate Content", "Misinformation")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AppBeige,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "Report Post",
                fontWeight = FontWeight.Bold,
                fontFamily = appFont,
                fontSize = 22.sp,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Your report is anonymous. Why are you reporting this?",
                color = TextGray,
                fontFamily = appFont,
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            reasons.forEach { reason ->
                val isSelected = selectedReason == reason
                val bgColor by animateColorAsState(targetValue = if (isSelected) Color(0xFFFEE8E7) else Color.Transparent)
                val textColor by animateColorAsState(targetValue = if (isSelected) Color(0xFFD32F2F) else TextDark)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .clickable { selectedReason = reason }
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = reason,
                        color = textColor,
                        fontFamily = appFont,
                        fontSize = 16.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Selected",
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { selectedReason?.let { onSubmit(it) } },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = selectedReason != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE53935),
                    disabledContainerColor = DividerColor,
                    disabledContentColor = TextGray
                )
            ) {
                Text(
                    text = "Submit Report",
                    color = if (selectedReason != null) Color.White else TextGray,
                    fontFamily = appFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}