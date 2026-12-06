package com.example.drivesync.driverSyncApp.presentation.authentication

import androidx.lifecycle.ViewModel
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    /** Email of the signed-in user, shown on the profile screen. */
    val currentUserEmail: String?
        get() = auth.currentUser?.email

    init {
        checkAuthStatus()
    }

    /*
      Check for auth status
    */
    fun checkAuthStatus() {
        _authState.value =
            if (auth.currentUser == null) AuthState.Unauthenticated
            else AuthState.Authenticated
    }

    /*
      Login functionality
    */
    fun login(email: String, password: String) {
        authenticate(email, password) {
            auth.signInWithEmailAndPassword(email.trim(), password)
        }
    }

    /*
      Signup functionality
    */
    fun signup(email: String, password: String) {
        authenticate(email, password) {
            auth.createUserWithEmailAndPassword(email.trim(), password)
        }
    }

    /*
       SignOut functionality
    */
    fun signOut() {
        auth.signOut()
        _authState.value = AuthState.Unauthenticated
    }

    /** Hides a previous error once the user starts editing the form again. */
    fun clearError() {
        if (_authState.value is AuthState.Error) {
            _authState.value = AuthState.Unauthenticated
        }
    }

    private fun authenticate(
        email: String,
        password: String,
        action: () -> Task<*>
    ) {
        if (email.isBlank() || password.isEmpty()) {
            _authState.value = AuthState.Error("Email or Password can't be empty")
            return
        }
        _authState.value = AuthState.Loading
        action().addOnCompleteListener { task ->
            _authState.value =
                if (task.isSuccessful) {
                    AuthState.Authenticated
                } else {
                    AuthState.Error(task.exception?.message ?: "Something went wrong")
                }
        }
    }
}
