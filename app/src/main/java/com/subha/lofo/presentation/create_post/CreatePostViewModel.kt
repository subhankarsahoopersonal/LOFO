package com.subha.lofo.presentation.create_post

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subha.lofo.data.network.SupabaseClient
import com.subha.lofo.domain.model.Post
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

class CreatePostViewModel : ViewModel() {

    private val MAX_FILE_SIZE = 5 * 1024 * 1024

    // NEW: Expose the rate limit status to the UI so we can show a countdown
    private val _rateLimitMinutesRemaining = MutableStateFlow<Long?>(null)
    val rateLimitMinutesRemaining: StateFlow<Long?> = _rateLimitMinutesRemaining.asStateFlow()

    fun submitPost(
        title: String,
        description: String,
        category: String,
        images: List<Uri>,
        context: Context,
        onSuccess: () -> Unit,
        onError: () -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val currentUserId = SupabaseClient.client.auth.currentUserOrNull()?.id
                    ?: throw Exception("User is not logged in")

                // 1. Rate Limiter (2 posts per rolling 60 minutes) Pre-Check
                val allPosts = SupabaseClient.client.from("posts").select().decodeList<Post>()
                val oneHourAgo = Instant.now().minus(1, ChronoUnit.HOURS)

                // Get all posts by this user from the last hour, sorted oldest first
                val recentPosts = allPosts.filter { post ->
                    post.authorId == currentUserId &&
                            try {
                                val timeString = if (!post.createdAt.endsWith("Z") && !post.createdAt.contains("+")) "${post.createdAt}Z" else post.createdAt
                                Instant.parse(timeString).isAfter(oneHourAgo)
                            } catch (e: Exception) { false }
                }.sortedBy { it.createdAt }

                if (recentPosts.size >= 2) {
                    // Find the oldest post in the 1-hour window. The limit lifts 60 mins after THIS post.
                    val oldestLimitingPostTime = try {
                        val timeString = if (!recentPosts.first().createdAt.endsWith("Z") && !recentPosts.first().createdAt.contains("+")) "${recentPosts.first().createdAt}Z" else recentPosts.first().createdAt
                        Instant.parse(timeString)
                    } catch (e: Exception) { Instant.now() }

                    val limitLiftsAt = oldestLimitingPostTime.plus(1, ChronoUnit.HOURS)
                    val minutesRemaining = ChronoUnit.MINUTES.between(Instant.now(), limitLiftsAt)

                    // Ensure it doesn't show 0 or negative if milliseconds are weird
                    val displayMinutes = if (minutesRemaining <= 0) 1L else minutesRemaining

                    withContext(Dispatchers.Main) {
                        _rateLimitMinutesRemaining.value = displayMinutes
                        Toast.makeText(context, "Rate limit reached. Try again in $displayMinutes minutes.", Toast.LENGTH_LONG).show()
                        onError()
                    }
                    return@launch
                } else {
                    // Clear the rate limit if they pass the check
                    withContext(Dispatchers.Main) {
                        _rateLimitMinutesRemaining.value = null
                    }
                }

                val uploadedUrls = mutableListOf<String>()
                val bucket = SupabaseClient.client.storage.from("post_images")

                for (uri in images) {
                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    if (bytes != null) {
                        if (bytes.size > MAX_FILE_SIZE) {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, "An image exceeds the 5MB limit", Toast.LENGTH_SHORT).show()
                                onError()
                            }
                            return@launch
                        }

                        val fileName = "${UUID.randomUUID()}.jpg"
                        bucket.upload(fileName, bytes)
                        uploadedUrls.add(bucket.publicUrl(fileName))
                    }
                }

                val newPost = Post(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    description = description,
                    category = category,
                    authorId = currentUserId,
                    imageUrls = uploadedUrls
                )

                SupabaseClient.client.from("posts").insert(newPost)

                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Post published successfully!", Toast.LENGTH_SHORT).show()
                    onSuccess()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                android.util.Log.e("SupabaseError", "Failed to upload post", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Upload failed: ${e.message}", Toast.LENGTH_LONG).show()
                    onError()
                }
            }
        }
    }
}