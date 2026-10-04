package com.subha.lofo.presentation.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subha.lofo.R
import com.subha.lofo.presentation.auth.AuthViewModel
import com.subha.lofo.presentation.auth.UserStats

// --- Unified Brand Colors ---
val AppBeige = Color(0xFFF6EFE6)
val TextDark = Color(0xFF1E1E1E)
val TextGray = Color(0xFF6E6E6E)
val PrimaryBlue = Color(0xFF385EFA)
val DividerColor = Color(0xFFE5DCD0)
val CardSurface = Color(0xFFFFFFFF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: AuthViewModel,
    onLogoutClick: () -> Unit
) {
    val profile by viewModel.userProfile.collectAsState()
    val stats by viewModel.userStats.collectAsState() // NEW: Collect the live stats

    LaunchedEffect(Unit) {
        viewModel.fetchUserProfile()
    }

    val appFont = MaterialTheme.typography.bodyLarge.fontFamily
    val appName = stringResource(id = R.string.app_name)

    val context = androidx.compose.ui.platform.LocalContext.current
    val photoPickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            // Simply pass the raw URI and Context straight to our upgraded ViewModel!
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
            // --- UX UPDATED: CenterAlignedTopAppBar guarantees perfect centering ---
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
                avatarUrl = profile?.avatarUrl, // Will pull from your database
                onCameraClick = {
                    photoPickerLauncher.launch(
                        androidx.activity.result.PickVisualMediaRequest(
                            androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = profile?.fullName ?: "Loading...",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark,
                fontFamily = appFont
            )
            Text(
                text = "${profile?.department ?: "No Department"} • ${profile?.semester ?: "No Semester"}",
                fontSize = 14.sp,
                color = TextGray,
                fontFamily = appFont
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Pass the real stats down to the card
            UserStatsCard(appFont = appFont, stats = stats)

            Spacer(modifier = Modifier.height(24.dp))

            ProfileMenu(appFont = appFont, onLogoutClick = onLogoutClick)

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun ProfileAvatar(
    avatarUrl: String?,
    onCameraClick: () -> Unit
) {
    Box(contentAlignment = Alignment.BottomEnd) {
        // Automatically loads the image from Supabase, or shows a gray circle if null
        Surface(
            modifier = Modifier.size(110.dp),
            shape = CircleShape,
            color = Color.LightGray
        ) {
            if (avatarUrl != null) {
                coil.compose.AsyncImage(
                    model = avatarUrl,
                    contentDescription = "Profile Picture",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            }
        }

        Surface(
            modifier = Modifier
                .size(36.dp)
                .offset(x = (-4).dp, y = (-4).dp)
                .clickable { onCameraClick() }, // Makes the camera button clickable!
            shape = CircleShape,
            color = PrimaryBlue,
            border = BorderStroke(3.dp, AppBeige)
        ) {
            Icon(
                imageVector = Icons.Outlined.CameraAlt,
                contentDescription = "Change Avatar",
                tint = Color.White,
                modifier = Modifier.padding(6.dp)
            )
        }
    }
}

// Updated to accept the live stats data
@Composable
fun UserStatsCard(appFont: FontFamily?, stats: UserStats) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatItem(count = stats.posts.toString(), label = "Posts", appFont = appFont)
            HorizontalDivider(
                modifier = Modifier
                    .height(32.dp)
                    .width(1.dp),
                color = DividerColor
            )
            StatItem(count = stats.likes.toString(), label = "Likes", appFont = appFont) // Changed to Likes
            HorizontalDivider(
                modifier = Modifier
                    .height(32.dp)
                    .width(1.dp),
                color = DividerColor
            )
            StatItem(count = stats.comments.toString(), label = "Comments", appFont = appFont) // Changed to Comments
        }
    }
}

@Composable
fun StatItem(count: String, label: String, appFont: FontFamily?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count,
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
fun ProfileMenu(appFont: FontFamily?, onLogoutClick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ProfileMenuOption(icon = Icons.AutoMirrored.Outlined.Article, title = "My Posts", appFont = appFont) {}
        ProfileMenuOption(icon = Icons.Outlined.BookmarkBorder, title = "Saved / Found", appFont = appFont) {}
        ProfileMenuOption(icon = Icons.Outlined.PersonOutline, title = "Edit Profile", appFont = appFont) {}
        ProfileMenuOption(icon = Icons.Outlined.Settings, title = "Settings", appFont = appFont) {}

        ProfileMenuOption(
            icon = Icons.AutoMirrored.Filled.ExitToApp,
            title = "Log Out",
            appFont = appFont,
            isDestructive = true,
            onClick = onLogoutClick
        )
    }
}

@Composable
fun ProfileMenuOption(
    icon: ImageVector,
    title: String,
    appFont: FontFamily?,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    val contentColor = if (isDestructive) Color(0xFFE53935) else TextDark

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = contentColor
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = contentColor,
                fontFamily = appFont
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Navigate",
                tint = TextGray.copy(alpha = 0.5f)
            )
        }
    }
}