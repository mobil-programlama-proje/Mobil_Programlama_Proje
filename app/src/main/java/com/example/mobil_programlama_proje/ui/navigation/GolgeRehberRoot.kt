package com.example.mobil_programlama_proje.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.example.mobil_programlama_proje.data.repository.AuthRepository
import com.example.mobil_programlama_proje.ui.login.LoginRoute

/**
 * Uygulamanın en üst katmanı: giriş yapılmışsa ana uygulama, yapılmamışsa giriş ekranı.
 * Giriş ya da çıkış yapılınca ekran kendiliğinden değişir.
 */
@Composable
fun GolgeRehberRoot() {
    val authRepository = remember { AuthRepository() }
    val signedInFlow = remember { authRepository.observeSignedIn() }
    val signedIn by signedInFlow.collectAsState(initial = authRepository.isSignedIn())

    if (signedIn) {
        AppNavHost(onSignOut = authRepository::signOut)
    } else {
        LoginRoute()
    }
}