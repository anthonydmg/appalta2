package pe.inicteluni.appalta2.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowWidthSizeClass
import pe.inicteluni.appalta2.R
import pe.inicteluni.appalta2.ui.theme.GreenPrimary
import pe.inicteluni.appalta2.ui.viewmodels.AuthState
import pe.inicteluni.appalta2.ui.viewmodels.AuthViewModel


@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    goToRegister: () -> Unit,
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfo().windowSizeClass,
){
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf(value = "") }

    val state by authViewModel.state.collectAsState()
    val isLoading = state is AuthState.Loading

    val snackbarHostState = remember { SnackbarHostState() }

    when (val s = state){
        is AuthState.Success -> {
            LaunchedEffect(s) {
                onLoginSuccess()
            }
        }

        is AuthState.Error -> {
            LaunchedEffect(s) {
                snackbarHostState.showSnackbar(s.message?: "Error desconocido")
                authViewModel.resetState()
            }
        }
        else -> {}
    }

    val iconSize = when (windowSizeClass.windowWidthSizeClass){
        WindowWidthSizeClass.COMPACT -> 24.dp
        WindowWidthSizeClass.MEDIUM -> 36.dp
        WindowWidthSizeClass.EXPANDED -> 48.dp
        else -> 24.dp
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {

        Image(
            painter = painterResource(id = R.drawable.ic_avocado_home),
            contentDescription = "Logo",
            modifier = Modifier.size(200.dp))

        Text(
            text = "APPALTA",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        // User
        OutlinedTextField(
            value = email,
            onValueChange = {email = it},
            label = { Text("Correo electrónico") },
            enabled = !isLoading,
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_user_login),
                    contentDescription = "Usuario",
                    modifier = Modifier.size(iconSize)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        // Password
        OutlinedTextField(
            value = password,
            onValueChange = {password = it},
            label = { Text("Contraseña") },
            enabled = !isLoading,
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_password_login),
                    contentDescription = "Contraseña",
                    modifier = Modifier.size(iconSize)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(modifier = Modifier.height(20.dp))
        TextButton(onClick = {}) {
            Text("¿Olvidaste tu contraseña?", color = Color.Gray, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                authViewModel.login(email.trim(), password)
                //onLoginSuccess()
            },
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(contentColor = Color(0xFF4ADE80)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp), // Tamaño pequeño para encajar
                    color = Color.White, // Color del indicador para que contraste con el fondo del botón
                    strokeWidth = 3.dp
                )
            } else {
            Text("INICIAR",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            }
        }



        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ){
            Text("¿No tienes cuenta?", color = Color.Gray, fontSize = 14.sp)
            TextButton(onClick = { goToRegister()}) {
                Text("Unete", color = GreenPrimary, fontSize = 14.sp)
            }
        }
        /*OutlinedButton(
            onClick = {},
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF4ADE80)),
            border = BorderStroke(2.dp, Color(0xFF4ADE80))
        ) {
            Text("SOLICITAR LICENCIA")
        }*/

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = {}) {
            Text("Acerca de", color = Color.Gray, fontSize = 14.sp)
        }
    }

}

