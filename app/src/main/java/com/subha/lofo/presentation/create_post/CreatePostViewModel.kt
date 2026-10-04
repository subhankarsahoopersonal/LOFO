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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

class CreatePostViewModel : ViewModel() {

    // 5 MB Limit in bytes
    private val MAX_FILE_SIZE = 5 * 1024 * 1024

    fun submitPost(
        title: String,
        description: String,
        category: String,
        images: List<Uri>,
        context: Context,
        onSuccess: () -> Unit,
        onError: () -> Unit // NEW: Added so we can tell the UI to stop loading on failure
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val currentUserId = SupabaseClient.client.auth.currentUserOrNull()?.id
                    ?: throw Exception("User is not logged in")

                // --- NEW: 1. Rate Limiter (2 posts per hour) Pre-Check ---
                val allPosts = SupabaseClient.client.from("posts").select().decodeList<Post>()
                val oneHourAgo = Instant.now().minus(1, ChronoUnit.HOURS)

                val recentPostCount = allPosts.count { post ->
                    post.authorId == currentUserId &&
                            try {
                                val timeString = if (!post.createdAt.endsWith("Z") && !post.createdAt.contains("+")) "${post.createdAt}Z" else post.createdAt
                                Instant.parse(timeString).isAfter(oneHourAgo)
                            } catch (e: Exception) { false }
                }

                if (recentPostCount >= 2) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Rate limit reached: You can only publish 2 posts per hour.", Toast.LENGTH_LONG).show()
                        onError() // Stop the loading spinner
                    }
                    return@launch // Abort the function before uploading any images
                }
                // ---------------------------------------------------------

                val uploadedUrls = mutableListOf<String>()
                val bucket = SupabaseClient.client.storage.from("post_images")

                // 2. Process and upload each selected image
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

                // 3. Attach the generated URLs to the new post
                val newPost = Post(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    description = description,
                    category = category,
                    authorId = currentUserId,
                    imageUrls = uploadedUrls
                )

                SupabaseClient.client.from("posts").insert(newPost)

                // 4. Update UI on Main thread
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Post published successfully!", Toast.LENGTH_SHORT).show()
                    onSuccess()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                android.util.Log.e("SupabaseError", "Failed to upload post", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Upload failed: ${e.message}", Toast.LENGTH_LONG).show()
                    onError() // Stop the loading spinner on crash
                }
            }
        }
    }
}