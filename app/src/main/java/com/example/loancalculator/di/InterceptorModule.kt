package com.example.loancalculator.di

import com.das.network.ConverterFactoryDiNames
import com.das.network.NetworkDiNames
import okhttp3.Interceptor
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Converter
import retrofit2.converter.gson.GsonConverterFactory
import com.das.network.network.ServerErrorInterceptor

private val sLogLevel = HttpLoggingInterceptor.Level.BODY

val interceptorModule = module {

    single<Converter.Factory>(named(ConverterFactoryDiNames.GSON)) {
        GsonConverterFactory.create()
    }

    single<Interceptor>(named(NetworkDiNames.SERVER_INTERCEPTOR)) { ServerErrorInterceptor() }

    single<Interceptor>(named(NetworkDiNames.HTTP_LOG_INTERCEPTOR)) {
        HttpLoggingInterceptor().setLevel(sLogLevel)
    }

    single<Array<Interceptor>>(named(NetworkDiNames.LIST_INTERCEPTOR)) {
        arrayOf(
            get<Interceptor>(named(NetworkDiNames.SERVER_INTERCEPTOR)),
            get<Interceptor>(named(NetworkDiNames.HTTP_LOG_INTERCEPTOR)),
        )
    }
}