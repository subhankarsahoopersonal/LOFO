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
        // FIX: Directly grab the secure ID from the Auth session instead of querying the table
        _currentUserId.value = SupabaseClient.client.auth.currentUserOrNull()?.id
    }

    fun fetchPosts() {
        viewModelScope.launch {
            _isLoading.value = true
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
                // If Supabase rejects the like (e.g., network error), revert UI to truth
                fetchPosts()
            }
        }
    }

    fun reportPost(postId: String, reason: String, context: android.content.Context) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val userId = _currentUserId.value ?: return@launch

                // Using a Map so you don't need to create a whole new Data Class!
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
                    // This catches your SQL trigger rate-limit error perfectly!
                    val errorMsg = e.message ?: "Failed to report post"
                    android.widget.Toast.makeText(context, errorMsg, android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}