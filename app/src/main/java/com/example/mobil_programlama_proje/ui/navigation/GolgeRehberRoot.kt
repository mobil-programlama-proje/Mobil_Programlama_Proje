package com.example.mobil_programlama_proje.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.mobil_programlama_proje.GolgeRehberApplication
import com.example.mobil_programlama_proje.data.repository.AuthRepository
import com.example.mobil_programlama_proje.data.sync.UserDataSync
import com.example.mobil_programlama_proje.ui.login.LoginRoute
import kotlinx.coroutines.launch

@Composable
fun GolgeRehberRoot() {
    val container = (LocalContext.current.applicationContext as GolgeRehberApplication).container
    val authRepository = remember { AuthRepository() }
    val signedInFlow = remember { authRepository.observeSignedIn() }
    val signedIn by signedInFlow.collectAsState(initial = authRepository.isSignedIn())
    val uid = authRepository.currentUid

    if (signedIn && uid != null) {
        SignedInContent(
            uid = uid,
            userDataSync = container.userDataSync,
            onSignOut = authRepository::signOut
        )
    } else {
        LoginRoute()
    }
}

/** Önce kullanıcının bulut verisini indirir, sonra uygulamayı açar. */
@Composable
private fun SignedInContent(
    uid: String,
    userDataSync: UserDataSync,
    onSignOut: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isReady by remember(uid) { mutableStateOf(false) }

    LaunchedEffect(uid) {
        userDataSync.syncIfNeeded(uid)
        isReady = true
    }

    if (isReady) {
        AppNavHost(onSignOut = {
            scope.launch {
                userDataSync.clearForSignOut() // önce telefondaki veriyi sil
                onSignOut()                    // sonra oturumu kapat
            }
        })
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}