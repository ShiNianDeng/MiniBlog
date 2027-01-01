package com.lxc.miniblog.presentation.favorite.list

import com.lxc.miniblog.model.Post

data class FavoriteListUiState
    (
    val favoritePosts: List<Post> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)