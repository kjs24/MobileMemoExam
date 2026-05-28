package com.example.mobilememo.data

data class Memo(
    val id: Long,
    val title: String,
    val content: String,
    val imageUri: String?,
    val createdAt: Long,
    val updatedAt: Long
)
