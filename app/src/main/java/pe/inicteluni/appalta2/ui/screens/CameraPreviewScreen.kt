package pe.inicteluni.appalta2.ui.screens

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.provider.Settings
import android.net.Uri
import androidx.compose.foundation.Image
import android.content.pm.PackageManager.PERMISSION_GRANTED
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.BlendMode
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pe.inicteluni.appalta2.R
import pe.inicteluni.appalta2.data.db.DatabaseManager
import pe.inicteluni.appalta2.data.models.DiagnoseClass
import pe.inicteluni.appalta2.ui.theme.GreenPrimary
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.content.ContentResolver
import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import pe.inicteluni.appalta2.ml.LeafDamageClassifier
import pe.inicteluni.appalta2.ml.LeafMTDamageClassifier
import pe.inicteluni.appalta2.ml.LeafSegmenter
import pe.inicteluni.appalta2.ui.components.ScanningOverlay
import pe.inicteluni.appalta2.ui.viewmodels.UserViewModel
import java.io.File
import java.io.FileOutputStream

@Composable
fun CameraPreviewScreen(
    navController : NavController,
    userViewModel: UserViewModel,){
    val context = LocalContext.current

    val classifier: LeafDamageClassifier = remember {
        LeafDamageClassifier(
            context = context
        )
    }

    val segmenter: LeafSegmenter = remember {
        LeafSegmenter(
            context = context
        )
    }

    val mtDamageClassifier: LeafMTDamageClassifier = remember {
        LeafMTDamageClassifier(
            context = context
        )
    }

    val dbManager = remember { DatabaseManager(context) }
    val diagnoses_class = remember { mutableStateListOf<DiagnoseClass>() }

    val user by userViewModel.user.collectAsState()

    val user_id = user?.id ?: -1
    val activity = context as Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    // ImageCapture para la captura de foto
    //var imageCapture by remember { mutableStateOf<ImageCapture?>(null)}
    val imageCapture = remember { ImageCapture.Builder().build() }

    // Estado para el efecto de flash a tomar foto
    var flashVisible by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(value = false) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null)}

    // --- NUEVO: Estado para la máscara de segmentación (el "brillo") ---
    var segmentationMask by remember { mutableStateOf<Bitmap?>(null) }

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

