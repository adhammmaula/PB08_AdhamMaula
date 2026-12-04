package com.example.tugasku_adhammaula_0102524001.data.repository

import com.example.tugasku_adhammaula_0102524001.data.dto.PostDto
import com.example.tugasku_adhammaula_0102524001.data.remote.PostApiService
import com.example.tugasku_adhammaula_0102524001.data.remote.RetrofitClient

class PostRepository(
    private val apiService: PostApiService = RetrofitClient.apiService
) {
    suspend fun getPosts(): List<PostDto> {
        return apiService.getPosts()
    }

    suspend fun getPostById(id: Int): PostDto {
        return apiService.getPostById(id)
    }
}