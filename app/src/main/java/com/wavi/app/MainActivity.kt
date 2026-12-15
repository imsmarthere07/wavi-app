package com.wavi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.wavi.app.feature.auth.*
import com.wavi.app.feature.dashboard.MainDashboardScreen
import com.wavi.app.ui.theme.WaviTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WaviTheme {
                WaviRootNav()
            }
        }
    }
}

@Composable
private fun WaviRootNav(viewModel: AuthViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val navController = rememberNavController()

    if (state.isLoading && state.currentUser == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (state.currentUser != null) {
        MainDashboardScreen(
            user = state.currentUser!!,
            loginHistory = state.loginHistory,
            recoveryCodeBanner = state.recoveryCodeBanner,
            onDismissRecoveryBanner = viewModel::dismissRecoveryCodeBanner,
            onLogout = viewModel::logout
        )
        return
    }

    NavHost(navController = navController, startDestination = "onboarding") {
        composable("onboarding") {
            OnboardingScreen(
                deviceId = state.deviceId,
                onGoRegister = {
                    viewModel.clearMessages()
                    navController.navigate("register")
                },
                onGoLogin = {
                    viewModel.clearMessages()
                    navController.navigate("login")
                }
            )
        }
        composable("register") {
            RegisterScreen(
                deviceId = state.deviceId,
                errorMessage = state.errorMessage,
                onRegister = viewModel::register,
                onBack = { navController.popBackStack() }
            )
        }
        composable("login") {
            LoginScreen(
                errorMessage = state.errorMessage,
                onLogin = viewModel::login,
                onForgotPassword = {
                    viewModel.clearMessages()
                    navController.navigate("forgot")
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable("forgot") {
            ForgotPasswordScreen(
                fetchedQuestion = state.fetchedSecretQuestion,
                errorMessage = state.errorMessage,
                success = state.passwordResetSuccess,
                onLookupQuestion = viewModel::loadSecretQuestion,
                onResetPassword = viewModel::resetPassword,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
