package com.example.drivesync.driverSyncApp.presentation.authentication

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.drivesync.R

@Composable
fun SignupPage(
    navigateToLogin: () -> Unit,
    onSignupSuccess: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val authState by authViewModel.authState.collectAsStateWithLifecycle()

    // Firebase signs the new user in straight away, so go to the dashboard
    LaunchedEffect(authState) {
        if (authState is AuthState.Authenticated) {
            onSignupSuccess()
        }
    }

    AuthForm(
        title = stringResource(R.string.signup_title),
        subtitle = stringResource(R.string.signup_subtitle),
        submitLabel = stringResource(R.string.signup_button),
        switchLabel = stringResource(R.string.signup_switch_to_login),
        authState = authState,
        onSubmit = authViewModel::signup,
        onSwitch = navigateToLogin,
        onInputChange = authViewModel::clearError,
    )
}
