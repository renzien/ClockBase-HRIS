package com.renzien.clockbase.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.renzien.clockbase.data.model.Employee
import com.renzien.clockbase.data.repository.ClockBaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val currentEmployee: Employee? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val pendingResetEmail: String = ""
)

class AuthViewModel(
    private val repository: ClockBaseRepository = ClockBaseRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun isUserLoggedIn(): Boolean = repository.isLoggedIn()

    fun loadExistingSession() {
        if (!repository.isLoggedIn()) return
        viewModelScope.launch {
            repository.loadCurrentEmployee().onSuccess { emp ->
                _uiState.update { it.copy(currentEmployee = emp) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Email dan kata sandi wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.loginEmployee(email, password)
                .onSuccess { emp ->
                    _uiState.update { it.copy(isLoading = false, currentEmployee = emp) }
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = translateAuthError(err.message)
                        )
                    }
                }
        }
    }

    fun signUp(
        fullName: String,
        email: String,
        companyCode: String,
        password: String,
        confirmPassword: String,
        acceptedTerms: Boolean,
        onSuccess: () -> Unit
    ) {
        when {
            fullName.isBlank() || email.isBlank() || companyCode.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Lengkapi seluruh kolom pendaftaran.") }
                return
            }
            password.length < 8 -> {
                _uiState.update { it.copy(errorMessage = "Kata sandi minimal 8 karakter.") }
                return
            }
            password != confirmPassword -> {
                _uiState.update { it.copy(errorMessage = "Konfirmasi kata sandi tidak cocok.") }
                return
            }
            !acceptedTerms -> {
                _uiState.update { it.copy(errorMessage = "Centang persetujuan Syarat & Kebijakan Privasi.") }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.registerEmployee(fullName, email, companyCode, password)
                .onSuccess { emp ->
                    _uiState.update { it.copy(isLoading = false, currentEmployee = emp) }
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = translateAuthError(err.message)
                        )
                    }
                }
        }
    }

    fun sendPasswordReset(email: String, onSuccess: () -> Unit) {
        if (email.isBlank() || !email.contains("@")) {
            _uiState.update { it.copy(errorMessage = "Masukkan alamat email kantor yang valid.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.sendPasswordReset(email)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            pendingResetEmail = email.trim(),
                            infoMessage = "Tautan & kode verifikasi telah dikirim ke ${email.trim()}."
                        )
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = translateAuthError(err.message)
                        )
                    }
                }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        repository.logout()
        _uiState.value = AuthUiState()
        onLoggedOut()
    }

    private fun translateAuthError(raw: String?): String {
        val msg = raw.orEmpty().lowercase()
        return when {
            "credential" in msg || "password" in msg || "user-not-found" in msg ->
                "Email atau kata sandi salah. Silakan periksa kembali."
            "already in use" in msg ->
                "Email ini sudah terdaftar. Silakan masuk ke akun Anda."
            "network" in msg ->
                "Koneksi internet bermasalah. Periksa jaringan Anda."
            "badly formatted" in msg ->
                "Format alamat email tidak valid."
            else -> raw ?: "Terjadi kesalahan. Silakan coba beberapa saat lagi."
        }
    }
}