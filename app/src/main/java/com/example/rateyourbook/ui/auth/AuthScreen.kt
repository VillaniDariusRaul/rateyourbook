package com.example.rateyourbook.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.rateyourbook.ui.theme.BackgroundPink
import com.example.rateyourbook.ui.theme.OnSeafoamGreen
import com.example.rateyourbook.ui.theme.SeafoamGreen
import com.example.rateyourbook.ui.theme.SeafoamGreenDark
import com.example.rateyourbook.ui.theme.TextDark

@Composable
fun AuthScreen(onAuthenticated: () -> Unit) {
    var showRegister by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundPink)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        // Antet cu colțuri rotunjite jos, ca bara de sus din aplicație
        Surface(
            color = SeafoamGreen,
            shape = RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(vertical = 40.dp, horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "RateYourBook",
                    style = MaterialTheme.typography.headlineLarge,
                    color = OnSeafoamGreen
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (showRegister) "Create your account" else "Welcome back",
                    style = MaterialTheme.typography.titleMedium,
                    color = OnSeafoamGreen
                )
            }
        }

        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (showRegister) {
                RegisterForm(
                    onRegister = { _, _, _ ->
                        // TODO backend: apel de înregistrare, apoi onAuthenticated()
                        showRegister = false
                    },
                    onGoToLogin = { showRegister = false }
                )
            } else {
                LoginForm(
                    onLogin = { _, _ ->
                        // TODO backend: apel de login, apoi onAuthenticated()
                        onAuthenticated()
                    },
                    onGoToRegister = { showRegister = true }
                )
            }
        }
    }
}

@Composable
private fun LoginForm(
    onLogin: (email: String, password: String) -> Unit,
    onGoToRegister: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }

    val emailError = if (submitted && !email.isValidEmail()) "Enter a valid email" else null
    val passwordError = if (submitted && password.isEmpty()) "Enter your password" else null

    fun submit() {
        submitted = true
        if (email.isValidEmail() && password.isNotEmpty()) onLogin(email.trim(), password)
    }

    AuthField(
        value = email, onValueChange = { email = it }, label = "Email",
        modifier = Modifier.fillMaxWidth(),
        keyboardType = KeyboardType.Email, error = emailError
    )
    AuthField(
        value = password, onValueChange = { password = it }, label = "Password",
        modifier = Modifier.fillMaxWidth(),
        isPassword = true, imeAction = ImeAction.Done, error = passwordError
    )

    Spacer(Modifier.height(12.dp))
    PrimaryAuthButton(text = "Log in", onClick = ::submit)

    Row2(
        question = "Don't have an account?",
        action = "Register",
        onClick = onGoToRegister
    )
}

@Composable
private fun RegisterForm(
    onRegister: (username: String, email: String, password: String) -> Unit,
    onGoToLogin: () -> Unit
) {
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }

    val usernameError = if (submitted && username.isBlank()) "Choose a username" else null
    val emailError = if (submitted && !email.isValidEmail()) "Enter a valid email" else null
    val passwordError = if (submitted && password.length < 6) "At least 6 characters" else null
    val confirmError = if (submitted && confirm != password) "Passwords don't match" else null

    fun submit() {
        submitted = true
        if (usernameError == null && emailError == null &&
            username.isNotBlank() && email.isValidEmail() &&
            password.length >= 6 && confirm == password
        ) {
            onRegister(username.trim(), email.trim(), password)
        }
    }

    AuthField(
        value = username, onValueChange = { username = it }, label = "Username",
        modifier = Modifier.fillMaxWidth(), error = usernameError
    )
    AuthField(
        value = email, onValueChange = { email = it }, label = "Email",
        modifier = Modifier.fillMaxWidth(),
        keyboardType = KeyboardType.Email, error = emailError
    )
    AuthField(
        value = password, onValueChange = { password = it }, label = "Password",
        modifier = Modifier.fillMaxWidth(), isPassword = true, error = passwordError
    )
    AuthField(
        value = confirm, onValueChange = { confirm = it }, label = "Confirm password",
        modifier = Modifier.fillMaxWidth(),
        isPassword = true, imeAction = ImeAction.Done, error = confirmError
    )

    Spacer(Modifier.height(12.dp))
    PrimaryAuthButton(text = "Create account", onClick = ::submit)

    Row2(
        question = "Already have an account?",
        action = "Log in",
        onClick = onGoToLogin
    )
}

@Composable
private fun PrimaryAuthButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(containerColor = SeafoamGreenDark)
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun Row2(question: String, action: String, onClick: () -> Unit) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(question, color = TextDark)
        TextButton(onClick = onClick) { Text(action) }
    }
}

private fun String.isValidEmail(): Boolean =
    android.util.Patterns.EMAIL_ADDRESS.matcher(trim()).matches()