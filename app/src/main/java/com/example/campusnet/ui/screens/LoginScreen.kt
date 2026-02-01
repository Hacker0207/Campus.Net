package com.example.campusnet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.campusnet.data.AuthRepository
import com.example.campusnet.data.POORNIMA_EMAIL_DOMAIN
import com.example.campusnet.ui.theme.CampusNetTheme
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock

@Composable
fun LoginScreen(
    authRepository: AuthRepository,
    snackbarHostState: SnackbarHostState,
    onLoginSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    fun validate(): Boolean {
        emailError = when {
            email.isBlank() -> "Email is required"
            !authRepository.isPoornimaEmail(email) ->
                "Only $POORNIMA_EMAIL_DOMAIN addresses are allowed"
            else -> null
        }
        passwordError = when {
            password.isBlank() -> "Password is required"
            password.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
        return emailError == null && passwordError == null
    }

    /* ===== Better Background Gradient ===== */
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.tertiary,
            MaterialTheme.colorScheme.secondary
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
            .padding(24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        /* ===== Branding ===== */
        Text(
            text = "Campus.Net",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onPrimary
        )
        Text(
            text = "Poornima University",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
        )

        Spacer(modifier = Modifier.height(36.dp))

        /* ===== Login Card ===== */
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = null
                    },
                    label = { Text("Email") },
                    placeholder = { Text("name$POORNIMA_EMAIL_DOMAIN") },
                    singleLine = true,
                    isError = emailError != null,
                    supportingText = {
                        emailError?.let { Text(it) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        passwordError = null
                    },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    isError = passwordError != null,
                    supportingText = {
                        passwordError?.let { Text(it) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (!validate() || loading) return@Button
                        loading = true
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                authRepository.signIn(email, password)
                            }
                            result.onSuccess {
                                onLoginSuccess()
                            }.onFailure {
                                loading = false
                                snackbarHostState.showSnackbar(
                                    it.message ?: "Login failed"
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !loading
                ) {
                    Text(if (loading) "Signing in…" else "Sign in")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    CampusNetTheme {
        LoginScreen(
            authRepository = object : AuthRepository {
                override val currentUser: FirebaseUser? = null
                override val currentUserFlow: Flow<FirebaseUser?> = flowOf(null)
                override fun isPoornimaEmail(email: String) =
                    email.endsWith(POORNIMA_EMAIL_DOMAIN)

                override suspend fun signIn(
                    email: String,
                    password: String
                ): Result<FirebaseUser> = Result.success(mockUser())

                override suspend fun signUp(
                    email: String,
                    password: String,
                    displayName: String?
                ): Result<FirebaseUser> = Result.success(mockUser())

                override fun signOut() {}
            },
            snackbarHostState = SnackbarHostState(),
            onLoginSuccess = {}
        )
    }
}

private fun mockUser(): FirebaseUser = mock {
    on { uid } doReturn "123"
    on { email } doReturn "john.doe@poornima.edu.in"
    on { displayName } doReturn "John Doe"
}
