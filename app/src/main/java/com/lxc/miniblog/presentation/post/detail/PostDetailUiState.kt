package com.lxc.miniblog.presentation.post.detail

import com.lxc.miniblog.model.Post

data class PostDetailUiState (
    val isLoading: Boolean = true,
    val post: Post? = null,
    val error: String? = null,
    val isFavorite: Boolean? = null
)