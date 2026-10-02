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
        onSuccess: () -> Unit
    ) {
        // Move all heavy lifting off the UI thread
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val currentUserId = SupabaseClient.client.auth.currentUserOrNull()?.id
                    ?: throw Exception("User is not logged in")

                val uploadedUrls = mutableListOf<String>()
                val bucket = SupabaseClient.client.storage.from("post_images")

                // 1. Process and upload each selected image
                for (uri in images) {
                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    if (bytes != null) {
                        if (bytes.size > MAX_FILE_SIZE) {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, "An image exceeds the 5MB limit", Toast.LENGTH_SHORT).show()
                            }
                            return@launch // Stop upload if a file is too big
                        }

                        // Generate a unique filename and upload
                        val fileName = "${UUID.randomUUID()}.jpg"
                        bucket.upload(fileName, bytes)
                        uploadedUrls.add(bucket.publicUrl(fileName))
                    }
                }

                // 2. Attach the generated URLs to the new post
                val newPost = Post(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    description = description,
                    category = category,
                    authorId = currentUserId,
                    imageUrls = uploadedUrls // Links are saved here!
                )

                SupabaseClient.client.from("posts").insert(newPost)

                // 3. Update UI on Main thread
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Post published successfully!", Toast.LENGTH_SHORT).show()
                    onSuccess()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                android.util.Log.e("SupabaseError", "Failed to upload post", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Upload failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}