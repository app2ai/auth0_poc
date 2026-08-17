package com.example.auth0poc.presentation.biometric

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel

@Composable
fun BiometricGateScreen(
    onNavigateHome: () -> Unit,
    onNavigateToLoginChoice: () -> Unit,
    viewModel: BiometricGateViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val activity = LocalContext.current as Activity

    LaunchedEffect(Unit) {
        viewModel.onIntent(BiometricGateIntent.ScreenStarted(activity))
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                BiometricGateEffect.NavigateHome -> onNavigateHome()
                BiometricGateEffect.NavigateToLoginChoice -> onNavigateToLoginChoice()
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (state.isChecking) {
            CircularProgressIndicator()
            Text("Unlocking...")
        } else {
            state.errorMessage?.let { Text(it) }
            Button(onClick = { viewModel.onIntent(BiometricGateIntent.UnlockClicked(activity)) }) {
                Text("Unlock with biometrics")
            }
        }
    }
}
