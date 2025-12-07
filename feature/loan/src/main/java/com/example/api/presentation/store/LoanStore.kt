package com.example.api.presentation.store

import com.example.api.repository.ILoanRepository
import com.example.api.presentation.AppTheme
import com.example.api.presentation.LoanAction
import com.example.api.presentation.LoanEffect
import com.example.api.presentation.LoanReducer
import com.example.api.presentation.LoanState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoanStore(
    initialState: LoanState = LoanState(),
    private val reducer: LoanReducer,
    private val repository: ILoanRepository,
    private val scope: CoroutineScope
) {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<LoanState> = _state.asStateFlow()

    private val _effect = Channel<LoanEffect>(Channel.Factory.BUFFERED)
    val effect: Flow<LoanEffect> = _effect.receiveAsFlow()

    private var saveJob: Job? = null

    init {
        scope.launch {
            repository.getLastSelection()?.let { (savedAmount, savedDays) ->
                val savedThemeIndex = repository.loadTheme()
                val theme = AppTheme.values().getOrElse(savedThemeIndex) { AppTheme.System }
                _state.update {
                    it.copy(
                        amount = savedAmount,
                        durationDays = savedDays,
                        selectedTheme = theme
                    )
                }
            }
        }
    }

    fun dispatch(action: LoanAction) {
        _state.update { current -> reducer(current, action) }

        handleSideEffects(action, _state.value)
    }

    private fun handleSideEffects(action: LoanAction, state: LoanState) {
        when (action) {
            is LoanAction.ChangeAmount,
            is LoanAction.ChangeDuration -> {
                debounceSave(state.amount, state.durationDays)
            }

            LoanAction.ApplyLoan -> {
                scope.launch {
                    if (!state.isValid) {
                        _effect.send(LoanEffect.ShowToast("Invalid data"))
                        _state.update { it.copy(isLoading = false) }
                        return@launch
                    }

                    try {
                        repository.saveAmount(state.amount)
                        repository.saveDuration(state.durationDays)

                        repository.sendApply(
                            state.amount.toInt(),
                            state.durationDays,
                            state.totalRepay.toInt()
                        )

                        _state.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Application submitted successfully!"
                            )
                        }
                        _effect.send(LoanEffect.ShowToast("Loan Approved!"))

                    } catch (e: Throwable) {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = e.message ?: "Unknown error"
                            )
                        }
                    }
                }
            }

            LoanAction.DismissError,
            LoanAction.DismissSuccess,
            is LoanAction.ChangeTheme -> {
                if (action is LoanAction.ChangeTheme) {
                    scope.launch { repository.saveTheme(action.theme.ordinal) }
                }
            }
        }
    }

    private fun debounceSave(amount: Float, duration: Int) {
        saveJob?.cancel()
        saveJob = scope.launch {
            delay(500)
            repository.saveAmount(amount)
            repository.saveDuration(duration)
        }
    }
}