package com.example.mentalwellnesstracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    // State to hold authentication results and UI status
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    init {
        // Check if a user is already logged in when the app starts
        _uiState.update { it.copy(currentUser = auth.currentUser) }
    }

    private fun validateAuthFields(email: String, password: String, isSignUp: Boolean): String? {
        if (email.isBlank() || password.isBlank()) {
            return "Email and password cannot be empty."
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return "Please enter a valid email address."
        }
        if (password.length < 6) {
            return "Password must be at least 6 characters long."
        }
        // Add more complex checks here if needed
        return null
    }

    fun signIn(email: String, password: String) {
        val validationError = validateAuthFields(email, password, false)
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                auth.signInWithEmailAndPassword(email, password).await()
                _uiState.update { it.copy(currentUser = auth.currentUser, isAuthenticated = true, isLoading = false) }
            } catch (e: Exception) {
                // Firebase specific errors (e.g., WRONG_PASSWORD, USER_NOT_FOUND) will be caught here
                _uiState.update { it.copy(isLoading = false, error = e.localizedMessage ?: "Sign In Failed") }
            }
        }
    }

    fun signUp(email: String, password: String, confirmPassword: String) {
        val validationError = validateAuthFields(email, password, true)
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }
        if (password != confirmPassword) {
            _uiState.update { it.copy(error = "Passwords do not match.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                auth.createUserWithEmailAndPassword(email, password).await()
                _uiState.update { it.copy(currentUser = auth.currentUser, isAuthenticated = true, isLoading = false) }
            } catch (e: Exception) {
                // Catch errors like "Email already in use"
                _uiState.update { it.copy(isLoading = false, error = e.localizedMessage ?: "Sign Up Failed") }
            }
        }
    }

    // Function to reset the navigation flag after a successful login/signup
    fun resetAuthenticationStatus() {
        _uiState.update { it.copy(isAuthenticated = false) }
    }
}

data class AuthUiState(
    val currentUser: FirebaseUser? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAuthenticated: Boolean = false
)