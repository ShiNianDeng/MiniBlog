package com.lxc.miniblog.presentation.post.list

import com.lxc.miniblog.model.Post

sealed interface PostListUiState {
    object Loading : PostListUiState
    data class Success(val data: List<Post>) : PostListUiState
    data class Error(val message: String) : PostListUiState
}