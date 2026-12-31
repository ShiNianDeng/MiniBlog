package com.lxc.miniblog.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "favorite_posts")
data class FavoritePostEntity(
    @PrimaryKey
    val postId: Int,
    @ColumnInfo(defaultValue = "0")
    val userId: Int,
    @ColumnInfo(defaultValue = "''")
    val title: String,
    @ColumnInfo(defaultValue = "''")
    val body: String
)