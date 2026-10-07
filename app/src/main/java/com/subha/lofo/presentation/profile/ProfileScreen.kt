package com.subha.lofo.presentation.profile

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subha.lofo.R
import com.subha.lofo.domain.model.Post
import com.subha.lofo.presentation.auth.AuthViewModel
import com.subha.lofo.presentation.auth.UserStats
import java.time.Duration
import java.time.Instant

// --- Unified Brand Colors ---
val AppBeige = Color(0xFFF6EFE6)
val TextDark = Color(0xFF1E1E1E)
val TextGray = Color(0xFF6E6E6E)
val PrimaryBlue = Color(0xFF385EFA)
val DividerColor = Color(0xFFE5DCD0)
val CardSurface = Color(0xFFFFFFFF)

val TagPurpleBg = Color(0xFFE9E4FE)
val TagPurpleText = Color(0xFF7A59E3)
val TagGreenBg = Color(0xFFDFF5E8)
val TagGreenText = Color(0xFF2EA667)
val TagBlueBg = Color(0xFFDFEAFF)
val TagBlueText = Color(0xFF4980F0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: AuthViewModel,
    onLogoutClick: () -> Unit,
    onNavigateToPostDetails: (String) -> Unit
) {
    val profile by viewModel.userProfile.collectAsState()
    val stats by viewModel.userStats.collectAsState()

    var showMyPostsSheet by remember { mutableStateOf(false) }
    var showEditProfileSheet by remember { mutableStateOf(false) }
    var showSavedSheet by remember { mutableStateOf(false) }

    // FIX: Removed the LaunchedEffect that forced a fetch on every screen load!
    // The data is now pre-fetched and instantly available from the ViewModel.

    val appFont = MaterialTheme.typography.bodyLarge.fontFamily
    val appName = stringResource(id = R.string.app_name)

    val context = androidx.compose.ui.platform.LocalContext.current
    val photoPickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            viewModel.uploadAvatar(it, context)
        }
    }

    val splitIndex = remember(appName) {
        when {
            appName.contains("&") -> appName.indexOf("&") + 1
            appName.contains(" ") -> appName.indexOf(" ") + 1
            else -> (appName.length + 1) / 2
        }
    }
    val firstHalf = appName.take(splitIndex)
    val secondHalf = appName.drop(splitIndex)

    Scaffold(
        containerColor = AppBeige,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = TextDark)) { append(firstHalf) }
                            withStyle(SpanStyle(color = PrimaryBlue)) { append(secondHalf) }
                        },
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1).sp,
                        fontFamily = appFont
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = AppBeige)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            ProfileAvatar(
                avatarUrl = profile?.avatarUrl,
                onCameraClick = {
                    photoPickerLauncher.launch(
                        androidx.activity.result.PickVisualMediaRequest(
                            androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // NEW: Added a clean fallback while pre-fetching completes
            Text(
                text = profile?.fullName ?: "Loading Profile...",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = if (profile?.fullName == null) TextGray else TextDark,
                fontFamily = appFont
            )
            Text(
                text = if (profile != null) "${profile?.department ?: "No Department"} • ${profile?.semester ?: "No Semester"}" else "",
                fontSize = 14.sp,
                color = TextGray,
                fontFamily = appFont
            )

            Spacer(modifier = Modifier.height(24.dp))

            UserStatsCard(appFont = appFont, stats = stats)

            Spacer(modifier = Modifier.height(24.dp))

            ProfileMenu(
                appFont = appFont,
                onLogoutClick = onLogoutClick,
                onMyPostsClick = { showMyPostsSheet = true },
                onEditProfileClick = { showEditProfileSheet = true },
                onSavedClick = { showSavedSheet = true }
            )

            Spacer(modifier = Modifier.height(40.dp))
        }

        if (showMyPostsSheet) {
            MyPostsBottomSheet(viewModel = viewModel, appFont = appFont, onDismiss = { showMyPostsSheet = false })
        }

        if (showEditProfileSheet) {
            EditProfileBottomSheet(viewModel = viewModel, appFont = appFont, onDismiss = { showEditProfileSheet = false })
        }

        if (showSavedSheet) {
            SavedFoundBottomSheet(
                viewModel = viewModel,
                appFont = appFont,
                onDismiss = { showSavedSheet = false },
                onPostClick = { postId ->
                    showSavedSheet = false
                    onNavigateToPostDetails(postId)
                }
            )
        }
    }
}

@Composable
fun ProfileAvatar(avatarUrl: String?, onCameraClick: () -> Unit) {
    Box(contentAlignment = Alignment.BottomEnd) {
        Surface(modifier = Modifier.size(110.dp), shape = CircleShape, color = Color.LightGray) {
            if (avatarUrl != null) {
                coil.compose.AsyncImage(model = avatarUrl, contentDescription = "Profile Picture", modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
            }
        }
        Surface(modifier = Modifier.size(36.dp).offset(x = (-4).dp, y = (-4).dp).clickable { onCameraClick() }, shape = CircleShape, color = PrimaryBlue, border = BorderStroke(3.dp, AppBeige)) {
            Icon(imageVector = Icons.Outlined.CameraAlt, contentDescription = "Change Avatar", tint = Color.White, modifier = Modifier.padding(6.dp))
        }
    }
}

@Composable
fun UserStatsCard(appFont: FontFamily?, stats: UserStats) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = CardSurface, shadowElevation = 2.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // FIX: Pass the raw Int instead of toString() so we can animate it
            StatItem(targetCount = stats.posts, label = "Posts", appFont = appFont)
            HorizontalDivider(modifier = Modifier.height(32.dp).width(1.dp), color = DividerColor)
            StatItem(targetCount = stats.likes, label = "Likes", appFont = appFont)
            HorizontalDivider(modifier = Modifier.height(32.dp).width(1.dp), color = DividerColor)
            StatItem(targetCount = stats.comments, label = "Comments", appFont = appFont)
        }
    }
}

