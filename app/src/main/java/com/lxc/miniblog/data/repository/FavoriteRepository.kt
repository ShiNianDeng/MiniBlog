package com.lxc.miniblog.data.repository

import com.lxc.miniblog.data.local.dao.FavoritePostDao
import com.lxc.miniblog.data.local.entity.FavoritePostEntity
import com.lxc.miniblog.model.Post
import kotlinx.coroutines.flow.Flow

class FavoriteRepository(private val favoritePostDao: FavoritePostDao) {
    suspend fun addFavoritePost(post: Post) {
        favoritePostDao.addPost(FavoritePostEntity(post.id,post.userId,post.title,post.body))
    }

    suspend fun deleteFavoritePost(post: Post) {
        favoritePostDao.deleteById(post.id)
    }

    fun isFavoritePost(postId: Int): Flow<Boolean> {
        return favoritePostDao.observeFavoriteStatus(postId)
    }

    suspend fun toggleFavoritePost(post: Post) {
        favoritePostDao.toggleFavorite(FavoritePostEntity(post.id,post.userId,post.title,post.body))
    }

}