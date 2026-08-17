package com.example.auth0poc.presentation.passwordless

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel

@Composable
fun PasswordlessScreen(
    onNavigateHome: () -> Unit,
    viewModel: PasswordlessViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                PasswordlessEffect.NavigateHome -> onNavigateHome()
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Log in with a one-time code")

        OutlinedTextField(
            value = state.email,
            onValueChange = { viewModel.onIntent(PasswordlessIntent.EmailChanged(it)) },
            label = { Text("Email") },
            enabled = !state.codeSent,
            modifier = Modifier.fillMaxWidth()
        )

        if (!state.codeSent) {
            Button(
                onClick = { viewModel.onIntent(PasswordlessIntent.SendCodeClicked) },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Send code") }
        } else {
            OutlinedTextField(
                value = state.code,
                onValueChange = { viewModel.onIntent(PasswordlessIntent.CodeChanged(it)) },
                label = { Text("6-digit code") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { viewModel.onIntent(PasswordlessIntent.VerifyCodeClicked) },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Verify & log in") }
        }

        state.errorMessage?.let { Text(it) }
    }
}
