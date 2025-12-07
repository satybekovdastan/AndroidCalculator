package com.example.api.presentation

import androidx.lifecycle.ViewModel

import androidx.lifecycle.viewModelScope
import com.example.api.repository.ILoanRepository
import com.example.api.presentation.store.LoanStore
import kotlinx.coroutines.flow.*

class LoanViewModel(
    private val repository: ILoanRepository
) : ViewModel() {

    private val store = LoanStore(
        initialState = LoanState(),
        reducer = loanReducer,
        repository = repository,
        scope = viewModelScope
    )

    val state: StateFlow<LoanState> = store.state
    val effect: Flow<LoanEffect> = store.effect

    fun dispatch(action: LoanAction) {
        store.dispatch(action)
    }

}
