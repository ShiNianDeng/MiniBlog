package com.lxc.miniblog.presentation.favorite.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lxc.miniblog.data.local.database.MiniBlogDatabase
import com.lxc.miniblog.data.repository.FavoriteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoriteListViewModel(
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(FavoriteListUiState())
    val uiState: StateFlow<FavoriteListUiState> = _uiState.asStateFlow()

    init {
        getAllFavoritePosts()
    }

    companion object {
        fun factory() = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                FavoriteListViewModel(
                    FavoriteRepository(MiniBlogDatabase.getDatabase(app).getFavoritePostDao())
                )
            }
        }
    }

    fun getAllFavoritePosts() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            favoriteRepository.getAllFavoritePosts().collect {
                _uiState.value = _uiState.value.copy(favoritePosts = it, isLoading = false)
            }
        }
    }
}
