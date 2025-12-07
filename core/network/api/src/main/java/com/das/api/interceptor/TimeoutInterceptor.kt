package com.das.api.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import java.util.concurrent.TimeUnit


class TimeoutInterceptor(private val networkConfiguration: NetworkConfiguration) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val timeout = networkConfiguration.getTimeout().toInt()
        val newChain = chain
            .withConnectTimeout(timeout, TimeUnit.SECONDS)
            .withReadTimeout(timeout, TimeUnit.SECONDS)
            .withWriteTimeout(timeout, TimeUnit.SECONDS)
        return newChain.proceed(newChain.request())
    }
}

fun interface NetworkConfiguration {
    fun getTimeout(): Long
}

