package com.example.drivesync.driverSyncApp.presentation.authentication

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.drivesync.R

@Composable
fun LoginPage(
    navigateToSignup: () -> Unit,
    onLoginSuccess: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val authState by authViewModel.authState.collectAsStateWithLifecycle()

    // Navigate to the dashboard when authentication succeeds
    LaunchedEffect(authState) {
        if (authState is AuthState.Authenticated) {
            onLoginSuccess()
        }
    }

    AuthForm(
        title = stringResource(R.string.login_title),
        subtitle = stringResource(R.string.login_subtitle),
        submitLabel = stringResource(R.string.login_button),
        switchLabel = stringResource(R.string.login_switch_to_signup),
        authState = authState,
        onSubmit = authViewModel::login,
        onSwitch = navigateToSignup,
        onInputChange = authViewModel::clearError,
    )
}