@Composable
fun StatItem(targetCount: Int, label: String, appFont: FontFamily?) {
    // 1. Keep track of whether the animation has started
    var animationPlayed by remember { mutableStateOf(false) }

    // 2. Trigger the animation the moment this component appears on screen
    LaunchedEffect(key1 = targetCount) {
        animationPlayed = true
    }

    // 3. The magic counter! Starts at 0, counts up to targetCount over 1.2 seconds
    val animatedCount by animateIntAsState(
        targetValue = if (animationPlayed) targetCount else 0,
        animationSpec = tween(
            durationMillis = 1200,
            easing = FastOutSlowInEasing // Smoothly slows down as it reaches the final number
        ),
        label = "statAnimation"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = animatedCount.toString(),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
            fontFamily = appFont
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = TextGray,
            fontFamily = appFont
        )
    }
}

@Composable
fun StatItem(count: String, label: String, appFont: FontFamily?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = count, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextDark, fontFamily = appFont)
        Text(text = label, fontSize = 12.sp, color = TextGray, fontFamily = appFont)
    }
}

@Composable
fun ProfileMenu(appFont: FontFamily?, onLogoutClick: () -> Unit, onMyPostsClick: () -> Unit, onEditProfileClick: () -> Unit, onSavedClick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ProfileMenuOption(icon = Icons.AutoMirrored.Outlined.Article, title = "My Posts", appFont = appFont, onClick = onMyPostsClick)
        ProfileMenuOption(icon = Icons.Outlined.BookmarkBorder, title = "Saved / Found", appFont = appFont, onClick = onSavedClick)
        ProfileMenuOption(icon = Icons.Outlined.PersonOutline, title = "Edit Profile", appFont = appFont, onClick = onEditProfileClick)
        ProfileMenuOption(icon = Icons.Outlined.Settings, title = "Settings", appFont = appFont) {}
        ProfileMenuOption(icon = Icons.AutoMirrored.Filled.ExitToApp, title = "Log Out", appFont = appFont, isDestructive = true, onClick = onLogoutClick)
    }
}

