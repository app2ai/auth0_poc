package com.example.auth0poc.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.auth0poc.presentation.biometric.BiometricGateScreen
import com.example.auth0poc.presentation.common.LoginChoiceScreen
import com.example.auth0poc.presentation.home.HomeScreen
import com.example.auth0poc.presentation.login.LoginScreen
import com.example.auth0poc.presentation.passkey.PasskeyScreen
import com.example.auth0poc.presentation.passwordless.PasswordlessScreen
import com.example.auth0poc.presentation.universal.UniversalLoginScreen

@Composable
fun Auth0PocNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Routes.BIOMETRIC_GATE) {

        composable(Routes.BIOMETRIC_GATE) {
            BiometricGateScreen(
                onNavigateHome = { navController.navigateClearingBackStack(Routes.HOME) },
                onNavigateToLoginChoice = { navController.navigateClearingBackStack(Routes.LOGIN_CHOICE) }
            )
        }

        composable(Routes.LOGIN_CHOICE) {
            LoginChoiceScreen(
                onChooseEmailPassword = { navController.navigate(Routes.LOGIN_PASSWORD) },
                onChoosePasswordless = { navController.navigate(Routes.LOGIN_PASSWORDLESS) },
                onChoosePasskey = { navController.navigate(Routes.LOGIN_PASSKEY) },
                onChooseUniversalLogin = { navController.navigate(Routes.LOGIN_UNIVERSAL) }
            )
        }

        composable(Routes.LOGIN_PASSWORD) {
            LoginScreen(onNavigateHome = { navController.navigateClearingBackStack(Routes.HOME) })
        }

        composable(Routes.LOGIN_PASSWORDLESS) {
            PasswordlessScreen(onNavigateHome = { navController.navigateClearingBackStack(Routes.HOME) })
        }

        composable(Routes.LOGIN_PASSKEY) {
            PasskeyScreen(onNavigateHome = { navController.navigateClearingBackStack(Routes.HOME) })
        }

        composable(Routes.LOGIN_UNIVERSAL) {
            UniversalLoginScreen(onNavigateHome = { navController.navigateClearingBackStack(Routes.HOME) })
        }

        composable(Routes.HOME) {
            HomeScreen(onLoggedOut = { navController.navigateClearingBackStack(Routes.LOGIN_CHOICE) })
        }
    }
}

private fun NavHostController.navigateClearingBackStack(route: String) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
    }
}
