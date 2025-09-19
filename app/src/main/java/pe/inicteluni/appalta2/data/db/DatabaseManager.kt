package pe.inicteluni.appalta2.data.db

import android.content.Context
import android.content.ContentValues
import pe.inicteluni.appalta2.data.models.DiagnoseClass
import pe.inicteluni.appalta2.data.models.Diagnostico

class DatabaseManager(context: Context){
    private val dbHelper = AppDatabase(context)

    fun insertImage(file_path: String, creation_date: Long): Long{
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("ruta_archivo", file_path)
            put("fecha_creacion", creation_date)
        }
        val result = db.insert("imagen", null, values)
        db.close()
        return result
    }

    fun deleteImages(ids: List<Long>): Int {
        if(ids.isEmpty()) return 0
        val db = dbHelper.writableDatabase
        val placeholder = ids.joinToString(",") { "?" }
        val result = db.delete(
            "imagen",
            "id_imagen IN ($placeholder)",
            ids.map { it.toString() }.toTypedArray()
        )
        db.close()
        return result
    }

    fun deleteDiagnosis(id_diagnose: Long): Int{
        val db = dbHelper.writableDatabase
        val result = db.delete(
            "diagnostico",
            "id_diagnostico = ?",
                arrayOf(id_diagnose.toString())
        )
        db.close()
        return result
    }

    fun deleteDiagnoses(ids: List<Long>): Int {
        if(ids.isEmpty()) return 0
        val db = dbHelper.writableDatabase
        val placeholder = ids.joinToString(",") { "?" }
        val result = db.delete(
            "diagnostico",
            "id_diagnostico IN ($placeholder)",
            ids.map { it.toString() }.toTypedArray()
        )
        db.close()
        return result
    }

    fun insertDiagnosis(creation_date: Long,
                        id_class: Long,
                        probability: Float,
                        id_image: Long
    ): Long{
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("fecha_creacion", creation_date)
            put("id_clase", id_class)
            put("probabilidad", probability)
            put("id_imagen", id_image)
        }

        val result = db.insert("diagnostico", null, values)
        db.close()
        return result
    }

    fun getDiagnoses(): List<Diagnostico> {
        val list_diagnose = mutableListOf<Diagnostico>()
        val db = dbHelper.readableDatabase
        val query = """
            SELECT d.id_diagnostico, 
                   d.fecha_creacion, 
                   d.probabilidad,
                   c.nombre AS clase,
                   c.descripcion as descripcion,
                   i.ruta_archivo AS ruta_imagen,
                   c.id_clase_modelo AS id_clase_modelo
            FROM diagnostico d
            INNER JOIN clase_diagnostico c ON d.id_clase = c.id_clase
            INNER JOIN imagen i ON d.id_imagen = i.id_imagen
            ORDER BY d.fecha_creacion DESC
        """.trimIndent()

        val cursor = db.rawQuery(query, null)

        if (cursor.moveToFirst()){
            do {
                val diagnostico = Diagnostico(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id_diagnostico")),
                    creation_date = cursor.getLong(cursor.getColumnIndexOrThrow("fecha_creacion")),
                    title = cursor.getString(cursor.getColumnIndexOrThrow("clase")),
                    image_path = cursor.getString(cursor.getColumnIndexOrThrow("ruta_imagen")),
                    id_model_class = cursor.getInt(cursor.getColumnIndexOrThrow("id_clase_modelo")),
                    description = cursor.getString(cursor.getColumnIndexOrThrow("descripcion"))
                )
                list_diagnose.add(diagnostico)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list_diagnose
    }

    fun getAllDiagnoseClass(): List<DiagnoseClass> {
        val db = dbHelper.readableDatabase
        val list = mutableListOf<DiagnoseClass>()
        val cursor = db.rawQuery("SELECT * FROM clase_diagnostico", null)
        if (cursor.moveToFirst()){
            do {
                val diagnoseClass = DiagnoseClass(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id_clase")),
                    idModelClass = cursor.getInt(cursor.getColumnIndexOrThrow("id_clase_modelo")),
                    name = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                    description = cursor.getString(cursor.getColumnIndexOrThrow("descripcion"))
                )
                list.add(diagnoseClass)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }
}