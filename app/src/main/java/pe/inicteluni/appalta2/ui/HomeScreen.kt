package pe.inicteluni.appalta2.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.motionEventSpy
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import pe.inicteluni.appalta2.R
import pe.inicteluni.appalta2.ui.theme.GreenPrimary

@Composable
fun HomeScreen(navController : NavController){
    val diagnosticos = listOf(
        Diagnostico("Arañita Roja", "15 de Julio, 2025", R.drawable.example_capture),
        Diagnostico("Arañita Roja", "18 de Julio, 2025", R.drawable.example_capture),
        Diagnostico("Arañita Roja", "22 de Julio, 2025", R.drawable.example_capture),
        Diagnostico("Arañita Roja", "24 de Julio, 2025", R.drawable.example_capture),
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                contentColor = Color.White,
                containerColor = Color.White
                ){
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                    label = { Text("Inicio")},
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF1A793F),
                        unselectedIconColor = Color.Gray,
                        selectedTextColor = Color(0xFF1A793F),
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color.Transparent
                    )

                )

                NavigationBarItem(
                    selected = false,
                    onClick = {},
                    icon = { Icon(
                        painter = painterResource(R.drawable.ic_diagnose),
                        contentDescription = "Diagnosticar",
                        modifier = Modifier.size(24.dp))},
                    label = { Text("Diagnosticar")}
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {},
                    icon = { Icon(
                        painter = painterResource(R.drawable.ic_history),
                        contentDescription = "Historial",
                        modifier = Modifier.size(24.dp)
                    )},
                    label = { Text("Historial")}
                )
            }
        }
    ){ padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Top
            ){
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Row(verticalAlignment = Alignment.CenterVertically){
                        Image(
                            painter = painterResource(id = R.drawable.ic_avocado_home),
                            contentDescription = "Logo",
                            modifier = Modifier.size(52.dp)
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text("Appalta",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                // Bienvenida

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFCFFFD6)),
                    shape = RoundedCornerShape(12.dp)
                ){
                    Column(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("¡Bienvenido!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = GreenPrimary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            "Diagnostica las hojas de tus paltos y detecta problemas con solo una foto.",
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            color = GreenPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                // Boton Consejos
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEFD9BE)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp, vertical = 12.dp)

                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_advice),
                        contentDescription = "Icono consejos",
                        modifier = Modifier.size(24.dp),
                        tint = Color(0xFF8B5E3C)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        "Consejos Para Fotos",
                        color = Color(0xFF8B5E3C)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Botón diagnosticar
                Button(
                    onClick = { navController.navigate("cameraPreview")},
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4ADE80)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp, vertical = 12.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 6.dp
                    )

                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_diagnose),
                        contentDescription = "Icono diagnosticar",
                        modifier = Modifier.size(24.dp),
                        tint = Color.White
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        "Diagnosticar Hoja de Palta",
                        color = Color.White
                    )
                }

                // Diagnosticos Recientes

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp).fillMaxWidth()
                    ){
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ){
                            Text("Diagnósticos Recientes",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp)

                            TextButton(onClick = {}){
                                Text("Ver Todo",
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = Color(0xFF4ADE80)
                            )}
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ){
                            items(diagnosticos){
                                diagnostico ->
                                Card(
                                    modifier = Modifier
                                        .width(140.dp)
                                        .height(200.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFFF5F5F5)),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Image(
                                            painter = painterResource(id = diagnostico.imagen),
                                            contentDescription = "Hoja",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(140.dp),
                                            contentScale = ContentScale.Crop
                                        )

                                        Column(
                                            modifier = Modifier
                                                .padding(8.dp)

                                        ) {
                                            Text(diagnostico.diagnostico, fontWeight = FontWeight.Bold)
                                            Text(
                                                diagnostico.fecha,
                                                fontSize = 12.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                }
                            }

                        }
                    }

                }

            }
    }
}

data class Diagnostico(val diagnostico: String, val fecha: String, val imagen: Int)