package com.lxc.miniblog.presentation.post.list

import app.cash.turbine.test
import com.lxc.miniblog.MainDispatcherRule
import com.lxc.miniblog.data.repository.PostRepository
import com.lxc.miniblog.domain.result.ApiResult
import com.lxc.miniblog.model.Post
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PostListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<PostRepository>()

    @Test
    fun `emits loading then posts when request succeeds`() = runTest(mainDispatcherRule.dispatcher) {
        val posts = listOf(Post(userId = 3, id = 10, title = "Compose", body = "A post"))
        coEvery { repository.getPosts() } returns ApiResult.Success(posts)

        val viewModel = PostListViewModel(repository)
        viewModel.uiState.test {
            assertEquals(PostListUiState.Loading, awaitItem())
            runCurrent()
            assertEquals(PostListUiState.Success(posts), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `emits an error when request fails`() = runTest(mainDispatcherRule.dispatcher) {
        coEvery { repository.getPosts() } returns ApiResult.HttpError(503, "Unavailable")

        val viewModel = PostListViewModel(repository)
        viewModel.uiState.test {
            assertEquals(PostListUiState.Loading, awaitItem())
            runCurrent()
            assertEquals(PostListUiState.Error("Unavailable"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
