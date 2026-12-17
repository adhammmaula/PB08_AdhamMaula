package com.example.tugasku_adhammaula_0102524001.data.repository

import com.example.tugasku_adhammaula_0102524001.data.dto.PostDto
import com.example.tugasku_adhammaula_0102524001.data.remote.PostApiService
import com.example.tugasku_adhammaula_0102524001.data.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class PostRepository(
    private val apiService: PostApiService = RetrofitClient.apiService
) {
    private val _postsFlow = MutableStateFlow<List<PostDto>>(emptyList())
    val postsFlow: Flow<List<PostDto>> = _postsFlow.asStateFlow()

    /**
     * Suspend function for one-shot operation: fetches posts from remote API
     * and emits them to the reactive data stream.
     */
    suspend fun refreshPosts() {
        val posts = apiService.getPosts()
        _postsFlow.value = posts
    }

    /**
     * Suspend function for one-shot operation: fetches post detail by ID.
     */
    suspend fun getPostById(id: Int): PostDto {
        return apiService.getPostById(id)
    }
}