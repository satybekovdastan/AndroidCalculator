package com.das.network.network.data.exceptions

import com.das.network.network.data.fromJson
import okio.IOException
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Response
import java.net.UnknownHostException

/**
 * Handle only expected Exceptions, throw Errors and other Exceptions, like CancellationException
 */

fun Throwable.handle() = when (this) {
    is UnknownHostException -> ServerException.UnknownHostError
    is HttpException -> {
        this.response().handleError()
    }
    else -> this
}

fun IOException.isInternetConnection(): Boolean {
    return message == "ERR_INTERNET_DISCONNECTED"
}

private fun <T> Response<T>?.handleError(): ServerException {
    val code = this?.code() ?: -1
    val message = this?.errorBody()?.string().toString()
    return when (code) {
        500, 504 -> ServerException.ServerError()
        502 -> throw ServerException.ServerNotAvailable()
        403 -> throw ServerException.UserBlockedError(
            extractException(
                code,
                message
            ).message
        )
        404 -> ServerException.NotFoundError(extractException(404, message).errorCode)
        422 -> ServerException.ValidationError()
        409 -> ServerException.ConflictError()
        else -> extractException(code, message)
    }
}

private fun extractException(code: Int, bodyString: String): ServerException = try {
    val jsonObject = JSONObject(bodyString)
    when {
        jsonObject.optJSONArray("detail") != null -> {
            val serverError = fromJson<ServerErrorDetail>(bodyString)
            val serverErrorDetail = serverError?.detail?.firstOrNull()
            ServerException.ServerError(
                code = code,
                errorCode = serverErrorDetail?.type.orEmpty(),
                errorMessage = serverErrorDetail?.message.orEmpty()
            )
        }
        jsonObject.has("detail") -> {
            val message = jsonObject.get("detail").toString()
            ServerException.ServerError(
                code = code,
                errorCode = message,
                errorMessage = message
            )
        }
        jsonObject.has("message") -> {
            val errorDetail =
                if (jsonObject.has("error_code")) jsonObject.get("error_code").toString() else ""
            ServerException.ServerError(
                code = code,
                errorMessage = jsonObject.get("message").toString(),
                errorCode = errorDetail
            )
        }
        else -> {
            val serverError = fromJson<ServerErrorWrapper>(bodyString)
            ServerException.ServerError(
                code = code,
                errorCode = serverError?.errorCode.orEmpty(),
                errorMessage = serverError?.message.orEmpty()
            )
        }
    }
} catch (e: Throwable) {
    ServerException.ServerError(errorMessage = e.message.toString())
}

val doNothing = { }
