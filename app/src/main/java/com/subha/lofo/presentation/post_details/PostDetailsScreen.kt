package com.subha.lofo.presentation.post_details

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subha.lofo.core.utils.toRelativeTime
import com.subha.lofo.domain.model.Comment
import com.subha.lofo.domain.model.Post

// --- App Colors ---
val AppBeige = Color(0xFFF6EFE6)
val TextDark = Color(0xFF1E1E1E)
val TextGray = Color(0xFF6E6E6E)
val PrimaryBlue = Color(0xFF385EFA)
val SearchBg = Color(0xFFFFFFFF)
val DividerColor = Color(0xFFE5DCD0)
val TagPurpleBg = Color(0xFFE9E4FE)
val TagPurpleText = Color(0xFF7A59E3)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailsScreen(
    postId: String,
    viewModel: PostDetailsViewModel,
    onBackClick: () -> Unit
) {
    val appFont = MaterialTheme.typography.bodyLarge.fontFamily
    var commentText by remember { mutableStateOf("") }

    // Collect data from the ViewModel
    val post by viewModel.post.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val comments by viewModel.comments.collectAsState()

    // Fetch data when the screen opens
    LaunchedEffect(postId) {
        viewModel.fetchPostDetails(postId)
        viewModel.fetchComments(postId)
    }

    Scaffold(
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
                    IconButton(onClick = { /* More options */ }) {
                        Icon(Icons.Filled.MoreHoriz, contentDescription = "More", tint = TextDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBeige)
            )
        },
        bottomBar = {
            // Bottom Comment Input Field
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppBeige)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.SentimentSatisfied,
                    contentDescription = "Emoji",
                    tint = TextDark,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = { Text("Add a comment...", color = TextGray, fontFamily = appFont) },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SearchBg,
                        unfocusedContainerColor = SearchBg,
                        focusedBorderColor = DividerColor,
                        unfocusedBorderColor = DividerColor
                    )
                )
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(color = PrimaryBlue, CircleShape)
                        .clickable {
                            if (commentText.isNotBlank()) {
                                // 1. Save the text to a temporary variable
                                val textToSend = commentText

                                // 2. Instantly clear the UI field so the keyboard can close/reset
                                commentText = ""

                                // 3. Send the payload in the background
                                viewModel.addComment(postId = postId, content = textToSend)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp).padding(start = 4.dp)
                    )
                }
            }
        }
    ) { paddingValues ->
        // Handle loading, success, and error states so the UI doesn't crash on null data
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryBlue)
            }
        } else if (post != null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    // Pass the real post data down to the UI component
                    PostContentSection(post = post!!, appFont = appFont)
                }
                item {
                    CommentsHeader(commentsCount = comments.size, appFont = appFont)
                }
                
                if (comments.isEmpty()) {
                    item {
                        Text(
                            text = "No comments yet. Be the first!",
                            color = Color.Gray,
                            fontFamily = appFont,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    items(comments) { comment ->
                        CommentItem(
                            comment = comment,
                            appFont = appFont
                        )
                    }
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("Post not found.", color = TextDark, fontFamily = appFont)
            }
        }
    }
}

@Composable
fun PostContentSection(post: Post, appFont: androidx.compose.ui.text.font.FontFamily?) {
    Column(modifier = Modifier.padding(16.dp)) {
        // Author Info Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp).background(Color.LightGray, CircleShape)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                // Dynamically inject author name from the relational join
                Text(
                    text = post.author?.fullName ?: "Anonymous",
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    fontFamily = appFont,
                    fontSize = 16.sp
                )
                Text("Just now", color = TextGray, fontFamily = appFont, fontSize = 14.sp)
            }

            // Category Tag
            Box(
                modifier = Modifier
                    .background(TagPurpleBg, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                // Dynamically inject the post category
                Text(post.category, color = TagPurpleText, fontFamily = appFont, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dynamically inject Post Title
        Text(
            text = post.title,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = TextDark,
            fontFamily = appFont,
            lineHeight = 28.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        // Dynamically inject Post Description
        Text(
            text = post.description,
            fontSize = 16.sp,
            color = TextDark,
            fontFamily = appFont
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Actions Row (Likes, Comments, Share)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Like", tint = TextDark)
            Spacer(modifier = Modifier.width(6.dp))
            Text("0", color = TextDark, fontFamily = appFont)

            Spacer(modifier = Modifier.width(24.dp))

            Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment", tint = TextDark)
            Spacer(modifier = Modifier.width(6.dp))
            Text("0", color = TextDark, fontFamily = appFont)

            Spacer(modifier = Modifier.width(24.dp))

            Icon(Icons.Outlined.Share, contentDescription = "Share", tint = TextDark)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Share", color = TextDark, fontFamily = appFont)

            Spacer(modifier = Modifier.weight(1f))

            Icon(Icons.Outlined.BookmarkBorder, contentDescription = "Save", tint = TextDark)
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(color = DividerColor, thickness = 1.dp)
    }
}

@Composable
fun CommentsHeader(commentsCount: Int, appFont: FontFamily?) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Comments ($commentsCount)", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark, fontFamily = appFont)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Newest", color = TextGray, fontFamily = appFont, fontSize = 14.sp)
                Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "Sort", tint = TextGray)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun CommentItem(comment: Comment, appFont: androidx.compose.ui.text.font.FontFamily?) {
    // Fallback to "Unknown" if the author name is somehow missing
    val authorName = comment.author?.fullName ?: "Unknown"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 20.dp), // Spacing between comments
        verticalAlignment = Alignment.Top
    ) {
        // 1. Avatar Circle
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(Color(0xFFE0E0E0), CircleShape), // Light Grey
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = authorName.take(1).uppercase(), // First letter of name
                color = Color.DarkGray,
                fontWeight = FontWeight.Bold,
                fontFamily = appFont,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // 2. Author Name & Comment Text
        Column {
            Text(
                text = authorName,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.Black,
                fontFamily = appFont
            )
            // ADD THIS: Call the extension function on your timestamp
            Text(
                text = comment.createdAt.toRelativeTime(),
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