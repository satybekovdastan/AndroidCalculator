package com.example.api.presentation.views

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.api.presentation.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSwitcher(
    currentTheme: AppTheme,
    onThemeSelected: (AppTheme) -> Unit
) {
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier.fillMaxWidth()
    ) {
        AppTheme.values().forEachIndexed { index, theme ->
            SegmentedButton(
                shape = SegmentedButtonDefaults.itemShape(index = index, count = AppTheme.values().size),
                onClick = { onThemeSelected(theme) },
                selected = theme == currentTheme
            ) {
                Text(theme.name)
            }
        }
    }
}