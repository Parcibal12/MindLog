package com.example.mindlog.data

data class Entry(
    val id: String = "",
    val content: String = "",
    val emotionEmoji: String = "",
    val contextTag: String = "",
    val date: String = ""
)