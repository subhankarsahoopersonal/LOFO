package com.subha.lofo.presentation.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- Custom Color Palette ---
val AppBeige = Color(0xFFF6EFE6)
val TextDark = Color(0xFF1E1E1E)
val TextGray = Color(0xFF6E6E6E)
val PrimaryBlue = Color(0xFF385EFA)
val SearchBg = Color(0xFFFFFFFF)

// --- Tag Colors ---
val TagPurpleBg = Color(0xFFE9E4FE)
val TagPurpleText = Color(0xFF7A59E3)
val TagGreenBg = Color(0xFFDFF5E8)
val TagGreenText = Color(0xFF2EA667)
val TagBlueBg = Color(0xFFDFEAFF)
val TagBlueText = Color(0xFF4980F0)

// --- Data Models ---
enum class NotificationType {
    COMMENT, SAVED, TEAMMATE, EVENT, ACADEMIC_POST, FOLLOWER, ANNOUNCEMENT, SYSTEM
}

data class NotificationItem(
    val id: String,
    val type: NotificationType,
    val title: String,
    val description: String,
    val timeAgo: String,
    val isUnread: Boolean = false
)

@Composable
fun NotificationsScreen(
    onBackClick: () -> Unit
) {
    val notifications = remember {
        listOf(
            "Today" to listOf(
                NotificationItem("1", NotificationType.COMMENT, "New comment on your post", "Riya Verma commented on your post\n\"Can anyone share notes for DSA Unit 2?\"", "2h ago", true),
                NotificationItem("2", NotificationType.SAVED, "Post saved", "Someone saved your post\n\"Lost my AirPods near the library\"", "4h ago", true),
                NotificationItem("3", NotificationType.TEAMMATE, "New teammate request", "Karan Mehta wants to collaborate on\n\"Hackathon 2026\"", "6h ago", true)
            ),
            "Yesterday" to listOf(
                NotificationItem("4", NotificationType.EVENT, "Event update", "Campus fest registrations are now open!", "1d ago"),
                NotificationItem("5", NotificationType.ACADEMIC_POST, "New post in Academic Help", "Aarav Sharma posted \"DBMS Important PYQs\"", "1d ago"),
                NotificationItem("6", NotificationType.FOLLOWER, "New follower", "Sneha Patil started following you", "1d ago")
            ),
            "Earlier" to listOf(
                NotificationItem("7", NotificationType.ANNOUNCEMENT, "Announcement", "Library timings have been updated.", "3d ago"),
                NotificationItem("8", NotificationType.SYSTEM, "System notification", "Your profile information was updated successfully.", "5d ago")
            )
        )
    }

    Scaffold(
        containerColor = AppBeige,
        topBar = {
            NotificationsHeader(onBackClick = onBackClick)
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(bottom = 40.dp)
        ) {
            notifications.forEach { (timeGroup, items) ->
                item {
                    Text(
                        text = timeGroup,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextGray,
                        modifier = Modifier.padding(top = 24.dp, bottom = 12.dp)
                    )
                }
                items(items, key = { it.id }) { notification ->
                    NotificationCard(notification = notification)
                }
            }
        }
    }
}

@Composable
fun NotificationsHeader(onBackClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .statusBarsPadding()
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = TextDark)) { append("LO&") }
                withStyle(SpanStyle(color = PrimaryBlue)) { append("FO") }
            },
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-1).sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(32.dp)
                    .offset(x = (-8).dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextDark,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Notifications",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
        }
    }
}

@Composable
fun NotificationCard(notification: NotificationItem) {
    // Map notification types directly to your official brand tag colors
    val (iconVector, iconBgColor, iconColor) = when (notification.type) {
        NotificationType.COMMENT, NotificationType.ACADEMIC_POST -> Triple(Icons.Outlined.School, TagPurpleBg, TagPurpleText)
        NotificationType.SAVED, NotificationType.FOLLOWER -> Triple(Icons.Outlined.BookmarkBorder, TagGreenBg, TagGreenText)
        NotificationType.TEAMMATE -> Triple(Icons.Outlined.PeopleOutline, TagBlueBg, TagBlueText)
        NotificationType.EVENT, NotificationType.SYSTEM -> Triple(Icons.Outlined.Notifications, TagBlueBg, TagBlueText)
        NotificationType.ANNOUNCEMENT -> Triple(Icons.Outlined.Campaign, TagPurpleBg, TagPurpleText)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { /* Handle Click */ },
        color = SearchBg,
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(iconBgColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = notification.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = notification.description,
                    fontSize = 14.sp,
                    color = TextGray,
                    lineHeight = 20.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.width(50.dp)
            ) {
                Text(
                    text = notification.timeAgo,
                    fontSize = 12.sp,
                    color = TextGray
                )
                if (notification.isUnread) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(PrimaryBlue, CircleShape)
                    )
                }
            }
        }
    }
}