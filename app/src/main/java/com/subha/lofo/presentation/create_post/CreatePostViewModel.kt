package com.subha.lofo.presentation.create_post

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subha.lofo.data.network.SupabaseClient
import com.subha.lofo.domain.model.Post
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch
import java.util.UUID

class CreatePostViewModel : ViewModel() {

    // Add onSuccess as a parameter
    fun submitPost(title: String, description: String, category: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                // 1. Get the real ID of the logged-in user
                val currentUserId = SupabaseClient.client.auth.currentUserOrNull()?.id
                    ?: throw Exception("User is not logged in")

                // 2. Attach it to the post
                val newPost = Post(
                    id = java.util.UUID.randomUUID().toString(),
                    title = title,
                    description = description,
                    category = category,
                    authorId = currentUserId // <-- Send the real ID instead of null
                )

                SupabaseClient.client.from("posts").insert(newPost)

                println("Post successfully uploaded!")
                onSuccess() // Trigger navigation ONLY when upload is complete

            } catch (e: Exception) {
                e.printStackTrace()
                // Add this log so it prints bright red in your Logcat window
                android.util.Log.e("SupabaseError", "Failed to upload post: ${e.localizedMessage}", e)
            }
        }
    }
}