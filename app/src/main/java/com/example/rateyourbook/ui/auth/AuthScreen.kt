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
import com.example.rateyourbook.ui.theme.InputPink
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Box
import com.example.rateyourbook.data.remote.AuthRepository
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.size

@Composable
fun AuthScreen(
    authRepository: AuthRepository,
    onAuthenticated: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var isLoading by rememberSaveable { mutableStateOf(false) }
    var authError by rememberSaveable { mutableStateOf<String?>(null) }
    var showRegister by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundPink)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        // Antet verde
        Surface(
            color = SeafoamGreen,
            shape = RoundedCornerShape(
                bottomStart = 40.dp,
                bottomEnd = 40.dp
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(vertical = 25.dp, horizontal = 24.dp),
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

        // Card pentru Login / Register
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            color = InputPink,
            shape = RoundedCornerShape(28.dp),
            shadowElevation = 3.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (authError != null) {
                    Text(
                        text = authError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                if (showRegister) {
                    RegisterForm(
                        onRegister = { username, email, password ->
                            scope.launch {
                                isLoading = true
                                authError = null

                                try {
                                    authRepository.register(username, email, password)
                                    authRepository.logout()
                                    showRegister = false
                                } catch (e: Exception) {
                                    authError = "Registration failed. Check your details or server connection."
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        onGoToLogin = {
                            authError = null
                            showRegister = false
                        },
                        isLoading = isLoading
                    )
                } else {
                    LoginForm(
                        onLogin = { login, password ->
                            scope.launch {
                                isLoading = true
                                authError = null

                                try {
                                    authRepository.login(login, password)
                                    onAuthenticated()
                                } catch (e: Exception) {
                                    authError = "Login failed. Check your details or server connection."
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        onGoToRegister = {
                            authError = null
                            showRegister = true
                        },
                        isLoading = isLoading
                    )
                }
            }
        }

        // Mesaj decorativ
        Text(
            text = "Your next favorite book is waiting.",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            color = SeafoamGreenDark,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(28.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookDecoration(
                color = Color(0xFFEFA7C1),
                height = 100.dp,
                rotation = -10f
            )

            Spacer(Modifier.width(12.dp))

            BookDecoration(
                color = SeafoamGreen,
                height = 125.dp,
                rotation = 0f
            )

            Spacer(Modifier.width(12.dp))

            BookDecoration(
                color = Color(0xFFDDA6C2),
                height = 100.dp,
                rotation = 10f
            )
        }
    }
}

@Composable
private fun LoginForm(
    onLogin: (email: String, password: String) -> Unit,
    onGoToRegister: () -> Unit,
    isLoading: Boolean
){
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }

    val loginError = if (submitted && email.isBlank()) "Enter your email or username" else null
    val passwordError = if (submitted && password.isEmpty()) "Enter your password" else null

    fun submit() {
        submitted = true
        if (email.isNotBlank() && password.isNotEmpty()) {
            onLogin(email.trim(), password)
        }
    }

    AuthField(
        value = email, onValueChange = { email = it }, label = "Email or username",
        modifier = Modifier.fillMaxWidth(),
        keyboardType = KeyboardType.Text, error = loginError
    )
    AuthField(
        value = password, onValueChange = { password = it }, label = "Password",
        modifier = Modifier.fillMaxWidth(),
        isPassword = true, imeAction = ImeAction.Done, error = passwordError
    )

    Spacer(Modifier.height(12.dp))
    PrimaryAuthButton(
        text = "Log in",
        onClick = ::submit,
        isLoading = isLoading
    )

    Row2(
        question = "Don't have an account?",
        action = "Register",
        onClick = onGoToRegister
    )
}

@Composable
private fun RegisterForm(
    onRegister: (username: String, email: String, password: String) -> Unit,
    onGoToLogin: () -> Unit,
    isLoading: Boolean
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
    PrimaryAuthButton(
        text = "Create account",
        onClick = ::submit,
        isLoading = isLoading
    )

    Row2(
        question = "Already have an account?",
        action = "Log in",
        onClick = onGoToLogin
    )
}

@Composable
private fun PrimaryAuthButton(
    text: String,
    onClick: () -> Unit,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = SeafoamGreenDark
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = Color.White,
                strokeWidth = 2.dp
            )
        } else {
            Text(text, style = MaterialTheme.typography.titleMedium)
        }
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

@Composable
fun BookDecoration(
    color: Color,
    height: Dp,
    rotation: Float
) {
    Box(
        modifier = Modifier
            .width(58.dp)
            .height(height)
            .rotate(rotation)
            .clip(RoundedCornerShape(8.dp))
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(30.dp)
                    .height(3.dp)
                    .background(Color.White.copy(alpha = 0.8f))
            )

            Box(
                modifier = Modifier
                    .width(22.dp)
                    .height(3.dp)
                    .background(Color.White.copy(alpha = 0.8f))
            )

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(2.dp)
                    .background(Color.White.copy(alpha = 0.6f))
            )
        }
    }
}

private fun String.isValidEmail(): Boolean =
    android.util.Patterns.EMAIL_ADDRESS.matcher(trim()).matches()