package com.lxc.miniblog.data.local.database

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.lxc.miniblog.data.local.dao.FavoritePostDao
import com.lxc.miniblog.data.local.entity.FavoritePostEntity

@Database(
    version = 4,
    entities = [FavoritePostEntity::class],
    exportSchema = true
)
abstract class MiniBlogDatabase : RoomDatabase() {
    abstract fun getFavoritePostDao(): FavoritePostDao

    companion object {
        @Volatile
        private var instance: MiniBlogDatabase? = null

        fun getDatabase(context: Context): MiniBlogDatabase {
            return instance ?: synchronized(this) {   // 第一次检查：已创建就不用加锁
                instance ?: Room.databaseBuilder<MiniBlogDatabase>(   // 第二次检查：防止重复创建
                    context.applicationContext,
                    "mydb.db"
                )
                    .setDriver(AndroidSQLiteDriver())
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigration(dropAllTables = true)   // 仅限开发阶段
                    .build()
                    .also { instance = it }
            }
        }
    }
}