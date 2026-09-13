package pe.inicteluni.appalta2.ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Divider
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import pe.inicteluni.appalta2.R
import pe.inicteluni.appalta2.data.db.DatabaseManager
import pe.inicteluni.appalta2.data.models.DiagnoseClass

@Composable
fun PhotoPreviewScreen(uri: String, model_class_id: Int, navController: NavController) {
    val context = LocalContext.current
    val dbManager = remember { DatabaseManager(context) }
    val diagnoses_class = remember { mutableStateListOf<DiagnoseClass>() }
    val imageUri = remember(uri) { Uri.parse(uri) }

    LaunchedEffect(Unit) {
        diagnoses_class.clear()
        diagnoses_class.addAll(dbManager.getAllDiagnoseClass())
    }

    val index_id = diagnoses_class.indexOfFirst { it.idModelClass == model_class_id }
    val diagnose_cls = diagnoses_class.getOrNull(index_id)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black) // Fondo oscuro por si la imagen no cubre todo
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            title = { Text("Diagnóstico", color = Color.White) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = Color.Black)
                }
            },
            backgroundColor = Color.White,
            elevation = 0.dp
        )

        // Imagen
        AsyncImage(
            model = imageUri,
            contentDescription = "Foto capture",
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 400.dp), // Ajusta según qué tan grande quieras la imagen
            contentScale = ContentScale.Crop
        )

        // Contenedor estilo "Bottom Sheet" (Panel inferior)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-20).dp), // Sube el panel un poco sobre la imagen
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                if (diagnose_cls != null) {
                    // Badge (Etiqueta de Alerta / Saludable)
                    if (diagnose_cls.name == "Hoja Saludable") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(Color(0xFFE8F5E9), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_success),
                                contentDescription = "Saludable",
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Saludable",
                                color = Color(0xFF2E7D32),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(Color(0xFFFFF3E0), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                Icons.Default.Info, // Asegúrate de tener importado material icons
                                contentDescription = "Alerta",
                                tint = Color(0xFFE65100),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Alerta",
                                color = Color(0xFFE65100),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Separar Título y Subtítulo por el guion "-"
                    val mainTitle = diagnose_cls.name
                    val subTitle = diagnose_cls.pest_taxonomy?: ""

                    // Título Principal
                    Text(
                        text = mainTitle,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = Color.Black,
                        lineHeight = 28.sp
                    )

                    // Subtítulo (Nombre científico, en cursiva)
                    if (diagnose_cls.pest_taxonomy != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = subTitle,
                            fontStyle = FontStyle.Italic,
                            fontSize = 16.sp,
                            color = Color.DarkGray
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Descripción sin el recuadro amarillo
                    Text(
                        text = diagnose_cls.description,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF333333),
                        lineHeight = 24.sp,
                        softWrap = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp)) // Espacio extra al final

                    // Ítems de recomendación (puedes hacer dinámico esto si viene de base de datos)

                    if (diagnose_cls.titulo_recomendacion_1 !=null) {

                        Divider(color = Color(0xFFEEEEEE), thickness = 1.dp)
                        Spacer(modifier = Modifier.height(24.dp))

                        // SECCIÓN: RECOMENDACIONES GENERALES
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "RECOMENDACIONES GENERALES",
                                color = Color.Gray,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))


                        RecommendationItem(
                            title = diagnose_cls.titulo_recomendacion_1 + ":",
                            description = diagnose_cls.recomendacion_1?: ""
                        )
                    }

                    if (diagnose_cls.titulo_recomendacion_2 !=null) {
                        RecommendationItem(
                            title = diagnose_cls.titulo_recomendacion_2 + ":",
                            description = diagnose_cls.recomendacion_2?: ""
                        )
                    }

                    if (diagnose_cls.titulo_recomendacion_3 !=null) {
                        RecommendationItem(
                            title = diagnose_cls.titulo_recomendacion_3 + ":",
                            description = diagnose_cls.recomendacion_3?: ""
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                    }


                }
            }
        }
    }
}

// Composable auxiliar para los bullets de recomendaciones
@Composable
fun RecommendationItem(title: String, description: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.Top // ¡Corregido aquí!
    ) {
        Text(
            text = "•",
            fontSize = 18.sp,
            color = Color(0xFF2E7D32), // Bullet verde
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            text = buildAnnotatedString {
                withStyle(style = SpanStyle(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF212121)
                )
                ) {
                    append("$title ")
                }
                withStyle(style = SpanStyle(color = Color(0xFF424242))) {
                    append(description)
                }
            },
            fontSize = 14.sp,
            lineHeight = 22.sp
        )
    }
}