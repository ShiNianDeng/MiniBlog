package com.lxc.miniblog.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import com.lxc.miniblog.data.local.entity.FavoritePostEntity
import com.lxc.miniblog.model.Post
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritePostDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addPost(favoritePostEntity: FavoritePostEntity)

    @Query(
        "SELECT EXISTS(SELECT 1 FROM favorite_posts WHERE postId = :postId)"
    )
    fun observeFavoriteStatus(postId: Int): Flow<Boolean>

    @Transaction
    suspend fun toggleFavorite(favoritePostEntity: FavoritePostEntity): Boolean {
        return if (isFavoriteNow(favoritePostEntity.postId)) {
            deleteById(favoritePostEntity.postId)
            false
        } else {
            addPost(favoritePostEntity)
            true
        }
    }

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_posts WHERE postId = :postId)")
    suspend fun isFavoriteNow(postId: Int): Boolean

    @Query("DELETE FROM favorite_posts WHERE postId = :postId")
    suspend fun deleteById(postId: Int)
}