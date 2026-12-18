package pe.inicteluni.appalta2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import pe.inicteluni.appalta2.data.AuthRepository
import pe.inicteluni.appalta2.data.ChatRepository
import pe.inicteluni.appalta2.data.CropFieldRepository
import pe.inicteluni.appalta2.data.StationRepository
import pe.inicteluni.appalta2.data.DiagnosisSyncRepository
import pe.inicteluni.appalta2.data.UserRepository
import pe.inicteluni.appalta2.data.db.DatabaseManager
import pe.inicteluni.appalta2.data.db.SharedPrefManager
import pe.inicteluni.appalta2.network.RetrofitClient
import pe.inicteluni.appalta2.ui.screens.ForgotPasswordScreen
import pe.inicteluni.appalta2.ui.screens.LoginScreen
import pe.inicteluni.appalta2.ui.screens.MainScreen
import pe.inicteluni.appalta2.ui.screens.RegisterScreen
import pe.inicteluni.appalta2.ui.screens.SplashScreen
import pe.inicteluni.appalta2.ui.theme.Appalta2Theme
import pe.inicteluni.appalta2.ui.viewmodels.AuthViewModel
import pe.inicteluni.appalta2.ui.viewmodels.ChatViewModel
import pe.inicteluni.appalta2.ui.viewmodels.CropFieldsViewModel
import pe.inicteluni.appalta2.ui.viewmodels.SplashViewModel
import pe.inicteluni.appalta2.ui.viewmodels.StationViewModel
import pe.inicteluni.appalta2.ui.viewmodels.DiagnosisSyncViewModel
import pe.inicteluni.appalta2.ui.viewmodels.GeneralChatViewModel
import pe.inicteluni.appalta2.ui.viewmodels.UserViewModel

class MainActivity : ComponentActivity() {

    // Crea (o recupera tras rotar la pantalla) el ViewModel de la Activity con sus dependencias
    private inline fun <reified VM : ViewModel> viewModel(crossinline create: () -> VM): VM =
        ViewModelProvider(this, viewModelFactory { initializer { create() } })[VM::class.java]

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val api = RetrofitClient.apiService
        val prefs = SharedPrefManager(this)
        val dbManager = DatabaseManager(this)
        // applicationContext: el repositorio vive en un ViewModel y no debe retener la Activity
        val authRepository = AuthRepository(api, prefs, dbManager, applicationContext)
        val cropFieldsRepository = CropFieldRepository(
            api = RetrofitClient.cropFieldsApi,
            databaseManager = dbManager
        )

        // Repositorio compartido para sincronización
        val diagnosisSyncRepository = DiagnosisSyncRepository(
            dbManager,
            prefs,
            api
        )

        val authViewModel = viewModel { AuthViewModel(authRepository) }
        val splashViewModel = viewModel { SplashViewModel(authRepository) }
        val userViewModel = viewModel { UserViewModel(UserRepository(dbManager, prefs)) }
        val stationViewModel = viewModel { StationViewModel(StationRepository(api)) }
        val chatViewModel = viewModel { ChatViewModel(ChatRepository(RetrofitClient.agriSenseApi, api, prefs)) }
        // ViewModel del chat
        val generalChatViewModel = viewModel {
            GeneralChatViewModel(
                repository = ChatRepository(
                    RetrofitClient.agriSenseApi,
                    api,
                    prefs
                ),
                syncRepository = diagnosisSyncRepository,
                userViewModel = userViewModel
            )
        }

        val cropFieldsViewModel = viewModel {
            CropFieldsViewModel(cropFieldsRepository)
        }
        val diagnosisSyncViewModel = viewModel { DiagnosisSyncViewModel(diagnosisSyncRepository) }

        enableEdgeToEdge()
        setContent {
            Appalta2Theme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
                    AppNavigation(authViewModel = authViewModel,
                        splashViewModel = splashViewModel,
                        userViewModel = userViewModel,
                        stationViewModel = stationViewModel,
                        chatViewModel = chatViewModel,
                        generalChatViewModel = generalChatViewModel,
                        diagnosisSyncViewModel = diagnosisSyncViewModel,
                        cropFieldsViewModel = cropFieldsViewModel)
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
                  chatViewModel: ChatViewModel,
                  generalChatViewModel: GeneralChatViewModel,
                  diagnosisSyncViewModel: DiagnosisSyncViewModel,
                  cropFieldsViewModel: CropFieldsViewModel){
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
                generalChatViewModel,
                diagnosisSyncViewModel,
                cropFieldsViewModel,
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
