package com.example.auth

interface AuthRepository {

    suspend fun isAuthorized(): Boolean
}