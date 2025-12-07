package com.example.api.presentation


typealias LoanReducer = (LoanState, LoanAction) -> LoanState

val loanReducer: LoanReducer = { state, action ->
    when (action) {
        is LoanAction.ChangeTheme ->
            state.copy(selectedTheme = action.theme)

        is LoanAction.ChangeAmount -> {
            val clamped = action.newAmount.coerceIn(5000f, 50000f)
            state.copy(amount = clamped)
        }

        is LoanAction.ChangeDuration -> {
            val days = when (action.newDurationIndex) {
                0 -> 7
                1 -> 14
                2 -> 21
                else -> 28
            }
            state.copy(durationDays = days)
        }

        LoanAction.ApplyLoan ->
            state.copy(isLoading = true, error = null, successMessage = null)

        LoanAction.DismissError ->
            state.copy(error = null)

        LoanAction.DismissSuccess ->
            state.copy(successMessage = null)
    }
}
