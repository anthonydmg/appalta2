package pe.inicteluni.appalta2.ui.screens


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import pe.inicteluni.appalta2.ui.viewmodels.AuthViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import pe.inicteluni.appalta2.ui.viewmodels.AuthState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.collectAsState
import android.widget.Toast
import androidx.compose.material3.Button


@Composable
fun ForgotPasswordScreen(
    authViewModel: AuthViewModel,
    goToLogin: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val state by authViewModel.state.collectAsState()

    when (val s = state) {
        is AuthState.Success -> {
            if (s.message.contains("recuperación")) {
                showSuccessDialog = true
                authViewModel.resetState()
            }
        }
        is AuthState.Error -> {
            Toast.makeText(context, s.message, Toast.LENGTH_SHORT).show()
        }
        else -> {}
    }

    if (showSuccessDialog) {
        SuccessDialog(
            title = "Revisa tu correo",
            // El backend responde igual exista o no la cuenta (no revela qué correos están registrados)
            message = "Si el correo está registrado, te enviaremos un enlace para restablecer tu contraseña.",
            onDismiss = {
                showSuccessDialog = false
                goToLogin()
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Recuperar contraseña", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo electrónico") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { authViewModel.forgotPassword(email) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Enviar correo")
        }
    }
}