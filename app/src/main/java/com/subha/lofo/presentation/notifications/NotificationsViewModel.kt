package com.subha.lofo.presentation.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subha.lofo.data.network.SupabaseClient
import com.subha.lofo.domain.model.Post
import com.subha.lofo.domain.model.Profile
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

@Serializable
data class NotificationDto(
    val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("actor_id") val actorId: String,
    val type: String,
    @SerialName("post_id") val postId: String? = null,
    @SerialName("is_unread") val isUnread: Boolean = true,
    @SerialName("created_at") val createdAt: String
)

class NotificationsViewModel : ViewModel() {
    private val _groupedNotifications = MutableStateFlow<Map<String, List<NotificationItem>>>(emptyMap())
    val groupedNotifications: StateFlow<Map<String, List<NotificationItem>>> = _groupedNotifications.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // NEW: Single Source of Truth for the blue dot!
    private val _hasUnread = MutableStateFlow(false)
    val hasUnread: StateFlow<Boolean> = _hasUnread.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                SupabaseClient.client.auth.awaitInitialization()
                if (SupabaseClient.client.auth.currentUserOrNull() != null) {
                    fetchNotifications(isInitialLoad = true)
                } else {
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _isLoading.value = false
            }
        }
    }

    fun fetchNotifications(isInitialLoad: Boolean = false) {
        viewModelScope.launch {
            if (_groupedNotifications.value.isEmpty()) {
                _isLoading.value = true
            }

            try {
                val userId = SupabaseClient.client.auth.currentUserOrNull()?.id ?: return@launch

                val rawNotifs = SupabaseClient.client.from("notifications")
                    .select {
                        filter { eq("user_id", userId) }
                        order("created_at", order = Order.DESCENDING)
                    }
                    .decodeList<NotificationDto>()

                val actorIds = rawNotifs.map { it.actorId }.distinct()
                val postIds = rawNotifs.mapNotNull { it.postId }.distinct()

                val profiles = if (actorIds.isNotEmpty()) {
                    SupabaseClient.client.from("profiles")
                        .select { filter { isIn("id", actorIds) } }
                        .decodeList<Profile>()
                } else emptyList()

                val posts = if (postIds.isNotEmpty()) {
                    SupabaseClient.client.from("posts")
                        .select { filter { isIn("id", postIds) } }
                        .decodeList<Post>()
                } else emptyList()

                val uiItems = rawNotifs.map { dto ->
                    val actor = profiles.find { it.id == dto.actorId }
                    val post = posts.find { it.id == dto.postId }

                    val type = when (dto.type) {
                        "COMMENT" -> NotificationType.COMMENT
                        "LIKE" -> NotificationType.LIKE
                        else -> NotificationType.SYSTEM
                    }

                    val title = when (dto.type) {
                        "COMMENT" -> "New comment on your post"
                        "LIKE" -> "New like on your post"
                        else -> "Notification"
                    }

                    val actorName = actor?.fullName ?: "Someone"
                    val postTitle = post?.title ?: "a post"

                    val description = when (dto.type) {
                        "COMMENT" -> "$actorName commented on your post\n\"$postTitle\""
                        "LIKE" -> "$actorName liked your post\n\"$postTitle\""
                        else -> "You have a new update."
                    }

                    NotificationItem(
                        id = dto.id,
                        type = type,
                        title = title,
                        description = description,
                        timeAgo = getTimeAgo(dto.createdAt),
                        isUnread = dto.isUnread,
                        createdAt = dto.createdAt,
                        postId = dto.postId
                    )
                }

                _groupedNotifications.value = groupNotificationsByDate(uiItems)

                // NEW: Update the blue dot state whenever we fetch!
                _hasUnread.value = uiItems.any { it.isUnread }

            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            try {
                val currentGroups = _groupedNotifications.value.toMutableMap()
                for ((key, list) in currentGroups) {
                    currentGroups[key] = list.map {
                        if (it.id == notificationId) it.copy(isUnread = false) else it
                    }
                }
                _groupedNotifications.value = currentGroups

                // NEW: Instantly update the blue dot state when an item is tapped!
                _hasUnread.value = currentGroups.values.flatten().any { it.isUnread }

                SupabaseClient.client.from("notifications")
                    .update({ set("is_unread", false) }) {
                        filter { eq("id", notificationId) }
                    }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun getTimeAgo(createdAt: String): String {
        return try {
            val timeString = if (!createdAt.endsWith("Z") && !createdAt.contains("+")) "${createdAt}Z" else createdAt
            val postTime = Instant.parse(timeString)
            val now = Instant.now()
            val seconds = java.time.Duration.between(postTime, now).seconds

            when {
                seconds < 60 -> "Just now"
                seconds < 3600 -> "${seconds / 60}m ago"
                seconds < 86400 -> "${seconds / 3600}h ago"
                seconds < 2592000 -> "${seconds / 86400}d ago"
                else -> "${seconds / 2592000}mo ago"
            }
        } catch (e: Exception) {
            "Just now"
        }
    }

    private fun groupNotificationsByDate(items: List<NotificationItem>): Map<String, List<NotificationItem>> {
        val today = mutableListOf<NotificationItem>()
        val yesterday = mutableListOf<NotificationItem>()
        val earlier = mutableListOf<NotificationItem>()

        val now = Instant.now()
        val zone = ZoneId.systemDefault()
        val todayStart = now.atZone(zone).toLocalDate().atStartOfDay(zone).toInstant()
        val yesterdayStart = todayStart.minus(1, ChronoUnit.DAYS)

        for (item in items) {
            try {
                val timeString = if (!item.createdAt.endsWith("Z") && !item.createdAt.contains("+")) "${item.createdAt}Z" else item.createdAt
                val itemTime = Instant.parse(timeString)

                if (itemTime.isAfter(todayStart)) {
                    today.add(item)
                } else if (itemTime.isAfter(yesterdayStart)) {
                    yesterday.add(item)
                } else {
                    earlier.add(item)
                }
            } catch (e: Exception) {
                today.add(item)
            }
        }

        val result = mutableMapOf<String, List<NotificationItem>>()
        if (today.isNotEmpty()) result["Today"] = today
        if (yesterday.isNotEmpty()) result["Yesterday"] = yesterday
        if (earlier.isNotEmpty()) result["Earlier"] = earlier
        return result
    }
}