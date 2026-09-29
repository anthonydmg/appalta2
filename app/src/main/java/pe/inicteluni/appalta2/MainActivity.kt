package pe.inicteluni.appalta2

import android.Manifest
import android.content.ContentValues
import android.os.Bundle
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.os.Build
import android.util.Log
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.camera.core.ImageCapture
import androidx.camera.view.PreviewView
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.core.Preview
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import pe.inicteluni.appalta2.ui.theme.Appalta2Theme
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import coil.compose.AsyncImage
import pe.inicteluni.appalta2.data.AuthRepository
import pe.inicteluni.appalta2.data.ChatRepository
import pe.inicteluni.appalta2.data.StationRepository
import pe.inicteluni.appalta2.data.UserRepository
import pe.inicteluni.appalta2.data.db.DatabaseManager
import pe.inicteluni.appalta2.data.db.SharedPrefManager
import pe.inicteluni.appalta2.data.models.User
import pe.inicteluni.appalta2.network.RetrofitClient
import pe.inicteluni.appalta2.ui.screens.ForgotPasswordScreen
import pe.inicteluni.appalta2.ui.screens.LoginScreen
import pe.inicteluni.appalta2.ui.screens.MainScreen
import pe.inicteluni.appalta2.ui.screens.RegisterScreen
import pe.inicteluni.appalta2.ui.screens.SplashScreen
import pe.inicteluni.appalta2.ui.viewmodels.AuthViewModel
import pe.inicteluni.appalta2.ui.viewmodels.ChatViewModel
import pe.inicteluni.appalta2.ui.viewmodels.SplashViewModel
import pe.inicteluni.appalta2.ui.viewmodels.StationViewModel
import pe.inicteluni.appalta2.ui.viewmodels.UserViewModel

class MainActivity : ComponentActivity() {

    class AuthVMFactory(private val repo: AuthRepository): ViewModelProvider.Factory {
        override fun <T: ViewModel> create(modelClass: Class<T>): T {
            if(modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return AuthViewModel(repo) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    class SplashVMFactory(private val repo: AuthRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SplashViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return SplashViewModel(repo) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    class UserViewModelFactory(
        private val repo: UserRepository
    ): ViewModelProvider.Factory {
        override fun <T : ViewModel> create( modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(UserViewModel::class.java)){
                @Suppress("UNCHECKED_CAST")
                return UserViewModel(repo) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    class StationViewModelFactory(
        private val repo: StationRepository
    ) : ViewModelProvider.Factory {

        override fun <T : ViewModel> create(modelClass: Class<T>): T {

            if (modelClass.isAssignableFrom(StationViewModel::class.java)) {

                @Suppress("UNCHECKED_CAST")
                return StationViewModel(repo) as T
            }

            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    class ChatViewModelFactory(
        private val repo: ChatRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ChatViewModel(repo) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val api = RetrofitClient.provideApiService()
        val prefs = SharedPrefManager(this)
        val dbManager = DatabaseManager(this)
        val repo = AuthRepository(api, prefs, dbManager, this)
        val repoUser = UserRepository(dbManager, prefs)
        val repoStation = StationRepository(api)
        val repoChat = ChatRepository(RetrofitClient.provideAgriSenseApi(), api, prefs)

        val authFactory = AuthVMFactory(repo)
        val splashFactory = SplashVMFactory(repo)
        val userFactory = UserViewModelFactory(repoUser)
        val stationFactory = StationViewModelFactory(repoStation)
        val chatFactory = ChatViewModelFactory(repoChat)
        // Create viewmodels
        val authViewModel = ViewModelProvider(this, authFactory)[AuthViewModel::class.java]
        val splashViewModel = ViewModelProvider(this, splashFactory)[SplashViewModel::class.java]
        val userViewModel = ViewModelProvider(this, userFactory)[UserViewModel::class.java]
        val stationViewModel = ViewModelProvider(this, stationFactory)[StationViewModel::class.java]
        val chatViewModel = ViewModelProvider(this, chatFactory)[ChatViewModel::class.java]

        enableEdgeToEdge()
        setContent {
            Appalta2Theme {
                Surface(modifier = Modifier.fillMaxSize(),
                    color = Color.White//Color(0xFFE8F9C8)
                ) {
                    AppNavigation(authViewModel = authViewModel,
                        splashViewModel = splashViewModel,
                        userViewModel = userViewModel,
                        stationViewModel = stationViewModel,
                        chatViewModel = chatViewModel)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(authViewModel: AuthViewModel,
                  splashViewModel: SplashViewModel,
                  userViewModel: UserViewModel,
                  stationViewModel: StationViewModel,
                  chatViewModel: ChatViewModel){
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = "splash"
    ){
        composable("splash") {
            SplashScreen(
                navController = navController,
                splashViewModel = splashViewModel,
                userViewModel = userViewModel
            )
        }

        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                userViewModel = userViewModel,
                onLoginSuccess = {
                    navController.navigate("main"){ popUpTo("login"){ inclusive = true } }
                },
                goToRegister = {
                    authViewModel.resetState()
                    navController.navigate("register")
                },
                resendEmail = { email -> authViewModel.resendVerification(email)},
                goToForgotPassword = {
                    navController.navigate("forgotPassword")
                })
        }

        composable(route = "register") {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate("main")
                },
                goToLogin = {
                    authViewModel.resetState()
                    navController.navigate("login")
                }
            )
        }

        composable("main") {
            MainScreen(
                navController,
                userViewModel,
                stationViewModel,
                chatViewModel,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate("login")
                })
        }

        composable("forgotPassword") {
            ForgotPasswordScreen(
                authViewModel = authViewModel,
                goToLogin = { navController.popBackStack("login", false) }
            )
        }
    }
}



