package com.das.api.utils

import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

fun Interceptor.Chain.emptyResponse(e: Exception): Response {
    if (e is HttpException ||
        e is UnknownHostException ||
        e is SocketTimeoutException
    )
        throw e

    return Response.Builder()
        .request(request())
        .code(204)
        .message("")
        .body("204".toResponseBody())
        .protocol(Protocol.HTTP_1_1)
        .build()
}
