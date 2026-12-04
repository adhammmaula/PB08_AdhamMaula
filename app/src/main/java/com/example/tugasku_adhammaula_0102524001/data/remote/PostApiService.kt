package com.example.tugasku_adhammaula_0102524001.data.remote

import com.example.tugasku_adhammaula_0102524001.data.dto.PostDto
import retrofit2.http.GET
import retrofit2.http.Path

interface PostApiService {
    @GET("posts")
    suspend fun getPosts(): List<PostDto>

    @GET("posts/{id}")
    suspend fun getPostById(@Path("id") id: Int): PostDto
}