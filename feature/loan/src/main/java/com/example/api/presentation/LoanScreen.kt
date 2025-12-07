package com.example.api.presentation

import android.widget.Toast
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt
import com.example.loancalculator.feature.loan.R
import androidx.compose.ui.res.stringResource
import com.example.api.presentation.views.InputSection
import com.example.api.presentation.views.ResultRow
import com.example.api.presentation.views.ThemeSwitcher

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanScreen(
    viewModel: LoanViewModel
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    val isDarkTheme = when (state.selectedTheme) {
        AppTheme.Light -> false
        AppTheme.Dark -> true
        AppTheme.System -> isSystemInDarkTheme()
    }

    val colorScheme = if (isDarkTheme) darkColorScheme() else lightColorScheme()

    MaterialTheme(colorScheme = colorScheme) {

        LaunchedEffect(Unit) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    is LoanEffect.ShowToast -> {
                         Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        Scaffold(
            snackbarHost = {
                if (state.error != null || state.successMessage != null) {
                    Snackbar(
                        action = {
                            TextButton(onClick = {
                                if (state.error != null) viewModel.dispatch(LoanAction.DismissError)
                                else viewModel.dispatch(LoanAction.DismissSuccess)
                            }) { Text("Close", color = MaterialTheme.colorScheme.inversePrimary) }
                        },
                        containerColor = if (state.error != null) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (state.error != null) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Text(state.error ?: state.successMessage ?: "")
                    }
                }
            },
            bottomBar = {
                Button(
                    onClick = { viewModel.dispatch(LoanAction.ApplyLoan) },
                    enabled = !state.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(56.dp)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(stringResource(R.string.apply_now))
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                ThemeSwitcher(
                    currentTheme = state.selectedTheme,
                    onThemeSelected = { viewModel.dispatch(LoanAction.ChangeTheme(it)) }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Amount Slider
                InputSection(
                    title = stringResource(R.string.amount_title),
                    displayValue = "${
                        NumberFormat.getNumberInstance(Locale.US).format(state.amount.toInt())
                    } $",
                    sliderValue = state.amount,
                    sliderRange = 5000f..50000f,
                    steps = 0,
                    color = colorResource(id = R.color.slider_green),
                    onValueChange = { viewModel.dispatch(LoanAction.ChangeAmount(it)) }
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Duration Slider
                val currentStep = when (state.durationDays) {
                    7 -> 0f; 14 -> 1f; 21 -> 2f; else -> 3f
                }

                InputSection(
                    title = stringResource(R.string.duration_title),
                    displayValue = "${state.durationDays} ${stringResource(R.string.days_suffix)}",
                    sliderValue = currentStep,
                    sliderRange = 0f..3f,
                    steps = 2,
                    color = colorResource(id = R.color.slider_orange),
                    onValueChange = {
                        viewModel.dispatch(LoanAction.ChangeDuration(it.roundToInt()))
                    },
                    startLabel = stringResource(R.string.slider_min_days),
                    endLabel = stringResource(R.string.slider_max_days)
                )

                Spacer(modifier = Modifier.height(32.dp))

                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            stringResource(R.string.summary_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        ResultRow(
                            icon = Icons.Outlined.Percent,
                            label = stringResource(R.string.interest_rate),
                            value = "${state.interestRatePercent}%"
                        )
                        HorizontalDivider(Modifier.padding(vertical = 8.dp))
                        ResultRow(
                            icon = Icons.Outlined.AttachMoney,
                            label = stringResource(R.string.total_repayment),
                            value = NumberFormat.getCurrencyInstance(Locale.US)
                                .format(state.totalRepay)
                        )
                        HorizontalDivider(Modifier.padding(vertical = 8.dp))
                        ResultRow(
                            icon = Icons.Outlined.CalendarMonth,
                            label = stringResource(R.string.due_date),
                            value = state.dueDate.format(
                                DateTimeFormatter.ofPattern(
                                    "MMM dd, yyyy",
                                    Locale.US
                                )
                            )
                        )
                    }
                }
            }
        }
    }
}

