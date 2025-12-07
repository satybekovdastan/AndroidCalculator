package com.example.cache

interface Cache {

    fun loadTheme(): Int
    fun getAmount(): Float
    fun getDuration(): Int
    fun saveAmount(amount: Float)
    fun saveDuration(duration: Int)
    fun saveTheme(theme: Int)

}