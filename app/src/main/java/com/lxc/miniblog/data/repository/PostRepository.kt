package com.lxc.miniblog.data.repository

import com.lxc.miniblog.data.local.dao.FavoritePostDao
import com.lxc.miniblog.data.local.entity.FavoritePostEntity
import com.lxc.miniblog.data.remote.api.PostApiService
import com.lxc.miniblog.domain.result.ApiResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.SerializationException
import retrofit2.Response

class PostRepository(
    private val postApiService: PostApiService,
) {



    suspend fun getPosts() = safeApiCall { postApiService.getPosts() }
    suspend fun getPostById(id: Int) = safeApiCall { postApiService.getPostById(id) }

    private suspend fun <T> safeApiCall(apiCall: suspend () -> Response<T>): ApiResult<T> {
        return try {
            val response = apiCall()
            if (response.isSuccessful) {
                val data = response.body()
                if (data != null) {
                    ApiResult.Success(data)
                } else {
                    ApiResult.EmptyBody(response.code())
                }

            } else {
                ApiResult.HttpError(
                    response.code(),
                    response.errorBody()?.string()
                        ?.takeIf { it.isNotBlank() }
                        ?: "请求失败(HTTP ${response.code()})"
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: java.net.SocketTimeoutException) {
            ApiResult.SocketTimeoutError(e)
        } catch (e: java.io.IOException) {
            ApiResult.IOError(e)
        } catch (e: SerializationException) {
            ApiResult.ParseError(e)
        } catch (e: Exception) {
            ApiResult.UnknownError(e)
        }
    }
}
