package com.example.miniproject.model

import com.google.gson.annotations.SerializedName

data class Post(
    val id: Int = 0,
    val userId: Int,
    val title: String,
    @SerializedName("body")
    val body: String
)
