package com.subha.lofo.presentation.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subha.lofo.data.network.SupabaseClient
import com.subha.lofo.domain.model.InsertLike
import com.subha.lofo.domain.model.Like
import com.subha.lofo.domain.model.Post
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

// NEW: A tiny data class just to grab the ID of unread notifications
@Serializable
data class UnreadCheck(val id: String)

class HomeViewModel : ViewModel() {

    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts: StateFlow<List<Post>> = _posts.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // NEW: Live state for the blue dot
    private val _hasUnreadNotifications = MutableStateFlow(false)
    val hasUnreadNotifications: StateFlow<Boolean> = _hasUnreadNotifications.asStateFlow()

    init {
        fetchCurrentUser()
        fetchPosts()
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    private fun fetchCurrentUser() {
        _currentUserId.value = SupabaseClient.client.auth.currentUserOrNull()?.id
    }

    // NEW: Function to check if the user has any unread notifications
    private fun checkUnreadNotifications() {
        viewModelScope.launch {
            try {
                val userId = _currentUserId.value ?: return@launch
                val unreadList = SupabaseClient.client.from("notifications")
                    .select(columns = Columns.raw("id")) {
                        filter {
                            eq("user_id", userId)
                            eq("is_unread", true)
                        }
                        // Limit to 1 because we only care IF one exists, not how many
                        limit(1)
                    }
                    .decodeList<UnreadCheck>()

                _hasUnreadNotifications.value = unreadList.isNotEmpty()
            } catch (e: Exception) {
                _hasUnreadNotifications.value = false
            }
        }
    }

    fun fetchPosts() {
        viewModelScope.launch {
            _isLoading.value = true

            // NEW: Every time we refresh the feed, check for new notifications too!
            checkUnreadNotifications()

            try {
                val fetchedPosts = SupabaseClient.client.from("posts")
                    .select(columns = Columns.raw("*, profiles(*), comments(*)")) {
                        order("created_at", Order.DESCENDING)
                    }
                    .decodeList<Post>()

                val fetchedLikes = try {
                    SupabaseClient.client.from("likes").select().decodeList<Like>()
                } catch (e: Exception) {
                    emptyList()
                }

                val result = fetchedPosts.map { post ->
                    post.copy(likes = fetchedLikes.filter { it.postId == post.id })
                }

                _posts.value = result
            } catch (e: Exception) {
                _posts.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleLike(postId: String) {
        viewModelScope.launch {
            try {
                val currentUserId = _currentUserId.value ?: return@launch

                val postToUpdate = _posts.value.find { it.id == postId } ?: return@launch
                val hasLiked = postToUpdate.likes.any { it.userId == currentUserId }

                val updatedPosts = _posts.value.map { post ->
                    if (post.id == postId) {
                        val newLikes = if (hasLiked) {
                            post.likes.filter { it.userId != currentUserId }
                        } else {
                            post.likes + Like(postId = postId, userId = currentUserId)
                        }
                        post.copy(likes = newLikes)
                    } else post
                }
                _posts.value = updatedPosts

                if (hasLiked) {
                    SupabaseClient.client.from("likes")
                        .delete {
                            filter {
                                eq("post_id", postId)
                                eq("user_id", currentUserId)
                            }
                        }
                } else {
                    val newLike = InsertLike(
                        postId = postId,
                        userId = currentUserId
                    )
                    SupabaseClient.client.from("likes").insert(newLike)
                }

            } catch (e: Exception) {
                fetchPosts()
            }
        }
    }

    fun reportPost(postId: String, reason: String, context: android.content.Context) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val userId = _currentUserId.value ?: return@launch

                val reportData = mapOf(
                    "post_id" to postId,
                    "reporter_id" to userId,
                    "reason" to reason
                )

                SupabaseClient.client.from("post_reports").insert(reportData)

                withContext(kotlinx.coroutines.Dispatchers.Main) {
                    android.widget.Toast.makeText(context, "Report submitted. Thank you for keeping LO&FO safe.", android.widget.Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                    val errorMsg = e.message ?: "Failed to report post"
                    android.widget.Toast.makeText(context, errorMsg, android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}