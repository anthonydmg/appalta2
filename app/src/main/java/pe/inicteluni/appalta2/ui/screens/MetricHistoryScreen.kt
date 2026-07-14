package pe.inicteluni.appalta2.ui.screens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.inicteluni.appalta2.R


// --- ESTRUCTURA DE DATOS PARA LA PANTALLA DINÁMICA ---
data class MetricConfig(
    val title: String, val chartTitle: String, val unit: String,
    val icon: Int, val themeColor: Color, val lightBgColor: Color,
    val maxVal: String, val maxBg: Color, val maxText: Color,
    val avgVal: String, val avgBg: Color, val avgText: Color,
    val minVal: String, val minBg: Color, val minText: Color,
    val readings: List<Pair<String, String>>
)

// --- REPOSITORIO FALSO DE CONFIGURACIONES (Mapeo por ID) ---
fun getMetricConfig(metricId: String): MetricConfig {
    return when (metricId) {
        "temp_amb" -> MetricConfig(
            "Temp. Ambiental", "Fluctuación Térmica", "°C", R.drawable.icon_sol,
            Color(0xFFFF8A65), Color(0xFFFBE9E7),
            "26°C", Color(0xFFFFCCBC), Color(0xFFD84315),
            "22°C", Color(0xFFEEEEEE), Color(0xFF424242),
            "18°C", Color(0xFFE3F2FD), Color(0xFF1565C0),
            listOf("22.4 °C" to "Hace 5 minutos", "21.8 °C" to "Hace 20 minutos", "20.5 °C" to "Hace 45 minutos")
        )
        "humedad" -> MetricConfig(
            "Humedad", "Fluctuación de Humedad", "% Humedad", R.drawable.icon_agua,
            Color(0xFF29B6F6), Color(0xFFE1F5FE),
            "65%", Color(0xFFBBDEFB), Color(0xFF0D47A1),
            "60%", Color(0xFFEEEEEE), Color(0xFF424242),
            "55%", Color(0xFFE3F2FD), Color(0xFF1565C0),
            listOf("60.5 %" to "Hace 5 minutos", "59.8 %" to "Hace 20 minutos", "62.1 %" to "Hace 45 minutos")
        )
        "ph_suelo" -> MetricConfig(
            "ph del Suelo", "Fluctuación de pH", "pH", R.drawable.icon_ph,
            Color(0xFF66BB6A), Color(0xFFE8F5E9),
            "6.5 pH", Color(0xFFC8E6C9), Color(0xFF2E7D32),
            "6.2 pH", Color(0xFFEEEEEE), Color(0xFF424242),
            "5.9 pH", Color(0xFFDCEDC8), Color(0xFF33691E),
            listOf("6.2 pH" to "Hace 5 minutos", "6.1 pH" to "Hace 20 minutos", "6.3 pH" to "Hace 45 minutos")
        )
        "temp_suelo" -> MetricConfig(
            "Temp. Suelo", "Fluctuación Térmica (Suelo)", "°C", R.drawable.icon_temperature,
            Color(0xFF8D6E63), Color(0xFFEFEBE9),
            "20°C", Color(0xFFFFCCBC), Color(0xFFD84315),
            "18°C", Color(0xFFEEEEEE), Color(0xFF424242),
            "16°C", Color(0xFF64B5F6), Color(0xFF0D47A1),
            listOf("18.2 °C" to "Hace 5 minutos", "17.9 °C" to "Hace 20 minutos", "18.5 °C" to "Hace 45 minutos")
        )
        "presion" -> MetricConfig(
            "Presion Atmosferica", "Fluctuación de Presión", "hPa", R.drawable.icon_pres,
            Color(0xFFAB47BC), Color(0xFFF3E5F5),
            "1016 hPa", Color(0xFFF3E5F5), Color(0xFF6A1B9A),
            "1014 hPa", Color(0xFFEEEEEE), Color(0xFF424242),
            "1012 hPa", Color(0xFFF3E5F5), Color(0xFF6A1B9A),
            listOf("1014 hPa" to "Hace 5 minutos", "1013 hPa" to "Hace 20 minutos", "1015 hPa" to "Hace 45 minutos")
        )
        else -> MetricConfig( // hum_suelo por defecto
            "Humedad de Suelo", "Fluctuación de Humedad (Suelo)", "%", R.drawable.icon_humedad,
            Color(0xFFD4E157), Color(0xFFF9FBE7),
            "35%", Color(0xFFF9FBE7), Color(0xFF827717),
            "30%", Color(0xFFEEEEEE), Color(0xFF424242),
            "25%", Color(0xFFF9FBE7), Color(0xFF827717),
            listOf("30.2 %" to "Hace 5 minutos", "29.7 %" to "Hace 20 minutos", "31.0 %" to "Hace 45 minutos")
        )
    }
}
// --- PANTALLA PRINCIPAL DEL HISTORIAL ---

