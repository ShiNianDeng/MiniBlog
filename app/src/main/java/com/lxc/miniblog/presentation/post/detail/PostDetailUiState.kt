package com.lxc.miniblog.presentation.post.detail

import com.lxc.miniblog.model.Post

sealed interface PostDetailUiState {
    object Loading : PostDetailUiState
    data class Success(val data: Post) : PostDetailUiState
    data class Error(val message: String) : PostDetailUiState
}