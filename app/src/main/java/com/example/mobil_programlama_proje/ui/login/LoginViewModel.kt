package com.example.mobil_programlama_proje.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobil_programlama_proje.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Giriş / kayıt formunu yönetir. Başarılı girişte ekranı değiştirmez; uygulama giriş durumunu dinleyip kendisi geçer. */
class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }

    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }

    /** "Hesabın yok mu? Kayıt ol" ↔ "Zaten hesabın var mı? Giriş yap" */
    fun onToggleMode() = _uiState.update {
        it.copy(
            mode = if (it.mode == LoginMode.SIGN_IN) LoginMode.SIGN_UP else LoginMode.SIGN_IN,
            error = null
        )
    }

    fun onSubmit() {
        val state = _uiState.value
        if (!state.canSubmit) return
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val error = when (state.mode) {
                LoginMode.SIGN_IN -> authRepository.signIn(state.email, state.password)
                LoginMode.SIGN_UP -> authRepository.signUp(state.email, state.password)
            }
            _uiState.update { it.copy(isLoading = false, error = error) }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { LoginViewModel(AuthRepository()) }
        }
    }
}