package com.example.mobilememo.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.mobilememo.data.MemoRepository
import com.example.mobilememo.util.InputSanitizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MemoViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {
    private val repository = MemoRepository(application)

    private val _uiState = MutableStateFlow(
        MemoUiState(
            title = savedStateHandle[KEY_TITLE] ?: "",
            content = savedStateHandle[KEY_CONTENT] ?: "",
            imageUri = savedStateHandle[KEY_IMAGE_URI]
        )
    )
    val uiState: StateFlow<MemoUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun onTitleChange(value: String) {
        val clean = InputSanitizer.cleanTitle(value)
        savedStateHandle[KEY_TITLE] = clean
        _uiState.update { it.copy(title = clean) }
    }

    fun onContentChange(value: String) {
        val clean = InputSanitizer.cleanContent(value)
        savedStateHandle[KEY_CONTENT] = clean
        _uiState.update { it.copy(content = clean) }
    }

    fun onImageSelected(uri: Uri?) {
        val text = uri?.toString()
        savedStateHandle[KEY_IMAGE_URI] = text
        _uiState.update { it.copy(imageUri = text) }
    }

    fun saveMemo() {
        val state = _uiState.value
        if (!InputSanitizer.isSavable(state.title, state.content)) {
            _uiState.update { it.copy(message = "제목이나 내용을 입력하세요.") }
            return
        }

        viewModelScope.launch {
            val memos = repository.addMemo(state.title, state.content, state.imageUri)
            clearDraft()
            _uiState.update {
                it.copy(memos = memos, message = "메모가 저장되었습니다.", isLoading = false)
            }
        }
    }

    fun deleteMemo(id: Long) {
        viewModelScope.launch {
            val memos = repository.deleteMemo(id)
            _uiState.update { it.copy(memos = memos, message = "메모가 삭제되었습니다.") }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    fun showPermissionDenied() {
        _uiState.update { it.copy(message = "이미지 권한이 거부되어 텍스트 메모로 작성할 수 있습니다.") }
    }

    private fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            _uiState.update { it.copy(memos = repository.loadMemos(), isLoading = false) }
        }
    }

    private fun clearDraft() {
        savedStateHandle[KEY_TITLE] = ""
        savedStateHandle[KEY_CONTENT] = ""
        savedStateHandle[KEY_IMAGE_URI] = null
        _uiState.update { it.copy(title = "", content = "", imageUri = null) }
    }

    companion object {
        private const val KEY_TITLE = "draft_title"
        private const val KEY_CONTENT = "draft_content"
        private const val KEY_IMAGE_URI = "draft_image_uri"
    }
}
