package com.lxc.miniblog.presentation.post.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lxc.miniblog.data.local.database.MiniBlogDatabase
import com.lxc.miniblog.data.remote.NetworkModule
import com.lxc.miniblog.data.repository.FavoriteRepository
import com.lxc.miniblog.data.repository.PostRepository
import com.lxc.miniblog.domain.result.ApiResult
import com.lxc.miniblog.model.Post
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PostDetailViewModel(
    private val post: Post,
    private val postRepository: PostRepository,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(PostDetailUiState())
    val uiState: StateFlow<PostDetailUiState> = _uiState.asStateFlow()

    init {
        getPostById()
        getFavoriteStatus()
    }

    companion object {
        fun factory(post: Post) = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                PostDetailViewModel(
                    post,
                    PostRepository(NetworkModule.postApiService),
                    FavoriteRepository(MiniBlogDatabase.getDatabase(app).getFavoritePostDao())
                )
            }
        }
    }


    fun toggleFavorite() {
        val currentStatus = _uiState.value.isFavorite ?: return
        viewModelScope.launch {
            favoriteRepository.toggleFavoritePost(post)
        }
    }

    fun getFavoriteStatus() {
        viewModelScope.launch {
            favoriteRepository.isFavoritePost(post.id).collect { isFavorite ->
                _uiState.value = _uiState.value.copy(isFavorite = isFavorite)
            }
        }
    }

    fun getPostById() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = postRepository.getPostById(post.id)) {
                is ApiResult.Success -> _uiState.value =
                    _uiState.value.copy(post = result.data, isLoading = false)

                is ApiResult.EmptyBody -> _uiState.value =
                    _uiState.value.copy(
                        error = "服务器没有返回文章数据",
                        post = null,
                        isLoading = false
                    )

                is ApiResult.HttpError -> _uiState.value =
                    _uiState.value.copy(error = result.message, post = null, isLoading = false)

                is ApiResult.SocketTimeoutError -> _uiState.value =
                    _uiState.value.copy(
                        error = result.e.message ?: "网络超时",
                        post = null,
                        isLoading = false
                    )

                is ApiResult.IOError -> _uiState.value =
                    _uiState.value.copy(
                        error = result.e.message ?: "IO错误",
                        post = null,
                        isLoading = false
                    )

                is ApiResult.ParseError -> _uiState.value =
                    _uiState.value.copy(
                        error = result.e.message ?: "解析错误",
                        post = null,
                        isLoading = false
                    )

                is ApiResult.UnknownError -> _uiState.value =
                    _uiState.value.copy(
                        error = result.e.message ?: "未知错误",
                        post = null,
                        isLoading = false
                    )
            }

        }
    }
}