package com.subha.lofo.data.repository

import com.subha.lofo.domain.model.Post
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object PostRepository {
    private val _cachedPosts = MutableStateFlow<List<Post>>(emptyList())
    val cachedPosts: StateFlow<List<Post>> = _cachedPosts.asStateFlow()

    // FIX: Converted to a MutableStateFlow so screens can actively listen to changes!
    private val _savedPostIds = MutableStateFlow<Set<String>>(emptySet())
    val savedPostIdsFlow: StateFlow<Set<String>> = _savedPostIds.asStateFlow()

    fun updatePosts(posts: List<Post>) {
        _cachedPosts.value = posts
    }

    fun getPostById(postId: String): Post? {
        return _cachedPosts.value.find { it.id == postId }
    }

    // FIX: Update the flow value
    fun updateSavedPosts(savedIds: Set<String>) {
        _savedPostIds.value = savedIds
    }

    // Still available for synchronous checks
    fun getSavedPosts(): Set<String> {
        return _savedPostIds.value
    }

    fun isPostSaved(postId: String): Boolean {
        return _savedPostIds.value.contains(postId)
    }
}