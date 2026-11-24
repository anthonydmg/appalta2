package pe.inicteluni.appalta2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.inicteluni.appalta2.ui.theme.GreenPrimary

// Modelo temporal de un vuelo
data class MosaicFlight(
    val id: String,
    val name: String,
    val flightDate: String,
    val description: String
)

@Composable
fun MosaicsScreen(
    onFlightClick: (String) -> Unit
) {

    // Datos temporales mientras implementamos el endpoint
    val flights = listOf(
        MosaicFlight(
            id = "auquibamaba-oct-2025",
            name = "Auquibamaba",
            flightDate = "Octubre de 2025",
            description = "Mosaico RGB e índice NDVI"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAF8))
            .padding(16.dp)
    ) {

        // Encabezado
        Text(
            text = "Mapas",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Consulta los mosaicos y mapas de tus cultivos.",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Título de la lista
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Vuelos disponibles",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF263238)
            )

            Text(
                text = "${flights.size} vuelo",
                fontSize = 13.sp,
                color = GreenPrimary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(flights.size) { index ->

                val flight = flights[index]

                FlightCard(
                    flight = flight,
                    onClick = {
                        onFlightClick(flight.id)
                    }
                )
            }
        }
    }
}

@Composable
private fun FlightCard(
    flight: MosaicFlight,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(14.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Icono representativo del mosaico
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .background(
                            color = Color(0xFFE2F5E8),
                            shape = RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = "Mapa del vuelo",
                        tint = GreenPrimary,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {

                    Text(
                        text = flight.name,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF263238)
                    )

                    Text(
                        text = flight.flightDate,
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    Text(
                        text = flight.id,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                Icon(
                    imageVector = Icons.Default.Layers,
                    contentDescription = "Abrir visor",
                    tint = GreenPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Separador
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFFEAEAEA))
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                Color(0xFF2E9D50),
                                RoundedCornerShape(50)
                            )
                    )

                    Spacer(modifier = Modifier.width(7.dp))

                    Text(
                        text = "Disponible",
                        fontSize = 12.sp,
                        color = Color(0xFF2E9D50),
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = flight.description,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
    }
}