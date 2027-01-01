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
    /**
     * 添加收藏的文章
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFavorite(favoritePostEntity: FavoritePostEntity)

    /**
     * 观察收藏状态（根据文章ID）
     */
    @Query(
        "SELECT EXISTS(SELECT 1 FROM favorite_posts WHERE postId = :postId)"
    )
    fun observeFavoriteStatus(postId: Int): Flow<Boolean>

    /**
     * 切换收藏状态
     */
    @Transaction
    suspend fun toggleFavorite(favoritePostEntity: FavoritePostEntity): Boolean {
        return if (isFavoriteNow(favoritePostEntity.postId)) {
            deleteById(favoritePostEntity.postId)
            false
        } else {
            addFavorite(favoritePostEntity)
            true
        }
    }

    /**
     * 根据文章ID查询是否收藏
     */
    @Query("SELECT EXISTS(SELECT 1 FROM favorite_posts WHERE postId = :postId)")
    suspend fun isFavoriteNow(postId: Int): Boolean

    /**
     * 根据文章ID删除文章
     */
    @Query("DELETE FROM favorite_posts WHERE postId = :postId")
    suspend fun deleteById(postId: Int)

    /**
     * 查询所有收藏(使用升序排列)
     */
    @Query("SELECT * FROM favorite_posts order by postId asc")
    fun getAllFavoritePosts(): Flow<List<FavoritePostEntity>>
}