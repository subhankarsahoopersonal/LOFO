package com.subha.lofo.presentation.post_details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subha.lofo.data.network.SupabaseClient
import com.subha.lofo.data.repository.PostRepository
import com.subha.lofo.domain.model.Comment
import com.subha.lofo.domain.model.InsertComment
import com.subha.lofo.domain.model.InsertLike
import com.subha.lofo.domain.model.Like
import com.subha.lofo.domain.model.Post
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
data class SaveCheck(val post_id: String)

class PostDetailsViewModel : ViewModel() {

    private val _post = MutableStateFlow<Post?>(null)
    val post: StateFlow<Post?> = _post.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isCommentsLoading = MutableStateFlow(true)
    val isCommentsLoading: StateFlow<Boolean> = _isCommentsLoading.asStateFlow()

    private val _comments = MutableStateFlow<List<Comment>>(emptyList())
    val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    private val _isNewestFirst = MutableStateFlow(true)
    val isNewestFirst: StateFlow<Boolean> = _isNewestFirst.asStateFlow()

    private val _isSavedByMe = MutableStateFlow(false)
    val isSavedByMe: StateFlow<Boolean> = _isSavedByMe.asStateFlow()

    // NEW: Debounce job specifically for the details screen
    private var likeJob: Job? = null

    init {
        _currentUserId.value = SupabaseClient.client.auth.currentUserOrNull()?.id
    }

    fun toggleCommentSort(postId: String) {
        _isNewestFirst.value = !_isNewestFirst.value
        _comments.value = if (_isNewestFirst.value) {
            _comments.value.sortedByDescending { it.createdAt }
        } else {
            _comments.value.sortedBy { it.createdAt }
        }
    }

    fun fetchComments(postId: String, isBackgroundRefresh: Boolean = false) {
        viewModelScope.launch {
            if (!isBackgroundRefresh && _comments.value.isEmpty()) {
                _isCommentsLoading.value = true
            }
            try {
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
            } finally {
                _isCommentsLoading.value = false
            }
        }
    }

    fun addComment(postId: String, content: String) {
        viewModelScope.launch {
            try {
                val authorId = _currentUserId.value ?: return@launch
                val newComment = InsertComment(postId = postId, authorId = authorId, content = content)

                SupabaseClient.client.from("comments").insert(newComment)

                fetchPostDetails(postId, isBackgroundRefresh = true)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchPostDetails(postId: String, isBackgroundRefresh: Boolean = false) {
        viewModelScope.launch {
            val cachedPost = PostRepository.getPostById(postId)

            if (!isBackgroundRefresh && _post.value == null) {
                _isSavedByMe.value = PostRepository.isPostSaved(postId)
            }

            if (cachedPost != null && _post.value == null) {
                _post.value = cachedPost
                _isLoading.value = false
            } else if (!isBackgroundRefresh && _post.value == null) {
                _isLoading.value = true
            }

            try {
                val fetchedPost = SupabaseClient.client.from("posts")
                    .select(columns = Columns.raw("*, profiles!posts_author_id_fkey(*), comments(*)")) {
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

                val userId = _currentUserId.value
                if (userId != null) {
                    try {
                        val saves = SupabaseClient.client.from("saves")
                            .select(columns = Columns.raw("post_id")) {
                                filter {
                                    eq("post_id", postId)
                                    eq("user_id", userId)
                                }
                            }.decodeList<SaveCheck>()
                        _isSavedByMe.value = saves.isNotEmpty()
                    } catch (e: Exception) {
                        _isSavedByMe.value = false
                    }
                }

                _post.value = fetchedPost.copy(likes = fetchedLikes)
                fetchComments(postId, isBackgroundRefresh)
            } catch (e: Exception) {
                println("SUPABASE FETCH ERROR: ${e.message}")
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleLike(postId: String) {
        val userId = _currentUserId.value ?: return
        val currentPost = _post.value ?: return
        val hasLiked = currentPost.likes.any { it.userId == userId }

        // Optimistic update
        val newLikes = if (hasLiked) {
            currentPost.likes.filter { it.userId != userId }
        } else {
            currentPost.likes + Like(postId = postId, userId = userId)
        }
        _post.value = currentPost.copy(likes = newLikes)

        // Cancel previous job
        likeJob?.cancel()

        // Start Debounced Job
        likeJob = viewModelScope.launch(Dispatchers.IO) {
            delay(500) // Wait for them to stop tapping

            try {
                if (hasLiked) {
                    SupabaseClient.client.from("likes").delete {
                        filter { eq("post_id", postId); eq("user_id", userId) }
                    }
                    // Clean up notifications explicitly!
                    SupabaseClient.client.from("notifications").delete {
                        filter {
                            eq("post_id", postId)
                            eq("actor_id", userId)
                            eq("type", "LIKE")
                        }
                    }
                } else {
                    SupabaseClient.client.from("likes").insert(InsertLike(postId = postId, userId = userId))
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    fetchPostDetails(postId, isBackgroundRefresh = true)
                }
            }
        }
    }

    fun toggleSave(postId: String) {
        viewModelScope.launch {
            val userId = _currentUserId.value ?: return@launch
            val currentlySaved = _isSavedByMe.value

            _isSavedByMe.value = !currentlySaved

            val updatedSavedPosts = if (_isSavedByMe.value) {
                PostRepository.getSavedPosts() + postId
            } else {
                PostRepository.getSavedPosts() - postId
            }
            PostRepository.updateSavedPosts(updatedSavedPosts)

            try {
                if (currentlySaved) {
                    SupabaseClient.client.from("saves").delete {
                        filter { eq("post_id", postId); eq("user_id", userId) }
                    }
                } else {
                    val saveMap = mapOf("post_id" to postId, "user_id" to userId)
                    SupabaseClient.client.from("saves").insert(saveMap)
                }
            } catch (e: Exception) {
                _isSavedByMe.value = currentlySaved

                val rolledBackSavedPosts = if (currentlySaved) {
                    PostRepository.getSavedPosts() + postId
                } else {
                    PostRepository.getSavedPosts() - postId
                }
                PostRepository.updateSavedPosts(rolledBackSavedPosts)

                println("SUPABASE SAVE ERROR: ${e.message}")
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