//    fun classifyImage(bitmap: Bitmap): Pair<String, Float> {
//        val tensorImage = TensorImage.fromBitmap(bitmap)
////        val results = classifier.classify(tensorImage)
////
////        val category = results[0].categories.maxByOrNull { it.score }!!
////        return Pair(category.label, category.score)
//        return Pair("Mosca", 0.75f)
//    }


    suspend fun copyImageToInternalStorage(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(uri) ?: return@withContext null

            // Creamos un nombre único para la captura de la hoja
            val fileName = "diagnostico_hoja_${System.currentTimeMillis()}.jpg"

            // Lo guardamos en el directorio interno de la app (filesDir)
            val file = File(context.filesDir, fileName)
            val outputStream = FileOutputStream(file)

            inputStream.copyTo(outputStream)

            inputStream.close()
            outputStream.close()

            // Retornamos la URI del nuevo archivo interno como String
            return@withContext Uri.fromFile(file).toString()

        } catch (e: Exception) {
            Log.e("Storage", "Error copiando imagen al almacenamiento interno", e)
            return@withContext null
        }
    }

    fun processAndAnalyzeImage(bitmap: Bitmap, uri: Uri) {
        // 1. Configurar UI inicial
        capturedBitmap = bitmap
        segmentationMask = null
        isProcessing = true

        scope.launch {
            try {
                // 2. INFERENCIA MULTITAREA (Un solo pase por el modelo LiteRT)
                // Aquí adentro es donde se hace el Letterboxing, el ByteBuffer CHW y se llama al intérprete
                val resultado = withContext(Dispatchers.Default) {
                    mtDamageClassifier.analyze(bitmap)
                }

                // 3. VALIDAR RESULTADOS
                if (resultado?.mascaraBitmap == null) {
                    isProcessing = false
                    capturedBitmap = null
                    Toast.makeText(context, "No se detectó tejido foliar válido.", Toast.LENGTH_LONG).show()
                    return@launch
                }

                // 4. MOSTRAR RESALTADO VERDE (Highlight) en la UI
                segmentationMask = resultado.mascaraBitmap
                delay(1000) // Pausa estética para el usuario

                // 5. GUARDAR EN BD Y NAVEGAR
                val current_date = System.currentTimeMillis()

                // Copiamos la imagen al directorio seguro de la app
                val permanentUriString = copyImageToInternalStorage(context, uri)
                    ?: uri.toString() // Fallback a la original por si algo falla

                val id_image_db = dbManager.insertImage(
                    file_path = permanentUriString, //uri.toString(),
                    creation_date = current_date
                )

                // Manejo Multi-Etiqueta: Guardamos cada danio detectado
                if (resultado.states.isNotEmpty()) {

                    // A. CREAMOS EL DIAGNÓSTICO BASE (Una sola vez)
                    val id_diagnostico = dbManager.insertDiagnosis(
                        creation_date = current_date,
                        id_image = id_image_db,
                        id_user = user_id
                    )


                    var idModelClassPrincipal = 0 // Para enviar a la siguiente pantalla

                    resultado.states.forEach { (predId, predScore) ->
                        val found = diagnoses_class.getOrNull(predId)
                        if (found != null) {
                            idModelClassPrincipal = found.idModelClass

                            dbManager.insertSintomaDetectado(
                                id_diagnostico = id_diagnostico,
                                id_clase = found.id, // Asegúrate de que este sea el ID de la tabla clase_diagnostico
                                probabilidad = predScore
                            )
                        }
                    }

                    // 6. NAVEGAR (Usamos la clase de mayor probabilidad para la ruta)
                    val encodedUri = Uri.encode(uri.toString())

                    isProcessing = false
                    capturedBitmap = null
                    segmentationMask = null

                    navController.navigate("photoPreview/$encodedUri/$id_diagnostico")

                } else {
                    // Si la lista está vacía, la red predijo la clase 0 (Sana)
                    isProcessing = false
                    Toast.makeText(context, "Hoja Sana. No se detectaron patologías.", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                isProcessing = false
                capturedBitmap = null
                segmentationMask = null
                Log.e("Error", "Error procesando: ${e.message}")
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun processAndAnalyzeImageV1(bitmap: Bitmap, uri: Uri) {
        // 1. Configurar UI inicial: Mostrar imagen estática y activar "Escaner"
        capturedBitmap = bitmap
        segmentationMask = null // Limpiar máscara anterior
        isProcessing = true

        scope.launch {
            try {
                // 2. SEGMENTAR (Operación pesada)
                // delay(500) // Opcional: Pequeña pausa para que se vea el inicio del escáner

                val segmentedResult = withContext(Dispatchers.Default) {
                    segmenter.segmentAndCut(bitmap)
                }

                // 3. VALIDAR SI SE ENCONTRÓ HOJA
                if (segmentedResult == null) {
                    isProcessing = false
                    capturedBitmap = null
                    Toast.makeText(context, "No se detectó ninguna hoja válida.", Toast.LENGTH_LONG).show()
                    return@launch
                }

                // 4. MOSTRAR RESALTADO VERDE (Highlight)
                segmentationMask = segmentedResult // Esto activa el Image con ColorFilter en la UI

                // Pausa estética para que el usuario vea qué se detectó
                delay(1000)

                // 5. CLASIFICAR (Usando la imagen recortada)
                val (predId, predScore) = try {
                    withContext(Dispatchers.Default) {
                        classifier.classify(segmentedResult)
                    }
                } catch (e: Exception) {
                    Log.e("TFLite", "Error clasificación: ${e.message}")
                    Pair(-1, 0.0f)
                }

                // 6. GUARDAR EN BD
                val current_date = System.currentTimeMillis()
                val id_image_db = dbManager.insertImage(
                    file_path = uri.toString(),
                    creation_date = current_date
                )

                if (predId >= 0) {
                    val found = diagnoses_class.getOrNull(predId)
                    val id_class = found?.id ?: diagnoses_class.random().id
                    val id_model_class = found?.idModelClass ?: diagnoses_class.random().idModelClass

                    dbManager.insertDiagnosis(
                        creation_date = current_date,
                        id_image = id_image_db,
                        id_user = user_id
                    )

                    // 7. NAVEGAR
                    val encodedUri = Uri.encode(uri.toString())

                    // Limpieza de estados antes de irnos
                    isProcessing = false
                    capturedBitmap = null
                    segmentationMask = null

                    navController.navigate("photoPreview/$encodedUri/$id_model_class")
                } else {
                    isProcessing = false
                    Toast.makeText(context, "No se pudo clasificar la enfermedad.", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                isProcessing = false
                capturedBitmap = null
                segmentationMask = null
                Log.e("Error", "Error procesando: ${e.message}")
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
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

                        try {
                            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                val source = ImageDecoder.createSource(resolver, uri)
                                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                                    // Si tu modelo necesita un tamaño fijo, puedes escalar aquí:
                                    // decoder.setTargetSize(MODEL_WIDTH, MODEL_HEIGHT)
                                    decoder.isMutableRequired = false
                                }
                            } else {
                                // fallback si API < 28 (opcional)
                                MediaStore.Images.Media.getBitmap(resolver, uri)
                            }

                            processAndAnalyzeImage(bitmap, savedUri)

//                            capturedBitmap = bitmap // Guardamos para mostrar en pantalla
//                            // Clasificar en coroutine (off main thread)
//                            isProcessing = true
//
//                            scope.launch {
//                                //isProcessing = true
//
//                                // 1. Segmentar
//                                val segmentedBitmap = withContext(Dispatchers.Default) {
//                                    segmenter.segmentAndCut(bitmap)
//                                }
//
//                                // 2. VALIDAR SI SE ENCONTRÓ ALGO
//                                if (segmentedBitmap == null){
//                                    isProcessing = false
//                                    capturedBitmap = null
//                                    Toast.makeText(
//                                        context,
//                                        "No se detectó ninguna hoja válida. Intenta acercarte más.",
//                                        Toast.LENGTH_LONG
//                                    ).show()
//                                    return@launch
//                                }
//                                segmentationMask = segmentedBitmap
//                                delay(3000)
//                                // 3. Clasificar (Solo llega aquí si segmentedBitmap NO es null)
//                                val (predId, predScore) = try {
//                                    withContext(Dispatchers.Default) {
//                                        classifier.classify(segmentedBitmap)
//                                    }
//                                } catch (e: Exception) {
//                                    Log.e("TFLite", "Error clasificación: ${e.message}")
//                                    Pair(-1, 0.0f)
//                                }
//
//                                // guardar en BD (ahora con la predicción real)
//                                val current_date = System.currentTimeMillis()
//                                val id_image_db = dbManager.insertImage(
//                                    file_path = uri.toString(),
//                                    creation_date = current_date
//                                )
//                                // Buscar id de clase en tu tabla: si tu DB tiene mapping por label -> idModelClass
//                                // Aquí ejemplifico: intento buscar clase por id pred, si no existe uso random
//                                if (predId >=0) {
//                                    val found = diagnoses_class[predId] // ajusta propiedad 'name'
//                                    val id_class = found?.id ?: diagnoses_class.random().id
//                                    val id_model_class = found?.idModelClass ?: diagnoses_class.random().idModelClass
//                                    val prob = predScore
//
//                                    dbManager.insertDiagnosis(
//                                        creation_date = current_date,
//                                        id_image = id_image_db,
//                                        id_class = id_class,
//                                        probability = prob,
//                                        id_user = user_id
//                                    )
//
//                                    // navegar a preview pasando uri y id_model_class
//                                    val encodedUri = Uri.encode(uri.toString())
//
//                                    delay(1000)
//                                    // Limpieza final
//                                    isProcessing = false
//                                    capturedBitmap = null
//                                    segmentationMask = null
//                                    navController.navigate("photoPreview/$encodedUri/$id_model_class")
//                                }
//                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error al procesar imagen: ${e.message}", Toast.LENGTH_SHORT).show()
                            isProcessing = false
                        }

                    }else {
                        Toast.makeText(context, "Error: URI Nula", Toast.LENGTH_SHORT).show()
                        isProcessing = false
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

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {

            try {
                val resolver = context.contentResolver

                val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(resolver, uri)
                    ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                        decoder.isMutableRequired = false  // evita Config.HARDWARE
                    }
                } else {
                    MediaStore.Images.Media.getBitmap(resolver, uri)
                }
                processAndAnalyzeImage(bitmap, uri)
                // Ejecutar clasificación en coroutine
//                scope.launch {
//                    val (predId, predScore) = try {
//                        classifier.classify(bitmap)
//                    } catch (e: Exception) {
//                        Log.e("TFLite", "Error clasificando imagen de galería: ${e.message}")
//                        Pair(-1, 0.0f)
//                    }
//
//                    val currentDate = System.currentTimeMillis()
//
//                    // Registrar imagen en base de datos usando su URI real
//                    val idImage = dbManager.insertImage(
//                        file_path = uri.toString(),
//                        creation_date = currentDate
//                    )
//
//                    if (predId >= 0) {
//                        val found = diagnoses_class[predId]
//                        val id_class = found?.id ?: diagnoses_class.random().id
//                        val id_model_class = found?.idModelClass ?: diagnoses_class.random().idModelClass
//
//                        dbManager.insertDiagnosis(
//                            creation_date = currentDate,
//                            id_image = idImage,
//                            id_class = id_class,
//                            probability = predScore,
//                            id_user = user_id
//                        )
//
//                        val encodedUri = Uri.encode(uri.toString())
//                        navController.navigate("photoPreview/$encodedUri/$id_model_class")
//                    }
//                }
//
            } catch (e: Exception) {
                Toast.makeText(context, "Error al cargar imagen: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    Box(modifier = Modifier.fillMaxWidth()){
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ){

                // CAPA 1: La Cámara en vivo (Siempre está, pero quedará tapada)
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
                // CAPA 2: La Imagen Congelada

                if (isProcessing && capturedBitmap != null) {
                    Image(
                        bitmap = capturedBitmap!!.asImageBitmap(),
                        contentDescription = "Foto capturada",
                        contentScale = ContentScale.Crop, // Importante para llenar pantalla
                        modifier = Modifier.matchParentSize()
                    )
                }

                // CAPA 3: MÁSCARA DE RESALTADO (Highlight) ---

                if (isProcessing && segmentationMask != null) {
                    Image(
                        bitmap = segmentationMask!!.asImageBitmap(),
                        contentDescription = "Mask Highlight",
                        contentScale = ContentScale.FillBounds, // Debe coincidir con la Capa 2
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(0.7f), // Un poco de transparencia general
                        // TINTADO VERDE: Pinta los pixeles no transparentes (la hoja) de verde
                        colorFilter = ColorFilter.tint(
                            color = Color(0xFF00E676), // Un verde neón brillante
                            blendMode = BlendMode.SrcIn // Reemplaza el color de la hoja por verde
                        )
                    )
                }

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
                    onClick = {galleryLauncher.launch("image/*")},
                    modifier =
                        Modifier
                            .padding(16.dp)
                            .size(60.dp),
                    enabled = !isProcessing // Bloquear si procesa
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
                            .size(70.dp),
                        enabled = !isProcessing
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
        // 2. OVERLAY DE ESCANEO (Se muestra encima de todo cuando isProcessing es true)
        // CAPA 4: Escáner (Overlay Animation)
        ScanningOverlay(isVisible = isProcessing && segmentationMask == null)
    }
}




fun loadBitmapCompat(resolver: ContentResolver, uri: Uri): Bitmap {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        // API 28+
        val source = ImageDecoder.createSource(resolver, uri)
        ImageDecoder.decodeBitmap(source)
    } else {
        // API 24–27 (tu caso)
        resolver.openInputStream(uri).use { input ->
            BitmapFactory.decodeStream(input)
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