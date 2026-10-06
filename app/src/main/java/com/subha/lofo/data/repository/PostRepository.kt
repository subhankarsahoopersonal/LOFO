package com.subha.lofo.data.repository

import com.subha.lofo.domain.model.Post
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object PostRepository {
    // This holds your posts in memory while the app is open
    private val _cachedPosts = MutableStateFlow<List<Post>>(emptyList())
    val cachedPosts: StateFlow<List<Post>> = _cachedPosts.asStateFlow()

    // HomeViewModel will call this to save downloaded posts
    fun updatePosts(posts: List<Post>) {
        _cachedPosts.value = posts
    }

    // PostDetailsViewModel will call this to grab a post instantly!
    fun getPostById(postId: String): Post? {
        return _cachedPosts.value.find { it.id == postId }
    }
}