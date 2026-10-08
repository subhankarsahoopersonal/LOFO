package com.subha.lofo.presentation.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subha.lofo.data.network.SupabaseClient
import com.subha.lofo.data.repository.PostRepository
import com.subha.lofo.domain.model.InsertLike
import com.subha.lofo.domain.model.Like
import com.subha.lofo.domain.model.Post
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.coroutines.Dispatchers

@Serializable
data class UnreadCheck(val id: String)

@Serializable
data class InsertSave(
    @kotlinx.serialization.SerialName("post_id") val postId: String,
    @kotlinx.serialization.SerialName("user_id") val userId: String
)

@Serializable
data class SaveRecord(
    @kotlinx.serialization.SerialName("post_id") val postId: String,
    @kotlinx.serialization.SerialName("user_id") val userId: String
)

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

    private val _hasUnreadNotifications = MutableStateFlow(false)
    val hasUnreadNotifications: StateFlow<Boolean> = _hasUnreadNotifications.asStateFlow()

    private val _savedPostIds = MutableStateFlow<Set<String>>(emptySet())
    val savedPostIds: StateFlow<Set<String>> = _savedPostIds.asStateFlow()

    // NEW: The Job map to handle rapid-tap debouncing for each specific post!
    private val likeJobs = mutableMapOf<String, Job>()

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
            checkUnreadNotifications()

            var tempPosts = emptyList<Post>()
            var fetchFailed = false

            try {
                tempPosts = SupabaseClient.client.from("posts")
                    .select(columns = Columns.raw("*, profiles!posts_author_id_fkey(*), comments(*)")) {
                        order("created_at", Order.DESCENDING)
                    }
                    .decodeList<Post>()
            } catch (e: Exception) {
                fetchFailed = true
                println("🚨 POSTS FETCH ERROR: ${e.message}")
            }

            val fetchedLikes = try {
                SupabaseClient.client.from("likes").select().decodeList<Like>()
            } catch (e: Exception) {
                println("🚨 LIKES FETCH ERROR: ${e.message}")
                emptyList()
            }

            val currentUserId = _currentUserId.value
            if (currentUserId != null) {
                try {
                    val fetchedSaves = SupabaseClient.client.from("saves")
                        .select(columns = Columns.raw("post_id, user_id")) {
                            filter { eq("user_id", currentUserId) }
                        }
                        .decodeList<SaveRecord>()
                    _savedPostIds.value = fetchedSaves.map { it.postId }.toSet()

                    PostRepository.updateSavedPosts(_savedPostIds.value)
                } catch (e: Exception) {
                    println("🚨 SAVES FETCH ERROR: ${e.message}")
                    _savedPostIds.value = emptySet()
                    PostRepository.updateSavedPosts(emptySet())
                }
            }

            if (!fetchFailed) {
                val result = tempPosts.map { post ->
                    post.copy(likes = fetchedLikes.filter { it.postId == post.id })
                }
                _posts.value = result
                PostRepository.updatePosts(result)
            }

            _isLoading.value = false
        }
    }

    fun toggleLike(postId: String) {
        val currentUserId = _currentUserId.value ?: return
        val postToUpdate = _posts.value.find { it.id == postId } ?: return
        val hasLiked = postToUpdate.likes.any { it.userId == currentUserId }

        // 1. Optimistic UI - Update the screen instantly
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
        PostRepository.updatePosts(updatedPosts)

        // 2. Cancel any previous network call for this specific post
        likeJobs[postId]?.cancel()

        // 3. Start a new Job with a delay (The Debounce Shield)
        likeJobs[postId] = viewModelScope.launch(Dispatchers.IO) {
            delay(500) // Wait half a second to see if they tap it again!

            try {
                if (hasLiked) {
                    // FINAL DECISION: They unliked it. Remove the like from the DB.
                    SupabaseClient.client.from("likes").delete {
                        filter {
                            eq("post_id", postId)
                            eq("user_id", currentUserId)
                        }
                    }
                    // DATABASE CLEANUP: Explicitly destroy the notification to prevent ghost blue dots
                    SupabaseClient.client.from("notifications").delete {
                        filter {
                            eq("post_id", postId)
                            eq("actor_id", currentUserId)
                            eq("type", "LIKE")
                        }
                    }
                } else {
                    // FINAL DECISION: They liked it. Insert the new like.
                    // (Supabase triggers will automatically handle the new notification)
                    val newLike = InsertLike(postId = postId, userId = currentUserId)
                    SupabaseClient.client.from("likes").insert(newLike)
                }
            } catch (e: Exception) {
                println("🚨 SUPABASE LIKE ERROR: ${e.message}")
                // If it fails, refresh from server to fix the UI
                withContext(Dispatchers.Main) { fetchPosts() }
            }
        }
    }

    fun toggleSave(postId: String) {
        viewModelScope.launch {
            val currentUserId = _currentUserId.value ?: return@launch
            val isCurrentlySaved = _savedPostIds.value.contains(postId)

            _savedPostIds.value = if (isCurrentlySaved) {
                _savedPostIds.value - postId
            } else {
                _savedPostIds.value + postId
            }

            PostRepository.updateSavedPosts(_savedPostIds.value)

            try {
                if (isCurrentlySaved) {
                    SupabaseClient.client.from("saves").delete {
                        filter {
                            eq("post_id", postId)
                            eq("user_id", currentUserId)
                        }
                    }
                } else {
                    val newSave = InsertSave(postId = postId, userId = currentUserId)
                    SupabaseClient.client.from("saves").insert(newSave)
                }
            } catch (e: Exception) {
                println("🚨 SUPABASE SAVE ERROR: ${e.message}")
                e.printStackTrace()

                _savedPostIds.value = if (isCurrentlySaved) {
                    _savedPostIds.value + postId
                } else {
                    _savedPostIds.value - postId
                }

                PostRepository.updateSavedPosts(_savedPostIds.value)
            }
        }
    }

    fun reportPost(postId: String, reason: String, context: android.content.Context) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val userId = _currentUserId.value ?: return@launch
                val reportData = mapOf("post_id" to postId, "reporter_id" to userId, "reason" to reason)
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