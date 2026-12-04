package com.example.tugasku_adhammaula_0102524001.data.dto

import com.google.gson.annotations.SerializedName

data class PostDto(
    @SerializedName("userId")
    val userId: Int,

    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("body")
    val body: String
)