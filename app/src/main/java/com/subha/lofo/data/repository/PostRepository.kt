package com.subha.lofo.data.repository

import com.subha.lofo.domain.model.Post
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object PostRepository {
    // This holds your posts in memory while the app is open
    private val _cachedPosts = MutableStateFlow<List<Post>>(emptyList())
    val cachedPosts: StateFlow<List<Post>> = _cachedPosts.asStateFlow()

    // NEW: Cache for saved post IDs to prevent the "unsaved flash"
    private var _savedPostIds: Set<String> = emptySet()

    fun updatePosts(posts: List<Post>) {
        _cachedPosts.value = posts
    }

    fun getPostById(postId: String): Post? {
        return _cachedPosts.value.find { it.id == postId }
    }

    // NEW: Update and read saved post IDs instantly across screens
    fun updateSavedPosts(savedIds: Set<String>) {
        _savedPostIds = savedIds
    }

    fun getSavedPosts(): Set<String> {
        return _savedPostIds
    }

    fun isPostSaved(postId: String): Boolean {
        return _savedPostIds.contains(postId)
    }
}