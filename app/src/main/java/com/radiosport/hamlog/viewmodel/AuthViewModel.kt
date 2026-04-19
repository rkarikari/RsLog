package com.radiosport.hamlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.radiosport.hamlog.data.model.User
import com.radiosport.hamlog.data.model.UserRole
import com.radiosport.hamlog.data.prefs.PrefsManager
import com.radiosport.hamlog.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean      = false,
    val isFirstRun: Boolean     = true,
    val currentUser: User?      = null,
    val error: String?          = null,
    val successMessage: String? = null,
    val pendingUsers: List<User> = emptyList()
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepo: AuthRepository,
    private val prefs: PrefsManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val currentUserCall: StateFlow<String?> = prefs.sessionCallFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val pendingUsers = authRepo.pendingUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers = authRepo.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        checkFirstRun()
    }

    private fun checkFirstRun() {
        viewModelScope.launch {
            val firstRun = authRepo.isFirstRun()
            _uiState.update { it.copy(isFirstRun = firstRun) }
        }
    }

    fun setupAdmin(callsign: String, name: String, password: String, confirm: String) {
        if (password.length < 6) { setError("Password must be at least 6 characters."); return }
        if (password != confirm)  { setError("Passwords do not match."); return }
        if (callsign.isBlank())   { setError("Callsign is required."); return }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = authRepo.createAdminAccount(callsign.uppercase(), name, password)
            _uiState.update { state ->
                when (result) {
                    is AuthRepository.AuthResult.Success -> state.copy(
                        isLoading = false, currentUser = result.user, isFirstRun = false
                    )
                    is AuthRepository.AuthResult.Error -> state.copy(isLoading = false, error = result.message)
                    else -> state.copy(isLoading = false)
                }
            }
        }
    }

    fun login(callsign: String, password: String, remember: Boolean) {
        if (callsign.isBlank() || password.isBlank()) { setError("Enter callsign and password."); return }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = authRepo.login(callsign.uppercase(), password)
            _uiState.update { state ->
                when (result) {
                    is AuthRepository.AuthResult.Success -> {
                        viewModelScope.launch {
                            authRepo.saveSession(
                                result.user.callsign,
                                result.user.role.name.lowercase(),
                                result.user.name,
                                remember
                            )
                        }
                        state.copy(isLoading = false, currentUser = result.user)
                    }
                    is AuthRepository.AuthResult.Error -> state.copy(isLoading = false, error = result.message)
                    is AuthRepository.AuthResult.PendingApproval -> state.copy(
                        isLoading = false,
                        error = "⏳ Your registration is pending admin approval."
                    )
                }
            }
        }
    }

    fun register(callsign: String, name: String, qth: String, password: String, confirm: String) {
        if (callsign.isBlank()) { setError("Callsign is required."); return }
        if (password.length < 6) { setError("Password must be at least 6 characters."); return }
        if (password != confirm) { setError("Passwords do not match."); return }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = authRepo.registerOperator(callsign.uppercase(), name, qth, password)
            _uiState.update { state ->
                when (result) {
                    is AuthRepository.AuthResult.Success -> state.copy(
                        isLoading = false,
                        successMessage = "✅ Registration submitted! An admin will approve your account."
                    )
                    is AuthRepository.AuthResult.Error -> state.copy(isLoading = false, error = result.message)
                    else -> state.copy(isLoading = false)
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepo.clearSession()
            _uiState.update { it.copy(currentUser = null) }
        }
    }

    fun approveUser(callsign: String) {
        viewModelScope.launch { authRepo.approveUser(callsign) }
    }

    fun deleteUser(callsign: String) {
        viewModelScope.launch { authRepo.deleteUser(callsign) }
    }

    fun changePassword(callsign: String, oldPass: String, newPass: String, confirm: String, isAdmin: Boolean) {
        if (newPass.length < 6)  { setError("Password must be at least 6 characters."); return }
        if (newPass != confirm)  { setError("Passwords do not match."); return }
        viewModelScope.launch {
            val result = authRepo.changePassword(callsign, oldPass, newPass, isAdmin)
            _uiState.update { state ->
                when (result) {
                    is AuthRepository.AuthResult.Success -> state.copy(successMessage = "✅ Password changed successfully.")
                    is AuthRepository.AuthResult.Error   -> state.copy(error = result.message)
                    else -> state
                }
            }
        }
    }

    fun clearError() = _uiState.update { it.copy(error = null, successMessage = null) }
    private fun setError(msg: String) = _uiState.update { it.copy(error = msg) }
}
