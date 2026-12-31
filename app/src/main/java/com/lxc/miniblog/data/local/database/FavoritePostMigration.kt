package com.lxc.miniblog.data.local.database

import android.util.Log
import androidx.room3.migration.Migration
import androidx.sqlite.execSQL

val MIGRATION_1_2 = Migration(1, 2) { connection ->
    Log.d("RoomMigration", "开始执行 MIGRATION_1_2")

    connection.execSQL(
        """
        ALTER TABLE favorite_posts
        ADD COLUMN userId INTEGER NOT NULL DEFAULT 0
        """
    )
    connection.execSQL(
        """
        ALTER TABLE favorite_posts
        ADD COLUMN title TEXT NOT NULL DEFAULT ''
        """
    )
    connection.execSQL(
        """
        ALTER TABLE favorite_posts
        ADD COLUMN body TEXT NOT NULL DEFAULT ''
        """
    )
    Log.d("RoomMigration", "MIGRATION_1_2 执行完成")
}

val MIGRATION_2_3 = Migration(2, 3) { connection ->
    Log.d("RoomMigration", "开始执行 MIGRATION_2_3")

    Log.d("RoomMigration", "MIGRATION_2_3 执行完成")
}
val MIGRATION_3_4 = Migration(3, 4) { connection ->
    Log.d("RoomMigration", "执行 MIGRATION_3_4")
}