package com.subha.lofo.presentation.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subha.lofo.domain.model.Post
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
// Add these imports at the top:
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
// Change this import to match wherever your Supabase client instance lives:
import com.subha.lofo.data.network.SupabaseClient

class HomeViewModel : ViewModel() {

    // 1. The state holding your list of posts
    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts: StateFlow<List<Post>> = _posts.asStateFlow()

    // 2. The state holding the loading spinner status
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        fetchPosts()
    }

    private fun fetchPosts() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // 1. Query the 'posts' table
                val fetchedPosts = SupabaseClient.client
                    .from("posts")
                    // 2. The raw column string tells Supabase to perform a relational join
                    .select(columns = Columns.raw("*, author:profiles(*)")) {
                        // 3. Sort by newest first
                        order("created_at", order = Order.DESCENDING)
                    }.decodeList<Post>() // 4. Parse the JSON directly into your Post data class

                // Update the UI state with the real data
                _posts.value = fetchedPosts
            } catch (e: Exception) {
                e.printStackTrace()
                // If the network fails, default to an empty list so it doesn't spin forever
                _posts.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
}