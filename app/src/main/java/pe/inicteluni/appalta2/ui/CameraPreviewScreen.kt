package pe.inicteluni.appalta2.ui

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.provider.Settings
import android.net.Uri

import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.media.Image
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.motionEventSpy
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import pe.inicteluni.appalta2.R
import pe.inicteluni.appalta2.data.db.DatabaseManager
import pe.inicteluni.appalta2.data.models.DiagnoseClass
import pe.inicteluni.appalta2.ui.theme.GreenPrimary

@Composable
fun CameraPreviewScreen(navController : NavController){
    val context = LocalContext.current
    val dbManager = remember { DatabaseManager(context) }
    val diagnoses_class = remember { mutableStateListOf<DiagnoseClass>() }
    val activity = context as Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    // ImageCapture para la captura de foto
    //var imageCapture by remember { mutableStateOf<ImageCapture?>(null)}
    val imageCapture = remember { ImageCapture.Builder().build() }
    // Estado para el efecto de flash a tomar foto
    var flashVisible by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Permisos segun la version de Andriod
    val requiredPermissions = remember {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.READ_MEDIA_IMAGES
            )
        } else {
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        }
    }

    val hasPermissions = requiredPermissions.all {
        ContextCompat.checkSelfPermission(context, it) == PERMISSION_GRANTED
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.all { it.value}){
            Log.d("Permision", "Permisos concedidos")
        }else{
            Log.d("Permision", "Permisos Denegados")
            Toast.makeText(context, "Se requieren permisos de camara para accader a esta funcion", Toast.LENGTH_SHORT).show()
            val permanentlyDenied = permissions.any{(perm, granted) ->
                !granted && !ActivityCompat.shouldShowRequestPermissionRationale(context, perm)
            }

            if(permanentlyDenied){
                Toast.makeText(
                    context,
                    "Debes habilitar los permisos desde Ajustes",
                    Toast.LENGTH_SHORT
                ).show()
            }

            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            intent.data = Uri.fromParts("package", context.packageName, null)
            context.startActivity(intent)
        }

    }

    LaunchedEffect(Unit) {
        diagnoses_class.clear()
        diagnoses_class.addAll(dbManager.getAllDiagnoseClass())

        if(!hasPermissions){
            permissionLauncher.launch(requiredPermissions)
        }

    }

    fun takePhoto(){

        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "IMG_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES)
            }
        }

        val resolver = context.contentResolver

        val  uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: throw IllegalStateException("No se pudo crear el archivo en MediaStore")

        val outputStream = resolver.openOutputStream(uri)
            ?: throw IllegalStateException("No se pudo abrir el stream de salida")

        val outputOptions = ImageCapture.OutputFileOptions.Builder(outputStream).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object: ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    val savedUri = uri
                    if (savedUri != null){
                        Toast.makeText(context, "Foto guardada!", Toast.LENGTH_SHORT).show()
                        val encodedUri = Uri.encode(savedUri.toString())

                        val current_date = System.currentTimeMillis()
                        val id_image_db = dbManager.insertImage(
                            file_path = savedUri.toString(),
                            creation_date = current_date)

                        val randomIndex = (0..3).random()
                        val id_class = diagnoses_class[randomIndex].id
                        val id_model_class = diagnoses_class[randomIndex].idModelClass
                        val prob = 0.85f

                        dbManager.insertDiagnosis(
                            creation_date = current_date,
                            id_image = id_image_db,
                            id_class = id_class,
                            probability = prob

                        )

                        navController.navigate("photoPreview/$encodedUri/$id_model_class")
                    }else {
                        Toast.makeText(context, "Error: URI Nula", Toast.LENGTH_SHORT).show()
                    }
                    outputStream.close()
                    //dbManager.insertImage()
                }

                override fun onError(exception: ImageCaptureException) {
                    Toast.makeText(context, "Error al guardar: ${exception.message}", Toast.LENGTH_SHORT).show()
                }
            }
        )

    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {


        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ){
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                imageCapture
                            )
                        }catch (e: Exception){
                            Log.e("Diagnosticar", "Error inicializando cámara", e)
                        }
                    }, ContextCompat.getMainExecutor(ctx))

                    previewView
                },
                modifier = Modifier
                    .matchParentSize()

            )
            if(flashVisible) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.White.copy(alpha = 0.7f))
                )
            }

        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(40.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ){
            // Botón para abrir galería
            IconButton(
                onClick = {},
                modifier =
                    Modifier
                        .padding(16.dp)
                        .size(60.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_gallery),
                    contentDescription = "Abrir galeria",
                    modifier = Modifier
                        .padding(6.dp)
                )
            }

            // Botón de captura
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .border(3.dp, color = Color(0xFF2E7D32), shape = CircleShape)
                    .background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = {
                        flashVisible = true

                        scope.launch {
                            delay(100)
                            flashVisible = false
                        }

                        takePhoto()
                              },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GreenPrimary,
                        contentColor = GreenPrimary
                    ),
                    modifier = Modifier
                        .size(70.dp)
                ) { }

            }

            IconButton(
                onClick = {},
                modifier =
                    Modifier
                        .padding(16.dp)
                        .size(60.dp)
                        .alpha(0f),
                enabled = false
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_gallery),
                    contentDescription = "Abrir galeria",
                    modifier = Modifier
                        .padding(6.dp)
                )
            }


        }
    }
}

@Composable
fun FrameCorner() {
    val cornerSize = 40.dp
    val strokeWidth = 4.dp
    val color = Color(0xFF4CAF50)

    // Esquinas verdes
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(cornerSize)
                .drawBehind {
                    val stroke = strokeWidth.toPx()

                    drawLine(
                        color = color,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = stroke
                    )

                    drawLine(
                        color = color,
                        start = Offset(0f, 0f),
                        end = Offset(0f, size.height),
                        strokeWidth = stroke
                    )
                }
        )
    }
}