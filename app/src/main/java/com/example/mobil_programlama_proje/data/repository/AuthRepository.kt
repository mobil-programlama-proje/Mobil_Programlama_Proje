package com.example.mobil_programlama_proje.data.repository

import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Giriş ve kayıtta çıkabilecek hatalar. Ekran her biri için ayrı mesaj gösterir. */
enum class AuthError {
    INVALID_EMAIL,        // E-posta biçimi hatalı
    INVALID_CREDENTIALS,  // E-posta ya da şifre yanlış
    EMAIL_IN_USE,         // Bu e-postayla zaten hesap var
    WEAK_PASSWORD,        // Şifre çok kısa
    NETWORK,              // İnternet yok
    OTHER
}

/** Firebase Authentication ile e-posta/şifre girişi, kayıt ve çıkış. */
class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    fun isSignedIn(): Boolean = auth.currentUser != null

    val currentEmail: String? get() = auth.currentUser?.email
    val currentUid: String? get() = auth.currentUser?.uid

    /** Giriş durumu her değiştiğinde (giriş, çıkış) yeni değer yayar. */
    fun observeSignedIn(): Flow<Boolean> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser != null) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    /** Başarılıysa null, değilse hatanın türü döner. */
    suspend fun signIn(email: String, password: String): AuthError? =
        runAuth { auth.signInWithEmailAndPassword(email.trim(), password).await() }

    suspend fun signUp(email: String, password: String): AuthError? =
        runAuth { auth.createUserWithEmailAndPassword(email.trim(), password).await() }

    fun signOut() = auth.signOut()

    private suspend fun runAuth(block: suspend () -> Unit): AuthError? =
        try {
            block()
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.toAuthError()
        }

    private fun Exception.toAuthError(): AuthError = when (this) {
        // Sıra önemli: zayıf şifre hatası "geçersiz bilgi" hatasının özel bir türü
        is FirebaseAuthWeakPasswordException -> AuthError.WEAK_PASSWORD
        is FirebaseAuthUserCollisionException -> AuthError.EMAIL_IN_USE
        is FirebaseAuthInvalidUserException -> AuthError.INVALID_CREDENTIALS
        is FirebaseAuthInvalidCredentialsException ->
            if (errorCode == "ERROR_INVALID_EMAIL") AuthError.INVALID_EMAIL else AuthError.INVALID_CREDENTIALS
        is FirebaseNetworkException -> AuthError.NETWORK
        else -> AuthError.OTHER
    }
}

/** Firebase'in işini (Task) coroutine içinde bekler. */
private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { cont.resume(it) }
    addOnFailureListener { cont.resumeWithException(it) }
}