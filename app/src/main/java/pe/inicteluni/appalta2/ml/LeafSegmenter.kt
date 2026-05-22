package pe.inicteluni.appalta2.ml
import android.util.Log // Asegúrate de importar esto
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import com.google.ai.edge.litert.Accelerator
import com.google.ai.edge.litert.CompiledModel
import pe.inicteluni.appalta2.ml.LeafDamageClassifier // Opcional si están en el mismo paquete

class LeafSegmenter(
    context: Context,
    modelPath: String = "deeplab_v3_mobilenetlarge.tflite"
) {
    // 1. Configuración del modelo con LiteRT
    private val model: CompiledModel = CompiledModel.create(
        context.assets,
        modelPath,
        CompiledModel.Options(Accelerator.CPU) // Puedes cambiar a GPU si el dispositivo lo soporta
    )

    private val inputBuffers = model.createInputBuffers()
    private val outputBuffers = model.createOutputBuffers()

    // Constantes del modelo
    private val IMG_SIZE = 512
    private val NUM_CLASSES = 3 // 0: Fondo, 1: Hoja, 2: Otro
    private val MIN_PIXELS_THRESHOLD = 10

    fun segmentAndCut(bitmap: Bitmap): Bitmap? {
        try {
            // A. Preparar Bitmap
            val safeBitmap = ensureBitmapReadable(bitmap)
            // 1. MEDIR PREPROCESAMIENTO (Resize + bitmapToFloatArray)
            // -----------------------------------------------------
            val startPre = System.currentTimeMillis()
            // B. Preprocesamiento (Resize + Normalización)
            // Necesitamos la versión escalada para extraer los pixeles originales después
            val scaledBitmap = Bitmap.createScaledBitmap(safeBitmap, IMG_SIZE, IMG_SIZE, true)
            val inputTensor = bitmapToFloatArrayV1(scaledBitmap, IMG_SIZE)

            // C. Inferencia
            inputBuffers[0].writeFloat(inputTensor)


            val endPre = System.currentTimeMillis()
            val timePre = endPre - startPre

            // -----------------------------------------------------
            // 2. MEDIR INFERENCIA (Solo la ejecución del modelo)
            // -----------------------------------------------------
            val startInf = System.currentTimeMillis()

            model.run(inputBuffers, outputBuffers)
            val endInf = System.currentTimeMillis()
            val timeInf = endInf - startInf
            // -----------------------------------------------------
            // 3. MEDIR POSTPROCESAMIENTO (Leer salida + createMaskedBitmap)
            // -----------------------------------------------------
            val startPost = System.currentTimeMillis()
            // D. Leer salida
            // El output es un array plano de tamaño: 512 * 512 * 3
            val outputArray = outputBuffers[0].readFloat()

            val result = createMaskedBitmap(outputArray, scaledBitmap)

            val endPost = System.currentTimeMillis()
            val timePost = endPost - startPost

            // E. Post-procesamiento (Recorte)

            val total = timePre + timeInf + timePost
            Log.d("TIEMPOS_DEBUG", "------------------------------------------")
            Log.d("TIEMPOS_DEBUG", "⏱️ Preprocesamiento : $timePre ms")
            Log.d("TIEMPOS_DEBUG", "⏱️ Inferencia       : $timeInf ms")
            Log.d("TIEMPOS_DEBUG", "⏱️ Postprocesamiento: $timePost ms")
            Log.d("TIEMPOS_DEBUG", "🟰 TIEMPO TOTAL     : $total ms")
            Log.d("TIEMPOS_DEBUG", "------------------------------------------")
            return result

        } catch (e: Exception) {
            Log.e("ML_ERROR", "Error al leer la salida: ${e.message}")
            e.printStackTrace()
            return null
        }
    }

    private fun ensureBitmapReadable(bmp: Bitmap): Bitmap {
        return if (bmp.config != Bitmap.Config.ARGB_8888) {
            bmp.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            bmp
        }
    }

    private fun bitmapToFloatArray(bitmap: Bitmap, size: Int): FloatArray {
        // 1. Extraer todos los píxeles a un array de enteros (ARGB_8888)
        val intValues = IntArray(size * size)
        bitmap.getPixels(intValues, 0, size, 0, 0, size, size)

        // 2. Preparar el array de salida (3 canales: R, G, B)
        val floatInput = FloatArray(size * size * 3)
        var idx = 0

        // 3. Extraer componentes y guardarlos sin normalizar
        for (pixelValue in intValues) {
            // Extraemos los canales usando bit shifting y máscaras
            // Conservamos el valor 0-255 tal cual
            val r = (pixelValue shr 16 and 0xFF).toFloat()
            val g = (pixelValue shr 8 and 0xFF).toFloat()
            val b = (pixelValue and 0xFF).toFloat()

            floatInput[idx++] = r
            floatInput[idx++] = g
            floatInput[idx++] = b
        }
        return floatInput
    }

    /**
     * Convierte el bitmap a float array aplicando la normalización Mean/Std de ImageNet
     * necesaria para DeepLabV3.
     */
    private fun bitmapToFloatArrayV1(bitmap: Bitmap, size: Int): FloatArray {
        val mean = floatArrayOf(0.485f, 0.456f, 0.406f)
        val std = floatArrayOf(0.229f, 0.224f, 0.225f)

        // 1. Extraer TODOS los píxeles de golpe a un array de enteros
        val intValues = IntArray(size * size)
        bitmap.getPixels(intValues, 0, size, 0, 0, size, size)

        val floatInput = FloatArray(size * size * 3)
        var idx = 0

        // 2. Iterar sobre el array de enteros (miles de veces más rápido que getPixel)
        for (pixelValue in intValues) {
            // Extraer canales usando bit shifting
            val r = ((pixelValue shr 16) and 0xFF) / 255f
            val g = ((pixelValue shr 8) and 0xFF) / 255f
            val b = (pixelValue and 0xFF) / 255f

            // Normalizar y guardar
            floatInput[idx++] = (r - mean[0]) / std[0]
            floatInput[idx++] = (g - mean[1]) / std[1]
            floatInput[idx++] = (b - mean[2]) / std[2]
        }
        return floatInput
    }

    /**
     * Reconstruye la imagen tomando los logits del modelo y aplicando transparencia
     * donde no detecta "Hoja".
     */
    private fun createMaskedBitmap(output: FloatArray, original: Bitmap): Bitmap? {
        val size = IMG_SIZE
        val totalPixels = size * size

        // 1. Obtenemos los píxeles originales en un array
        val originalPixels = IntArray(totalPixels)
        original.getPixels(originalPixels, 0, size, 0, 0, size, size)

        // 2. Preparamos el array de salida
        val outputPixels = IntArray(totalPixels)

        // Offsets para formato NCHW (Planar)
        val planeSize = totalPixels
        val class0Offset = 0
        val class1Offset = planeSize
        val class2Offset = planeSize * 2

        var leafPixelCount = 0

        // 3. Loop optimizado (sin llamadas a funciones externas dentro)
        for (i in 0 until totalPixels) {
            val scoreBg = output[class0Offset + i]
            val scoreLeafHaz = output[class1Offset + i]
            val scoreLeafEnves = output[class2Offset + i]

            // Lógica de decisión
            val isLeaf = (scoreLeafHaz > scoreBg) || (scoreLeafEnves > scoreBg)

            if (isLeaf) {
                outputPixels[i] = originalPixels[i] // Copiamos el color original
                leafPixelCount++
            } else {
                outputPixels[i] = Color.TRANSPARENT
            }
        }

        if (leafPixelCount < MIN_PIXELS_THRESHOLD) return null

        // 4. Crear el bitmap final de golpe
        return Bitmap.createBitmap(outputPixels, size, size, Bitmap.Config.ARGB_8888)
    }

    fun close() {
        model.close()
    }
}