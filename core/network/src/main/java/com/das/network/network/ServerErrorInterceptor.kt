package com.das.network.network

import com.das.network.network.data.fromJson
import okhttp3.Interceptor
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.json.JSONObject
import com.das.network.network.data.exceptions.ServerErrorDetail
import com.das.network.network.data.exceptions.ServerErrorWrapper
import java.io.IOException

class ServerErrorInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        val response = try {
            chain.proceed(request)
        } catch (e: IOException) {
            val keyword = extractNetworkErrorKeyword(e)
            if (keyword != null) {
                throw ServerException.NetworkAccessException
            } else {
                throw e
            }
        }
        return when (response.code) {
            500, 504 -> throw ServerException.ServerError()
            502 -> throw ServerException.ServerNotAvailable()
            401 -> throw ServerException.UnauthorizedError
            403 -> throw ServerException.UserBlockedError(
                extractException(
                    response.code,
                    response.body.string()
                ).message
            )
            404 -> throw ServerException.NotFoundError(extractException(
                404,
                response.body.string()
            ).errorCode)
            409 -> throw ServerException.ConflictError()
            else -> handleResponse(response)
        }
    }

    private fun extractNetworkErrorKeyword(e: Throwable): String? {
        // Ключевые слова, которые не в формате ERR_...
        val extraKeywords = listOf(
            "Unable to resolve host",
            "Failed to connect",
            "ERR_NAME_NOT_RESOLVED",
            "net::ERR_NAME_NOT_RESOLVED"
        )

        return generateSequence(e) { it.cause }
            .mapNotNull { it.message }
            .flatMap { msg ->
                buildList {
                    val upperMsg = msg.uppercase()

                    // 1. Если Cronet-ошибка формата ERR_XXXX
                    val match = Regex("""ERR_[A-Z_]+""").find(upperMsg)
                    if (match != null) add(match.value)

                    // 2. Если обычная ошибка из списка
                    extraKeywords
                        .filter { upperMsg.contains(it.uppercase(), ignoreCase = true) }
                        .forEach { add(it) }
                }
            }
            .firstOrNull()
    }

    private fun handleResponse(response: Response): Response {
        try {
            val bodyString = response.body.string()
            return if (response.isSuccessful) {
                buildResponseBody(response, bodyString)
            } else {
                throw extractException(response.code, bodyString)
            }
        } catch (e: ServerException) {
            throw e
        } catch (e: Exception) {
            throw IOException("Error reading response error body ${e.message}", e)
        }
    }

    private fun buildResponseBody(response: Response, bodyString: String) =
        response
            .newBuilder()
            .body(bodyString.toResponseBody(null))
            .build()

    private fun extractException(code: Int, bodyString: String): Exception = try {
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
        IOException(bodyString, e)
    }
}

private val Exception.errorCode
    get() = (this as? ServerException)?.errorCode.orEmpty()
