package com.example.estiamapp.ui.screens

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.estiamapp.ui.auth.AuthViewModel
import com.example.estiamapp.ui.theme.EstiamAppTheme
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun LoginScreen(
    onNavigateRegister: () -> Unit,
    onLoggedIn: () -> Unit,
    isAuthenticated: Boolean,
    onLoginClicked: (String, String, (String) -> Unit) -> Unit,
) {


    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(isAuthenticated) {
        if (isAuthenticated) {
            onLoggedIn()
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Login", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = email,
            onValueChange = { email = it; error = "" },
            label = { Text("Email") },
            isError = error.isNotEmpty(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = pass,
            onValueChange = { pass = it; error = "" },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            isError = error.isNotEmpty(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                error = ""

                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    error = "Format d'email invalide"
                    return@Button
                }
                if (pass.length < 6) {
                    error = "Le mot de passe doit faire au moins 6 caractères"
                    return@Button
                }

                isLoading = true

                onLoginClicked(email, pass) { errorMessage ->
                    error = errorMessage
                    isLoading = false
                }
            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Login")
        }

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            } else {
                Text(error, color = MaterialTheme.colorScheme.error)
            }
        }

        TextButton(onClick = onNavigateRegister) {
            Text("Register")
        }
    }


}



@Preview(
    showBackground = true,
    name = "Phone - Light",
    device = Devices.PHONE,
    locale = "fr"
)
@Composable
fun LoginScreenPreview() {
    EstiamAppTheme {
        LoginScreen(
            isAuthenticated = false,
            onLoginClicked = { _, _, _ -> },
            onNavigateRegister = {},
            onLoggedIn = {}
        )
    }
}


@Composable
fun LoginRoute(
    onNavigateRegister: () -> Unit,
    onLoggedIn: () -> Unit,
    vm: AuthViewModel = viewModel()
) {
    val isAuthenticated by vm.isAuthenticated.collectAsState()

    LoginScreen(
        isAuthenticated = isAuthenticated,
        onLoginClicked = { email, pass, onError ->
            vm.login(email, pass, onError)
        },
        onNavigateRegister = onNavigateRegister,
        onLoggedIn = onLoggedIn
    )
}