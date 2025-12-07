package com.das.network.network.data.exceptions

import java.io.IOException

sealed class ServerException(
    open val code: Int,
    open val errorCode: String = "",
    open val errorMessage: String
) : IOException(errorMessage) {

    data class ServerError(
        override val code: Int = 500,
        override val errorCode: String = "",
        override val errorMessage: String = "Ошибка сервера"
    ) : ServerException(
        code = code,
        errorCode = errorCode,
        errorMessage = errorMessage,
    )

    /**
     * Exception when user getting blocked
     */
    class UserBlockedError(message: String?) : ServerException(
        code = 403,
        errorMessage = message.orEmpty()
    )

    class ServerNotAvailable : ServerException(
        code = 502,
        errorMessage = "Сервер не отвечает",
    )

    class NotFoundError(errorCode: String) : ServerException(
        code = 404,
        errorCode = errorCode,
        errorMessage = "Ничего не найдено",
    )

    class ValidationError : ServerException(
        code = 422,
        errorCode = "ValidationError",
        errorMessage = "Ошибка валидации, попробуйте позже"
    )

    class ConflictError : ServerException(
        code = 409,
        errorCode = "conflict error",
        errorMessage = ""
    )

    object UnauthorizedError : ServerException(
        code = 401,
        errorCode = "Access token expired",
        errorMessage = "Access token expired"
    ) {
        private fun readResolve(): Any = UnauthorizedError
    }

    object NetworkAccessException : ServerException(
        code = 2,
        errorMessage = "Отсутствует подключение к интернету",
        errorCode = "Отсутствует подключение к интернету"
    ) {
        private fun readResolve(): Any = NetworkAccessException
    }

    object UnknownHostError: ServerException(
        code = 1,
        errorMessage = "Ошибка сети"
    ) {
        private fun readResolve(): Any = UnknownHostError
    }

}
