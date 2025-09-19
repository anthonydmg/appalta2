package pe.inicteluni.appalta2.ui

import android.app.Activity
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import pe.inicteluni.appalta2.R
import pe.inicteluni.appalta2.data.db.DatabaseManager
import pe.inicteluni.appalta2.data.models.DiagnoseClass

@Composable
fun PhotoPreviewScreen(uri: String, model_class_id: Int, navController: NavController){
    val context = LocalContext.current
    val dbManager = remember { DatabaseManager(context) }
    val diagnoses_class = remember { mutableStateListOf<DiagnoseClass>() }
    val imageUri = remember(uri) { Uri.parse(uri)}

    LaunchedEffect(Unit) {
        diagnoses_class.clear()
        diagnoses_class.addAll(dbManager.getAllDiagnoseClass())
    }

    //Toast.makeText(context, "preview model_class_id=$model_class_id", Toast.LENGTH_SHORT).show()
    val index_id = diagnoses_class.indexOfFirst {it.idModelClass == model_class_id}
    //Toast.makeText(context, "preview index_id=$index_id", Toast.LENGTH_SHORT).show()
    val diagnose_cls = diagnoses_class.getOrNull(index_id)
        Column(
            modifier = Modifier
                .fillMaxSize()
                //.padding(padding)
                .background(Color.White)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            TopAppBar(
                title = { Text("Diagnóstico") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                backgroundColor = Color.White
            )
            AsyncImage(
                model = imageUri,
                contentDescription = "Foto capture",
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.Fit
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                if (diagnose_cls != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (diagnose_cls.name.equals("Hoja Saludable")) {
                            Icon(
                                painter = painterResource(R.drawable.ic_success),
                                contentDescription = "Alerta",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(28.dp)
                            )
                        } else {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = "Alerta",
                                tint = Color(0xFFFFA000),
                                modifier = Modifier.size(28.dp)

                            )
                        }
                        Spacer(Modifier.size(20.dp))

                        Text(
                            text = diagnose_cls.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .background(
                                Color(0xFFFFF8E1),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(16.dp)

                    ) {
                        Text(
                            text = diagnose_cls.description, //"Se ha identificado que la hoja presenta signos de plaga de arañita roja. " +
                            //"Esta plaga succiona la savia de las plantas debilitándolas.",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color.Black,
                            softWrap = true,
                            overflow =  TextOverflow.Clip,
                            modifier = Modifier.fillMaxWidth()
                        )


                    }

                }


            }
        //}
    }
}