package com.subha.lofo.presentation.post_details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subha.lofo.data.network.SupabaseClient
import com.subha.lofo.domain.model.Post
import com.subha.lofo.domain.model.Comment
import com.subha.lofo.domain.model.Profile
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import com.subha.lofo.domain.model.InsertComment
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PostDetailsViewModel : ViewModel() {

    // Nullable Post because we don't have it before it loads
    private val _post = MutableStateFlow<Post?>(null)
    val post: StateFlow<Post?> = _post.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // 1. Update state to hold real Comment objects
    private val _comments = MutableStateFlow<List<Comment>>(emptyList())
    val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    // 2. Fetch comments for this specific post
    fun fetchComments(postId: String) {
        viewModelScope.launch {
            try {
                val fetchedComments = SupabaseClient.client.from("comments")
                    // Fetch comments AND the author's profile data simultaneously
                    .select(columns = Columns.raw("*, author:profiles(*)")) {
                        filter { eq("post_id", postId) }
                        order("created_at", order = Order.DESCENDING) // Newest at the top
                    }
                    .decodeList<Comment>()

                _comments.value = fetchedComments
            } catch (e: Exception) {
                println("SUPABASE FETCH COMMENTS ERROR: ${e.message}")
            }
        }
    }

    // 3. Insert a new comment
    fun addComment(postId: String, content: String) {
        viewModelScope.launch {
            try {
                // 1. MVP: Grab the first available profile to act as the author
                val testProfile = SupabaseClient.client.postgrest["profiles"]
                    .select { limit(1) }
                    .decodeList<Profile>()
                    .firstOrNull()

                val authorId = testProfile?.id ?: return@launch

                // 2. Prepare the data payload
                val newComment = InsertComment(
                    postId = postId,
                    authorId = authorId,
                    content = content
                )

                // 3. Send it to Supabase
                SupabaseClient.client.postgrest["comments"].insert(newComment)

                // 4. Trigger a refresh to show the new comment on screen
                // IMPORTANT: Replace this with the function you use to fetch comments!
                fetchComments(postId)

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
                    .select(columns = Columns.raw("*, author:profiles(*)")) {
                        filter {
                            eq("id", postId)
                        }
                    }
                    .decodeSingle<Post>() // Decode one exact match

                _post.value = fetchedPost
                fetchComments(postId)
            } catch (e: Exception) {
                println("SUPABASE FETCH ERROR: ${e.message}")
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }
}