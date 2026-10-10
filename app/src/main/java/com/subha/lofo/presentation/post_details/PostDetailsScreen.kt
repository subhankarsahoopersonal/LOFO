package com.subha.lofo.presentation.post_details

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.subha.lofo.core.utils.toRelativeTime
import com.subha.lofo.domain.model.Comment
import com.subha.lofo.domain.model.Post
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun PostDetailsScreen(
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    postId: String,
    viewModel: PostDetailsViewModel,
    onBackClick: () -> Unit
) {
    val appFont = MaterialTheme.typography.bodyLarge.fontFamily
    val context = androidx.compose.ui.platform.LocalContext.current
    val haptics = LocalHapticFeedback.current
    var commentText by remember { mutableStateOf("") }
    var selectedImageUrl by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var showReportSheet by remember { mutableStateOf(false) }

    var showEmojiPicker by remember { mutableStateOf(false) }
    val sendOffsetX = remember { Animatable(0f) }
    val sendAlpha = remember { Animatable(1f) }
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    val commentFocusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()

    val post by viewModel.post.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isCommentsLoading by viewModel.isCommentsLoading.collectAsState()
    val comments by viewModel.comments.collectAsState()
    val currentUserId by viewModel.currentUserId.collectAsState()
    val isNewestFirst by viewModel.isNewestFirst.collectAsState()
    val isSavedByMe by viewModel.isSavedByMe.collectAsState()

    val bottomBarHeightPx = remember { mutableStateOf(0f) }
    val bottomBarOffsetHeightPx = remember { mutableStateOf(0f) }

    // FIX: Track if the user explicitly clicked send
    var isAddingComment by remember { mutableStateOf(false) }
    var previousCommentCount by remember { mutableIntStateOf(comments.size) }

    BackHandler {
        onBackClick()
    }

    LaunchedEffect(comments.size) {
        // FIX: Only scroll if the user actively added a comment!
        // This prevents the screen from scrolling down on initial load.
        if (isAddingComment && comments.size > previousCommentCount && comments.isNotEmpty()) {
            delay(100)
            val targetIndex = if (isNewestFirst) {
                2
            } else {
                comments.size + 1
            }
            coroutineScope.launch {
                listState.animateScrollToItem(targetIndex)
            }
            isAddingComment = false // Reset the flag
        }
        previousCommentCount = comments.size
    }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                val newOffset = bottomBarOffsetHeightPx.value + delta
                bottomBarOffsetHeightPx.value = newOffset.coerceIn(-bottomBarHeightPx.value, 0f)
                return Offset.Zero
            }
        }
    }

    LaunchedEffect(postId) {
        viewModel.fetchPostDetails(postId)
    }

    Scaffold(
        modifier = Modifier
            .nestedScroll(nestedScrollConnection)
            .windowInsetsPadding(WindowInsets.ime),
        containerColor = AppBeige,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(style = SpanStyle(color = TextDark, fontWeight = FontWeight.ExtraBold)) { append("LO&") }
                                withStyle(style = SpanStyle(color = PrimaryBlue, fontWeight = FontWeight.ExtraBold)) { append("FO") }
                            },
                            fontFamily = appFont,
                            fontSize = 24.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextDark)
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { expanded = true }) {
                            Icon(Icons.Filled.MoreHoriz, contentDescription = "More", tint = TextDark)
                        }
                        androidx.compose.material3.DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(SearchBg).width(180.dp)
                        ) {
                            val composeFont = MaterialTheme.typography.bodyLarge.fontFamily
                            val mediumWeight = FontWeight.Medium

                            if (post?.authorId != currentUserId) {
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
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBeige)
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .onSizeChanged { bottomBarHeightPx.value = it.height.toFloat() }
                    .offset { IntOffset(x = 0, y = -bottomBarOffsetHeightPx.value.roundToInt()) }
                    .background(AppBeige)
                    .imePadding()
            ) {
                AnimatedVisibility(visible = showEmojiPicker) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SearchBg)
                            .padding(vertical = 12.dp, horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val emojis = listOf("😀", "😂", "🥰", "😎", "🤔", "🙌", "🔥", "👍", "❤", "✨", "😢", "🎉", "👀", "💯")
                        items(emojis) { emoji ->
                            Text(
                                text = emoji,
                                fontSize = 28.sp,
                                modifier = Modifier.clickable { commentText += emoji }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .navigationBarsPadding(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SentimentSatisfied,
                        contentDescription = "Emoji",
                        tint = if (showEmojiPicker) PrimaryBlue else TextDark,
                        modifier = Modifier
                            .size(28.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { showEmojiPicker = !showEmojiPicker }
                    )
                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .background(SearchBg, RoundedCornerShape(24.dp))
                            .border(1.dp, DividerColor, RoundedCornerShape(24.dp))
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (commentText.isEmpty()) {
                            Text("Add a comment...", color = TextGray, fontFamily = appFont, fontSize = 16.sp)
                        }
                        BasicTextField(
                            value = commentText,
                            onValueChange = { commentText = it },
                            textStyle = TextStyle(
                                color = TextDark,
                                fontFamily = appFont,
                                fontSize = 16.sp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(commentFocusRequester)
                                .onFocusChanged { focusState ->
                                    if (focusState.isFocused) {
                                        coroutineScope.launch {
                                            delay(300)
                                            listState.animateScrollToItem(1)
                                        }
                                    }
                                },
                            singleLine = true
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(color = PrimaryBlue, CircleShape)
                            .clickable {
                                if (commentText.isNotBlank()) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val textToSend = commentText
                                    coroutineScope.launch {
                                        launch { sendAlpha.animateTo(0f, tween(300)) }
                                        sendOffsetX.animateTo(50f, tween(300))

                                        // FIX: Set the flag so the UI knows the user intentionally posted!
                                        isAddingComment = true
                                        viewModel.addComment(postId = postId, content = textToSend)

                                        commentText = ""
                                        showEmojiPicker = false
                                        focusManager.clearFocus()

                                        sendOffsetX.snapTo(-50f)

                                        launch { sendAlpha.animateTo(1f, tween(300)) }
                                        sendOffsetX.animateTo(0f, tween(300))
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier
                                .size(20.dp)
                                .padding(start = 4.dp)
                                .graphicsLayer {
                                    translationX = sendOffsetX.value
                                    alpha = sendAlpha.value
                                }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryBlue)
            }
        } else if (post != null) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = paddingValues.calculateTopPadding(), bottom = 24.dp),
            ) {
                item(key = "post_content") {
                    PostContentSection(
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        postId = postId,
                        post = post!!,
                        currentUserId = currentUserId,
                        isSavedByMe = isSavedByMe,
                        appFont = appFont,
                        onLikeClick = { viewModel.toggleLike(postId) },
                        onSaveClick = { viewModel.toggleSave(postId) },
                        onImageClick = { clickedUrl -> selectedImageUrl = clickedUrl }
                    )
                }
                item(key = "comments_header") {
                    CommentsHeader(
                        commentsCount = if (isCommentsLoading) post!!.comments.size else comments.size,
                        isNewestFirst = isNewestFirst,
                        onToggleSort = { viewModel.toggleCommentSort(postId) },
                        appFont = appFont
                    )
                }

                if (isCommentsLoading) {
                    items(3, key = { "skeleton_$it" }) {
                        CommentSkeleton()
                    }
                } else if (comments.isEmpty()) {
                    item(key = "empty_state") {
                        Text(
                            text = "No comments yet. Be the first!",
                            color = Color.Gray,
                            fontFamily = appFont,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    items(comments, key = { it.id }) { comment ->
                        CommentItem(
                            comment = comment,
                            appFont = appFont
                        )
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("Post not found.", color = TextDark, fontFamily = appFont)
            }
        }
    }

    if (selectedImageUrl != null) {
        Dialog(
            onDismissRequest = { selectedImageUrl = null },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val offsetY = remember { Animatable(0f) }
            val dragThreshold = 400f
            val alpha = (1f - (abs(offsetY.value) / dragThreshold)).coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = alpha * 0.9f))
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                coroutineScope.launch {
                                    if (abs(offsetY.value) > dragThreshold / 2) {
                                        selectedImageUrl = null
                                    } else {
                                        offsetY.animateTo(0f, tween(300))
                                    }
                                }
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                coroutineScope.launch {
                                    offsetY.snapTo(offsetY.value + dragAmount)
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = selectedImageUrl,
                    contentDescription = "Full Image Preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(0, offsetY.value.roundToInt()) },
                    contentScale = ContentScale.Fit
                )
            }
        }
    }

    if (showReportSheet) {
        ReportBottomSheet(
            onDismiss = { showReportSheet = false },
            onSubmit = { reason ->
                showReportSheet = false
                viewModel.reportPost(postId, reason, context)
            },
            appFont = appFont
        )
    }
}

@Composable
fun CommentSkeleton() {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    val skeletonColor = Color.Gray.copy(alpha = alpha)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(skeletonColor)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(14.dp)
                    .background(skeletonColor, RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(12.dp)
                    .background(skeletonColor, RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(12.dp)
                    .background(skeletonColor, RoundedCornerShape(4.dp))
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun PostContentSection(
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    postId: String,
    post: Post,
    currentUserId: String?,
    isSavedByMe: Boolean,
    appFont: FontFamily?,
    onLikeClick: () -> Unit,
    onSaveClick: () -> Unit,
    onImageClick: (String) -> Unit
) {
    val isLikedByMe = post.likes.any { it.userId == currentUserId }
    val likesCount = post.likes.size.toString()
    val commentsCount = post.comments.size.toString()

    val authorName = post.author?.fullName ?: "Anonymous"
    val regNumber = post.author?.registrationNumber ?: "Student"

    val postTime = try {
        post.createdAt.toRelativeTime()
    } catch (e: Exception) {
        "Just now"
    }

    val haptics = LocalHapticFeedback.current
    val likeScale = remember { Animatable(1f) }
    val saveScale = remember { Animatable(1f) }
    val coroutineScope = rememberCoroutineScope()

    val tagBg = when (post.category) {
        "Academic", "Academic Help" -> TagPurpleBg
        "Lost & Found" -> TagGreenBg
        else -> TagBlueBg // General
    }
    val tagText = when (post.category) {
        "Academic", "Academic Help" -> TagPurpleText
        "Lost & Found" -> TagGreenText
        else -> TagBlueText // General
    }

    with(sharedTransitionScope) {
        Column(
            modifier = Modifier
                .sharedBounds(
                    sharedContentState = rememberSharedContentState(key = "post_$postId"),
                    animatedVisibilityScope = animatedVisibilityScope,
                    boundsTransform = { _, _ -> tween(300) }
                )
                .background(AppBeige)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = Color.LightGray
                ) {
                    if (post.author?.avatarUrl != null) {
                        AsyncImage(
                            model = post.author.avatarUrl,
                            contentDescription = "Profile Picture",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = Icons.Outlined.PersonOutline,
                                contentDescription = "Default Avatar",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = authorName,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        fontFamily = appFont,
                        fontSize = 16.sp
                    )
                    Text("$regNumber • $postTime", color = TextGray, fontFamily = appFont, fontSize = 14.sp)
                }

                Box(
                    modifier = Modifier
                        .background(tagBg, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(post.category, color = tagText, fontFamily = appFont, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = post.title,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = TextDark,
                fontFamily = appFont,
                lineHeight = 28.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = post.description,
                fontSize = 16.sp,
                color = TextDark,
                fontFamily = appFont
            )

            if (post.imageUrls.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    post.imageUrls.forEach { imageUrl ->
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = "Post Image",
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onImageClick(imageUrl) },
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                        onLikeClick()
                    }
                ) {
                    Icon(
                        imageVector = if (isLikedByMe) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (isLikedByMe) Color.Red else TextDark,
                        modifier = Modifier.graphicsLayer {
                            scaleX = likeScale.value
                            scaleY = likeScale.value
                        }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(likesCount, color = if (isLikedByMe) Color.Red else TextDark, fontFamily = appFont)
                }

                Spacer(modifier = Modifier.width(24.dp))

                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment", tint = TextDark)
                Spacer(modifier = Modifier.width(6.dp))
                Text(commentsCount, color = TextDark, fontFamily = appFont)

                Spacer(modifier = Modifier.width(24.dp))

                Icon(Icons.Outlined.Share, contentDescription = "Share", tint = TextDark)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share", color = TextDark, fontFamily = appFont)

                Spacer(modifier = Modifier.weight(1f))

                Icon(
                    imageVector = if (isSavedByMe) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Save",
                    tint = if (isSavedByMe) PrimaryBlue else TextDark,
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
                            onSaveClick()
                        }
                        .graphicsLayer {
                            scaleX = saveScale.value
                            scaleY = saveScale.value
                        }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = DividerColor, thickness = 1.dp)
        }
    }
}

@Composable
fun CommentsHeader(
    commentsCount: Int,
    isNewestFirst: Boolean,
    onToggleSort: () -> Unit,
    appFont: FontFamily?
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Comments ($commentsCount)", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark, fontFamily = appFont)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onToggleSort() }
                    .padding(vertical = 4.dp, horizontal = 8.dp)
            ) {
                Text(
                    text = if (isNewestFirst) "Newest" else "Oldest",
                    color = TextGray,
                    fontFamily = appFont,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (isNewestFirst) Icons.Outlined.KeyboardArrowDown else Icons.Outlined.KeyboardArrowUp,
                    contentDescription = "Sort",
                    tint = TextGray
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun CommentItem(comment: Comment, appFont: FontFamily?) {
    val authorName = comment.author?.fullName ?: "Unknown"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 20.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            modifier = Modifier.size(36.dp),
            shape = CircleShape,
            color = Color(0xFFE0E0E0)
        ) {
            if (comment.author?.avatarUrl != null) {
                AsyncImage(
                    model = comment.author.avatarUrl,
                    contentDescription = "Commenter Profile Picture",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = authorName.take(1).uppercase(),
                        color = Color.DarkGray,
                        fontWeight = FontWeight.Bold,
                        fontFamily = appFont,
                        fontSize = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = authorName,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.Black,
                fontFamily = appFont
            )
            Text(
                text = try { comment.createdAt.toRelativeTime() } catch(e: Exception) { "Just now" },
                fontSize = 12.sp,
                color = Color.Gray,
                fontFamily = appFont
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = comment.content,
                fontSize = 14.sp,
                color = Color.DarkGray,
                fontFamily = appFont,
                lineHeight = 20.sp
            )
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