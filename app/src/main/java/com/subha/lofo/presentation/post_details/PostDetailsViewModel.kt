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
import kotlinx.coroutines.withContext

class PostDetailsViewModel : ViewModel() {

    private val _post = MutableStateFlow<Post?>(null)
    val post: StateFlow<Post?> = _post.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _comments = MutableStateFlow<List<Comment>>(emptyList())
    val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    // NEW: State to track comment sort order
    private val _isNewestFirst = MutableStateFlow(true)
    val isNewestFirst: StateFlow<Boolean> = _isNewestFirst.asStateFlow()

    init {
        _currentUserId.value = SupabaseClient.client.auth.currentUserOrNull()?.id
    }

    // NEW: Function to toggle sort order locally for an instant UI update
    fun toggleCommentSort(postId: String) {
        _isNewestFirst.value = !_isNewestFirst.value

        // Sort the current list instantly without hitting the network
        _comments.value = if (_isNewestFirst.value) {
            _comments.value.sortedByDescending { it.createdAt }
        } else {
            _comments.value.sortedBy { it.createdAt }
        }
    }

    fun fetchComments(postId: String) {
        viewModelScope.launch {
            try {
                // FIX: Respect the current sort order when fetching from the database
                val orderDirection = if (_isNewestFirst.value) Order.DESCENDING else Order.ASCENDING

                val fetchedComments = SupabaseClient.client.from("comments")
                    .select(columns = Columns.raw("*, profiles(*)")) {
                        filter { eq("post_id", postId) }
                        order("created_at", order = orderDirection)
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
                val authorId = _currentUserId.value ?: return@launch

                val newComment = InsertComment(
                    postId = postId,
                    authorId = authorId,
                    content = content
                )

                SupabaseClient.client.from("comments").insert(newComment)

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
                val fetchedPost = SupabaseClient.client.from("posts")
                    .select(columns = Columns.raw("*, profiles(*), comments(*)")) {
                        filter { eq("id", postId) }
                    }
                    .decodeSingle<Post>()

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

    fun toggleLike(postId: String) {
        viewModelScope.launch {
            try {
                val userId = _currentUserId.value ?: return@launch
                val currentPost = _post.value ?: return@launch

                val hasLiked = currentPost.likes.any { it.userId == userId }

                val newLikes = if (hasLiked) {
                    currentPost.likes.filter { it.userId != userId }
                } else {
                    currentPost.likes + Like(postId = postId, userId = userId)
                }
                _post.value = currentPost.copy(likes = newLikes)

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
                fetchPostDetails(postId)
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