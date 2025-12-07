package com.das.network

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Converter
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

object ServiceGenerator {

    const val CONNECTION_TIMEOUT = 5L

    inline fun <reified T> generate(
        baseUrl: String,
        factory: Converter.Factory,
        interceptors: Array<Interceptor>
    ): T {
        val okHttpClientBuilder = OkHttpClient().newBuilder()

        for (interceptor in interceptors) {
            okHttpClientBuilder.addInterceptor(interceptor)
        }
        okHttpClientBuilder.connectTimeout(CONNECTION_TIMEOUT, TimeUnit.SECONDS)
        okHttpClientBuilder.readTimeout(CONNECTION_TIMEOUT, TimeUnit.SECONDS)
        okHttpClientBuilder.writeTimeout(CONNECTION_TIMEOUT, TimeUnit.SECONDS)

        val okHttpClient = okHttpClientBuilder
            .build()

        val retrofit = Retrofit.Builder().baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(factory)
            .build()
        return retrofit.create(T::class.java)
    }
}
