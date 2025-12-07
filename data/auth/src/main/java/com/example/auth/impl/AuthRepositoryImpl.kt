package com.example.auth.impl

import com.example.auth.AuthRepository
import com.example.shared.Cache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class AuthRepositoryImpl(
    private val cache: Cache,
    private val ioDispatcher: CoroutineContext = Dispatchers.IO
): AuthRepository {

    override suspend fun isAuthorized() = withContext(ioDispatcher) {
        cache.isAuthorized()
    }
}