package com.subha.lofo.presentation.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Brand Kit Colors
val BrandPrimary = Color(0xFF5B6EE8)
val BrandBackground = Color(0xFFF2E7C9)
val BrandText = Color(0xFF12100B)
val BrandSurface = Color(0xFFFBF4DE)

@Composable
fun ProfileScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandBackground)
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        ProfileTopBar()

        Spacer(modifier = Modifier.height(32.dp))

        ProfileAvatar()

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Subhankar Sahoo",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = BrandText
        )
        Text(
            text = "CSE • AI & ML",
            fontSize = 14.sp,
            color = BrandText.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        UserStatsCard()

        Spacer(modifier = Modifier.height(24.dp))

        ProfileMenu()

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun ProfileTopBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = BrandText)) { append("LO") }
                withStyle(SpanStyle(color = BrandPrimary)) { append("FO") }
            },
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Icon(
            imageVector = Icons.Outlined.Settings,
            contentDescription = "Settings",
            tint = BrandText,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
fun ProfileAvatar() {
    Box(contentAlignment = Alignment.BottomEnd) {
        Surface(
            modifier = Modifier.size(110.dp),
            shape = CircleShape,
            color = Color.LightGray // Replace with AsyncImage for actual user photo
        ) {
            // Profile image loads here
        }

        Surface(
            modifier = Modifier
                .size(34.dp)
                .offset(x = (-4).dp, y = (-4).dp),
            shape = CircleShape,
            color = BrandPrimary,
            border = BorderStroke(2.dp, BrandBackground)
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

@Composable
fun UserStatsCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = BrandSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatItem(count = "24", label = "Posts")
            HorizontalDivider(
                modifier = Modifier
                    .height(32.dp)
                    .width(1.dp),
                color = BrandText.copy(alpha = 0.15f)
            )
            StatItem(count = "18", label = "Comments")
            HorizontalDivider(
                modifier = Modifier
                    .height(32.dp)
                    .width(1.dp),
                color = BrandText.copy(alpha = 0.15f)
            )
            StatItem(count = "12", label = "Saved")
        }
    }
}

@Composable
fun StatItem(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = BrandText
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = BrandText.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun ProfileMenu() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ProfileMenuOption(icon = Icons.AutoMirrored.Outlined.Article, title = "My Posts")
        ProfileMenuOption(icon = Icons.Outlined.BookmarkBorder, title = "Saved / Found")
        ProfileMenuOption(icon = Icons.Outlined.PersonOutline, title = "Edit Profile")
        ProfileMenuOption(icon = Icons.Outlined.Settings, title = "Settings")
        ProfileMenuOption(icon = Icons.AutoMirrored.Filled.ExitToApp, title = "Log Out")
    }
}

@Composable
fun ProfileMenuOption(icon: ImageVector, title: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* Handle navigation */ },
        shape = RoundedCornerShape(16.dp),
        color = BrandSurface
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
                tint = BrandText
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = BrandText
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Navigate",
                tint = BrandText.copy(alpha = 0.4f)
            )
        }
    }
}