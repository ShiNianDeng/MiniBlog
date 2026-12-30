package com.lxc.miniblog.presentation.post.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lxc.miniblog.data.remote.NetworkModule
import com.lxc.miniblog.data.repository.PostRepository
import com.lxc.miniblog.domain.result.ApiResult
import com.lxc.miniblog.presentation.post.list.PostListUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PostDetailViewModel(
    private val postId: Int,
    private val postRepository: PostRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<PostDetailUiState>(PostDetailUiState.Loading)
    val uiState: StateFlow<PostDetailUiState> = _uiState.asStateFlow()

    init {
        getPostById()
    }

    companion object {
        fun factory(postId: Int) = viewModelFactory {
            initializer {
                PostDetailViewModel(postId, PostRepository(NetworkModule.postApiService))
            }
        }
    }

    fun getPostById() {
        viewModelScope.launch {
            _uiState.value = PostDetailUiState.Loading
            when (val result = postRepository.getPostById(postId)) {
                is ApiResult.Success -> _uiState.value = PostDetailUiState.Success(result.data)
                is ApiResult.EmptyBody -> _uiState.value =
                    PostDetailUiState.Error("服务器没有返回文章数据")

                is ApiResult.HttpError -> _uiState.value = PostDetailUiState.Error(result.message)
                is ApiResult.SocketTimeoutError -> _uiState.value =
                    PostDetailUiState.Error(result.e.message ?: "网络超时")

                is ApiResult.IOError -> _uiState.value =
                    PostDetailUiState.Error(result.e.message ?: "IO错误")

                is ApiResult.ParseError -> _uiState.value =
                    PostDetailUiState.Error(result.e.message ?: "解析错误")

                is ApiResult.UnknownError -> _uiState.value =
                    PostDetailUiState.Error(result.e.message ?: "未知错误")
            }

        }
    }
}