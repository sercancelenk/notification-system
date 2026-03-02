package com.generalit.testapp

import androidx.compose.ui.window.ComposeUIViewController
import com.generalit.testapp.ui.AppViewModel

private val viewModel = AppViewModel().also { AppViewModelHolder.viewModel = it }

fun MainViewController() = ComposeUIViewController { App(viewModel = viewModel) }

fun getViewModel(): AppViewModel = viewModel
