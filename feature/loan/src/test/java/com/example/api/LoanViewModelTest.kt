package com.example.api

import com.example.api.model.LoanModel
import com.example.api.repository.ILoanRepository
import com.example.api.presentation.AppTheme
import com.example.api.presentation.LoanAction
import com.example.api.presentation.LoanViewModel
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LoanViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: ILoanRepository
    private lateinit var viewModel: LoanViewModel

    @Before
    fun setup() {
        repository = mockk()

        every { repository.saveAmount(any()) } just Runs
        every { repository.saveDuration(any()) } just Runs
        every { repository.saveTheme(any()) } just Runs

        every { repository.getLastSelection() } returns null
        every { repository.loadTheme() } returns 0
    }

    @Test
    fun `ChangeAmount recalculates Total Repayment automatically`() = runTest {
        viewModel = LoanViewModel(repository)
        runCurrent()

        // 10,000
        viewModel.dispatch(LoanAction.ChangeAmount(10000f))

        // Check: 10,000 + 15% = 11,500
        assertEquals(11500f, viewModel.state.value.totalRepay, 0.1f)

        // 20,000
        viewModel.dispatch(LoanAction.ChangeAmount(20000f))

        // Check: 20,000 + 15% = 23,000
        assertEquals(23000f, viewModel.state.value.totalRepay, 0.1f)
    }


    @Test
    fun `init loads saved data from repository`() = runTest {
        every { repository.getLastSelection() } returns (10000f to 14)
        every { repository.loadTheme() } returns AppTheme.Dark.ordinal

        viewModel = LoanViewModel(repository)
        runCurrent()

        val state = viewModel.state.value
        assertEquals(10000f, state.amount, 0.1f)
        assertEquals(14, state.durationDays)
        assertEquals(AppTheme.Dark, state.selectedTheme)
    }


    @Test
    fun `ApplyLoan success flow`() = runTest {
        val successModel = LoanModel(id = 123)
        coEvery { repository.sendApply(any(), any(), any()) } returns successModel

        viewModel = LoanViewModel(repository)
        runCurrent()

        viewModel.dispatch(LoanAction.ApplyLoan)

        assertTrue(viewModel.state.value.isLoading)

        advanceUntilIdle()

        assertFalse(viewModel.state.value.isLoading)
        assertEquals("Application submitted successfully!", viewModel.state.value.successMessage)
    }

    @Test
    fun `ApplyLoan error flow`() = runTest {
        val errorMessage = "Network Error"
        coEvery { repository.sendApply(any(), any(), any()) } throws RuntimeException(errorMessage)

        viewModel = LoanViewModel(repository)
        runCurrent()

        viewModel.dispatch(LoanAction.ApplyLoan)
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(errorMessage, viewModel.state.value.error)
    }
}
