package pe.inicteluni.appalta2

import android.Manifest
import android.content.ContentValues
import android.os.Bundle
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.os.Build
import android.util.Log
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.foundation.Image
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.camera.core.ImageCapture
import androidx.camera.view.PreviewView
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.core.Preview
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowWidthSizeClass
import pe.inicteluni.appalta2.ui.theme.Appalta2Theme
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import coil.compose.AsyncImage
import pe.inicteluni.appalta2.ui.LoginScreen
import pe.inicteluni.appalta2.ui.HomeScreen
import pe.inicteluni.appalta2.ui.CameraPreviewScreen
import pe.inicteluni.appalta2.ui.PhotoPreviewScreen
import pe.inicteluni.appalta2.ui.HistoryScreen
import pe.inicteluni.appalta2.ui.MainScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Appalta2Theme {
                Surface(modifier = Modifier.fillMaxSize(),
                    color = Color.White//Color(0xFFE8F9C8)
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation(){
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = "login"
    ){
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("main")
                })
        }

        composable("main") {
            MainScreen(navController)
        }
    }
}

@Composable
fun CameraApp(){
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    //
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null)}
    var capturedImageUri by remember { mutableStateOf<Uri?>(null) }
    var showPreview by remember { mutableStateOf(false) }
    var fileName by remember { mutableStateOf("foto_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(
        Date()
    )}") }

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
        if (permissions.all {it.value}){
            Log.d("Permision", "Permisos concedidos")
        }else{
            Log.d("Permision", "Permisos Denegados")
        }
    }

    fun takePhoto(){
        imageCapture?.let { capture ->
            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "IMG_${System.currentTimeMillis()}.jpg")
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                ?: throw IllegalStateException("No se pudo crear el archivo en MediaStore")

            val outputStream = resolver.openOutputStream(uri)
                ?: throw IllegalStateException("No se pudo abrir el stream de salida")

            val outputOptions = ImageCapture.OutputFileOptions.Builder(outputStream).build()

            capture.takePicture(
                outputOptions,
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback{
                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                        outputStream.close()
                        capturedImageUri = uri
                        showPreview = true
                    }

                    override fun onError(exception: ImageCaptureException) {
                        Log.e("CameraApp", "Error al capturar imagen: ${exception.message}", exception)
                    }
                }
            )
        }
    }
    //Verifica verifica permissos solo una vez cuando se inicia composable
    LaunchedEffect(Unit) {
        if (!hasPermissions){
            permissionLauncher.launch(requiredPermissions)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
        ){
        if(!hasPermissions){
            PermissionRequest{
                permissionLauncher.launch(requiredPermissions)
            }
        } else {
            if(!showPreview) {


            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = fileName,
                onValueChange = {fileName = it},
                label = { Text("Nombre del Archivo") },
                //modifier = Modifier.fillMaxSize(0.8f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { takePhoto ()}
            ){
                Text("Tomar Foto")
            }
                CameraPreviewWithCapture(
                    modifier = Modifier.weight(1f),
                    onImageCaptureInitialized = { capture ->
                        imageCapture = capture
                    })
            } else {
                capturedImageUri?.let { uri ->
                    ImagePreview(
                        imageUri = uri.toString(),
                        onRetake = {
                            showPreview = false
                            capturedImageUri = null
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun PermissionRequest(
    onRequestPermissions: () -> Unit
){
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ){
        Text("Se necesitan permisos para usar la cámara y almacenamiento")
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onRequestPermissions,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Text("Solicitar Permisos")
        }
    }
}
@Composable
fun CameraPreviewWithCapture(
    modifier: Modifier = Modifier,
    onImageCaptureInitialized: (ImageCapture) -> Unit
){
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        AndroidView(
            modifier = modifier,
            factory = { ctx ->
                PreviewView(ctx).apply {
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }
            },
            update = { previewView ->
                val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    val capture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()
                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            capture
                        )
                        onImageCaptureInitialized(capture)
                    }catch (exc: Exception){
                        exc.printStackTrace()
                    }
                }, ContextCompat.getMainExecutor(context))
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ){
            // Botón para abrir galería
            IconButton(
                onClick = {}
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBox,
                    contentDescription = "Abrir galeria",
                    modifier = Modifier.size(60.dp)
                )
            }
            // Botón de captura
            IconButton(
                onClick = {},
                modifier = Modifier
                    .size(80.dp)
                    .background(Color.Green,
                        shape = CircleShape)
            ) {

            }
        }
    }

}
fun createImageFile(context: Context, filename:String): File {
    var contentValues = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, "$filename.jpg")
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q){
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Appalta2")
        }
    }
    return try {
        val uri =   context.contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            contentValues)?:throw IllegalStateException("No se puedo crear el archivo de la imagen")
        val outputStream = context.contentResolver.openOutputStream(uri)
        val file = File(uri.path ?: throw IllegalStateException("Path nulo"))
        outputStream?.close()
        file
    } catch (e: Exception){
        val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
        val storageDir = File(picturesDir, "MyCameraApp").apply {
            if(!exists()) mkdirs()
        }
        File.createTempFile(
            filename,
            ".jpg",
            storageDir
        )
    }
}

@Composable
fun ImagePreview(
    imageUri: String,
    onRetake: () -> Unit,
    modifier: Modifier = Modifier
){
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AsyncImage(
            model = imageUri,
            contentDescription = "Vista Previa de la Foto",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {onRetake()}) {
            Text("Volver a Tomar Foto")
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}


