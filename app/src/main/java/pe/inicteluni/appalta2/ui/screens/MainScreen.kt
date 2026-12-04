package pe.inicteluni.appalta2.ui.screens

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import pe.inicteluni.appalta2.R
import pe.inicteluni.appalta2.ui.viewmodels.ChatViewModel
import pe.inicteluni.appalta2.ui.viewmodels.DiagnosisSyncViewModel
import pe.inicteluni.appalta2.ui.viewmodels.StationViewModel
import pe.inicteluni.appalta2.ui.viewmodels.UserViewModel
import androidx.compose.material.icons.filled.Map
import androidx.navigation.navArgument
import pe.inicteluni.appalta2.ui.viewmodels.CropFieldsViewModel

@Composable
fun MainScreen(
    navController: NavHostController,
    userViewModel: UserViewModel,
    stationViewModel: StationViewModel,
    chatViewModel: ChatViewModel,
    diagnosisSyncViewModel: DiagnosisSyncViewModel,
    cropFieldsViewModel: CropFieldsViewModel,
    onLogout: () -> Unit){
    val innerNavController = rememberNavController()
    val backStackEntry by innerNavController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination?.route?: ""
    // Rutas que si deben mostrar NavegationBar
    val bottomBarRoutes = listOf(
        "home",
        "history",
        "station",
        "station-detail",
        "mosaics"
    )



    Scaffold(
        bottomBar = {
            if (currentDestination in bottomBarRoutes) {
                NavigationBar(
                    contentColor = Color.White,
                    containerColor = Color.White
                ){
                    NavigationBarItem(
                        selected = currentDestination == "home",
                        onClick = { innerNavController.navigate("home")},
                        icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                        label = { Text("Inicio") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF1A793F),
                            unselectedIconColor = Color.Gray,
                            selectedTextColor = Color(0xFF1A793F),
                            unselectedTextColor = Color.Gray,
                            indicatorColor = Color.Transparent
                        )

                    )

                    NavigationBarItem(
                        selected = currentDestination == "cameraPreview",
                        onClick = {innerNavController.navigate("cameraPreview")},
                        icon = { Icon(
                            painter = painterResource(R.drawable.ic_diagnose),
                            contentDescription = "Diagnosticar",
                            modifier = Modifier.size(24.dp))
                        },
                        label = { Text("Diagnosticar") }
                    )

                    NavigationBarItem(
                        selected = currentDestination == "station",
                        onClick = { innerNavController.navigate("station")},
                        icon = { Icon(
                            painter = painterResource(R.drawable.estacion_wifi),
                            contentDescription = "Historial",
                            modifier = Modifier.size(24.dp)
                        )
                        },
                        label = { Text("Estacion") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF1A793F),
                            unselectedIconColor = Color.Gray,
                            selectedTextColor = Color(0xFF1A793F),
                            unselectedTextColor = Color.Gray,
                            indicatorColor = Color.Transparent
                        )
                    )

                    NavigationBarItem(
                        selected = currentDestination == "mosaics",
                        onClick = {
                            innerNavController.navigate("mosaics") {
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Map,
                                contentDescription = "Mosaicos"
                            )
                        },
                        label = {
                            Text("Mosaicos")
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF1A793F),
                            unselectedIconColor = Color.Gray,
                            selectedTextColor = Color(0xFF1A793F),
                            unselectedTextColor = Color.Gray,
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = innerNavController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ){
            composable("home") {
                HomeScreen(
                    innerNavController,
                    userViewModel,
                    onLogout = {
                        onLogout()
                    })
            }

            composable("station") { StationSelectionScreen(
                onStationClick = { station -> innerNavController.navigate("station-detail")
                },
                viewModel = stationViewModel
            ) }

            composable("station-detail") {
                StationDetailScreen(
                    onBackClick = { innerNavController.popBackStack() },
                    onMetricClick = { metricId ->
                        innerNavController.navigate("history/$metricId")
                    },
                    onAskAiClick = { innerNavController.navigate("station-chat") },
                    viewModel = stationViewModel
                )
            }

            // Chat del asistente IA: pantalla completa (sin barra inferior)
            composable("station-chat") {
                val station by stationViewModel.selectedStation.collectAsState()
                station?.let {
                    StationChatScreen(
                        stationCode = it.station_code,
                        stationName = it.name,
                        viewModel = chatViewModel,
                        onBackClick = { innerNavController.popBackStack() }
                    )
                }
            }

            composable("history/{metricId}") { backStackEntry ->
                val metricId = backStackEntry.arguments?.getString("metricId") ?: "temp"
                MetricHistoryScreen(
                    metricId = metricId,
                    viewModel = stationViewModel,
                    onBackClick = { innerNavController.popBackStack() }
                )
            }
            composable("history") {  HistoryScreen(
                innerNavController,
                userViewModel,
                syncViewModel = diagnosisSyncViewModel
            ) }
            composable("guide") { GuideScreen( onTakePhotoClick = { innerNavController.popBackStack() }) }
            // Pantallas que no tendran bottonBar
            composable("cameraPreview") { CameraPreviewScreen(innerNavController, userViewModel) }
            composable("photoPreview/{uri}/{id_diagnostico}",
                arguments = listOf(
                    navArgument("uri") {type = NavType.StringType},
                    navArgument("id_diagnostico"){type = NavType.LongType}
                )
            ) { backStackEntry ->
                val encodedUri = backStackEntry.arguments?.getString("uri")?: ""
                val decodedUri = Uri.decode(encodedUri)
                val id_diagnostico = backStackEntry.arguments?.getLong("id_diagnostico")?: 0

                PhotoPreviewScreen(uri = decodedUri,
                    id_diagnosis = id_diagnostico,
                    navController = innerNavController)
            }

            composable("mosaics") {
                MosaicsScreen(
                    viewModel = cropFieldsViewModel,
                    onFlightClick = { storageId ->
                        innerNavController.navigate("map-viewer/$storageId")
                    }
                )
            }

            // Visor geoespacial
            composable(
                route = "map-viewer/{storageId}",
                arguments = listOf(
                    navArgument("storageId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->

                val storageId = backStackEntry.arguments
                    ?.getString("storageId") ?: return@composable

                MapViewerScreen(
                    storageId = storageId,
                    onBackClick = {
                        innerNavController.popBackStack()
                    }
                )
            }
        }
    }

}