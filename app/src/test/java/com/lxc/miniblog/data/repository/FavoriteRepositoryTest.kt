package com.lxc.miniblog.data.repository

import app.cash.turbine.test
import com.lxc.miniblog.data.local.dao.FavoritePostDao
import com.lxc.miniblog.data.local.entity.FavoritePostEntity
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoriteRepositoryTest {
    private val dao = mockk<FavoritePostDao>(relaxed = true)
    private val repository = FavoriteRepository(dao)

    @Test
    fun `favorite status flow forwards database updates`() = runTest {
        val databaseStatus = MutableStateFlow(false)
        every { dao.observeFavoriteStatus(7) } returns databaseStatus

        repository.isFavoritePost(7).test {
            assertEquals(false, awaitItem())
            databaseStatus.value = true
            assertEquals(true, awaitItem())
            databaseStatus.value = false
            assertEquals(false, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `add and remove delegate expected entity to dao`() = runTest {
        repository.addFavoritePost(7)
        repository.deleteFavoritePost(7)

        coVerify(exactly = 1) { dao.addPost(FavoritePostEntity(7)) }
        coVerify(exactly = 1) { dao.deletePost(FavoritePostEntity(7)) }
    }

    @Test
    fun `toggle delegates the atomic operation to dao`() = runTest {
        repository.toggleFavoritePost(7)

        coVerify(exactly = 1) { dao.toggleFavorite(7) }
    }
}
