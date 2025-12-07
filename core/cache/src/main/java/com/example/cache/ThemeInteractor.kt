package com.example.cache

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ThemeInteractor(
    private val cache: CacheDataStore
) {
    private val _themeFlow = MutableStateFlow(cache.loadTheme())

    val themeFlow: StateFlow<Int> = _themeFlow.asStateFlow()

    fun setTheme(themeIndex: Int) {
        cache.saveTheme(themeIndex)

        _themeFlow.value = themeIndex
    }

    fun getCurrentTheme(): Int = _themeFlow.value

}