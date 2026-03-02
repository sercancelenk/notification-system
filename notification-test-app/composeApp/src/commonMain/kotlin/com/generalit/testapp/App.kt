package com.generalit.testapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.generalit.testapp.ui.AppViewModel
import com.generalit.testapp.ui.NotificationScreen

@Composable
fun App(viewModel: AppViewModel = AppViewModel()) {
    MaterialTheme {
        NotificationScreen(viewModel = viewModel)
    }
}
