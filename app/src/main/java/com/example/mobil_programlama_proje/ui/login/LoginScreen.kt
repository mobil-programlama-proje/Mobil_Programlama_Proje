package com.example.mobil_programlama_proje.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobil_programlama_proje.R
import com.example.mobil_programlama_proje.data.repository.AuthError
import com.example.mobil_programlama_proje.ui.theme.Mobil_Programlama_ProjeTheme

private val Accent = Color(0xFF6B3FA0)
private val ErrorRed = Color(0xFFA1261A)
private val FieldShape = RoundedCornerShape(16.dp)

/** Hata türüne göre Türkçe mesaj. */
@Composable
fun authErrorMessage(error: AuthError): String = stringResource(
    when (error) {
        AuthError.INVALID_EMAIL -> R.string.login_error_invalid_email
        AuthError.INVALID_CREDENTIALS -> R.string.login_error_invalid_credentials
        AuthError.EMAIL_IN_USE -> R.string.login_error_email_in_use
        AuthError.WEAK_PASSWORD -> R.string.login_error_weak_password
        AuthError.NETWORK -> R.string.login_error_network
        AuthError.OTHER -> R.string.login_error_other
    }
)

/** Logo: mor daire içinde uygulamanın konum simgesi. */
@Composable
fun LoginLogo() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(88.dp)
            .background(Accent, CircleShape)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_stamp_place),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(48.dp)
        )
    }
}

/** Giriş / kayıt ekranının tamamı. */
@Composable
fun LoginScreenContent(
    state: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onToggleMode: () -> Unit
) {
    var showPassword by rememberSaveable { mutableStateOf(false) }
    val isSignUp = state.mode == LoginMode.SIGN_UP

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        LoginLogo()
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.login_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.login_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = state.email,
            onValueChange = onEmailChange,
            label = { Text(stringResource(R.string.login_email)) },
            singleLine = true,
            shape = FieldShape,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = state.password,
            onValueChange = onPasswordChange,
            label = { Text(stringResource(R.string.login_password)) },
            supportingText = if (isSignUp) {
                { Text(stringResource(R.string.login_password_hint)) }
            } else null,
            singleLine = true,
            shape = FieldShape,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = { showPassword = !showPassword }) {
                    Text(stringResource(if (showPassword) R.string.login_hide else R.string.login_show))
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            modifier = Modifier.fillMaxWidth()
        )

        state.error?.let {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = authErrorMessage(it),
                color = ErrorRed,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onSubmit,
            enabled = state.canSubmit || state.isLoading,
            shape = FieldShape,
            colors = ButtonDefaults.buttonColors(containerColor = Accent),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
            } else {
                Text(stringResource(if (isSignUp) R.string.login_sign_up else R.string.login_sign_in))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onToggleMode, enabled = !state.isLoading) {
            Text(
                text = stringResource(
                    if (isSignUp) R.string.login_switch_to_sign_in else R.string.login_switch_to_sign_up
                ),
                color = Accent
            )
        }
    }
}

// ---------- Önizlemeler ----------

@Composable
private fun PreviewLogin(state: LoginUiState) {
    Mobil_Programlama_ProjeTheme {
        LoginScreenContent(state, onEmailChange = { }, onPasswordChange = { }, onSubmit = { }, onToggleMode = { })
    }
}

@Preview(showBackground = true, name = "Giriş")
@Composable
fun LoginSignInPreview() = PreviewLogin(LoginUiState())

@Preview(showBackground = true, name = "Kayıt + hata")
@Composable
fun LoginSignUpErrorPreview() = PreviewLogin(
    LoginUiState(
        mode = LoginMode.SIGN_UP,
        email = "ornek@gmail.com",
        password = "123456",
        error = AuthError.EMAIL_IN_USE
    )
)

@Preview(showBackground = true, name = "Yükleniyor")
@Composable
fun LoginLoadingPreview() = PreviewLogin(
    LoginUiState(email = "ornek@gmail.com", password = "123456", isLoading = true)
)