@Composable
fun ProfileMenuOption(icon: ImageVector, title: String, appFont: FontFamily?, isDestructive: Boolean = false, onClick: () -> Unit) {
    val contentColor = if (isDestructive) Color(0xFFE53935) else TextDark
    Surface(modifier = Modifier.fillMaxWidth().clickable { onClick() }, shape = RoundedCornerShape(16.dp), color = CardSurface, shadowElevation = 1.dp) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = title, tint = contentColor)
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = contentColor, fontFamily = appFont)
            Spacer(modifier = Modifier.weight(1f))
            Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Navigate", tint = TextGray.copy(alpha = 0.5f))
        }
    }
}

// --- ALL BOTTOM SHEETS ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedFoundBottomSheet(
    viewModel: AuthViewModel,
    appFont: FontFamily?,
    onDismiss: () -> Unit,
    onPostClick: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val savedPosts by viewModel.savedPosts.collectAsState()
    var selectedCategory by remember { mutableStateOf("All") }

    // --- FIX: Updated categories to match your request perfectly ---
    val categories = listOf("All", "Academic", "Lost & Found", "General")

    // Filter logic
    val filteredPosts = if (selectedCategory == "All") {
        savedPosts
    } else {
        savedPosts.filter { it.category == selectedCategory }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AppBeige,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.75f)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "Saved Posts",
                fontWeight = FontWeight.Bold,
                fontFamily = appFont,
                fontSize = 22.sp,
                color = TextDark,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Filter Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    val bgColor by animateColorAsState(if (isSelected) PrimaryBlue else Color(0xFFEFE8DF))
                    val textColor by animateColorAsState(if (isSelected) Color.White else TextGray)

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(bgColor)
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(text = category, color = textColor, fontFamily = appFont, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (filteredPosts.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("No saved posts here.", color = TextGray, fontFamily = appFont)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filteredPosts, key = { it.id }) { post ->
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { dismissValue ->
                                if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                                    viewModel.unsavePost(post.id)
                                    true
                                } else {
                                    false
                                }
                            }
                        )

                        SwipeToDismissBox(
                            state = dismissState,
                            enableDismissFromStartToEnd = false,
                            backgroundContent = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 24.dp, vertical = 6.dp)
                                        .background(Color(0xFFFEE8E7), RoundedCornerShape(16.dp))
                                        .padding(end = 24.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Icon(imageVector = Icons.Outlined.Delete, contentDescription = "Unsave", tint = Color(0xFFD32F2F))
                                }
                            }
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)) {
                                MyPostCompactCard(
                                    post = post,
                                    appFont = appFont,
                                    onClick = { onPostClick(post.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPostsBottomSheet(
    viewModel: AuthViewModel,
    appFont: FontFamily?,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val myPosts by viewModel.myPosts.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current

    var selectedTab by remember { mutableStateOf("Active") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AppBeige,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.75f)
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(text = "My Posts", fontWeight = FontWeight.Bold, fontFamily = appFont, fontSize = 22.sp, color = TextDark)
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFEFE8DF), RoundedCornerShape(12.dp)).padding(4.dp)) {
                listOf("Active", "Resolved").forEach { tab ->
                    val isSelected = selectedTab == tab
                    val bgColor by animateColorAsState(if (isSelected) CardSurface else Color.Transparent)
                    val textColor by animateColorAsState(if (isSelected) PrimaryBlue else TextGray)

                    Box(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(bgColor).clickable { selectedTab = tab }.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = tab, color = textColor, fontFamily = appFont, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, fontSize = 14.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (selectedTab == "Resolved") {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { Text("No resolved posts yet.", color = TextGray, fontFamily = appFont) }
            } else if (myPosts.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { Text("You haven't posted anything.", color = TextGray, fontFamily = appFont) }
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(myPosts, key = { it.id }) { post ->
                        MyPostCompactCard(
                            post = post,
                            appFont = appFont,
                            onDelete = { viewModel.deletePost(post.id, context) }
                        )
                    }
                }
            }
        }
    }
}

// Updated Card to handle regular clicks AND optional delete buttons
@Composable
fun MyPostCompactCard(
    post: Post,
    appFont: FontFamily?,
    onClick: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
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

    fun formatSimpleDate(createdAt: String): String {
        return try {
            val timeStr = if (!createdAt.endsWith("Z") && !createdAt.contains("+")) "${createdAt}Z" else createdAt
            val instant = Instant.parse(timeStr)
            val duration = Duration.between(instant, Instant.now())
            when {
                duration.toDays() > 0 -> "${duration.toDays()}d ago"
                duration.toHours() > 0 -> "${duration.toHours()}h ago"
                else -> "${duration.toMinutes()}m ago"
            }
        } catch (e: Exception) { "Just now" }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        shadowElevation = 1.dp
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.background(tagBg, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                        Text(text = post.category, color = tagText, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = appFont)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = formatSimpleDate(post.createdAt), color = TextGray, fontSize = 12.sp, fontFamily = appFont)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = post.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark, fontFamily = appFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp).background(Color(0xFFFEE8E7), CircleShape)) {
                    Icon(imageVector = Icons.Outlined.Delete, contentDescription = "Delete", tint = Color(0xFFD32F2F), modifier = Modifier.size(18.dp))
                }
            } else {
                Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "View", tint = TextGray.copy(alpha = 0.5f))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileBottomSheet(
    viewModel: AuthViewModel,
    appFont: FontFamily?,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val profile by viewModel.userProfile.collectAsState()

    var fullName by remember { mutableStateOf(profile?.fullName ?: "") }
    var department by remember { mutableStateOf(profile?.department ?: "") }
    var semester by remember { mutableStateOf(profile?.semester ?: "") }

    val regNo = profile?.registrationNumber ?: ""
    val dob = profile?.dob ?: ""

    val departments = listOf("Computer Science", "Electrical", "Mechanical", "Civil", "Electronics")
    val semesters = listOf("1st Semester", "2nd Semester", "3rd Semester", "4th Semester", "5th Semester", "6th Semester", "7th Semester", "8th Semester")

    var expandedDept by remember { mutableStateOf(false) }
    var expandedSem by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AppBeige,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).imePadding().verticalScroll(rememberScrollState())
        ) {
            Text(text = "Edit Profile", fontWeight = FontWeight.Bold, fontFamily = appFont, fontSize = 22.sp, color = TextDark)
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full Name", color = TextGray) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(fontFamily = appFont, color = TextDark),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = CardSurface, unfocusedContainerColor = CardSurface, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = DividerColor)
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExposedDropdownMenuBox(expanded = expandedDept, onExpandedChange = { expandedDept = it }) {
                OutlinedTextField(
                    value = department, onValueChange = {}, readOnly = true, label = { Text("Department", color = TextGray) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDept) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = CardSurface, unfocusedContainerColor = CardSurface, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = DividerColor)
                )
                ExposedDropdownMenu(expanded = expandedDept, onDismissRequest = { expandedDept = false }, modifier = Modifier.background(CardSurface)) {
                    departments.forEach { dept -> DropdownMenuItem(text = { Text(dept, color = TextDark) }, onClick = { department = dept; expandedDept = false }) }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ExposedDropdownMenuBox(expanded = expandedSem, onExpandedChange = { expandedSem = it }) {
                OutlinedTextField(
                    value = semester, onValueChange = {}, readOnly = true, label = { Text("Semester", color = TextGray) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSem) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = CardSurface, unfocusedContainerColor = CardSurface, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = DividerColor)
                )
                ExposedDropdownMenu(expanded = expandedSem, onDismissRequest = { expandedSem = false }, modifier = Modifier.background(CardSurface)) {
                    semesters.forEach { sem -> DropdownMenuItem(text = { Text(sem, color = TextDark) }, onClick = { semester = sem; expandedSem = false }) }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.saveProfileData(fullName = fullName, regNo = regNo, department = department, dob = dob, semester = semester, onSuccess = { viewModel.fetchUserProfile(); onDismiss() }, onError = {}) },
                modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) { Text(text = "Save Changes", fontFamily = appFont, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp) }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}