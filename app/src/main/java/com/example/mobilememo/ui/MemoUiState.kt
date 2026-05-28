package com.example.mobilememo.ui

import com.example.mobilememo.data.Memo

data class MemoUiState(
    val memos: List<Memo> = emptyList(),
    val title: String = "",
    val content: String = "",
    val imageUri: String? = null,
    val isLoading: Boolean = true,
    val message: String? = null
)