@Composable
fun MetricHistoryScreen(metricId: String, onBackClick : ()-> Unit){
    val config = getMetricConfig(metricId)
    val PrimaryGreen = Color(0xFF00643C)
    Scaffold(
        containerColor = Color(0xFFF7F8F9),
        topBar = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver",
                        tint = PrimaryGreen,
                        modifier = Modifier
                            .size(28.dp)
                            .clickable { onBackClick() }
                    )
                    Spacer(modifier =  Modifier.width(16.dp))
                    Text(
                        text = "Historial: ${config.title}",
                        color = PrimaryGreen,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                HorizontalDivider(color = Color(0xFFE0E0E0), thickness = 1.dp)
            }
        }
    ){
        paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                // Selector de Tiempo (24h, 7d, 1m)
                TimeSelector()

                Spacer(modifier = Modifier.height(20.dp))

                // Tarjeta del Gráfico
                ChartCard(config)

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ){
                    StatCard(title = "MÁXIMO", value = config.maxVal, bg = config.maxBg, textCol = config.maxText, modifier = Modifier.weight(1f))
                    StatCard(title = "PROMEDIO", value = config.avgVal, bg = config.avgBg, textCol = config.avgText, modifier = Modifier.weight(1f))
                    StatCard(title = "MÍNIMO", value = config.minVal, bg = config.minBg, textCol = config.minText, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Lecturas Recientes",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Lista de Lecturas Recientes
                config.readings.forEach { reading ->
                    ReadingItemCard(config, value = reading.first, time = reading.second)
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
    }
}

@Composable
fun TimeSelector(){
    val options = listOf("24h", "7d", "1m")
    val PrimaryGreen = Color(0xFF00643C)
    // Variable de estado que recuerda la opción seleccionada (por defecto "24h")
    var selectedOption by remember { mutableStateOf(options[0]) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFE8ECEF), RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ){
        options.forEach { option ->
            val isSelected = selectedOption == option
            Box(
                modifier = Modifier
                    .weight(1f)
                    // Hacemos el clip ANTES del background y clickable para que el efecto de toque no se salga de los bordes curvos
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) PrimaryGreen else Color.Transparent)
                    .clickable { selectedOption = option } // <-- AQUÍ SE REALIZA EL CAMBIO AL HACER CLIC
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    color = if (isSelected) Color.White else Color.Gray,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun ChartCard(config: MetricConfig){
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0))
    ){
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = config.chartTitle, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Box(
                    modifier = Modifier
                        .background(config.lightBgColor, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ){
                    Text(text = config.unit, color = config.themeColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            // Gráfico Curvo Generado Dinámicamente
            Box(modifier = Modifier.fillMaxWidth().height(140.dp)){
                CurvedLineChart(themeColor = config.themeColor)
            }

            Spacer(modifier = Modifier.height(16.dp))

        }
    }
}

@Composable
fun CurvedLineChart(themeColor: Color){
    Canvas(modifier = Modifier.fillMaxSize()){
        val width = size.width
        val height = size.height

        val path = Path().apply {
            moveTo(0f, height * 0.7f)
            // Curvas suaves para simular la imagen
            cubicTo(width * 0.2f, height * 0.6f, width * 0.3f, height * 0.9f, width * 0.5f, height * 0.5f)
            cubicTo(width * 0.7f, height * 0.1f, width * 0.8f, height * 0.8f, width, height * 0.4f)
        }

        val fillPath = Path().apply {
            addPath(path)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(themeColor.copy(alpha = 0.3f), Color.Transparent),
                startY = 0f,
                endY = height
            )
        )

        // 2. Dibujar la línea principal
        drawPath(
            path = path,
            color = themeColor,
            style = Stroke(width = 6f)
        )
    }
}
@Composable
fun StatCard(title: String, value: String, bg: Color, textCol: Color, modifier: Modifier = Modifier){
    Surface(
        modifier = modifier.height(80.dp),
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.Black.copy(alpha = 0.05f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = textCol)
        }
    }
}

@Composable
fun ReadingItemCard(config: MetricConfig, value: String, time: String){
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(config.lightBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(painter = painterResource(config.icon), contentDescription = null, tint = config.themeColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Text(text = time, fontSize = 13.sp, color = Color.Gray)
            }
        }
    }
}