package com.lxc.miniblog.data.repository

import com.lxc.miniblog.data.local.dao.FavoritePostDao
import com.lxc.miniblog.data.local.entity.FavoritePostEntity
import kotlinx.coroutines.flow.Flow

class FavoriteRepository(private val favoritePostDao: FavoritePostDao) {
    suspend fun addFavoritePost(postId: Int) {
        favoritePostDao.addPost(FavoritePostEntity(postId))
    }

    suspend fun deleteFavoritePost(postId: Int) {
        favoritePostDao.deletePost(FavoritePostEntity(postId))
    }

    fun isFavoritePost(postId: Int): Flow<Boolean> {
        return favoritePostDao.observeFavoriteStatus(postId)
    }

    suspend fun toggleFavoritePost(postId: Int) {
        favoritePostDao.toggleFavorite(postId)
    }

}