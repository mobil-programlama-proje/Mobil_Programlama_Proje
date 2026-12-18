package com.example.mobil_programlama_proje.ui.login

import com.example.mobil_programlama_proje.data.repository.AuthError

/** Ekran giriş mi yapıyor, kayıt mı? */
enum class LoginMode { SIGN_IN, SIGN_UP }

/** Giriş ekranının o an göstereceği her şey. */
data class LoginUiState(
    val mode: LoginMode = LoginMode.SIGN_IN,
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: AuthError? = null
) {
    /** Firebase en az 6 karakterlik şifre istiyor. */
    val canSubmit: Boolean
        get() = email.isNotBlank() && password.length >= MIN_PASSWORD_LENGTH && !isLoading

    companion object {
        const val MIN_PASSWORD_LENGTH = 6
    }
}