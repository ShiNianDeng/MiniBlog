package com.lxc.miniblog.data.local.database

import androidx.room3.migration.Migration
import androidx.sqlite.execSQL

val MIGRATION_1_2 = Migration(1, 2) { connection ->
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
}