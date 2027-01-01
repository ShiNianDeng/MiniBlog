package com.lxc.miniblog.data.repository

import com.lxc.miniblog.data.local.dao.FavoritePostDao
import com.lxc.miniblog.data.local.entity.FavoritePostEntity
import com.lxc.miniblog.model.Post
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoriteRepository(
    private val favoritePostDao: FavoritePostDao,
) {
    fun getAllFavoritePosts(): Flow<List<Post>> {
        return favoritePostDao.getAllFavoritePosts().map { entities ->
            entities.map { entity ->
                Post(entity.userId, entity.postId, entity.title, entity.body)
            }
        }
    }

    suspend fun addFavoritePost(post: Post) {
        favoritePostDao.addFavorite(FavoritePostEntity(post.id, post.userId, post.title, post.body))
    }

    suspend fun deleteFavoritePost(post: Post) {
        favoritePostDao.deleteById(post.id)
    }

    fun isFavoritePost(postId: Int): Flow<Boolean> {
        return favoritePostDao.observeFavoriteStatus(postId)
    }

    suspend fun toggleFavoritePost(post: Post) {
        favoritePostDao.toggleFavorite(
            FavoritePostEntity(
                post.id,
                post.userId,
                post.title,
                post.body
            )
        )
    }

}