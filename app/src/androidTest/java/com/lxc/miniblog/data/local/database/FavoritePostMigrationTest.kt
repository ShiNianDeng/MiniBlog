package com.lxc.miniblog.data.local.database

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FavoritePostMigrationTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    private val context = instrumentation.targetContext

    companion object {
        private const val TEST_DB = "migration-test.db"
    }

    @get:Rule
    val helper = MigrationTestHelper(
        instrumentation = instrumentation,
        file = context.getDatabasePath(TEST_DB),
        driver = AndroidSQLiteDriver(),
        databaseClass = MiniBlogDatabase::class
    )

    @Test
    fun migrate1To2() = runTest {
        val database = helper.createDatabase(1)

        database.execSQL(
            """
        INSERT INTO favorite_posts (postId)
        VALUES (1)
        """
        )

        database.close()

        val migratedDatabase = helper.runMigrationsAndValidate(
            2,
            listOf(MIGRATION_1_2)
        )
        val statement = migratedDatabase.prepare(
            """
                 SELECT postId, userId, title, body
                 FROM favorite_posts
                 """
        )
        statement.use { cursor ->
            assertTrue(cursor.step())

            val postId = cursor.getInt(0)
            val userId = cursor.getInt(1)
            val title = cursor.getText(2)
            val body = cursor.getText(3)

            assertEquals(1, postId)
            assertEquals(0, userId)
            assertEquals("", title)
            assertEquals("", body)

            assertFalse(cursor.step())
        }
        migratedDatabase.close()
    }
}