package pe.inicteluni.appalta2.ml

import android.content.Context
import android.graphics.Bitmap
import androidx.core.graphics.get
import com.google.ai.edge.litert.Accelerator
import com.google.ai.edge.litert.CompiledModel
import com.google.ai.edge.litert.TensorBuffer
import java.nio.ByteBuffer

class LeafDamageClassifier(
    context: Context,
    modelPath: String = "efficientnetv2_s_final.tflite"//,
    //private val labels: List<String>
){
    private val model: CompiledModel = CompiledModel.create(
        context.assets,
        modelPath,
        CompiledModel.Options(Accelerator.CPU))

    private val inputBuffers = model.createInputBuffers()
    private val outputBuffers = model.createOutputBuffers()

    fun classify(bitmap: Bitmap): Pair<Int, Float>{
        // Convertir la imagen a float array normalizado
        val safe = ensureBitmapReadable(bitmap)
        val inputTensor = bitmapToFloatArray(safe, 224)
        // Enviar los datos al buffer
        inputBuffers[0].writeFloat(inputTensor)
        // Ejecutar inferencia
        model.run(inputBuffers, outputBuffers)

        // Leer resultados del output
        val output = outputBuffers[0].readFloat()

        // output es un FloatArray
        val bestIdx = output.indices.maxByOrNull { output[it] } ?: 0
        return Pair(bestIdx, output[bestIdx])
    }

    fun ensureBitmapReadable(bmp: Bitmap): Bitmap {
        return if (bmp.config != Bitmap.Config.ARGB_8888) {
            bmp.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            bmp
        }
    }

    private fun bitmapToFloatArray(bitmap: Bitmap, size:Int): FloatArray{
        val resized = Bitmap.createScaledBitmap(bitmap, size, size, true)
        val array = FloatArray(size * size * 3)
        var idx = 0

        for (y in 0 until size){
            for (x in 0 until size){
                val pixel = resized.getPixel(x,y)
                array[idx++] = ((pixel shr 16) and 0xFF) / 255f
                array[idx++] = ((pixel shr 8) and 0xFF) / 255f
                array[idx++] = (pixel and 0xFF) / 255f
            }
        }
        return array
    }

    fun close() {
        model.close()
    }
}
