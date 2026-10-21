package pe.inicteluni.appalta2.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import pe.inicteluni.appalta2.data.db.DatabaseManager
import pe.inicteluni.appalta2.data.models.Diagnostico
import pe.inicteluni.appalta2.data.models.User
import pe.inicteluni.appalta2.ui.viewmodels.UserViewModel
import pe.inicteluni.appalta2.utils.DateUtils


@Composable
fun HistoryScreen(
    navController : NavController,
    userViewModel : UserViewModel){
    val context = LocalContext.current

    val dbManager = remember {DatabaseManager(context)}
    var diagnoses = remember { mutableStateListOf<Diagnostico>()}
    val user by userViewModel.user.collectAsState()
    val user_id = user?.id?: -1

    LaunchedEffect(Unit) {
        diagnoses.clear()
        // distinctBy filtra los resultados para mostrar solo un ítem por cada foto analizada
        diagnoses.addAll(dbManager.getDiagnosesByUser(user_id).distinctBy { it.id })
    }

    val selected = diagnoses.count{ it.seleccionado}

    fun deleteDiagnoses(all_diagnoses: List<Diagnostico>){
        val selectedIds: List<Long> = all_diagnoses
            .filter { it.seleccionado }
            .map { it.id.toLong() }

        if (selectedIds.isNotEmpty()){
            dbManager.deleteDiagnoses(selectedIds)
            diagnoses.clear()
            diagnoses.addAll(dbManager.getDiagnosesByUser(user_id).distinctBy { it.id })
        }
    }

    fun goToPreviewDiagnose(diagnose: Diagnostico){
        val savedUri = diagnose.image_path
        val id_diagnostico = diagnose.id
        //val id_model_class = diagnose.id_model_class
        val encodedUri = Uri.encode(savedUri.toString())
        //Toast.makeText(context, "id_model=$id_model_class", Toast.LENGTH_SHORT).show()
        navController.navigate("photoPreview/$encodedUri/$id_diagnostico")
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        // Encabezado
        Text("Diagnosticos",
            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Seleccionados ($selected)", fontWeight = FontWeight.Medium)
            Row {
                IconButton(
                    onClick = {}
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Compartir")
                }

                IconButton(
                    onClick = { deleteDiagnoses(diagnoses)}
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Elminar", tint = Color.Red)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Lista Diagnosticos

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(diagnoses, key = { "${it.id}_${it.title}" }){ diag ->
                DiagnosticoItem(
                    diagnostico = diag,
                    onCheckedChange = { checked ->
                        val index = diagnoses.indexOfFirst { it.id == diag.id }
                        if(index != -1){
                            diagnoses[index] = diagnoses[index].copy(seleccionado = checked)
                        }
                    },
                    onClick = {goToPreviewDiagnose(diag)}
                )
            }
        }
    }

}

@Composable
fun DiagnosticoItem(diagnostico: Diagnostico,
                    onCheckedChange: (Boolean) -> Unit,
                    onClick: ()->Unit) {
    val uri = diagnostico.image_path
    val imageUri = remember(uri) { Uri.parse(uri)}

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF5F9F5),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable {onClick()}
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ){
        AsyncImage(
            model = imageUri,
            contentDescription = "Imagen diagnóstico",
            modifier = Modifier.size(60.dp),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)){
            Text(diagnostico.title, fontWeight = FontWeight.Bold)
            Text(DateUtils.timestampToString(diagnostico.creation_date), fontWeight = FontWeight.Medium, color = Color.Gray)
        }

        Checkbox(
            checked = diagnostico.seleccionado,
            onCheckedChange = onCheckedChange
        )
    }
}

