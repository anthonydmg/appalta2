package pe.inicteluni.appalta2.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.inicteluni.appalta2.R

@Composable
fun GuideScreen(
){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF9FAF9))
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Text(
            "Guía para una foto perfecta",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp)
        )

        Text(
            "Sigue estos sencillos consejos para obtener un diagnóstico más preciso.",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
        )

        //Encuadre
        SectionCard(
            title = "Encuadre y tipo de hoja",
            description = "Asegúrate de que la hoja ocupe la mayor parte de la foto. Puedes usar hojas del árbol o desprendidas."
        ) {
            SubSection(title = "Tomas Correctas") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SampleCard("Hoja en el árbol", R.drawable.ic_avocado_home)
                    SampleCard("Hoja desprendida", R.drawable.ic_avocado_home)
                }
            }

            SubSection(title = "Tomas Incorrectas") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SampleCard("Muy lejos", R.drawable.ic_avocado_home)
                    SampleCard("Muy cerca", R.drawable.ic_avocado_home)
                    SampleCard("Múltiples hojas", R.drawable.ic_avocado_home)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        // Iluminacion
        InfoCard(
            title = "Iluminación ideal",
            description = "Usa luz natural, pero evita el brillo excesivo. La luz solar directa puede funcionar si no es muy intensa."
        )

        InfoCard(
            title = "Sombras",
            description = "Evita sombras parciales sobre la hoja. Las sombras tenues y uniformes son aceptables."
        )

        InfoCard(
            title = "Enfoque claro",
            description = "Asegúrate de que la hoja esté bien enfocada y no borrosa."
        )

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
fun SectionCard(
  title: String,
  description: String,
  content: @Composable ColumnScope.() -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(16.dp)

    ) {
        Text(title,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )

        Text(description,
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.padding(top = 4.dp))

        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}

@Composable
fun SubSection(title: String, content: @Composable () -> Unit) {
    Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    Spacer(modifier = Modifier.height(8.dp))
    content()
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
fun SampleCard(label: String, imageRes: Int) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(Color(0xFFF0F0F0), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ){
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(50.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun InfoCard(title: String, description: String){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(16.dp)
            .padding(vertical = 8.dp)
    ) {
        Text(title, fontWeight = FontWeight.Bold)
        Text(description, fontSize = 13.sp, color = Color.Gray,
            modifier = Modifier.padding(top = 4.dp))
    }
}



