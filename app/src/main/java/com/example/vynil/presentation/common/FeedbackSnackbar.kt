package com.example.vynil.presentation.common

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

@Composable
fun FeedbackSnackbar(
    message: String?,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        if (message != null) {
            hostState.showSnackbar(message)
            onMessageShown()
        }
    }

    SnackbarHost(hostState = hostState, modifier = modifier)
}
