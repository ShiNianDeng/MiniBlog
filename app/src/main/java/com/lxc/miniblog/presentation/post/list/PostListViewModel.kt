package com.lxc.miniblog.presentation.post.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lxc.miniblog.data.remote.NetworkModule
import com.lxc.miniblog.data.repository.PostRepository
import com.lxc.miniblog.domain.result.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PostListViewModel(val postRepository: PostRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<PostListUiState>(PostListUiState.Loading)
    val uiState: StateFlow<PostListUiState> = _uiState.asStateFlow()

    companion object {
        val Factory = viewModelFactory {
            initializer {
                PostListViewModel(PostRepository(NetworkModule.postApiService))
            }
        }
    }

    init {
        getPosts()
    }

    fun getPosts() {
        viewModelScope.launch {
            _uiState.value = PostListUiState.Loading
            when (val result = postRepository.getPosts()) {
                is ApiResult.Success -> _uiState.value =
                    if (result.data.isEmpty()) {
                        PostListUiState.Error("暂时没有文章")
                    } else {
                        PostListUiState.Success(result.data)
                    }


                is ApiResult.EmptyBody -> _uiState.value =
                    PostListUiState.Error("服务器没有返回文章数据")

                is ApiResult.HttpError -> _uiState.value = PostListUiState.Error(result.message)
                is ApiResult.SocketTimeoutError -> _uiState.value =
                    PostListUiState.Error(result.e.message ?: "网络超时")

                is ApiResult.IOError -> _uiState.value =
                    PostListUiState.Error(result.e.message ?: "IO错误")

                is ApiResult.ParseError -> _uiState.value =
                    PostListUiState.Error(result.e.message ?: "解析错误")

                is ApiResult.UnknownError -> _uiState.value =
                    PostListUiState.Error(result.e.message ?: "未知错误")
            }
        }
    }
}