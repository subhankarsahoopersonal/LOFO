package com.subha.lofo.presentation.post_details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subha.lofo.data.network.SupabaseClient
import com.subha.lofo.domain.model.Comment
import com.subha.lofo.domain.model.InsertComment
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

class PostDetailsViewModel : ViewModel() {

    private val _post = MutableStateFlow<Post?>(null)
    val post: StateFlow<Post?> = _post.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _comments = MutableStateFlow<List<Comment>>(emptyList())
    val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    // NEW: Secure state for the current logged-in user
    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    init {
        // Grab the real ID immediately when the screen opens
        _currentUserId.value = SupabaseClient.client.auth.currentUserOrNull()?.id
    }

    fun fetchComments(postId: String) {
        viewModelScope.launch {
            try {
                val fetchedComments = SupabaseClient.client.from("comments")
                    .select(columns = Columns.raw("*, profiles(*)")) {
                        filter { eq("post_id", postId) }
                        order("created_at", order = Order.DESCENDING)
                    }
                    .decodeList<Comment>()

                _comments.value = fetchedComments
            } catch (e: Exception) {
                println("SUPABASE FETCH COMMENTS ERROR: ${e.message}")
            }
        }
    }

    fun addComment(postId: String, content: String) {
        viewModelScope.launch {
            try {
                // FIX: Use the securely grabbed ID instead of the limit(1) test profile hack
                val authorId = _currentUserId.value ?: return@launch

                val newComment = InsertComment(
                    postId = postId,
                    authorId = authorId,
                    content = content
                )

                SupabaseClient.client.from("comments").insert(newComment)

                // Refresh data to show new comment and update counts
                fetchComments(postId)
                fetchPostDetails(postId)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchPostDetails(postId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // FIX: Use the exact same standard query format as HomeViewModel so "Anonymous" disappears
                val fetchedPost = SupabaseClient.client.from("posts")
                    .select(columns = Columns.raw("*, profiles(*), comments(*)")) {
                        filter { eq("id", postId) }
                    }
                    .decodeSingle<Post>()

                // NEW: Fetch likes for this specific post so the heart button actually works
                val fetchedLikes = try {
                    SupabaseClient.client.from("likes")
                        .select { filter { eq("post_id", postId) } }
                        .decodeList<Like>()
                } catch (e: Exception) {
                    emptyList()
                }

                _post.value = fetchedPost.copy(likes = fetchedLikes)
                fetchComments(postId)
            } catch (e: Exception) {
                println("SUPABASE FETCH ERROR: ${e.message}")
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    // NEW: Function to toggle likes directly from the Post Details screen
    fun toggleLike(postId: String) {
        viewModelScope.launch {
            try {
                val userId = _currentUserId.value ?: return@launch
                val currentPost = _post.value ?: return@launch

                val hasLiked = currentPost.likes.any { it.userId == userId }

                // Optimistic UI update (feels instant to the user)
                val newLikes = if (hasLiked) {
                    currentPost.likes.filter { it.userId != userId }
                } else {
                    currentPost.likes + Like(postId = postId, userId = userId)
                }
                _post.value = currentPost.copy(likes = newLikes)

                // Backend execution
                if (hasLiked) {
                    SupabaseClient.client.from("likes").delete {
                        filter {
                            eq("post_id", postId)
                            eq("user_id", userId)
                        }
                    }
                } else {
                    SupabaseClient.client.from("likes").insert(InsertLike(postId = postId, userId = userId))
                }
            } catch (e: Exception) {
                // Revert on failure
                fetchPostDetails(postId)
            }
        }
    }
}