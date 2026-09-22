package com.subha.lofo.presentation.feed

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subha.lofo.domain.model.Post
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import com.subha.lofo.data.network.SupabaseClient
import com.subha.lofo.domain.model.Like
import com.subha.lofo.domain.model.InsertLike
import com.subha.lofo.domain.model.Profile

class HomeViewModel : ViewModel() {

    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts: StateFlow<List<Post>> = _posts.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    init {
        fetchCurrentUser()
        fetchPosts()
    }

    private fun fetchCurrentUser() {
        viewModelScope.launch {
            try {
                val testProfile = SupabaseClient.client.from("profiles")
                    .select { limit(1) }
                    .decodeList<Profile>()
                    .firstOrNull()
                _currentUserId.value = testProfile?.id
            } catch (e: Exception) {}
        }
    }

    fun fetchPosts() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                Log.d("LOFO_DEBUG", "Fetching posts...")
                // 1. Query the 'posts' table
                val fetchedPosts = SupabaseClient.client.from("posts")
                    .select(columns = Columns.raw("*, profiles(*), comments(*)")) {
                        // Optional: add your order filters here
                        order("created_at", Order.DESCENDING)
                    }
                    .decodeList<Post>()
                Log.d("LOFO_DEBUG", "Fetched posts count: ${fetchedPosts.size}")
                
                // 2. Query the 'likes' table separately since there is no foreign key relationship in Supabase
                 val fetchedLikes = try {
                     SupabaseClient.client.from("likes").select().decodeList<Like>()
                 } catch (e: Exception) {
                     Log.e("LOFO_DEBUG", "Likes fetch failed", e)
                     emptyList()
                 }
                
                // 3. Combine them manually using our local mock
                val result = fetchedPosts.map { post ->
                    post.copy(likes = fetchedLikes.filter { it.postId == post.id })
                }

                // Update the UI state with the real data
                _posts.value = result
            } catch (e: Exception) {
                android.util.Log.e("LOFO_ERROR", "Supabase fetch completely failed!", e)
                // If the network fails, default to an empty list so it doesn't spin forever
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
                
                // 1. Check current state
                val postToUpdate = _posts.value.find { it.id == postId } ?: return@launch
                val hasLiked = postToUpdate.likes.any { it.userId == currentUserId }

                // 2. Optimistic UI Update (Change UI instantly before network call)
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

                // 3. Network Request to Supabase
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
                // This will print the exact Supabase rejection reason to your Logcat!
                println("SUPABASE LIKE ERROR: ${e.localizedMessage}")
                e.printStackTrace()
                
                // If the network call failed, revert the UI back to the true database state
                fetchPosts()
            }
        }
    }
}