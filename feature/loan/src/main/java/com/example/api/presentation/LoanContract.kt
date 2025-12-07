package com.example.api.presentation

import java.time.LocalDate

enum class AppTheme {
    System, Light, Dark
}

/// State
data class LoanState(
    val amount: Float = 5000f,
    val durationDays: Int = 7,
    val interestRatePercent: Float = 15f,
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val selectedTheme: AppTheme = AppTheme.System
) {
    val totalRepay: Float
        get() = amount + (amount * (interestRatePercent / 100))

    val dueDate: LocalDate
        get() = LocalDate.now().plusDays(durationDays.toLong())

    val isValid: Boolean
        get() = amount in 5000f..50000f && durationDays in listOf(7, 14, 21, 28)
}

// Action
sealed interface LoanAction {
    data class ChangeTheme(val theme: AppTheme) : LoanAction
    data class ChangeAmount(val newAmount: Float) : LoanAction
    data class ChangeDuration(val newDurationIndex: Int) : LoanAction
    object ApplyLoan : LoanAction
    object DismissError : LoanAction
    object DismissSuccess : LoanAction
}

sealed interface LoanEffect {
    data class ShowToast(val message: String) : LoanEffect
    // object NavigateNext : LoanEffect // Если нужна навигация
}
