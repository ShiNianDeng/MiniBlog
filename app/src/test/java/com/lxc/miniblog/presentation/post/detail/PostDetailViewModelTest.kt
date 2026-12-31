package com.lxc.miniblog.presentation.post.detail

import com.lxc.miniblog.MainDispatcherRule
import com.lxc.miniblog.data.repository.FavoriteRepository
import com.lxc.miniblog.data.repository.PostRepository
import com.lxc.miniblog.domain.result.ApiResult
import com.lxc.miniblog.model.Post
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PostDetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val postRepository = mockk<PostRepository>()
    private val favoriteRepository = mockk<FavoriteRepository>()
    private val favoriteState = MutableStateFlow(false)
    private val post = Post(userId = 2, id = 7, title = "Detail", body = "Post body")

    private fun createViewModel(): PostDetailViewModel {
        coEvery { postRepository.getPostById(7) } returns ApiResult.Success(post)
        every { favoriteRepository.isFavoritePost(7) } returns favoriteState
        return PostDetailViewModel(7, postRepository, favoriteRepository)
    }

    @Test
    fun `loads post and reflects favorite flow updates`() = runTest(mainDispatcherRule.dispatcher) {
        val viewModel = createViewModel()

        runCurrent()
        assertEquals(post, viewModel.uiState.value.post)
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(false, viewModel.uiState.value.isFavorite)

        favoriteState.value = true
        runCurrent()
        assertEquals(true, viewModel.uiState.value.isFavorite)
    }

    @Test
    fun `shows error and exits loading when post request fails`() = runTest(mainDispatcherRule.dispatcher) {
        coEvery { postRepository.getPostById(7) } returns ApiResult.HttpError(404, "Not found")
        every { favoriteRepository.isFavoritePost(7) } returns favoriteState
        val viewModel = PostDetailViewModel(7, postRepository, favoriteRepository)

        runCurrent()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("Not found", viewModel.uiState.value.error)
    }

    @Test
    fun `toggle favorite delegates current database state to repository action`() = runTest(mainDispatcherRule.dispatcher) {
        coEvery { postRepository.getPostById(7) } returns ApiResult.Success(post)
        every { favoriteRepository.isFavoritePost(7) } returns favoriteState
        coEvery { favoriteRepository.toggleFavoritePost(7) } returns Unit
        val viewModel = PostDetailViewModel(7, postRepository, favoriteRepository)
        runCurrent()

        viewModel.toggleFavorite()
        runCurrent()

        coVerify(exactly = 1) { favoriteRepository.toggleFavoritePost(7) }
    }
}
