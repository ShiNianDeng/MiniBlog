package com.lxc.miniblog.domain.result

sealed interface ApiResult<out T> {
    data class Success<T>(val data:T): ApiResult<T>
    data class EmptyBody(val code : Int,val message:String = "服务器返回了空数据"): ApiResult<Nothing>
    data class HttpError(val code:Int,val message:String): ApiResult<Nothing>
    data class SocketTimeoutError(val e:Exception): ApiResult<Nothing>
    data class IOError(val e:Exception): ApiResult<Nothing>
    data class ParseError(val e:Exception): ApiResult<Nothing>
    data class UnknownError(val e:Exception): ApiResult<Nothing>
}